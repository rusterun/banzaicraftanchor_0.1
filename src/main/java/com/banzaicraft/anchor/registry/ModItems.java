package com.banzaicraft.anchor.registry;

import com.banzaicraft.anchor.BanzaiCraftAnchorMod;
import com.banzaicraft.anchor.item.AnchorWheelScrollItem;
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

    public static final DeferredItem<BlockItem> PERSONAL_ANCHOR =
            ITEMS.registerSimpleBlockItem("personal_anchor", ModBlocks.PERSONAL_ANCHOR);

    public static final DeferredItem<AnchorWheelScrollItem> ANCHOR_WHEEL_SCROLL = ITEMS.register(
            "anchor_wheel_scroll",
            () -> new AnchorWheelScrollItem(new Item.Properties().stacksTo(1))
    );
}