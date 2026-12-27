package com.banzaicraft.anchor.data;

import com.banzaicraft.anchor.BanzaiCraftAnchorMod;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import org.jetbrains.annotations.Nullable;

/**
 * Серверные данные о текущем Якоре корабля (один на мир).
 * Хранятся в overworld, поэтому доступно из любого измерения.
 */
public class HubAnchorData extends SavedData {

    private static final String DATA_ID = BanzaiCraftAnchorMod.MODID + "_hub_anchor";
    private static final String TAG_DIMENSION = "Dimension";
    private static final String TAG_POSITION = "Position";

    @Nullable
    private ResourceKey<Level> dimension;
    @Nullable
    private BlockPos position;

    public HubAnchorData() {
    }

    public static HubAnchorData get(ServerLevel level) {
        ServerLevel overworld = level.getServer().overworld();
        return overworld.getDataStorage().computeIfAbsent(
                new SavedData.Factory<>(HubAnchorData::new, HubAnchorData::load, null),
                DATA_ID
        );
    }

    private static HubAnchorData load(CompoundTag tag, HolderLookup.Provider registries) {
        HubAnchorData data = new HubAnchorData();
        ResourceLocation dimId = ResourceLocation.tryParse(tag.getString(TAG_DIMENSION));
        if (dimId != null && tag.contains(TAG_POSITION)) {
            data.dimension = ResourceKey.create(Registries.DIMENSION, dimId);
            data.position = BlockPos.of(tag.getLong(TAG_POSITION));
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        if (dimension != null && position != null) {
            tag.putString(TAG_DIMENSION, dimension.location().toString());
            tag.putLong(TAG_POSITION, position.asLong());
        }
        return tag;
    }

    public boolean hasAnchor() {
        return dimension != null && position != null;
    }

    @Nullable
    public ResourceKey<Level> dimension() {
        return dimension;
    }

    @Nullable
    public BlockPos position() {
        return position;
    }

    public void setAnchor(ResourceKey<Level> dimension, BlockPos position) {
        this.dimension = dimension;
        this.position = position.immutable();
        setDirty();
    }

    /** Сбрасывает якорь, если сломали именно его. */
    public void clearIfMatches(ResourceKey<Level> dimension, BlockPos position) {
        if (hasAnchor() && this.dimension.equals(dimension) && this.position.equals(position)) {
            clear();
        }
    }

    public void clear() {
        this.dimension = null;
        this.position = null;
        setDirty();
    }
}
