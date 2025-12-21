package primalcat.factionfrontier

import net.minecraft.client.Minecraft
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.fml.common.Mod
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent
import net.neoforged.fml.event.lifecycle.FMLDedicatedServerSetupEvent
import net.neoforged.neoforge.common.NeoForge
import org.apache.logging.log4j.Level
import org.apache.logging.log4j.LogManager
import org.apache.logging.log4j.Logger
import primalcat.factionfrontier.block.ModBlocks
import primalcat.factionfrontier.commands.FactionCommand
import primalcat.factionfrontier.data.attachment.PlayerFactionAttachment
import primalcat.factionfrontier.listeners.ActionListener
import primalcat.factionfrontier.listeners.ClientLoginListener
import primalcat.factionfrontier.listeners.ServerLoginListener
import primalcat.factionfrontier.ui.FactionScreenOpener
import primalcat.factionfrontier.ui.Tooltip
import primalcat.factionfrontier.ui.overlay.ActiveQuestOverlay
import thedarkcolour.kotlinforforge.neoforge.forge.MOD_BUS
import thedarkcolour.kotlinforforge.neoforge.forge.runForDist


/**
 * Main mod class.
 *
 * An example for blocks is in the `blocks` package of this mod.
 */
@Mod(Factionfrontier.ID)
@EventBusSubscriber(bus = EventBusSubscriber.Bus.MOD)
object Factionfrontier {
    const val ID = "factionfrontier"

    // the logger for our mod
    val LOGGER: Logger = LogManager.getLogger(ID)

    init {
        LOGGER.log(Level.INFO, "Hello world!")

        // Register the KDeferredRegister to the mod-specific event bus
        ModBlocks.REGISTRY.register(MOD_BUS)
        PlayerFactionAttachment.ATTACHMENT_TYPES.register(MOD_BUS)
        val obj = runForDist(clientTarget = {
            MOD_BUS.addListener(::onClientSetup)
            MOD_BUS.addListener(FactionScreenOpener::onRegisterKeyMappings)
            Minecraft.getInstance()
        }, serverTarget = {
            MOD_BUS.addListener(::onServerSetup)
            "test"
        })

        println(obj)
    }

    /**
     * This is used for initializing client specific
     * things such as renderers and keymaps
     * Fired on the mod specific event bus.
     */
    private fun onClientSetup(event: FMLClientSetupEvent) {
        LOGGER.log(Level.INFO, "Initializing client...")
        NeoForge.EVENT_BUS.register(ClientLoginListener())
        NeoForge.EVENT_BUS.register(Tooltip())
        FactionScreenOpener.registerTickHandler()
        ActiveQuestOverlay.register()
    }

    /**
     * Fired on the global Forge bus.
     */
    private fun onServerSetup(event: FMLDedicatedServerSetupEvent) {
        LOGGER.log(Level.INFO, "Server starting...")
    }

    @SubscribeEvent
    fun onCommonSetup(event: FMLCommonSetupEvent) {
        NeoForge.EVENT_BUS.register(ActionListener())
        NeoForge.EVENT_BUS.register(FactionCommand())
        NeoForge.EVENT_BUS.register(ServerLoginListener())
        LOGGER.log(Level.INFO, "Hello! This is working!")
    }
}
