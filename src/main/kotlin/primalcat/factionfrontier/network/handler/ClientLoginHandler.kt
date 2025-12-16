package primalcat.factionfrontier.network.handler

import net.minecraft.network.chat.Component
import net.neoforged.neoforge.network.handling.IPayloadContext
import primalcat.factionfrontier.network.payload.ClientLoginPayload
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.time.Duration
import java.util.concurrent.CompletableFuture
import java.util.concurrent.CompletionException
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference

object ClientLoginHandler {
    private val httpClient = HttpClient.newBuilder()
        .connectTimeout(Duration.ofSeconds(10))
        .build()

    private val AUTH_SERVERS = listOf(
        "http://melorium.ru:8080/auth/signin",
        "http://89.23.100.63:8080/auth/signin"
    )

    sealed class AuthResult {
        object Success : AuthResult()
        object Unauthorized : AuthResult()
        object Error : AuthResult()
    }

    fun handleClientLogin(payload: ClientLoginPayload, context: IPayloadContext) {
        val player = context.player() ?: return

        context.enqueueWork {
            val result = authenticatePlayer(payload.param1, payload.param2)

            when (result) {
                is AuthResult.Success -> {
                    println("Игрок ${payload.param1} успешно авторизован")
                }
                is AuthResult.Unauthorized -> {
                    println("Игрок ${payload.param1} получил 401 - отклонение")
                    context.disconnect(Component.literal("Вы не прошли проверку авторизации"))
                }
                is AuthResult.Error -> {
                    println("Игрок ${payload.param1} - ошибка подключения к серверам авторизации")
                    context.disconnect(Component.literal("Ошибка подключения к серверу авторизации"))
                }
            }
        }.exceptionally { e ->
            println("Исключение при авторизации: ${e.message}")
            e.printStackTrace()
            context.disconnect(Component.literal("Критическая ошибка при авторизации"))
            null
        }
    }

    private fun authenticatePlayer(username: String, accessToken: String): AuthResult {
        val json = """
            {
                "username": "$username",
                "password": "$accessToken"
            }
        """.trimIndent()

        val finalResult = AtomicReference<AuthResult?>(null)
        val latch = CountDownLatch(AUTH_SERVERS.size)

        val futures = AUTH_SERVERS.map { serverUrl ->
            CompletableFuture.supplyAsync {
                try {
                    val result = makeAuthRequest(serverUrl, json)

                    if (result is AuthResult.Unauthorized) {
                        finalResult.compareAndSet(null, AuthResult.Unauthorized)
                        println("Получен 401 от $serverUrl - немедленный выход")
                        repeat(AUTH_SERVERS.size) { latch.countDown() }
                        return@supplyAsync result
                    }

                    if (result is AuthResult.Success) {
                        finalResult.compareAndSet(null, AuthResult.Success)
                        println("Получен 200 от $serverUrl")
                    }

                    latch.countDown()
                    result

                } catch (e: Exception) {
                    println("Ошибка при запросе к $serverUrl: ${e.message}")
                    latch.countDown()
                    AuthResult.Error
                }
            }
        }

        try {
            latch.await()
        } catch (e: InterruptedException) {
            e.printStackTrace()
        }

        return when (val result = finalResult.get()) {
            AuthResult.Unauthorized -> {
                println("Финальный результат: 401 Unauthorized")
                AuthResult.Unauthorized
            }
            AuthResult.Success -> {
                println("Финальный результат: 200 Success")
                AuthResult.Success
            }
            else -> {
                println("Финальный результат: Все серверы недоступны")
                AuthResult.Error
            }
        }
    }

    private fun makeAuthRequest(serverUrl: String, jsonBody: String): AuthResult {
        return try {
            val request = HttpRequest.newBuilder()
                .uri(URI.create(serverUrl))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .timeout(Duration.ofSeconds(10))
                .build()

            val response = httpClient.send(request, HttpResponse.BodyHandlers.ofString())
            val statusCode = response.statusCode()

            println("Запрос к $serverUrl: статус $statusCode")

            when (statusCode) {
                200 -> AuthResult.Success
                401 -> AuthResult.Unauthorized
                else -> AuthResult.Error
            }
        } catch (e: Exception) {
            println("Не удалось подключиться к $serverUrl: ${e.message}")
            AuthResult.Error
        }
    }
}