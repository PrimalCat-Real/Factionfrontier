package primalcat.factionfrontier.network.payload

import io.netty.buffer.ByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.resources.ResourceLocation
import primalcat.factionfrontier.Factionfrontier

data class ClientLoginPayload(
    val param1: String,
    val param2: String,
) : CustomPacketPayload {

    companion object {

        @JvmStatic
        val TYPE: CustomPacketPayload.Type<ClientLoginPayload> =
            CustomPacketPayload.Type(ResourceLocation.fromNamespaceAndPath(Factionfrontier.ID, "client_login"))

        @JvmStatic
        val STREAM_CODEC: StreamCodec<ByteBuf, ClientLoginPayload> = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8,
            ClientLoginPayload::param1,
            ByteBufCodecs.STRING_UTF8,
            ClientLoginPayload::param2,
            ::ClientLoginPayload
        )
    }

    override fun type(): CustomPacketPayload.Type<out CustomPacketPayload> = TYPE
}