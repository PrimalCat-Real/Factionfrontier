package primalcat.factionfrontier.commands.admin

import com.mojang.brigadier.arguments.StringArgumentType
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import com.mojang.brigadier.context.CommandContext
import com.mojang.brigadier.suggestion.Suggestions
import com.mojang.brigadier.suggestion.SuggestionsBuilder
import net.minecraft.commands.CommandSourceStack
import net.minecraft.commands.Commands
import net.minecraft.commands.SharedSuggestionProvider
import net.minecraft.commands.arguments.EntityArgument
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.item.ItemStack
import primalcat.factionfrontier.config.quest.QuestConfig
import primalcat.factionfrontier.data.FactionSavedData
import primalcat.factionfrontier.data.helper.PlayerFactionHelper
import primalcat.factionfrontier.utils.TextUtil
import java.util.concurrent.CompletableFuture

object DepositQuestItemsCommand {

    fun register(): LiteralArgumentBuilder<CommandSourceStack> {
        return Commands.literal("deposit")
            .requires { it.hasPermission(2) }
            .then(
                Commands.argument("player", EntityArgument.player())
                    // /faction admin deposit <player> <quest_id>
                    .then(
                        Commands.argument("quest_id", StringArgumentType.word())
                            .suggests(::suggestQuestsForPlayerFaction)
                            .executes { ctx ->
                                executeWithFaction(
                                    ctx,
                                    explicitFactionArg = false,
                                    useActiveQuest = false
                                )
                            }
                    )
                    .executes { ctx ->
                        executeWithFaction(
                            ctx,
                            explicitFactionArg = false,
                            useActiveQuest = true
                        )
                    }
            )
    }

    private fun suggestQuestsForFactionArg(
        context: CommandContext<CommandSourceStack>,
        builder: SuggestionsBuilder
    ): CompletableFuture<Suggestions> {
        val factionId = StringArgumentType.getString(context, "faction_id")
        val quests = QuestConfig.getQuestsForFaction(factionId).map { it.id }
        return SharedSuggestionProvider.suggest(quests, builder)
    }

    private fun suggestQuestsForPlayerFaction(
        context: CommandContext<CommandSourceStack>,
        builder: SuggestionsBuilder
    ): CompletableFuture<Suggestions> {
        val targetPlayer = EntityArgument.getPlayer(context, "player")
        val factionId = PlayerFactionHelper.getFaction(targetPlayer)
        if (factionId.isEmpty()) {
            return SharedSuggestionProvider.suggest(emptyList<String>(), builder)
        }
        val quests = QuestConfig.getQuestsForFaction(factionId).map { it.id }
        return SharedSuggestionProvider.suggest(quests, builder)
    }

    private fun executeWithFaction(
        context: CommandContext<CommandSourceStack>,
        explicitFactionArg: Boolean,
        useActiveQuest: Boolean
    ): Int {
        val source = context.source
        val registries = source.registryAccess()
        val level = source.level as ServerLevel
        val targetPlayer = EntityArgument.getPlayer(context, "player") as ServerPlayer

        val factionId = if (explicitFactionArg) {
            StringArgumentType.getString(context, "faction_id")
        } else {
            val f = PlayerFactionHelper.getFaction(targetPlayer)
            if (f.isEmpty()) {
                source.sendFailure(TextUtil.parse("<red>Игрок не состоит во фракции.</red>", registries))
                return 0
            }
            f
        }

        val savedData = FactionSavedData.get(level)

        val questId: String
        val questDef = if (useActiveQuest) {
            val activeId = savedData.getActiveQuest(factionId)
            if (activeId.isNullOrEmpty()) {
                source.sendFailure(
                    TextUtil.parse(
                        "<red>У фракции <gold>$factionId</gold> нет активного квеста.</red>",
                        registries
                    )
                )
                return 0
            }
            val def = QuestConfig.getQuest(activeId)
            if (def == null) {
                source.sendFailure(
                    TextUtil.parse(
                        "<red>Активный квест <bold>$activeId</bold> не найден в конфиге.</red>",
                        registries
                    )
                )
                return 0
            }
            questId = activeId
            def
        } else {
            val argId = StringArgumentType.getString(context, "quest_id")
            val def = QuestConfig.getQuest(argId)
            if (def == null) {
                source.sendFailure(
                    TextUtil.parse("<red>Квест '<bold>$argId</bold>' не найден.</red>", registries)
                )
                return 0
            }
            questId = argId
            def
        }

        if (questDef.factionId != factionId) {
            source.sendFailure(
                TextUtil.parse(
                    "<red>Квест '<bold>$questId</bold>' принадлежит фракции <yellow>${questDef.factionId}</yellow>, а не <yellow>$factionId</yellow>.</red>",
                    registries
                )
            )
            return 0
        }

        val requirements = questDef.requirements
        if (requirements.isEmpty()) {
            source.sendFailure(
                TextUtil.parse("<red>У квеста нет требований для сдачи предметов.</red>", registries)
            )
            return 0
        }

        var totalDeposited = 0

        for (required in requirements) {
            val neededItemId = required.itemId
            val requiredAmount = required.amount

            val already = savedData.getGlobalQuestProgress(factionId, questId, neededItemId)
            var remainingToGoal = requiredAmount - already
            if (remainingToGoal <= 0) continue

            val inventory = targetPlayer.inventory

            for (slot in 0 until inventory.containerSize) {
                if (remainingToGoal <= 0) break

                val stack = inventory.getItem(slot)
                if (stack.isEmpty) continue

                val key = BuiltInRegistries.ITEM.getKey(stack.item).toString()
                if (key != neededItemId) continue

                val canTakeFromStack = stack.count
                val take = minOf(canTakeFromStack, remainingToGoal)
                if (take <= 0) continue

                stack.shrink(take)
                if (stack.count <= 0) {
                    inventory.setItem(slot, ItemStack.EMPTY)
                }

                remainingToGoal -= take
                totalDeposited += take

                savedData.addGlobalQuestProgress(factionId, questId, neededItemId, take)
            }
        }

        if (totalDeposited <= 0) {
            source.sendFailure(
                TextUtil.parse("<yellow>У игрока нет подходящих предметов для сдачи.</yellow>", registries)
            )
            return 0
        }

        level.players().filterIsInstance<ServerPlayer>().forEach { player ->
            if (PlayerFactionHelper.getFaction(player) == factionId) {
                FactionSavedData.syncQuestToPlayer(player, factionId)
            }
        }

        source.sendSuccess(
            {
                TextUtil.parse(
                    "<green>Сдано предметов для квеста <aqua>${questDef.title}</aqua> фракции <gold>$factionId</gold> от игрока <yellow>${targetPlayer.scoreboardName}</yellow>.</green>",
                    registries
                )
            },
            true
        )

        return 1
    }

    @Suppress("unused")
    private fun serverLevel(): ServerLevel {
        return this as ServerLevel
    }
}
