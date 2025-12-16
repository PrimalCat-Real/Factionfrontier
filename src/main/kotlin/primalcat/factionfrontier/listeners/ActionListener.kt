package primalcat.factionfrontier.listeners

import net.minecraft.ChatFormatting
import net.minecraft.network.chat.Component
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.entity.player.Player
import net.neoforged.bus.api.EventPriority
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.neoforge.event.entity.living.LivingEquipmentChangeEvent
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent
import primalcat.factionfrontier.utils.FactionAccess

class ActionListener {

    private fun notifyDeny(player: Player) {
        if (Math.random() < 0.1) {
            player.displayClientMessage(
                Component.translatable("message.factionfrontier.requirement_not_met2").withStyle(ChatFormatting.RED),
                true
            )
        }else {
            player.displayClientMessage(
                Component.translatable("message.factionfrontier.requirement_not_met").withStyle(ChatFormatting.RED),
                true
            )
        }

    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    fun onLeftClickBlock(event: PlayerInteractEvent.LeftClickBlock) {
        val player = event.entity
        if (player.isCreative) return

        val itemStack = event.itemStack
        if (!itemStack.isEmpty && !FactionAccess.canUseItem(player, itemStack)) {
            event.isCanceled = true
            notifyDeny(player)
            return
        }

//        val state = event.level.getBlockState(event.pos)
//        if (!FactionAccess.canUseBlock(player, state.block)) {
//            event.isCanceled = true
//            notifyDeny(player)
//        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    fun onRightClickBlock(event: PlayerInteractEvent.RightClickBlock) {
        val player = event.entity
        if (player.isCreative) return

        val itemStack = event.itemStack
        if (!itemStack.isEmpty && !FactionAccess.canUseItem(player, itemStack)) {
            event.isCanceled = true
            notifyDeny(player)
            return
        }

        val state = event.level.getBlockState(event.pos)
        if (!FactionAccess.canUseBlock(player, state.block)) {
            event.isCanceled = true
            notifyDeny(player)
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    fun onRightClickItem(event: PlayerInteractEvent.RightClickItem) {
        val player = event.entity
        if (player.isCreative) return

        val itemStack = event.itemStack
        if (!itemStack.isEmpty && !FactionAccess.canUseItem(player, itemStack)) {
            event.isCanceled = true
            notifyDeny(player)
        }
    }


    @SubscribeEvent(priority = EventPriority.HIGHEST)
    fun onEntityInteract(event: PlayerInteractEvent.EntityInteract) {
        val player = event.entity
        if (player.isCreative) return

        val itemStack = event.itemStack
        if (!itemStack.isEmpty && !FactionAccess.canUseItem(player, itemStack)) {
            event.isCanceled = true
            notifyDeny(player)
            return
        }

        val target = event.target
        if (!FactionAccess.canInteractEntity(player, target)) {
            event.isCanceled = true
            notifyDeny(player)
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    fun onChangeEquipment(event: LivingEquipmentChangeEvent) {
        val player = event.entity as? Player ?: return
        if (player.isCreative) return

        if (event.slot.type == EquipmentSlot.Type.HUMANOID_ARMOR || event.slot == EquipmentSlot.OFFHAND) {
            val newItem = event.to

            if (!newItem.isEmpty && !FactionAccess.canUseItem(player, newItem)) {
                val toDrop = newItem.copy()
                player.drop(toDrop, false)

                player.setItemSlot(event.slot, net.minecraft.world.item.ItemStack.EMPTY)

                notifyDeny(player)
            }
        }
    }


}