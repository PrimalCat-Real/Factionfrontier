package primalcat.factionfrontier.ui.overlay

import com.mojang.blaze3d.systems.RenderSystem
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.resources.ResourceLocation
import net.minecraft.util.FormattedCharSequence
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
import primalcat.factionfrontier.utils.ColorUtil
import primalcat.factionfrontier.utils.TextUtil
import kotlin.math.min

object ActiveQuestOverlay {

    fun register() {
        NeoForge.EVENT_BUS.register(this)
    }

    @SubscribeEvent
    fun onRenderGui(event: RenderGuiEvent.Post) {
        val mc = Minecraft.getInstance()
        if (mc.options.hideGui || mc.gui.debugOverlay.showDebugScreen()) return
        if (ClientQuestCache.activeQuestId.isNullOrEmpty()) return

        drawMission(event.guiGraphics, event.guiGraphics.guiWidth(), 10)
    }

//    private fun drawMission(graphics: GuiGraphics, screenWidth: Int, y: Int) {
//        val mc = Minecraft.getInstance()
//        val font = mc.font
//        val requirements = ClientQuestCache.requirements
//
//        val titleH = font.lineHeight + QuestOverlayHelper.LINE_SPACING
//
//        val progressBlockHeightPerReq =
//            (font.lineHeight * 2) + QuestOverlayHelper.BAR_HEIGHT + 2 * QuestOverlayHelper.LINE_SPACING
//
//        val contentH = titleH + requirements.size * progressBlockHeightPerReq
//        val bgW = QuestOverlayHelper.CONTENT_WIDTH + QuestOverlayHelper.PADDING_SIDE * 2
//        val bgH = contentH + QuestOverlayHelper.PADDING_TOP + QuestOverlayHelper.PADDING_BOTTOM
//
//        val x = screenWidth - bgW - 10
//
//        OverlayRenderHelper.drawNineSlice(graphics, QuestOverlayHelper.NINE_SLICE_BACKGROUND, x, y, bgW, bgH)
//
//        val contentX = x + QuestOverlayHelper.PADDING_SIDE + 1
//        var currentY = y + QuestOverlayHelper.PADDING_TOP
//
//        val isAllComplete = requirements.all { it.current >= it.target }
//        val titleColor = if (isAllComplete) ColorUtil.COLOR_TITLE_COMPLETE else ColorUtil.COLOR_TITLE_INCOMPLETE
//
//        val titleComp = TextUtil.parse(
//            "<$titleColor>${ClientQuestCache.questTitle}</$titleColor>",
//            mc.level!!.registryAccess()
//        )
//        graphics.drawString(font, titleComp, contentX, currentY, 0, false)
//
//        currentY += titleH
//
//        requirements.forEach { req ->
//            OverlayRenderHelper.drawRequirementProgress(graphics, contentX, currentY, req)
//            currentY += font.lineHeight * 2 + QuestOverlayHelper.LINE_SPACING
//
//            val isComplete = req.current >= req.target
//            val ratio = min(1.0f, req.current.toFloat() / req.target.toFloat())
//
//            OverlayRenderHelper.drawProgressBar(
//                graphics,
//                contentX - 1,
//                currentY,
//                QuestOverlayHelper.CONTENT_WIDTH,
//                QuestOverlayHelper.BAR_HEIGHT,
//                ratio,
//                isComplete
//            )
//
//            currentY += QuestOverlayHelper.BAR_HEIGHT + QuestOverlayHelper.LINE_SPACING
//        }
//    }

    private fun drawMission(graphics: GuiGraphics, screenWidth: Int, y: Int) {
        val mc = Minecraft.getInstance()
        val font = mc.font
        val requirements = ClientQuestCache.requirements

        val titleH = font.lineHeight + QuestOverlayHelper.LINE_SPACING

        // Блок на одно требование: 2 строки текста + бар + вертикальные отступы
        val perRequirementHeight =
            (font.lineHeight * 2) + QuestOverlayHelper.BAR_HEIGHT + 2 * QuestOverlayHelper.LINE_SPACING

        val contentH = titleH + requirements.size * perRequirementHeight
        val bgW = QuestOverlayHelper.CONTENT_WIDTH + QuestOverlayHelper.PADDING_SIDE * 2
        val bgH = contentH + QuestOverlayHelper.PADDING_TOP + QuestOverlayHelper.PADDING_BOTTOM

        val x = screenWidth - bgW - 10

        OverlayRenderHelper.drawNineSlice(
            graphics,
            QuestOverlayHelper.NINE_SLICE_BACKGROUND,
            x,
            y,
            bgW,
            bgH
        )

        val contentX = x + QuestOverlayHelper.PADDING_SIDE + 1
        var currentY = y + QuestOverlayHelper.PADDING_TOP

        val isAllComplete = requirements.all { it.current >= it.target }
        val titleColor =
            if (isAllComplete) ColorUtil.COLOR_TITLE_COMPLETE else ColorUtil.COLOR_TITLE_INCOMPLETE

        val titleComp = TextUtil.parse(
            "<$titleColor>${ClientQuestCache.questTitle}</$titleColor>",
            mc.level!!.registryAccess()
        )
        graphics.drawString(font, titleComp, contentX, currentY, 0, false)
        currentY += titleH

        requirements.forEach { req ->
            OverlayRenderHelper.drawRequirementProgress(graphics, contentX, currentY, req)
            currentY += font.lineHeight * 2 + QuestOverlayHelper.LINE_SPACING

            val isCompleteReq = req.current >= req.target
            val ratio = (req.current.toFloat() / req.target.toFloat()).coerceIn(0f, 1f)

            OverlayRenderHelper.drawProgressBar(
                graphics,
                contentX - 1,
                currentY,
                QuestOverlayHelper.CONTENT_WIDTH,
                QuestOverlayHelper.BAR_HEIGHT,
                ratio,
                isCompleteReq
            )
            currentY += QuestOverlayHelper.BAR_HEIGHT + QuestOverlayHelper.LINE_SPACING
        }
    }

}