package com.banzaicraft.anchor.registry;

import com.banzaicraft.anchor.BanzaiCraftAnchorMod;
import com.banzaicraft.anchor.block.PersonalAnchorBlock;
import com.banzaicraft.anchor.block.PersonalAnchorBlockEntity;
import com.banzaicraft.anchor.block.ShipAnchorBlock;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlocks {

    private ModBlocks() {
    }

    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(BanzaiCraftAnchorMod.MODID);

    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, BanzaiCraftAnchorMod.MODID);

    public static final DeferredBlock<ShipAnchorBlock> SHIP_ANCHOR = BLOCKS.register(
            "ship_anchor",
            () -> new ShipAnchorBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(3.5F)
                    .sound(SoundType.METAL)
                    .lightLevel(state -> 7))
    );

    public static final DeferredBlock<PersonalAnchorBlock> PERSONAL_ANCHOR = BLOCKS.register(
            "personal_anchor",
            () -> new PersonalAnchorBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(3.5F)
                    .sound(SoundType.METAL)
                    .lightLevel(state -> 7))
    );

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PersonalAnchorBlockEntity>> PERSONAL_ANCHOR_BE =
            BLOCK_ENTITIES.register("personal_anchor",
                    () -> BlockEntityType.Builder.of(PersonalAnchorBlockEntity::new, PERSONAL_ANCHOR.get()).build(null));
}
