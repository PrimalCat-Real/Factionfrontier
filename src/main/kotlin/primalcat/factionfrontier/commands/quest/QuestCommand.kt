package primalcat.factionfrontier.commands.quest

import com.mojang.brigadier.builder.LiteralArgumentBuilder
import net.minecraft.commands.CommandSourceStack
import net.minecraft.commands.Commands

object QuestCommand {
    fun register(): LiteralArgumentBuilder<CommandSourceStack> {
        return Commands.literal("quest")
            .then(SetActiveCommand.register())
    }
}