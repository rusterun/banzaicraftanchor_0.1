package com.banzaicraft.anchor.item;

import com.banzaicraft.anchor.util.ShipTeleport;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * Свиток возврата на корабль. Не расходуется, но имеет задержку.
 */
public class ReturnScrollItem extends Item {

    /** Задержка между использованиями, в тиках (30 секунд). */
    public static final int COOLDOWN_TICKS = 30 * 20;

    public ReturnScrollItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (level.isClientSide) {
            return InteractionResultHolder.success(stack);
        }
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return InteractionResultHolder.pass(stack);
        }

        if (!ShipTeleport.teleportToAnchor(serverPlayer)) {
            serverPlayer.displayClientMessage(
                    Component.translatable("message.banzaicraftanchor.no_anchor").withStyle(ChatFormatting.RED),
                    true);
            return InteractionResultHolder.fail(stack);
        }

        serverPlayer.displayClientMessage(
                Component.translatable("message.banzaicraftanchor.teleported").withStyle(ChatFormatting.AQUA),
                true);
        serverPlayer.getCooldowns().addCooldown(this, COOLDOWN_TICKS);
        return InteractionResultHolder.success(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.banzaicraftanchor.return_scroll.tooltip")
                .withStyle(ChatFormatting.GRAY));
    }
}
