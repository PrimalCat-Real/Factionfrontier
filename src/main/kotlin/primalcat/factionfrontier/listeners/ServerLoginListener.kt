package primalcat.factionfrontier.listeners

import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.neoforge.event.entity.player.PlayerEvent
import primalcat.factionfrontier.data.FactionSavedData
import primalcat.factionfrontier.data.helper.PlayerFactionHelper

class ServerLoginListener {
    @SubscribeEvent
    fun onPlayerLoggedIn(event: PlayerEvent.PlayerLoggedInEvent) {
        val player = event.entity as? net.minecraft.server.level.ServerPlayer ?: return
        val factionId = PlayerFactionHelper.getFaction(player)

        if (factionId.isNotEmpty()) {
            FactionSavedData.syncQuestToPlayer(player, factionId)
        }
    }
}