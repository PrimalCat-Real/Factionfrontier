package primalcat.factionfrontier.commands

import net.minecraft.commands.Commands
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.neoforge.event.RegisterCommandsEvent
import primalcat.factionfrontier.commands.quest.QuestCommand
import primalcat.factionfrontier.commands.quest.SetFactionQuestCommand

class FactionCommand {
    @SubscribeEvent
    fun onRegisterCommands(event: RegisterCommandsEvent) {
        event.dispatcher.register(
            Commands.literal("faction")
                .then(QuestCommand.register())
                .then(
                    Commands.literal("admin")
                        .requires { it.hasPermission(2) }
                        .then(SetFactionQuestCommand.register())
                )
        )
    }
}