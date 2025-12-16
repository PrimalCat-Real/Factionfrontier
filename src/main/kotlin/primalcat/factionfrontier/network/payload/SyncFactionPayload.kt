package primalcat.factionfrontier.network.payload

import io.netty.buffer.ByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.resources.ResourceLocation
import primalcat.factionfrontier.Factionfrontier


data class SyncFactionPayload(
    val factionId: String
) : CustomPacketPayload {

    companion object {
        @JvmStatic
        val TYPE: CustomPacketPayload.Type<SyncFactionPayload> =
            CustomPacketPayload.Type(
                ResourceLocation.fromNamespaceAndPath(Factionfrontier.ID, "sync_faction")
            )

        @JvmStatic
        val STREAM_CODEC: StreamCodec<ByteBuf, SyncFactionPayload> =
            StreamCodec.composite(
                ByteBufCodecs.STRING_UTF8,
                SyncFactionPayload::factionId,
                ::SyncFactionPayload
            )
    }

    override fun type(): CustomPacketPayload.Type<out CustomPacketPayload> = TYPE
}