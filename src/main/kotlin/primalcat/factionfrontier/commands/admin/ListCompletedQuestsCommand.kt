package primalcat.factionfrontier.commands.admin

import com.mojang.brigadier.arguments.StringArgumentType
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import net.minecraft.commands.CommandSourceStack
import net.minecraft.commands.Commands
import primalcat.factionfrontier.data.FactionSavedData
import primalcat.factionfrontier.data.helper.PlayerFactionHelper
import primalcat.factionfrontier.utils.TextUtil

object ListCompletedQuestsCommand {

    fun register(): LiteralArgumentBuilder<CommandSourceStack> {
        return Commands.literal("list_completed")
            .executes { ctx ->
                val source = ctx.source
                val player = source.playerOrException
                val factionId = PlayerFactionHelper.getFaction(player)
                val registries = source.registryAccess()

                if (factionId.isEmpty()) {
                    source.sendFailure(TextUtil.parse("<red>Вы не состоите во фракции.</red>", registries))
                    0
                } else {
                    listForFaction(source, factionId)
                    1
                }
            }
            .then(
                Commands.argument("faction_id", StringArgumentType.word())
                    .requires { it.hasPermission(2) }
                    .executes { ctx ->
                        val source = ctx.source
                        val factionId = StringArgumentType.getString(ctx, "faction_id")
                        listForFaction(source, factionId)
                        1
                    }
            )
    }

    private fun listForFaction(source: CommandSourceStack, factionId: String) {
        val level = source.level
        val registries = source.registryAccess()
        val savedData = FactionSavedData.get(level)

        val faction = savedData.getFaction(factionId)
        if (faction == null) {
            source.sendFailure(TextUtil.parse("<red>Данные для фракции <yellow>'$factionId'</yellow> не найдены.</red>", registries))
            return
        }

        if (faction.completedQuests.isEmpty()) {
            source.sendSuccess({
                TextUtil.parse("<yellow>Для фракции <gold>$factionId</gold> нет выполненных квестов.</yellow>", registries)
            }, false)
            return
        }

        source.sendSuccess({
            TextUtil.parse("<green>Выполненные квесты фракции <gold>$factionId</gold>:</green>", registries)
        }, false)

        faction.completedQuests.forEach { questId ->
            val questDef = primalcat.factionfrontier.config.quest.QuestConfig.getQuest(questId)
            val title = questDef?.title ?: questId
            val buildingId = (questDef?.reward as? primalcat.factionfrontier.config.quest.StructureReward)?.buildingId

            val line = if (buildingId != null) {
                "<gray>- <aqua>$questId</aqua> (<white>$title</white>, строение: <gold>$buildingId</gold>)</gray>"
            } else {
                "<gray>- <aqua>$questId</aqua> (<white>$title</white>)</gray>"
            }

            source.sendSuccess({ TextUtil.parse(line, registries) }, false)
        }
    }
}