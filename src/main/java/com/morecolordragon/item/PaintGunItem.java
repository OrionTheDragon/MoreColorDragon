package com.morecolordragon.item;

import com.iafenvoy.iceandfire.entity.DragonBaseEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResult;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.Slot;
import net.minecraft.util.ClickType;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.inventory.StackReference;

public class PaintGunItem extends Item {

    public PaintGunItem(Settings settings) {
        super(settings);
    }

    public static int getAmmo(ItemStack stack) {
        return stack.getOrDefault(ModDataComponents.PAINT_AMMO.get(), 0);
    }

    public static void setAmmo(ItemStack stack, int ammo) {
        stack.set(ModDataComponents.PAINT_AMMO.get(), ammo);
    }

    @Override
    public void appendTooltip(ItemStack stack, net.minecraft.item.Item.TooltipContext context, java.util.List<Text> tooltip, TooltipType type) {
        tooltip.add(Text.translatable("item.morecolordragon.paint_gun.tooltip").formatted(Formatting.GRAY));
        tooltip.add(Text.translatable("tooltip.morecolordragon.paint_gun.ammo", getAmmo(stack), 3).formatted(Formatting.YELLOW));
        super.appendTooltip(stack, context, tooltip, type);
    }

    @Override
    public ActionResult useOnEntity(ItemStack stack, PlayerEntity player, LivingEntity interactionTarget, Hand usedHand) {
        if (interactionTarget instanceof DragonBaseEntity dragon) {
            int ammo = getAmmo(stack);
            if (ammo > 0) {
                if (player.getWorld().isClient) {
                    com.morecolordragon.client.PaintGunClientHelper.openPaintGunScreen(dragon);
                }
                player.swingHand(usedHand);
                return ActionResult.success(player.getWorld().isClient);
            } else {
                if (player.getWorld().isClient) {
                    player.sendMessage(Text.translatable("message.morecolordragon.paint_gun_empty").formatted(Formatting.RED), true);
                }
                return ActionResult.CONSUME;
            }
        }
        return super.useOnEntity(stack, player, interactionTarget, usedHand);
    }

    @Override
    public boolean onClicked(ItemStack stack, ItemStack other, Slot slot, ClickType clickType, PlayerEntity player, StackReference cursorStackReference) {
        if (clickType == ClickType.RIGHT && slot.canTakeItems(player)) {
            if (other.getItem() == ModItems.PAINT_FOR_DRAGONS.get() && getAmmo(stack) <= 0) {
                // Reload
                other.decrement(1);
                setAmmo(stack, 3);
                player.playSound(net.minecraft.sound.SoundEvents.ITEM_ARMOR_EQUIP_IRON.value(), 1.0F, 1.0F);
                return true;
            }
        }
        return false;
    }
}
