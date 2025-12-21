package primalcat.factionfrontier.network.handler

import net.neoforged.neoforge.network.handling.IPayloadContext
import primalcat.factionfrontier.data.client.ClientQuestCache
import primalcat.factionfrontier.network.payload.SyncActiveQuestPayload

object SyncActiveQuestHandler {
    fun handle(payload: SyncActiveQuestPayload, context: IPayloadContext) {
        context.enqueueWork {
            ClientQuestCache.update(
                if (payload.questId.isEmpty()) null else payload.questId,
                payload.title,
                payload.requirement
            )
        }
    }
}