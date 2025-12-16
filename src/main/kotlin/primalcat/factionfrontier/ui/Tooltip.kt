package primalcat.factionfrontier.ui

import net.minecraft.ChatFormatting
import net.minecraft.client.Minecraft
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.network.chat.Component
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent
import primalcat.factionfrontier.config.HardcodedConfig
import primalcat.factionfrontier.utils.TextUtil


class Tooltip {
    @SubscribeEvent
    fun onTooltipDisplay(event: ItemTooltipEvent) {
        if (Minecraft.getInstance().player != null) {
            val stack = event.itemStack
            val resource = BuiltInRegistries.ITEM.getKey(stack.item)
            val requirements = getRequirements(resource.toString())
            val player = event.entity ?: return
            val registries = player.registryAccess()
            val style = ChatFormatting.RED
            if (requirements.isNotEmpty()) {
                event.toolTip.add(Component.empty())
                event.toolTip.add(Component.translatable("tooltip.factionfrontier.requirement").withStyle(ChatFormatting.GRAY))

                for ((factionName, levelIndex) in requirements) {
                    val factionConfig = HardcodedConfig.factionProgressions[factionName] ?: continue
                    val levelDesc = factionConfig.levels.getOrNull(levelIndex)?.description ?: "Level $levelIndex"

                    val prefix = factionConfig.prefix
                    val prefixComponent = TextUtil.parse(prefix, registries)
                    event.toolTip.add(Component.literal(" - ")
                        .append(prefixComponent)
                        .append(Component.literal(" : $levelDesc"))
                        .withStyle(style)
                    )
                }
            }
        }
    }

    private fun getRequirements(resourceStr: String): List<Pair<String, Int>> {
        val results = mutableListOf<Pair<String, Int>>()

        for ((id, config) in HardcodedConfig.factionProgressions) {
            for ((index, levelConfig) in config.levels.withIndex()) {
                val ruleSet = HardcodedConfig.resolveRuleSet(levelConfig.ruleSet)
                val match = ruleSet.items.any { it == resourceStr || (it.endsWith(":*") && resourceStr.startsWith(it.replace(":*", ":"))) }
                        || ruleSet.crafting.any { it == resourceStr }

                if (match) {
                    results.add(id to index)
                    break
                }
            }
        }
        return results
    }
}