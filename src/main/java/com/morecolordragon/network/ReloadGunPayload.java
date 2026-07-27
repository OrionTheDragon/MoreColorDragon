package com.morecolordragon.network;

import com.morecolordragon.MoreColorDragon;
import com.morecolordragon.item.ModItems;
import com.morecolordragon.item.PaintGunItem;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.item.ItemStack;

public record ReloadGunPayload() implements CustomPayload {

    public static final Id<ReloadGunPayload> ID = new Id<>(Identifier.of(MoreColorDragon.MOD_ID, "reload_gun"));
    public static final PacketCodec<PacketByteBuf, ReloadGunPayload> CODEC = PacketCodec.unit(new ReloadGunPayload());

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }

    public static void handle(ReloadGunPayload payload, net.neoforged.neoforge.network.handling.IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayerEntity player) {
                // Check if holding empty gun
                ItemStack gunStack = null;
                if (player.getMainHandStack().getItem() == ModItems.PAINT_GUN.get() && PaintGunItem.getAmmo(player.getMainHandStack()) <= 0) {
                    gunStack = player.getMainHandStack();
                } else if (player.getOffHandStack().getItem() == ModItems.PAINT_GUN.get() && PaintGunItem.getAmmo(player.getOffHandStack()) <= 0) {
                    gunStack = player.getOffHandStack();
                }

                if (gunStack != null) {
                    // Check if player has paint flask
                    int flaskSlot = -1;
                    for (int i = 0; i < player.getInventory().size(); i++) {
                        if (player.getInventory().getStackInSlot(i).getItem() == ModItems.PAINT_FOR_DRAGONS.get()) {
                            flaskSlot = i;
                            break;
                        }
                    }

                    if (flaskSlot != -1) {
                        player.getInventory().removeStack(flaskSlot, 1);
                        PaintGunItem.setAmmo(gunStack, 3);
                        player.getWorld().playSound(null, player.getBlockPos(), net.minecraft.sound.SoundEvents.ITEM_ARMOR_EQUIP_IRON.value(), net.minecraft.sound.SoundCategory.PLAYERS, 1.0F, 1.0F);
                    }
                }
            }
        });
    }
}
