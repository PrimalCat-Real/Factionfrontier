package primalcat.factionfrontier.network.payload

import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.resources.ResourceLocation
import primalcat.factionfrontier.Factionfrontier
import primalcat.factionfrontier.config.LevelRequirement
import primalcat.factionfrontier.data.client.ClientRequirement

class SyncActiveQuestPayload(
    val questId: String,
    val title: String,
    val requirement: List<ClientRequirement>
): CustomPacketPayload {
    override fun type(): CustomPacketPayload.Type<SyncActiveQuestPayload> = TYPE

    companion object {
        val TYPE = CustomPacketPayload.Type<SyncActiveQuestPayload>(
            ResourceLocation.fromNamespaceAndPath(Factionfrontier.ID, "sync_active_quest")
        )

        val STREAM_CODEC: StreamCodec<RegistryFriendlyByteBuf, SyncActiveQuestPayload> =
            CustomPacketPayload.codec(
                { payload, buffer ->
                    buffer.writeUtf(payload.questId)
                    buffer.writeUtf(payload.title)

                    buffer.writeInt(payload.requirement.size)
                    payload.requirement.forEach { req ->
                        buffer.writeUtf(req.itemId)
                        buffer.writeInt(req.current)
                        buffer.writeInt(req.target)
                    }
                },
                { buffer ->
                    val questId = buffer.readUtf()
                    val title = buffer.readUtf()

                    val size = buffer.readInt()
                    val reqs = ArrayList<ClientRequirement>(size)
                    for (i in 0 until size) {
                        reqs.add(ClientRequirement(
                            buffer.readUtf(), // itemId
                            buffer.readInt(), // current
                            buffer.readInt()  // target
                        ))
                    }

                    SyncActiveQuestPayload(questId, title, reqs)
                }
            )
    }
}