package primalcat.factionfrontier.fixes

import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.player.AbstractClientPlayer
import net.minecraft.client.renderer.MultiBufferSource

object FirthPersonBetterCombatFix {
    var isRenderingPlayer: Boolean = false
    inline fun runInFirstPersonMode(block: () -> Unit) {
        isRenderingPlayer = true
        try {
            block()
        } finally {
            isRenderingPlayer = false
        }
    }
}