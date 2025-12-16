package primalcat.factionfrontier.data.helper

import net.minecraft.world.entity.player.Player
import primalcat.factionfrontier.data.attachment.PlayerFactionAttachment

object PlayerFactionHelper {

    fun setFaction(player: Player, factionId: String) {
        player.setData(PlayerFactionAttachment.PLAYER_FACTION, factionId)
    }

    fun getFaction(player: Player): String {
        return player.getData(PlayerFactionAttachment.PLAYER_FACTION)
    }

    fun hasFaction(player: Player): Boolean {
        return getFaction(player).isNotEmpty()
    }

    fun removeFaction(player: Player) {
        setFaction(player, "")
    }
}