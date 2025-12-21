package primalcat.factionfrontier.ui.overlay

import net.minecraft.resources.ResourceLocation
import primalcat.factionfrontier.Factionfrontier

object QuestOverlayHelper {
    val NINE_SLICE_BACKGROUND = ResourceLocation.fromNamespaceAndPath(Factionfrontier.ID, "textures/gui/mission_background.png")
    val MISSION_BARS_TEXTURE = ResourceLocation.fromNamespaceAndPath(Factionfrontier.ID, "textures/gui/mission_bars.png")

    const val BACKGROUND_OPACITY = 0.8f
    const val CONTENT_WIDTH = 160

    const val PADDING_TOP = 5
    const val PADDING_BOTTOM = 4
    const val PADDING_SIDE = 4

    const val LINE_SPACING = 3
    const val BAR_HEIGHT = 5


}