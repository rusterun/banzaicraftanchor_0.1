package com.banzaicraft.anchor.registry;

import com.banzaicraft.anchor.BanzaiCraftAnchorMod;
import com.banzaicraft.anchor.item.ReturnScrollItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {

    private ModItems() {
    }

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(BanzaiCraftAnchorMod.MODID);

    public static final DeferredItem<BlockItem> SHIP_ANCHOR =
            ITEMS.registerSimpleBlockItem("ship_anchor", ModBlocks.SHIP_ANCHOR);

    public static final DeferredItem<ReturnScrollItem> RETURN_SCROLL = ITEMS.register(
            "return_scroll",
            () -> new ReturnScrollItem(new Item.Properties().stacksTo(1))
    );
}
