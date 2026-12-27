package com.banzaicraft.anchor;

import com.banzaicraft.anchor.event.AnchorEvents;
import com.banzaicraft.anchor.registry.ModBlocks;
import com.banzaicraft.anchor.registry.ModItems;
import com.banzaicraft.anchor.registry.ModTabs;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(BanzaiCraftAnchorMod.MODID)
public final class BanzaiCraftAnchorMod {

    public static final String MODID = "banzaicraftanchor";
    public static final Logger LOGGER = LoggerFactory.getLogger("BanzaiCraftAnchor");

    public BanzaiCraftAnchorMod(IEventBus modEventBus, ModContainer modContainer) {
        ModBlocks.BLOCKS.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
        ModTabs.TABS.register(modEventBus);

        NeoForge.EVENT_BUS.addListener(AnchorEvents::onPlayerLoggedIn);
        NeoForge.EVENT_BUS.addListener(AnchorEvents::onRegisterCommands);
        // LOWEST — после PlayerRevive: он отменяет смерть, пока игрок ещё истекает кровью.
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, AnchorEvents::onLivingDeath);
        NeoForge.EVENT_BUS.addListener(AnchorEvents::onPlayerRespawn);
    }
}
