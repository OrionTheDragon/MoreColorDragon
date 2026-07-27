package com.morecolordragon.network;

import com.morecolordragon.MoreColorDragon;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.UUID;

public record PaintDragonPayload(
        UUID dragonId,
        boolean wash,
        String abdomen,
        String back,
        String sides,
        String leftEye,
        String rightEye
) implements CustomPayload {

    public static final CustomPayload.Id<PaintDragonPayload> ID = new CustomPayload.Id<>(Identifier.of(MoreColorDragon.MOD_ID, "paint_dragon"));

    public static final PacketCodec<PacketByteBuf, PaintDragonPayload> CODEC = PacketCodec.of(
            PaintDragonPayload::write,
            PaintDragonPayload::new
    );

    private PaintDragonPayload(PacketByteBuf buf) {
        this(
                buf.readUuid(),
                buf.readBoolean(),
                buf.readString(64),
                buf.readString(64),
                buf.readString(64),
                buf.readString(64),
                buf.readString(64)
        );
    }

    private void write(PacketByteBuf buf) {
        buf.writeUuid(this.dragonId);
        buf.writeBoolean(this.wash);
        buf.writeString(this.abdomen);
        buf.writeString(this.back);
        buf.writeString(this.sides);
        buf.writeString(this.leftEye);
        buf.writeString(this.rightEye);
    }

    public void handle(IPayloadContext context) {
        context.enqueueWork(() -> {
            ServerPlayerEntity player = (ServerPlayerEntity) context.player();
            ServerWorld world = player.getServerWorld();
            net.minecraft.entity.Entity entity = world.getEntity(dragonId);
            if (!(entity instanceof com.iafenvoy.iceandfire.entity.DragonBaseEntity dragon)) return;
            if (!com.morecolordragon.mechanics.DragonVariantConfig.isValidColor(abdomen)
                    || !com.morecolordragon.mechanics.DragonVariantConfig.isValidColor(back)
                    || !com.morecolordragon.mechanics.DragonVariantConfig.isValidColor(sides)
                    || !com.morecolordragon.mechanics.DragonVariantConfig.isValidEyeColor(leftEye)
                    || !com.morecolordragon.mechanics.DragonVariantConfig.isValidEyeColor(rightEye)) {
                return;
            }
            
            // Validate distance
            if (player.squaredDistanceTo(dragon) > 64) return;
            
            net.minecraft.item.ItemStack mainHand = player.getStackInHand(Hand.MAIN_HAND);
            net.minecraft.item.ItemStack offHand = player.getStackInHand(Hand.OFF_HAND);
            net.minecraft.item.ItemStack paintGun = null;
            
            if (mainHand.getItem() == com.morecolordragon.item.ModItems.PAINT_GUN.get()) paintGun = mainHand;
            else if (offHand.getItem() == com.morecolordragon.item.ModItems.PAINT_GUN.get()) paintGun = offHand;
            
            if (paintGun == null) return; // Player must be holding the gun
            
            com.morecolordragon.mechanics.DragonColorState state = com.morecolordragon.mechanics.DragonColorState.get(world.getServer());
            com.morecolordragon.mechanics.DragonColorState.ColorData data = state.getOrCreate(dragonId);
            
            if (wash) {
                // Find water bucket
                int waterBucketSlot = -1;
                for (int i = 0; i < player.getInventory().main.size(); i++) {
                    if (player.getInventory().main.get(i).getItem() == net.minecraft.item.Items.WATER_BUCKET) {
                        waterBucketSlot = i;
                        break;
                    }
                }
                
                if (waterBucketSlot != -1) {
                    // Consume water bucket, give empty bucket
                    player.getInventory().main.get(waterBucketSlot).decrement(1);
                    if (!player.getInventory().insertStack(new net.minecraft.item.ItemStack(net.minecraft.item.Items.BUCKET))) {
                        player.dropItem(new net.minecraft.item.ItemStack(net.minecraft.item.Items.BUCKET), false);
                    }
                    
                    // Revert to genetic colors
                    String type = "firedragon";
                    if (dragon instanceof com.iafenvoy.iceandfire.entity.IceDragonEntity) type = "icedragon";
                    else if (dragon instanceof com.iafenvoy.iceandfire.entity.LightningDragonEntity) type = "lightningdragon";
                    
                    data.restoreGeneticColors(type);
                    state.markDirty();
                    com.morecolordragon.mechanics.DragonColorManager.syncToTrackers(dragon);
                    
                    world.playSound(null, dragon.getBlockPos(), SoundEvents.ENTITY_GENERIC_SPLASH, SoundCategory.PLAYERS, 1.0f, 1.0f);
                }
            } else {
                // Check ammo
                int ammo = paintGun.getOrDefault(com.morecolordragon.item.ModDataComponents.PAINT_AMMO.get(), 0);
                if (ammo > 0) {
                    paintGun.set(com.morecolordragon.item.ModDataComponents.PAINT_AMMO.get(), ammo - 1);
                    
                    // Apply paint
                    data.setPaintedColor(abdomen, back, sides, leftEye, rightEye);
                    state.markDirty();
                    com.morecolordragon.mechanics.DragonColorManager.syncToTrackers(dragon);
                    
                    world.playSound(null, dragon.getBlockPos(), SoundEvents.ITEM_DYE_USE, SoundCategory.PLAYERS, 1.0f, 1.0f);
                    
                    // If ammo depleted, return glass bottle
                    if (ammo - 1 == 0) {
                        if (!player.getInventory().insertStack(new net.minecraft.item.ItemStack(net.minecraft.item.Items.GLASS_BOTTLE))) {
                            player.dropItem(new net.minecraft.item.ItemStack(net.minecraft.item.Items.GLASS_BOTTLE), false);
                        }
                    }
                }
            }
        });
    }

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
