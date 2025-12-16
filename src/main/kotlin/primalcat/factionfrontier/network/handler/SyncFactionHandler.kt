package primalcat.factionfrontier.network.handler

import net.minecraft.client.Minecraft
import net.neoforged.neoforge.network.handling.IPayloadContext
import primalcat.factionfrontier.data.helper.PlayerFactionHelper
import primalcat.factionfrontier.network.payload.SyncFactionPayload

object SyncFactionHandler {

    fun handle(payload: SyncFactionPayload, context: IPayloadContext) {
        context.enqueueWork {
            val player = Minecraft.getInstance().player ?: return@enqueueWork

            if (payload.factionId.isEmpty()) {
                PlayerFactionHelper.removeFaction(player)
            } else {
                PlayerFactionHelper.setFaction(player, payload.factionId)
            }
        }
    }
}