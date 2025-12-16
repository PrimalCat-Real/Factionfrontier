package primalcat.factionfrontier.ui.widgets

import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.components.AbstractWidget
import net.minecraft.client.gui.narration.NarrationElementOutput
import net.minecraft.network.chat.Component
import primalcat.factionfrontier.config.FactionProgressionLevel

class InfoPanelWidget(
    x: Int,
    y: Int,
    private val levels: List<FactionProgressionLevel>,
    private val currentTier: Int
) : AbstractWidget(x, y, 650, 120, Component.literal("Info Panel")) {
    override fun renderWidget(graphics: GuiGraphics, mouseX: Int, mouseY: Int, partialTick: Float) {
        TODO("Not yet implemented")
    }

    override fun updateWidgetNarration(narrationOutput: NarrationElementOutput) {
//        narrationOutput.add(NarrationElementOutput.Type.HINT, message)
    }


}