package primalcat.factionfrontier.ui.overlay

import com.mojang.blaze3d.systems.RenderSystem
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.client.event.RenderGuiEvent
import net.neoforged.neoforge.common.NeoForge
import primalcat.factionfrontier.Factionfrontier
import primalcat.factionfrontier.config.quest.QuestConfig
import primalcat.factionfrontier.data.client.ClientQuestCache
import primalcat.factionfrontier.data.client.ClientRequirement
import primalcat.factionfrontier.data.helper.PlayerFactionHelper
import primalcat.factionfrontier.utils.TextUtil

object ActiveQuestOverlay {

    private val MISSION_GUI_TEXTURE = ResourceLocation.fromNamespaceAndPath("brassworksmissions", "textures/gui/mission_gui.png")

    // Метод для регистрации (вызвать в Factionfrontier.onClientSetup)
    fun register() {
        NeoForge.EVENT_BUS.register(this)
    }

    @SubscribeEvent
    fun onRenderGui(event: RenderGuiEvent.Post) {
        val minecraft = Minecraft.getInstance()
        if (minecraft.options.hideGui || minecraft.gui.debugOverlay.showDebugScreen()) return

        if (ClientQuestCache.activeQuestId.isNullOrEmpty()) return

        val player = minecraft.player ?: return

        renderOverlay(
            event.guiGraphics,
            ClientQuestCache.questTitle,
            ClientQuestCache.requirements
        )
    }

    private fun renderOverlay(
        graphics: GuiGraphics,
        title: String,
        requirements: List<ClientRequirement>
    ) {
        val minecraft = Minecraft.getInstance()
        val font = minecraft.font
        val windowWidth = minecraft.window.guiScaledWidth
        val windowHeight = minecraft.window.guiScaledHeight

        val reqHeight = 25
        val baseHeight = 25
        val totalHeight = baseHeight + (requirements.size * reqHeight)
        val width = 140

        val x = windowWidth - width - 10
        val y = windowHeight / 2 - totalHeight / 2

        RenderSystem.enableBlend()

        graphics.blit(MISSION_GUI_TEXTURE, x, y, 0f, 0f, width, totalHeight, 256, 256)

        val titleComponent = TextUtil.parse("<gold><bold>$title</bold></gold>", minecraft.level!!.registryAccess())
        graphics.drawString(font, titleComponent, x + (width - font.width(titleComponent)) / 2, y + 6, 0xFFFFFF, false)

        var currentY = y + 20

        requirements.forEach { req ->
            renderRequirementRow(graphics, x, currentY, width, req)
            currentY += reqHeight
        }

        RenderSystem.disableBlend()
    }

    private fun renderRequirementRow(
        graphics: GuiGraphics,
        x: Int,
        y: Int,
        width: Int,
        req: ClientRequirement
    ) {
        val font = Minecraft.getInstance().font

        val itemStack = try {
            ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(ResourceLocation.parse(req.itemId)))
        } catch (e: Exception) { ItemStack(Items.BARRIER) }

        graphics.renderItem(itemStack, x + 8, y)

        val barX = x + 30
        val barY = y + 6
        val barWidth = width - 40
        val barHeight = 5

        graphics.fill(barX, barY, barX + barWidth, barY + barHeight, 0xFF444444.toInt())

        val ratio = (req.current.toFloat() / req.target.toFloat()).coerceIn(0f, 1f)
        val filledWidth = (barWidth * ratio).toInt()

        if (filledWidth > 0) {
            val color = if (ratio >= 1.0) 0xFF55FF55.toInt() else 0xFFFFAA00.toInt()
            graphics.fill(barX, barY, barX + filledWidth, barY + barHeight, color)
        }

        val progressText = "${req.current} / ${req.target}"
        graphics.pose().pushPose()
        graphics.pose().translate((barX).toDouble(), (barY + 8).toDouble(), 0.0)
        graphics.pose().scale(0.8f, 0.8f, 1.0f)
        graphics.drawString(font, progressText, 0, 0, 0xAAAAAA, false)
        graphics.pose().popPose()
    }
}