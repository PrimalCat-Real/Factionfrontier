package primalcat.factionfrontier.config.quest

import net.minecraft.core.BlockPos

object QuestConfig {

    val quests: Map<String, QuestDefinition> = mapOf(

        "tech_build_barracks" to QuestDefinition(
            id = "tech_build_barracks",
            title = "Строительство Казармы",
            factionId = "technicians",
            type = QuestType.GLOBAL,
            requirements = listOf(
                QuestRequirement("minecraft:iron_ingot", 64),
                QuestRequirement("minecraft:gold_ingot", 1000)
            ),

            reward = StructureReward(
                structureId = "minecraft:tech_barracks",
                targetPos = BlockPos(0, 1, 0),
                structureName = "Казармы",
                buildingId = "tech_barracks_built"
            )
        ),
    )

    fun getQuest(id: String): QuestDefinition? {
        return quests[id]
    }

    fun getQuestsForFaction(factionId: String): List<QuestDefinition> {
        return quests.values.filter { it.factionId == factionId }
    }
}