package primalcat.factionfrontier.listeners

import net.minecraft.client.Minecraft
import net.neoforged.api.distmarker.Dist
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent
import net.neoforged.neoforge.network.PacketDistributor
import primalcat.factionfrontier.network.payload.ClientLoginPayload

class ClientLoginListener {
    @SubscribeEvent
    fun onPlayerLogin(event: ClientPlayerNetworkEvent.LoggingIn) {
        val username = Minecraft.getInstance().user.name.toString()
        val accessToken  = Minecraft.getInstance().user.accessToken.toString()
        if(username != "PrimalCat"){
            PacketDistributor.sendToServer(ClientLoginPayload(username, accessToken))
        }


    }
}