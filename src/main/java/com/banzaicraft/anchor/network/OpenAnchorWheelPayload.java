package com.banzaicraft.anchor.network;

import com.banzaicraft.anchor.BanzaiCraftAnchorMod;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.ArrayList;
import java.util.List;

/** S2C: открыть колесо якорей со списком активных якорей. */
public record OpenAnchorWheelPayload(List<WheelEntry> entries) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<OpenAnchorWheelPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(BanzaiCraftAnchorMod.MODID, "open_anchor_wheel"));

    public static final StreamCodec<FriendlyByteBuf, OpenAnchorWheelPayload> STREAM_CODEC = StreamCodec.of(
            (buf, payload) -> {
                buf.writeVarInt(payload.entries().size());
                for (WheelEntry entry : payload.entries()) {
                    buf.writeUUID(entry.owner());
                    buf.writeUtf(entry.name());
                }
            },
            buf -> {
                int size = buf.readVarInt();
                List<WheelEntry> list = new ArrayList<>(size);
                for (int i = 0; i < size; i++) {
                    list.add(new WheelEntry(buf.readUUID(), buf.readUtf()));
                }
                return new OpenAnchorWheelPayload(list);
            }
    );

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(OpenAnchorWheelPayload payload, IPayloadContext context) {
        // Выполняется только на клиенте.
        context.enqueueWork(() -> com.banzaicraft.anchor.client.AnchorWheelScreen.open(payload.entries()));
    }
}