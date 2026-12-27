package com.banzaicraft.anchor.item;

import com.banzaicraft.anchor.network.OpenAnchorWheelPayload;
import com.banzaicraft.anchor.network.WheelEntry;
import com.banzaicraft.anchor.util.AnchorWheel;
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
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;

/**
 * Свиток якорей: открывает колесо активных якорей. Не расходуется, кулдаун ставится после телепорта.
 */
public class AnchorWheelScrollItem extends Item {

    public static final int COOLDOWN_TICKS = 30 * 20;

    public AnchorWheelScrollItem(Properties properties) {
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

        List<WheelEntry> entries = AnchorWheel.collect(serverPlayer);
        if (entries.isEmpty()) {
            serverPlayer.displayClientMessage(
                    Component.translatable("message.banzaicraftanchor.no_anchors").withStyle(ChatFormatting.RED), true);
            return InteractionResultHolder.fail(stack);
        }

        PacketDistributor.sendToPlayer(serverPlayer, new OpenAnchorWheelPayload(entries));
        return InteractionResultHolder.success(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.banzaicraftanchor.anchor_wheel_scroll.tooltip")
                .withStyle(ChatFormatting.GRAY));
    }
}