package primalcat.factionfrontier.config

data class RuleSet(
    val items: List<String> = emptyList(),
    val blocks: List<String> = emptyList(),
    val crafting: List<String> = emptyList(),
    val mods: List<String> = emptyList(),
    val includes: List<String> = emptyList()
)

data class FactionProgressionLevel(
    val ruleSet: String,
    val description: String,
    val required: List<LevelRequirement> = emptyList()
)

data class LevelRequirement(
    val type: String,
    val value: String
)

data class FactionProgressionConfig(
    val id: String,
    val icon: String,
    val prefix: String,
    val luckpermsGroup: String,
    val levels: List<FactionProgressionLevel>
)