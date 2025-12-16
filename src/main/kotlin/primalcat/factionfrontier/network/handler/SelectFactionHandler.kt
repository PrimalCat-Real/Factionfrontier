package primalcat.factionfrontier.network.handler

import net.minecraft.network.chat.Component
import net.minecraft.server.level.ServerPlayer
import net.neoforged.neoforge.network.handling.IPayloadContext
import primalcat.factionfrontier.config.FactionProgressionConfig
import primalcat.factionfrontier.config.HardcodedConfig
import primalcat.factionfrontier.data.helper.PlayerFactionHelper
import primalcat.factionfrontier.network.payload.SelectFactionPayload

object SelectFactionHandler {
    fun handle(payload: SelectFactionPayload, context: IPayloadContext) {
        context.enqueueWork {
            val player = context.player() as? ServerPlayer ?: return@enqueueWork

            val factionConfig = HardcodedConfig.factionProgressions[payload.factionId]

            if (factionConfig == null) {
                player.sendSystemMessage(
                    Component.literal("Неизвестная фракция: ${payload.factionId}")
                )
                return@enqueueWork
            }

            if (PlayerFactionHelper.hasFaction(player)) {
                player.sendSystemMessage(
                    Component.literal("У вас уже есть фракция!")
                )
                return@enqueueWork
            }

            PlayerFactionHelper.setFaction(player, payload.factionId)

            val displayName = extractNameFromPrefix(factionConfig.prefix)

            player.sendSystemMessage(
                Component.literal("Вы вступили во фракцию: $displayName!")
            )
        }
    }

    private fun extractNameFromPrefix(prefix: String): String {
        val match = "\\[(.+?)\\]".toRegex().find(prefix)
        return match?.groupValues?.get(1) ?: prefix
    }
}