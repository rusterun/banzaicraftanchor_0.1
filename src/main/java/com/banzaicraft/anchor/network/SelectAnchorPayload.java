package com.banzaicraft.anchor.network;

import com.banzaicraft.anchor.BanzaiCraftAnchorMod;
import com.banzaicraft.anchor.item.AnchorWheelScrollItem;
import com.banzaicraft.anchor.registry.ModItems;
import com.banzaicraft.anchor.util.ShipTeleport;
import net.minecraft.ChatFormatting;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.UUID;

/** C2S: игрок выбрал сектор в колесе якорей. */
public record SelectAnchorPayload(UUID owner) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<SelectAnchorPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(BanzaiCraftAnchorMod.MODID, "select_anchor"));

    public static final StreamCodec<FriendlyByteBuf, SelectAnchorPayload> STREAM_CODEC = StreamCodec.of(
            (buf, payload) -> buf.writeUUID(payload.owner()),
            buf -> new SelectAnchorPayload(buf.readUUID())
    );

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SelectAnchorPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) {
                return;
            }
            if (player.getCooldowns().isOnCooldown(ModItems.ANCHOR_WHEEL_SCROLL.get())) {
                return;
            }

            boolean ok = WheelEntry.HUB_ID.equals(payload.owner())
                    ? ShipTeleport.teleportToAnchor(player)
                    : ShipTeleport.teleportToPersonalAnchor(player, payload.owner());

            if (ok) {
                player.displayClientMessage(
                        Component.translatable("message.banzaicraftanchor.teleported").withStyle(ChatFormatting.AQUA), true);
                player.getCooldowns().addCooldown(ModItems.ANCHOR_WHEEL_SCROLL.get(), AnchorWheelScrollItem.COOLDOWN_TICKS);
            } else {
                player.displayClientMessage(
                        Component.translatable("message.banzaicraftanchor.no_anchor").withStyle(ChatFormatting.RED), true);
            }
        });
    }
}
