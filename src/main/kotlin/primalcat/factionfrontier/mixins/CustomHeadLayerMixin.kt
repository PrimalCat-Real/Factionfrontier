package primalcat.factionfrontier.mixins

import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer
import org.spongepowered.asm.mixin.Mixin
import org.spongepowered.asm.mixin.injection.At
import org.spongepowered.asm.mixin.injection.Inject
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo
import primalcat.factionfrontier.fixes.FirthPersonBetterCombatFix


@Mixin(HumanoidArmorLayer::class)
class CustomHeadLayerMixin {

    @Inject(method = ["render"], at = [At("HEAD")], cancellable = true)
    private fun render( ci: CallbackInfo) {
        if(FirthPersonBetterCombatFix.isRenderingPlayer) ci.cancel()
    }
}