package primalcat.factionfrontier.ui

import net.minecraft.client.KeyMapping
import net.minecraft.client.Minecraft
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.neoforge.client.event.ClientTickEvent
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent
import net.neoforged.neoforge.common.NeoForge
import org.lwjgl.glfw.GLFW
import primalcat.factionfrontier.ui.screens.FactionSelectionScreen

object FactionScreenOpener {

    val OPEN_FACTION_UI_KEY = KeyMapping(
        "key.melorium.open_faction_ui",
        GLFW.GLFW_KEY_K,
        "key.categories.melorium"
    )

    fun onRegisterKeyMappings(event: RegisterKeyMappingsEvent) {
        event.register(OPEN_FACTION_UI_KEY)
    }

    fun registerTickHandler() {
        NeoForge.EVENT_BUS.register(this)
    }

    @SubscribeEvent
    fun onClientTick(event: ClientTickEvent.Post) {
        while (OPEN_FACTION_UI_KEY.consumeClick()) {
            openFactionScreen()
        }
    }

    private fun openFactionScreen() {
        val minecraft = Minecraft.getInstance()
        if (minecraft.player == null) return

        if (minecraft.screen == null) {
            minecraft.setScreen(FactionSelectionScreen())
        }
    }
}
