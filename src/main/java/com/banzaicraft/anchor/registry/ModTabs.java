package com.banzaicraft.anchor.registry;

import com.banzaicraft.anchor.BanzaiCraftAnchorMod;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModTabs {

    private ModTabs() {
    }

    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(BuiltInRegistries.CREATIVE_MODE_TAB.key(), BanzaiCraftAnchorMod.MODID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAIN = TABS.register("main",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.banzaicraftanchor"))
                    .icon(() -> new ItemStack(ModItems.RETURN_SCROLL.get()))
                    .displayItems((parameters, output) -> {
                        output.accept(ModItems.SHIP_ANCHOR.get());
                        output.accept(ModItems.RETURN_SCROLL.get());
                        output.accept(ModItems.PERSONAL_ANCHOR.get());
                        output.accept(ModItems.ANCHOR_WHEEL_SCROLL.get());
                    })
                    .build());
}
