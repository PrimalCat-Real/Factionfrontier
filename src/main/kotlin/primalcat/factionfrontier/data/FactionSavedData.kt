package primalcat.factionfrontier.data

import net.minecraft.core.HolderLookup
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.ListTag
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.saveddata.SavedData
import net.neoforged.neoforge.network.PacketDistributor
import primalcat.factionfrontier.config.quest.QuestConfig
import primalcat.factionfrontier.data.client.ClientRequirement
import primalcat.factionfrontier.data.helper.PlayerFactionHelper
import primalcat.factionfrontier.network.payload.SyncActiveQuestPayload
import kotlin.collections.remove

class FactionSavedData private constructor() : SavedData() {
    companion object {
        private const val DATA_NAME = "melorium_factions"

        fun create(): FactionSavedData {
            val data = FactionSavedData()
            data.factions.add(FactionData("mages", 0))
            data.factions.add(FactionData("technicians", 0))
            return data
        }

        fun load(tag: CompoundTag, lookupProvider: HolderLookup.Provider): FactionSavedData {
            val data = FactionSavedData()

            val factionsTag = tag.getList("factions", 10)

            for (i in 0 until factionsTag.size) {
                val factionTag = factionsTag.getCompound(i)
                val factionId = factionTag.getString("factionId")
                val factionLevel = factionTag.getInt("factionLevel")

                val completedList = mutableSetOf<String>()
                val completedTag = factionTag.getList("completedQuests", 8)
                for (k in 0 until completedTag.size) {
                    completedList.add(completedTag.getString(k))
                }

                val progressMap = mutableMapOf<String, MutableMap<String, Int>>()
                val progressTag = factionTag.getCompound("globalProgress")

                for (questId in progressTag.allKeys) {
                    val itemsTag = progressTag.getCompound(questId)
                    val itemsMap = mutableMapOf<String, Int>()

                    for (itemId in itemsTag.allKeys) {
                        itemsMap[itemId] = itemsTag.getInt(itemId)
                    }
                    progressMap[questId] = itemsMap
                }

                var activeQuestId: String? = null
                if (factionTag.contains("activeQuestId")) {
                    activeQuestId = factionTag.getString("activeQuestId")
                }

                data.factions.add(FactionData(
                    factionId = factionId,
                    factionLevel = factionLevel,
                    globalQuestProgress = progressMap,
                    completedQuests = completedList,
                    activeQuestId = activeQuestId
                ))
            }

            if (data.factions.isEmpty()) {
                data.factions.add(FactionData("mages", 0))
                data.factions.add(FactionData("technicians", 0))
            }

            return data
        }

        fun get(level: ServerLevel): FactionSavedData {
            val overworld = level.server.overworld()
            return overworld.dataStorage.computeIfAbsent(
                Factory(::create, ::load),
                DATA_NAME
            )
        }


        fun syncQuestToPlayer(player: ServerPlayer, factionId: String){
            val savedData = get(player.serverLevel())
            val factionData = savedData.getFaction(factionId)

            if(factionData?.activeQuestId != null){
                val questId = factionData.activeQuestId!!
                val questDefinition = QuestConfig.getQuest(questId)

                if(questDefinition != null){
                    val clientRequirement = questDefinition.requirements.map {
                            requirement ->
                        val current = savedData.getGlobalQuestProgress(factionId, questId, requirement.itemId)
                        ClientRequirement(
                            requirement.itemId,
                            current,
                            requirement.amount
                        )
                    }

                    val packet = SyncActiveQuestPayload(
                        questId,
                        questDefinition.title,
                        clientRequirement
                    )

                    PacketDistributor.sendToPlayer(player, packet)
                    return
                }
            }
            PacketDistributor.sendToPlayer(
                player,
                SyncActiveQuestPayload("", "", emptyList())
            )
        }


    }

    private val factions = mutableListOf<FactionData>()

    override fun save(tag: CompoundTag, registries: HolderLookup.Provider): CompoundTag {
        val factionsListTag = net.minecraft.nbt.ListTag()

        factions.forEach { factionData ->
            val factionTag = CompoundTag()
            factionTag.putString("factionId", factionData.factionId)
            factionTag.putInt("factionLevel", factionData.factionLevel)

            if (factionData.activeQuestId != null) {
                factionTag.putString("activeQuestId", factionData.activeQuestId!!)
            }

            val completedTag = ListTag()
            factionData.completedQuests.forEach { questId ->
                val stringTag = net.minecraft.nbt.StringTag.valueOf(questId)
                completedTag.add(stringTag)
            }
            factionTag.put("completedQuests", completedTag)

            val globalProgressTag = CompoundTag()
            factionData.globalQuestProgress.forEach { (questId, itemsMap) ->
                val itemsTag = CompoundTag()
                itemsMap.forEach { (itemId, amount) ->
                    itemsTag.putInt(itemId, amount)
                }
                globalProgressTag.put(questId, itemsTag)
            }
            factionTag.put("globalProgress", globalProgressTag)

            factionsListTag.add(factionTag)
        }

        tag.put("factions", factionsListTag)
        return tag
    }

    fun getFaction(factionId: String): FactionData? {
        return factions.find { it.factionId == factionId }
    }

    fun getFactionLevel(factionId: String): Int {
        return getFaction(factionId)?.factionLevel ?: 0
    }

    fun setFactionLevel(factionId: String, level: Int) {
        val index = factions.indexOfFirst { it.factionId == factionId }
        if (index != -1) {
            factions[index] = factions[index].copy(factionLevel = level)
            setDirty()
        }
    }

    fun increaseFactionLevel(factionId: String): Boolean {
        val index = factions.indexOfFirst { it.factionId == factionId }
        if (index != -1) {
            factions[index] = factions[index].copy(
                factionLevel = factions[index].factionLevel + 1
            )
            setDirty()
            return true
        }
        return false
    }

    fun getAllFactions(): List<FactionData> = factions.toList()

    fun addGlobalQuestProgress(factionId: String, questId: String, itemId: String, amount: Int) {
        val faction = getFaction(factionId) ?: return
        val questItems = faction.globalQuestProgress.computeIfAbsent(questId) { mutableMapOf() }
        val currentAmount = questItems.getOrDefault(itemId, 0)
        questItems[itemId] = currentAmount + amount
        setDirty()
    }

    fun getGlobalQuestProgress(factionId: String, questId: String, itemId: String): Int {
        val faction = getFaction(factionId) ?: return 0
        return faction.globalQuestProgress[questId]?.get(itemId) ?: 0
    }

    fun markQuestCompleted(factionId: String, questId: String) {
        val faction = getFaction(factionId) ?: return
        faction.completedQuests.add(questId)
        faction.globalQuestProgress.remove(questId)
        faction.activeQuestId = null
        setDirty()
    }

    fun isQuestCompleted(factionId: String, questId: String): Boolean {
        return getFaction(factionId)?.completedQuests?.contains(questId) == true
    }

    fun setActiveQuest(factionId: String, questId: String): Boolean {
        val faction = getFaction(factionId) ?: return false
        faction.activeQuestId = questId
        setDirty()
        return true
    }

    fun getActiveQuest(factionId: String): String? {
        return getFaction(factionId)?.activeQuestId
    }


}

data class FactionData(
    val factionId: String,
    val factionLevel: Int,
    val globalQuestProgress: MutableMap<String, MutableMap<String, Int>> = mutableMapOf(),
    val completedQuests: MutableSet<String> = mutableSetOf(),
    var activeQuestId: String? = null
)