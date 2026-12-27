package com.banzaicraft.anchor.command;

import com.banzaicraft.anchor.data.HubAnchorData;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;

/**
 * Отладочная команда: /bcanchor info | clear
 */
public final class AnchorCommand {

    private AnchorCommand() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("bcanchor")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("info").executes(ctx -> info(ctx.getSource())))
                .then(Commands.literal("clear").executes(ctx -> clear(ctx.getSource())))
        );
    }

    private static int info(CommandSourceStack source) {
        ServerLevel level = source.getLevel();
        HubAnchorData data = HubAnchorData.get(level);
        ResourceKey<Level> dim = data.dimension();
        BlockPos pos = data.position();
        if (dim == null || pos == null) {
            source.sendSuccess(() -> Component.translatable("message.banzaicraftanchor.cmd.no_anchor")
                    .withStyle(ChatFormatting.YELLOW), false);
            return 0;
        }
        source.sendSuccess(() -> Component.translatable("message.banzaicraftanchor.cmd.info",
                dim.location().toString(), pos.getX(), pos.getY(), pos.getZ()), false);
        return 1;
    }

    private static int clear(CommandSourceStack source) {
        HubAnchorData.get(source.getLevel()).clear();
        source.sendSuccess(() -> Component.translatable("message.banzaicraftanchor.cmd.cleared")
                .withStyle(ChatFormatting.YELLOW), false);
        return 1;
    }
}
