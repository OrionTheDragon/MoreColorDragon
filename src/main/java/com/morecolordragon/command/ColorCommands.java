package com.morecolordragon.command;

import com.morecolordragon.mechanics.DragonColorManager;
import com.morecolordragon.mechanics.DragonColorState;
import com.iafenvoy.iceandfire.entity.DragonBaseEntity;
import com.iafenvoy.iceandfire.entity.FireDragonEntity;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.entity.Entity;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;

public class ColorCommands {

    public static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
        dispatcher.register(
                CommandManager.literal("randomcolor")
                        .requires(source -> source.hasPermissionLevel(2))
                        .executes(ColorCommands::randomizeColor)
        );
        dispatcher.register(
                CommandManager.literal("spawndead")
                        .requires(source -> source.hasPermissionLevel(2))
                        .then(CommandManager.argument("type", com.mojang.brigadier.arguments.StringArgumentType.word())
                                .executes(ColorCommands::spawnDead))
        );
    }

    private static int randomizeColor(CommandContext<ServerCommandSource> context) {
        ServerCommandSource source = context.getSource();
        ServerPlayerEntity player = source.getPlayer();

        if (player == null) {
            source.sendError(Text.translatable("morecolordragon.command.only_players"));
            return 0;
        }

        double reachDistance = 40.0;
        HitResult hit = player.raycast(reachDistance, 1.0F, false);

        Entity target = null;
        if (hit.getType() == HitResult.Type.ENTITY) {
            target = ((EntityHitResult) hit).getEntity();
        } else {
            net.minecraft.util.math.Vec3d cameraPos = player.getCameraPosVec(1.0F);
            net.minecraft.util.math.Vec3d rotation = player.getRotationVec(1.0F);
            net.minecraft.util.math.Vec3d end = cameraPos.add(rotation.x * reachDistance, rotation.y * reachDistance, rotation.z * reachDistance);
            net.minecraft.util.math.Box box = player.getBoundingBox().stretch(rotation.multiply(reachDistance)).expand(2.0D, 2.0D, 2.0D);

            double closestDist = reachDistance * reachDistance;
            for (Entity e : player.getWorld().getOtherEntities(player, box, e -> e instanceof DragonBaseEntity)) {
                net.minecraft.util.math.Box eBox = e.getBoundingBox().expand(e.getTargetingMargin());
                java.util.Optional<net.minecraft.util.math.Vec3d> intercept = eBox.raycast(cameraPos, end);
                if (intercept.isPresent()) {
                    double dist = cameraPos.squaredDistanceTo(intercept.get());
                    if (dist < closestDist) {
                        closestDist = dist;
                        target = e;
                    }
                }
            }
        }

        if (!(target instanceof DragonBaseEntity dragon) || !(dragon instanceof com.iafenvoy.iceandfire.entity.FireDragonEntity || dragon instanceof com.iafenvoy.iceandfire.entity.IceDragonEntity || dragon instanceof com.iafenvoy.iceandfire.entity.LightningDragonEntity)) {
            source.sendError(Text.translatable("morecolordragon.command.randomcolor.no_dragon"));
            return 0;
        }

        // Randomize
        DragonColorManager.randomizeDragonColor(dragon);

        // Fetch colors to report
        DragonColorState.ColorData data = DragonColorState.get(source.getServer()).peek(dragon.getUuid());
        int stage = dragon.getDragonStage();

        String abdomenFile = "none".equals(data.abdomenColor) ? "original" : data.abdomenColor + "_" + stage + ".png";
        String backFile = "none".equals(data.backColor) ? "original" : data.backColor + "_" + stage + ".png";
        String sidesFile = "none".equals(data.sidesColor) ? "original" : data.sidesColor + "_" + stage + ".png";
        String leftEyeFile = "left_" + data.leftEyeColor + "_eyes_" + stage + ".png";
        String rightEyeFile = "right_" + data.rightEyeColor + "_eyes_" + stage + ".png";

        Text msg = Text.translatable("morecolordragon.command.randomcolor.result",
                stage,
                data.abdomenColor, abdomenFile,
                data.backColor, backFile,
                data.sidesColor, sidesFile,
                data.leftEyeColor, leftEyeFile,
                data.rightEyeColor, rightEyeFile);

        source.sendFeedback(() -> msg, true);
        return 1;
    }

    private static int spawnDead(CommandContext<ServerCommandSource> context) {
        ServerCommandSource source = context.getSource();
        String type = com.mojang.brigadier.arguments.StringArgumentType.getString(context, "type");
        net.minecraft.entity.EntityType<?> entityType;

        if ("fire".equalsIgnoreCase(type)) {
            entityType = net.minecraft.registry.Registries.ENTITY_TYPE.get(net.minecraft.util.Identifier.of("iceandfire", "firedragon"));
        } else if ("ice".equalsIgnoreCase(type)) {
            entityType = net.minecraft.registry.Registries.ENTITY_TYPE.get(net.minecraft.util.Identifier.of("iceandfire", "icedragon"));
        } else if ("lightning".equalsIgnoreCase(type)) {
            entityType = net.minecraft.registry.Registries.ENTITY_TYPE.get(net.minecraft.util.Identifier.of("iceandfire", "lightningdragon"));
        } else {
            source.sendError(Text.translatable("morecolordragon.command.spawndead.invalid_type"));
            return 0;
        }

        Entity rawEntity = entityType.create(source.getWorld());
        if (rawEntity instanceof DragonBaseEntity dragon) {
            dragon.setPosition(source.getPosition());
            dragon.setAgeInDays(50);
            dragon.setModelDead(true);
            dragon.setDeathStage(0);
            dragon.setHealth(0.0F);
            source.getWorld().spawnEntity(dragon);
            source.sendFeedback(() -> Text.translatable("morecolordragon.command.spawndead.spawned", type), true);
            return 1;
        }

        source.sendError(Text.translatable("morecolordragon.command.spawndead.failed"));
        return 0;
    }
}
