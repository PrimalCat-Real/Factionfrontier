package primalcat.factionfrontier.data.client

object ClientQuestCache {
    var activeQuestId: String? = null
    var questTitle: String = ""
    var requirements: List<ClientRequirement> = emptyList()

    fun update(questId: String?, title: String, reqs: List<ClientRequirement>) {
        this.activeQuestId = questId
        this.questTitle = title
        this.requirements = reqs
    }

    fun clear() {
        activeQuestId = null
        questTitle = ""
        requirements = emptyList()
    }

}

data class ClientRequirement(
    val itemId: String,
    val current: Int,
    val target: Int
)