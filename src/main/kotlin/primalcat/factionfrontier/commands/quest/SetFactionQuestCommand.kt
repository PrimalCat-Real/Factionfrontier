package primalcat.factionfrontier.commands.quest


import com.mojang.brigadier.Command
import com.mojang.brigadier.arguments.StringArgumentType
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import com.mojang.brigadier.context.CommandContext
import com.mojang.brigadier.suggestion.Suggestions
import com.mojang.brigadier.suggestion.SuggestionsBuilder
import net.minecraft.commands.CommandSourceStack
import net.minecraft.commands.Commands
import net.minecraft.commands.SharedSuggestionProvider
import net.minecraft.server.level.ServerPlayer
import primalcat.factionfrontier.config.HardcodedConfig
import primalcat.factionfrontier.config.quest.QuestConfig
import primalcat.factionfrontier.data.FactionSavedData
import primalcat.factionfrontier.data.helper.PlayerFactionHelper
import primalcat.factionfrontier.utils.TextUtil
import java.util.concurrent.CompletableFuture

object SetFactionQuestCommand {
    fun register(): LiteralArgumentBuilder<CommandSourceStack> {
        return Commands.literal("set_quest")
            .requires { it.hasPermission(2) }
            .then(
                Commands.argument("faction_id", StringArgumentType.word())
                    .suggests(::suggestFactions)
                    .then(
                        Commands.argument("quest_id", StringArgumentType.word())
                            .suggests(::suggestQuests)
                            .executes(::execute)
                    )
            )
    }

    private fun suggestFactions(
        context: CommandContext<CommandSourceStack>,
        builder: SuggestionsBuilder
    ): CompletableFuture<Suggestions> {
        val factionIds = HardcodedConfig.factionProgressions.keys
        return SharedSuggestionProvider.suggest(factionIds, builder)
    }

    private fun suggestQuests(
        context: CommandContext<CommandSourceStack>,
        builder: SuggestionsBuilder
    ): CompletableFuture<Suggestions> {
        val factionId = StringArgumentType.getString(context, "faction_id")
        val quests = QuestConfig.getQuestsForFaction(factionId).map { it.id }
        return SharedSuggestionProvider.suggest(quests, builder)
    }




    private fun execute(context: CommandContext<CommandSourceStack>): Int {
        val source = context.source
        val factionId = StringArgumentType.getString(context, "faction_id")
        val questId = StringArgumentType.getString(context, "quest_id")
        val level = source.level
        val registries = source.registryAccess()

        val questDef = QuestConfig.getQuest(questId)
        if (questDef == null) {
            source.sendFailure(TextUtil.parse("<red>Ошибка: Квест <bold>'$questId'</bold> не найден в конфиге.</red>", registries))
            return 0
        }

        if(questDef.factionId != factionId){
            source.sendFailure(TextUtil.parse(
                "<red>Ошибка: Квест <bold>'$questId'</bold> принадлежит фракции <yellow>'${questDef.factionId}'</yellow>, вы пытаетесь установить его для <yellow>'$factionId'</yellow>.</red>",
                registries
            ))
            return 0
        }

        val savedData = FactionSavedData.get(level)
        if (savedData.getFaction(factionId) == null) {
            source.sendFailure(TextUtil.parse("<red>Ошибка: Данные для фракции <yellow>'$factionId'</yellow> еще не созданы.</red>", registries))
            return 0
        }

        if (savedData.isQuestCompleted(factionId, questId)) {
            source.sendFailure(
                TextUtil.parse(
                    "<red>Ошибка: Квест <bold>'$questId'</bold> уже выполнен для фракции <yellow>'$factionId'</yellow>.</red>",
                    registries
                )
            )
            return 0
        }


        val success = savedData.setActiveQuest(factionId, questId)

        if (success) {
            source.sendSuccess({
                TextUtil.parse(
                    "<green>Успешно:</green> Активный квест для фракции <gold>$factionId</gold> изменен на: <aqua>${questDef.title}</aqua>",
                    registries
                )
            }, true)
            level.players().forEach { player ->
                if (PlayerFactionHelper.getFaction(player) == factionId) {
                    FactionSavedData.syncQuestToPlayer(player as ServerPlayer, factionId)
                }
            }
            return 1
        } else {
            source.sendFailure(TextUtil.parse("<red>Неизвестная ошибка при сохранении данных.</red>", registries))
            return 0
        }

    }
}