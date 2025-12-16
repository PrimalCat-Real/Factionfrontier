package primalcat.factionfrontier.ui.widgets

import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.components.AbstractWidget
import net.minecraft.client.gui.narration.NarrationElementOutput
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation

class FactionBannerWidget(
    x: Int,
    y: Int,
    private val factionId: String,
    private val displayName: Component,
    private val iconTexture: ResourceLocation,
    private val characterTexture: ResourceLocation,
    private val onSelectCallback: (String) -> Unit
) : AbstractWidget(x, y, 120, 180, displayName) {
    override fun renderWidget(graphics: GuiGraphics, mouseX: Int, mouseY: Int, partialTick: Float) {
        TODO("Not yet implemented")
    }

    override fun updateWidgetNarration(narrationOutput: NarrationElementOutput) {
        defaultButtonNarrationText(narrationOutput)
    }

    override fun mouseMoved(mouseX: Double, mouseY: Double) {
        isHovered = isMouseOver(mouseX, mouseY)
    }
}