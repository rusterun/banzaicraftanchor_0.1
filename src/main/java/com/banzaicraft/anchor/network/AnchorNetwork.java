package com.banzaicraft.anchor.network;

import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public final class AnchorNetwork {

    private AnchorNetwork() {
    }

    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToClient(OpenAnchorWheelPayload.TYPE, OpenAnchorWheelPayload.STREAM_CODEC, OpenAnchorWheelPayload::handle);
        registrar.playToServer(SelectAnchorPayload.TYPE, SelectAnchorPayload.STREAM_CODEC, SelectAnchorPayload::handle);
    }
}
