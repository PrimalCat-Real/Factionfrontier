package primalcat.factionfrontier.config.quest

import net.minecraft.core.BlockPos

data class QuestDefinition(
    val id: String,
    val title: String,
    val factionId: String,
    val type: QuestType,
    val requirements: List<QuestRequirement>,
    val reward: QuestReward
)

enum class QuestType {
    LOCAL,
    GLOBAL
}

data class QuestRequirement(
    val itemId: String,
    val amount: Int
)


sealed interface QuestReward

data class StructureReward(
    val structureId: String,
    val targetPos: BlockPos,
    val structureName: String,
    val buildingId: String
) : QuestReward

data class ItemReward(
    val items: List<ItemStackConfig>
) : QuestReward

data class ItemStackConfig(
    val itemId: String,
    val amount: Int
)
data class CompositeReward(
    val rewards: List<QuestReward>
) : QuestReward