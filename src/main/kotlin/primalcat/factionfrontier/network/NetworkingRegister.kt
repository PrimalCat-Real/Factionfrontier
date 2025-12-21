package primalcat.factionfrontier.network

import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent
import net.neoforged.neoforge.network.registration.PayloadRegistrar
import primalcat.factionfrontier.Factionfrontier
import primalcat.factionfrontier.network.handler.ClientLoginHandler
import primalcat.factionfrontier.network.handler.SelectFactionHandler
import primalcat.factionfrontier.network.handler.SyncActiveQuestHandler
import primalcat.factionfrontier.network.handler.SyncFactionHandler
import primalcat.factionfrontier.network.payload.ClientLoginPayload
import primalcat.factionfrontier.network.payload.SelectFactionPayload
import primalcat.factionfrontier.network.payload.SyncActiveQuestPayload
import primalcat.factionfrontier.network.payload.SyncFactionPayload


@EventBusSubscriber(modid = Factionfrontier.ID, bus = EventBusSubscriber.Bus.MOD)
object NetworkingRegister {
    @SubscribeEvent
    fun register(event: RegisterPayloadHandlersEvent) {
        val registrar: PayloadRegistrar = event.registrar("1")


        registrar.playToClient(
            SyncActiveQuestPayload.TYPE,
            SyncActiveQuestPayload.STREAM_CODEC,
            SyncActiveQuestHandler::handle
        )

        registrar.playToServer(
            SelectFactionPayload.TYPE,
            SelectFactionPayload.STREAM_CODEC,
            SelectFactionHandler::handle
        )
        registrar.playToServer(
            ClientLoginPayload.TYPE,
            ClientLoginPayload.STREAM_CODEC,
            ClientLoginHandler::handleClientLogin
        )

        registrar.playToClient(
            SyncFactionPayload.TYPE,
            SyncFactionPayload.STREAM_CODEC,
        ) { payload, context ->
            SyncFactionHandler.handle(payload, context)
        }
    }


}