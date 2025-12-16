package primalcat.factionfrontier.mixins
import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.CameraType
import net.minecraft.client.Minecraft
import net.minecraft.client.player.AbstractClientPlayer
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.entity.player.PlayerRenderer
import org.spongepowered.asm.mixin.Mixin
import org.spongepowered.asm.mixin.injection.At
import org.spongepowered.asm.mixin.injection.Inject
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo
import primalcat.factionfrontier.fixes.FirthPersonBetterCombatFix

@Mixin(PlayerRenderer::class)
class PlayerRendererMixin {
    @Inject(method = ["render"], at = [At("HEAD")])
    private fun onRenderHead(
        entity: AbstractClientPlayer,
        entityYaw: Float,
        partialTicks: Float,
        matrixStack: PoseStack,
        buffer: MultiBufferSource,
        packedLight: Int,
        ci: CallbackInfo
    ) {
        val mc = Minecraft.getInstance()

        val isMe = (entity == mc.player)
        val isFirstPerson = (mc.options.cameraType == CameraType.FIRST_PERSON)

        val isGuiOpen = (mc.screen != null)
        if (isMe && isFirstPerson && !isGuiOpen) {
            FirthPersonBetterCombatFix.isRenderingPlayer = true
        }
    }

    @Inject(method = ["render"], at = [At("RETURN")])
    private fun onRenderReturn(
        entity: AbstractClientPlayer,
        entityYaw: Float,
        partialTicks: Float,
        matrixStack: PoseStack,
        buffer: MultiBufferSource,
        packedLight: Int,
        ci: CallbackInfo
    ) {
        FirthPersonBetterCombatFix.isRenderingPlayer = false
    }
}