package primalcat.factionfrontier.utils

import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.block.Block
import net.neoforged.neoforge.registries.DeferredHolder
import primalcat.factionfrontier.config.HardcodedConfig
import primalcat.factionfrontier.config.RuleSet
import primalcat.factionfrontier.data.FactionSavedData
import primalcat.factionfrontier.data.helper.PlayerFactionHelper

object FactionAccess {
    fun canUseBlock(player: Player, block: Block): Boolean =
        checkAccess(player, getRegistryName(block))

    fun canUseItem(player: Player, stack: ItemStack): Boolean =
        checkAccess(player, getRegistryName(stack.item))

    fun canInteractEntity(player: Player, entity: Entity): Boolean =
        checkAccess(player, getRegistryName(entity.type))

    fun canCraftItem(player: Player, stack: ItemStack): Boolean =
        checkAccess(player, getRegistryName(stack.item))

    private fun checkAccess(player: Player, resource: ResourceLocation?): Boolean {
        if (resource == null) return true

        if (!isRestrictedResource(resource)) {
            return true
        }

        val factionId = PlayerFactionHelper.getFaction(player)
        if (factionId.isEmpty()) {
            return false
        }

        val level = getFactionLevel(player, factionId)

        return isAllowedForFaction(factionId, level, resource)
    }

    private fun isRestrictedResource(resource: ResourceLocation): Boolean {
        val resourceStr = resource.toString()

        for (factionConfig in HardcodedConfig.factionProgressions.values) {
            for (levelConfig in factionConfig.levels) {
                val ruleSet = HardcodedConfig.resolveRuleSet(levelConfig.ruleSet)
                if (matchesRuleSet(resourceStr, ruleSet)) {
                    return true
                }
            }
        }
        return false
    }

    private fun isAllowedForFaction(factionId: String, level: Int, resource: ResourceLocation): Boolean {
        val config = HardcodedConfig.factionProgressions[factionId] ?: return false
        val resourceStr = resource.toString()

        config.levels.forEachIndexed { index, levelConfig ->
            if (index <= level) {
                val ruleSet = HardcodedConfig.resolveRuleSet(levelConfig.ruleSet)
                if (matchesRuleSet(resourceStr, ruleSet)) {
                    return true
                }
            }
        }
        return false
    }

    private fun matchesRuleSet(resourceStr: String, ruleSet: RuleSet): Boolean {
        if (ruleSet.items.any { matchString(it, resourceStr) }) return true
        if (ruleSet.blocks.any { matchString(it, resourceStr) }) return true
        if (ruleSet.crafting.any { matchString(it, resourceStr) }) return true

        // "modid:*"
        return false
    }

    private fun matchString(pattern: String, target: String): Boolean {
        if (pattern == target) return true
        if (pattern.endsWith(":*")) {
            val modId = pattern.substringBefore(":")
            return target.startsWith("$modId:")
        }
        return false
    }


    private fun getFactionLevel(player: Player, factionId: String): Int {
        if (player is ServerPlayer) {
            val savedData = FactionSavedData.get(player.serverLevel())
            return savedData.getFactionLevel(factionId)
        } else {
            // CLIENT SIDE: TODO
            // WARNING: You currently only sync factionId in SyncFactionPayload.
            // You MUST verify if the client has the level data.
            // For now, we return 0 or need a ClientFactionData cache.
            // Ideally, you should add 'level' to your SyncFactionPayload.
            return 0
        }
    }

    private fun getRegistryName(entry: Any): ResourceLocation? {
        return when (entry) {
            is DeferredHolder<*, *> -> entry.key?.location()
            is Item -> BuiltInRegistries.ITEM.getKey(entry)
            is Block -> BuiltInRegistries.BLOCK.getKey(entry)
            is EntityType<*> ->BuiltInRegistries.ENTITY_TYPE.getKey(entry)
            else -> null
        }
    }
}