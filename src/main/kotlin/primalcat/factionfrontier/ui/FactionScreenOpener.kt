package primalcat.factionfrontier.ui

import net.minecraft.client.KeyMapping
import net.minecraft.client.Minecraft
import net.neoforged.api.distmarker.Dist
import net.neoforged.api.distmarker.OnlyIn
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.neoforge.client.event.ClientTickEvent
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent
import net.neoforged.neoforge.common.NeoForge
import org.lwjgl.glfw.GLFW
import primalcat.factionfrontier.ui.screens.FactionSelectionScreen

@OnlyIn(Dist.CLIENT)
object FactionScreenOpener {

    // Створюємо KeyMapping для клавіші К
    val OPEN_FACTION_UI_KEY = KeyMapping(
        "key.melorium.open_faction_ui",  // translation key
        GLFW.GLFW_KEY_K,                 // default key: K
        "key.categories.melorium"         // category
    )

    // Цей метод для MOD event bus - реєстрація клавіш
    @SubscribeEvent
    fun onRegisterKeyMappings(event: RegisterKeyMappingsEvent) {
        event.register(OPEN_FACTION_UI_KEY)
    }

    // Реєструємо обробник натискань на GAME event bus
    fun registerTickHandler() {
        NeoForge.EVENT_BUS.register(KeyPressHandler)
    }

    // Окремий object для GAME bus events
    @OnlyIn(Dist.CLIENT)
    private object KeyPressHandler {
        @SubscribeEvent
        fun onClientTick(event: ClientTickEvent.Post) {
            // consumeClick() повертає true при натисканні і "споживає" натискання
            while (OPEN_FACTION_UI_KEY.consumeClick()) {
                openFactionScreen()
            }
        }
    }

    private fun openFactionScreen() {
        val minecraft = Minecraft.getInstance()
        minecraft.execute {
            minecraft.setScreen(FactionSelectionScreen())
        }
    }
}
