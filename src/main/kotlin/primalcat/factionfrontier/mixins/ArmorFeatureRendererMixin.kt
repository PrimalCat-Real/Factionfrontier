package primalcat.factionfrontier.mixins
import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.Minecraft
import net.minecraft.client.model.HumanoidModel
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.entity.RenderLayerParent
import org.spongepowered.asm.mixin.*;


import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer
import net.minecraft.client.renderer.entity.layers.RenderLayer
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.entity.LivingEntity
import org.spongepowered.asm.mixin.injection.At
import org.spongepowered.asm.mixin.injection.Inject
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo
import primalcat.factionfrontier.fixes.FirthPersonBetterCombatFix

@Mixin(HumanoidArmorLayer::class)
abstract class ArmorFeatureRendererMixin<T : LivingEntity, M : HumanoidModel<T>, A : HumanoidModel<T>> :
    RenderLayer<T, M> {

    constructor(renderer: RenderLayerParent<T, M>) : super(renderer)


    @Inject(method = ["renderArmorPiece"], at = [At("HEAD")], cancellable = true)
    private fun renderArmorPiece(
        matrices: PoseStack,
        vertexConsumers: MultiBufferSource,
        entity: T,
        slot: EquipmentSlot,
        light: Int,
        model: A,
        ci: CallbackInfo
    ){
        if (slot == EquipmentSlot.HEAD && FirthPersonBetterCombatFix.isRenderingPlayer) {
            ci.cancel()
        }


    }
}