package primalcat.factionfrontier.commands.quest

import com.mojang.brigadier.arguments.StringArgumentType
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import com.mojang.brigadier.context.CommandContext
import com.mojang.brigadier.suggestion.Suggestions
import com.mojang.brigadier.suggestion.SuggestionsBuilder
import net.minecraft.commands.CommandSourceStack
import net.minecraft.commands.Commands
import net.minecraft.commands.SharedSuggestionProvider
import net.minecraft.network.chat.Component
import net.minecraft.server.level.ServerPlayer
import primalcat.factionfrontier.config.quest.QuestConfig
import primalcat.factionfrontier.data.FactionSavedData
import primalcat.factionfrontier.data.helper.PlayerFactionHelper
import java.util.concurrent.CompletableFuture

object SetActiveCommand {

    fun register(): LiteralArgumentBuilder<CommandSourceStack> {
        return Commands.literal("set_active")
            .then(
                Commands.argument("quest_id", StringArgumentType.word())
                    .suggests(::suggestQuests)
                    .executes(::execute)
            )
    }

    private fun suggestQuests(
        context: CommandContext<CommandSourceStack>,
        builder: SuggestionsBuilder
    ): CompletableFuture<Suggestions> {
        val allQuestIds = QuestConfig.quests.keys
        return SharedSuggestionProvider.suggest(allQuestIds, builder)
    }

    private fun execute(context: CommandContext<CommandSourceStack>): Int {
        val source = context.source
        val player = source.playerOrException
        val questId = StringArgumentType.getString(context, "quest_id")

        // 1. Check if player has a faction
        val factionId = PlayerFactionHelper.getFaction(player)
        if (factionId.isEmpty()) {
            source.sendFailure(Component.literal("You are not in a faction!"))
            return 0
        }

        // 2. Validate Quest ID
        val questDef = QuestConfig.getQuest(questId)
        if (questDef == null) {
            source.sendFailure(Component.literal("Quest '$questId' not found in config."))
            return 0
        }

        // 3. Validate Faction Match
        if (questDef.factionId != factionId) {
            source.sendFailure(Component.literal("This quest belongs to '${questDef.factionId}', but you are in '$factionId'."))
            return 0
        }

        // 4. Save Data
        val level = player.level()
        if (level is net.minecraft.server.level.ServerLevel) {
            val savedData = FactionSavedData.get(level)

            if (savedData.isQuestCompleted(factionId, questId)) {
                source.sendFailure(Component.literal("This quest is already completed for your faction."))
                return 0
            }

            savedData.setActiveQuest(factionId, questId)

            level.players().forEach { player ->
                if (PlayerFactionHelper.getFaction(player) == factionId) {
                    FactionSavedData.syncQuestToPlayer(player as ServerPlayer, factionId)
                }
            }

            source.sendSuccess({
                Component.literal("Active quest updated to: ").append(Component.literal(questDef.title))
            }, true)
            return 1
        }

        return 0
    }
}