package primalcat.factionfrontier.commands.admin

import com.mojang.brigadier.arguments.StringArgumentType
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import com.mojang.brigadier.context.CommandContext
import com.mojang.brigadier.suggestion.Suggestions
import com.mojang.brigadier.suggestion.SuggestionsBuilder
import net.minecraft.commands.CommandSourceStack
import net.minecraft.commands.Commands
import net.minecraft.commands.SharedSuggestionProvider
import primalcat.factionfrontier.data.FactionSavedData
import primalcat.factionfrontier.utils.TextUtil
import java.util.concurrent.CompletableFuture

object RemoveCompletedQuestCommand {

    fun register(): LiteralArgumentBuilder<CommandSourceStack> {
        return Commands.literal("remove_completed")
            .requires { it.hasPermission(2) }
            .then(
                Commands.argument("faction_id", StringArgumentType.word())
                    .then(
                        Commands.argument("quest_id", StringArgumentType.word())
                            .suggests(::suggestCompletedQuests)
                            .executes(::execute)
                    )
            )
    }

    private fun suggestCompletedQuests(
        context: CommandContext<CommandSourceStack>,
        builder: SuggestionsBuilder
    ): CompletableFuture<Suggestions> {
        val source = context.source
        val factionId = StringArgumentType.getString(context, "faction_id")
        val savedData = FactionSavedData.get(source.level)
        val faction = savedData.getFaction(factionId) ?: return SharedSuggestionProvider.suggest(emptyList<String>(), builder)
        return SharedSuggestionProvider.suggest(faction.completedQuests, builder)
    }

    private fun execute(context: CommandContext<CommandSourceStack>): Int {
        val source = context.source
        val registries = source.registryAccess()
        val level = source.level
        val factionId = StringArgumentType.getString(context, "faction_id")
        val questId = StringArgumentType.getString(context, "quest_id")

        val savedData = FactionSavedData.get(level)
        val faction = savedData.getFaction(factionId)

        if (faction == null) {
            source.sendFailure(TextUtil.parse("<red>Фракция <yellow>'$factionId'</yellow> не найдена.</red>", registries))
            return 0
        }

        if (!faction.completedQuests.remove(questId)) {
            source.sendFailure(TextUtil.parse("<yellow>Квест <aqua>$questId</aqua> не был отмечен как завершён для фракции <gold>$factionId</gold>.</yellow>", registries))
            return 0
        }

        savedData.setDirty()

        source.sendSuccess({
            TextUtil.parse("<green>Квест <aqua>$questId</aqua> удалён из списка завершённых фракции <gold>$factionId</gold>.</green>", registries)
        }, true)

        return 1
    }
}