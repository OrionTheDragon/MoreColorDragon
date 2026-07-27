package com.morecolordragon.command;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class ModCommands {

    public static final Set<UUID> DEBUG_PLAYERS = new HashSet<>();

    public static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
        dispatcher.register(CommandManager.literal("morecolordragon")
                .requires(source -> source.hasPermissionLevel(2)) // Requires OP / Creative
                .then(CommandManager.literal("debug_breeding")
                        .executes(context -> {
                            ServerCommandSource source = context.getSource();
                            if (source.getPlayer() != null) {
                                UUID playerId = source.getPlayer().getUuid();
                                if (DEBUG_PLAYERS.contains(playerId)) {
                                    DEBUG_PLAYERS.remove(playerId);
                                    source.sendFeedback(() -> Text.translatable("morecolordragon.command.debug.disabled"), false);
                                } else {
                                    DEBUG_PLAYERS.add(playerId);
                                    source.sendFeedback(() -> Text.translatable("morecolordragon.command.debug.enabled"), false);
                                }
                            }
                            return 1;
                        })));
    }
}
