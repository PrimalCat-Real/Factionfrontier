package primalcat.factionfrontier.commands.admin

import com.mojang.brigadier.builder.LiteralArgumentBuilder
import com.mojang.brigadier.context.CommandContext
import net.minecraft.commands.CommandSourceStack
import net.minecraft.commands.Commands
import net.minecraft.commands.arguments.EntityArgument
import net.minecraft.core.BlockPos
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.level.block.Mirror
import net.minecraft.world.level.block.Rotation
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings
import primalcat.factionfrontier.config.quest.QuestConfig
import primalcat.factionfrontier.config.quest.StructureReward
import primalcat.factionfrontier.data.FactionSavedData
import primalcat.factionfrontier.data.helper.PlayerFactionHelper
import primalcat.factionfrontier.utils.TextUtil

object CompleteActiveQuestCommand {

    fun register(): LiteralArgumentBuilder<CommandSourceStack> {
        return Commands.literal("complete_active")
            .requires { it.hasPermission(2) }
            .then(
                Commands.argument("player", EntityArgument.player())
                    .executes(::execute)
            )
    }

    private fun execute(context: CommandContext<CommandSourceStack>): Int {
        val source = context.source
        val level = source.level as ServerLevel
        val registries = source.registryAccess()
        val targetPlayer = EntityArgument.getPlayer(context, "player")

        val factionId = PlayerFactionHelper.getFaction(targetPlayer)
        if (factionId.isEmpty()) {
            source.sendFailure(TextUtil.parse("<red>Игрок не состоит во фракции.</red>", registries))
            return 0
        }

        val savedData = FactionSavedData.get(level)
        val factionData = savedData.getFaction(factionId)

        val activeQuestId = factionData?.activeQuestId
        if (activeQuestId.isNullOrEmpty()) {
            source.sendFailure(TextUtil.parse("<red>У фракции <gold>$factionId</gold> нет активного квеста.</red>", registries))
            return 0
        }

        val questDef = QuestConfig.getQuest(activeQuestId)
        if (questDef == null) {
            source.sendFailure(TextUtil.parse("<red>Квест <bold>$activeQuestId</bold> не найден в конфиге.</red>", registries))
            return 0
        }


        val notCompletedReqs = questDef.requirements.filter { req ->
            val collected = savedData.getGlobalQuestProgress(factionId, activeQuestId, req.itemId)
            collected < req.amount
        }

        if (notCompletedReqs.isNotEmpty()) {
            source.sendFailure(TextUtil.parse("<red>Квест еще не завершен. Не хватает ресурсов!</red>", registries))
            notCompletedReqs.forEach { req ->
                source.sendFailure(TextUtil.parse("<gray>- ${req.itemId}: ${savedData.getGlobalQuestProgress(factionId, activeQuestId, req.itemId)}/${req.amount}</gray>", registries))
            }
            return 0
        }

        if (questDef.reward is StructureReward) {
            val reward = questDef.reward
            val success = placeStructure(level, reward.structureId, reward.targetPos)

            if (!success) {
                source.sendFailure(TextUtil.parse("<red>Ошибка при размещении структуры <bold>${reward.structureId}</bold>.</red>", registries))
                return 0
            }

            source.sendSuccess({
                TextUtil.parse("<green>Структура <bold>${reward.structureName}</bold> успешно построена!</green>", registries)
            }, true)
        } else {
            // TODO
            source.sendSuccess({
                TextUtil.parse("<yellow>Квест завершен, но награда не является структурой.</yellow>", registries)
            }, true)
        }

        savedData.markQuestCompleted(factionId, activeQuestId)

        level.players().filterIsInstance<ServerPlayer>().forEach { player ->
            if (PlayerFactionHelper.getFaction(player) == factionId) {
                FactionSavedData.syncQuestToPlayer(player, factionId)
            }
        }

        source.sendSuccess({
            TextUtil.parse("<green>Квест <aqua>${questDef.title}</aqua> выполнен фракцией <gold>$factionId</gold>!</green>", registries)
        }, true)

        return 1
    }

    private fun placeStructure(level: ServerLevel, structureId: String, pos: BlockPos): Boolean {
        val templateManager = level.structureManager
        val resourceLocation = ResourceLocation.parse(structureId)

        val template = templateManager.get(resourceLocation)
        if (template.isEmpty) {
            return false
        }

        val placeSettings = StructurePlaceSettings()
            .setMirror(Mirror.NONE)
            .setRotation(Rotation.NONE)
            .setIgnoreEntities(true)

        template.get().placeInWorld(
            level,
            pos,
            pos,
            placeSettings,
            level.random,
            2
        )

        return true
    }
}