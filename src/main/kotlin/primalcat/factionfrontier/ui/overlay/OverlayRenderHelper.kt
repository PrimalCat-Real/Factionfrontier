package primalcat.factionfrontier.ui.overlay

import com.mojang.blaze3d.systems.RenderSystem
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.resources.ResourceLocation
import net.minecraft.util.FormattedCharSequence
import net.minecraft.world.item.ItemStack
import primalcat.factionfrontier.data.client.ClientQuestCache
import primalcat.factionfrontier.data.client.ClientRequirement
import primalcat.factionfrontier.utils.ColorUtil
import primalcat.factionfrontier.utils.TextUtil
import kotlin.math.min

object OverlayRenderHelper {
    fun drawNineSlice(graphics: GuiGraphics, texture: ResourceLocation, x: Int, y: Int, width: Int, height: Int) {
        RenderSystem.enableBlend()
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, QuestOverlayHelper.BACKGROUND_OPACITY)

        val corner = 3
        val texSize = 9
        val centerTexSize = texSize - 2 * corner
        val centerW = width - 2 * corner
        val centerH = height - 2 * corner

        // Corners
        graphics.blit(texture, x, y, 0f, 0f, corner, corner, texSize, texSize)
        graphics.blit(texture, x + width - corner, y, (corner + centerTexSize).toFloat(), 0f, corner, corner, texSize, texSize)
        graphics.blit(texture, x, y + height - corner, 0f, (corner + centerTexSize).toFloat(), corner, corner, texSize, texSize)
        graphics.blit(texture, x + width - corner, y + height - corner, (corner + centerTexSize).toFloat(), (corner + centerTexSize).toFloat(), corner, corner, texSize, texSize)

        // Edges & Center
        if (centerW > 0) {
            graphics.blit(texture, x + corner, y, centerW, corner, corner.toFloat(), 0f, centerTexSize, corner, texSize, texSize)
            graphics.blit(texture, x + corner, y + height - corner, centerW, corner, corner.toFloat(), (corner + centerTexSize).toFloat(), centerTexSize, corner, texSize, texSize)
        }
        if (centerH > 0) {
            graphics.blit(texture, x, y + corner, corner, centerH, 0f, corner.toFloat(), corner, centerTexSize, texSize, texSize)
            graphics.blit(texture, x + width - corner, y + corner, corner, centerH, (corner + centerTexSize).toFloat(), corner.toFloat(), corner, centerTexSize, texSize, texSize)
        }
        if (centerW > 0 && centerH > 0) {
            graphics.blit(texture, x + corner, y + corner, centerW, centerH, corner.toFloat(), corner.toFloat(), centerTexSize, centerTexSize, texSize, texSize)
        }

        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F)
        RenderSystem.disableBlend()
    }

    fun drawProgressBar(graphics: GuiGraphics, x: Int, y: Int, width: Int, height: Int, progress: Float, isComplete: Boolean) {
        val texW = 11
        val texH = 15
        val capW = 5
        val midX = 5f
        val rightX = 6f

        val vEmpty = 0f
        val vFilled = if (isComplete) 10f else 5f

        val midW = width - 2 * capW

        RenderSystem.enableBlend()

        // Empty Background
        graphics.blit(QuestOverlayHelper.MISSION_BARS_TEXTURE, x, y, 0f, vEmpty, capW, height, texW, texH)
        if (midW > 0) graphics.blit(QuestOverlayHelper.MISSION_BARS_TEXTURE, x + capW, y, midW, height, midX, vEmpty, 1, height, texW, texH)
        graphics.blit(QuestOverlayHelper.MISSION_BARS_TEXTURE, x + width - capW, y, rightX, vEmpty, capW, height, texW, texH)

        val px = (width * progress).toInt()
        if (px <= 0) {
            RenderSystem.disableBlend()
            return
        }

        // Filled Foreground
        val fillLeft = min(px, capW)
        if (fillLeft > 0) graphics.blit(QuestOverlayHelper.MISSION_BARS_TEXTURE, x, y, 0f, vFilled, fillLeft, height, texW, texH)

        if (px > capW && midW > 0) {
            val fillMid = min(px - capW, midW)
            if (fillMid > 0) graphics.blit(QuestOverlayHelper.MISSION_BARS_TEXTURE, x + capW, y, fillMid, height, midX, vFilled, 1, height, texW, texH)
        }

        if (px > capW + midW) {
            val fillRight = px - (capW + midW)
            if (fillRight > 0) graphics.blit(QuestOverlayHelper.MISSION_BARS_TEXTURE, x + capW + midW, y, rightX, vFilled, fillRight, height, texW, texH)
        }

        RenderSystem.disableBlend()
    }

    fun drawRequirementProgress(
        graphics: GuiGraphics,
        contentX: Int,
        y: Int,
        req: ClientRequirement
    ) {
        val mc = Minecraft.getInstance()
        val font = mc.font
        val registries = mc.level!!.registryAccess()

        val item = BuiltInRegistries.ITEM.get(ResourceLocation.parse(req.itemId))
        val stack = ItemStack(item)
        val itemName = stack.displayName.string

        val isComplete = req.current >= req.target
        val numColor =
            if (isComplete) ColorUtil.COLOR_TITLE_COMPLETE else ColorUtil.COLOR_TEXT_VALUE

        val iconX = contentX
        val iconY = y + 2
        graphics.renderItem(stack, iconX, iconY)

        val textX = iconX + 18

        val progressText = buildString {
            append("<${ColorUtil.COLOR_TEXT_LABEL}>Прогресс: </${ColorUtil.COLOR_TEXT_LABEL}>")
            append("<$numColor>${req.current}</$numColor>")
            append("<${ColorUtil.COLOR_TEXT_LABEL}> / </${ColorUtil.COLOR_TEXT_LABEL}>")
            append("<${ColorUtil.COLOR_TEXT_VALUE}>${req.target}</${ColorUtil.COLOR_TEXT_VALUE}>")
        }
        val progressComp = TextUtil.parse(progressText, registries)
        graphics.drawString(font, progressComp, textX, y + 2, 0, true)

        val nameText =
            "<${ColorUtil.COLOR_REQUIREMENT_NAME}>$itemName</${ColorUtil.COLOR_REQUIREMENT_NAME}>"
        val nameComp = TextUtil.parse(nameText, registries)
        graphics.drawString(font, nameComp, textX, y + 2 + font.lineHeight, 0, false)
    }

//    fun drawRequirementProgress(
//        graphics: GuiGraphics,
//        contentX: Int,
//        y: Int,
//        req: ClientRequirement
//    ) {
//        val mc = Minecraft.getInstance()
//        val font = mc.font
//        val registries = mc.level!!.registryAccess()
//
//        val item = BuiltInRegistries.ITEM.get(ResourceLocation.parse(req.itemId))
//        val stack = ItemStack(item)
//        val itemName = stack.displayName.string
//
//        val isComplete = req.current >= req.target
//        val numColor = if (isComplete) ColorUtil.COLOR_TITLE_COMPLETE else ColorUtil.COLOR_TEXT_VALUE
//
//        val iconX = contentX
//        val iconY = y
//        graphics.renderItem(stack, iconX, iconY)
//
//        val textX = iconX + 18
//
//        val progressText = buildString {
//            append("<${ColorUtil.COLOR_TEXT_LABEL}>Прогресс: </${ColorUtil.COLOR_TEXT_LABEL}>")
//            append("<$numColor>${req.current}</$numColor>")
//            append("<${ColorUtil.COLOR_TEXT_LABEL}> / </${ColorUtil.COLOR_TEXT_LABEL}>")
//            append("<${ColorUtil.COLOR_TEXT_VALUE}>${req.target}</${ColorUtil.COLOR_TEXT_VALUE}>")
//        }
//        val progressComp = TextUtil.parse(progressText, registries)
//        graphics.drawString(font, progressComp, textX, y + 2, 0, true)
//
//        val nameText = "<${ColorUtil.COLOR_REQUIREMENT_NAME}>$itemName</${ColorUtil.COLOR_REQUIREMENT_NAME}>"
//        val nameComp = TextUtil.parse(nameText, registries)
//        graphics.drawString(font, nameComp, textX, y + 2 + font.lineHeight, 0, false)
//    }

    private fun drawMission(graphics: GuiGraphics, screenWidth: Int, y: Int) {
        val mc = Minecraft.getInstance()
        val font = mc.font
        val requirements = ClientQuestCache.requirements

        val titleH = font.lineHeight + QuestOverlayHelper.LINE_SPACING

        val requirementLinesPerItem = mutableListOf<List<FormattedCharSequence>>()
        var requirementsTextHeight = 0

        requirements.forEach { req ->
            val item = BuiltInRegistries.ITEM.get(ResourceLocation.parse(req.itemId))
            val itemName = ItemStack(item).displayName.string
            val text = "×${req.target} $itemName"
            val lines = font.split(
                net.minecraft.network.chat.Component.literal(text),
                QuestOverlayHelper.CONTENT_WIDTH
            )
            requirementLinesPerItem += lines
            requirementsTextHeight += lines.size * font.lineHeight + QuestOverlayHelper.LINE_SPACING
        }

        val progressBlockHeight = requirements.size * (font.lineHeight + QuestOverlayHelper.BAR_HEIGHT + 2 * QuestOverlayHelper.LINE_SPACING)

        val contentH = titleH + requirementsTextHeight + progressBlockHeight
        val bgW = QuestOverlayHelper.CONTENT_WIDTH + QuestOverlayHelper.PADDING_SIDE * 2
        val bgH = contentH + QuestOverlayHelper.PADDING_TOP + QuestOverlayHelper.PADDING_BOTTOM

        val x = screenWidth - bgW - 10

        drawNineSlice(graphics, QuestOverlayHelper.NINE_SLICE_BACKGROUND, x, y, bgW, bgH)

        val contentX = x + QuestOverlayHelper.PADDING_SIDE + 1
        var currentY = y + QuestOverlayHelper.PADDING_TOP

        val isAllComplete = requirements.all { it.current >= it.target }
        val titleColor = if (isAllComplete) ColorUtil.COLOR_TITLE_COMPLETE else ColorUtil.COLOR_TITLE_INCOMPLETE

        val titleComp = TextUtil.parse("<$titleColor>${ClientQuestCache.questTitle}</$titleColor>", mc.level!!.registryAccess())
        graphics.drawString(font, titleComp, contentX, currentY, 0, false)
        currentY += titleH

        requirements.forEachIndexed { index, req ->
            val item = BuiltInRegistries.ITEM.get(ResourceLocation.parse(req.itemId))
            val itemName = ItemStack(item).displayName.string
            val text = "×${req.target} $itemName"

            val lines = requirementLinesPerItem[index]
            lines.forEach { line ->
                val colored = TextUtil.parse(
                    "<${ColorUtil.COLOR_REQUIREMENT_NAME}>${line}</${ColorUtil.COLOR_REQUIREMENT_NAME}>",
                    mc.level!!.registryAccess()
                )
                graphics.drawString(font, colored, contentX, currentY, 0, false)
                currentY += font.lineHeight
            }
            currentY += QuestOverlayHelper.LINE_SPACING
        }

        requirements.forEach { req ->
            drawRequirementProgress(graphics, contentX, currentY, req)
            currentY += font.lineHeight + QuestOverlayHelper.LINE_SPACING

            val isCompleteReq = req.current >= req.target
            val ratio = min(1.0f, req.current.toFloat() / req.target.toFloat())
            drawProgressBar(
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