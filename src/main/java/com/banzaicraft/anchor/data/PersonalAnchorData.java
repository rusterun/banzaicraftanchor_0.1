package com.banzaicraft.anchor.data;

import com.banzaicraft.anchor.BanzaiCraftAnchorMod;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import org.jetbrains.annotations.Nullable;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Серверные данные об активных персональных якорях (один активный якорь на игрока).
 * Хранятся в overworld, поэтому доступны из любого измерения.
 */
public class PersonalAnchorData extends SavedData {

    private static final String DATA_ID = BanzaiCraftAnchorMod.MODID + "_personal_anchors";
    private static final String TAG_LIST = "Anchors";
    private static final String TAG_OWNER = "Owner";
    private static final String TAG_OWNER_NAME = "OwnerName";
    private static final String TAG_DIMENSION = "Dimension";
    private static final String TAG_POSITION = "Position";
    private static final String TAG_TRACKING_POINT = "TrackingPoint";

    public record Entry(ResourceKey<Level> dimension, BlockPos position, String ownerName, @Nullable UUID trackingPoint) {
    }

    private final Map<UUID, Entry> anchors = new LinkedHashMap<>();

    public PersonalAnchorData() {
    }

    public static PersonalAnchorData get(ServerLevel level) {
        ServerLevel overworld = level.getServer().overworld();
        return overworld.getDataStorage().computeIfAbsent(
                new SavedData.Factory<>(PersonalAnchorData::new, PersonalAnchorData::load, null),
                DATA_ID
        );
    }

    private static PersonalAnchorData load(CompoundTag tag, HolderLookup.Provider registries) {
        PersonalAnchorData data = new PersonalAnchorData();
        ListTag list = tag.getList(TAG_LIST, Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag entryTag = list.getCompound(i);
            if (!entryTag.hasUUID(TAG_OWNER)) {
                continue;
            }
            ResourceLocation dimId = ResourceLocation.tryParse(entryTag.getString(TAG_DIMENSION));
            if (dimId == null || !entryTag.contains(TAG_POSITION)) {
                continue;
            }
            UUID trackingPoint = entryTag.hasUUID(TAG_TRACKING_POINT) ? entryTag.getUUID(TAG_TRACKING_POINT) : null;
            data.anchors.put(entryTag.getUUID(TAG_OWNER), new Entry(
                    ResourceKey.create(Registries.DIMENSION, dimId),
                    BlockPos.of(entryTag.getLong(TAG_POSITION)),
                    entryTag.getString(TAG_OWNER_NAME),
                    trackingPoint));
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag list = new ListTag();
        for (Map.Entry<UUID, Entry> me : anchors.entrySet()) {
            Entry entry = me.getValue();
            CompoundTag entryTag = new CompoundTag();
            entryTag.putUUID(TAG_OWNER, me.getKey());
            entryTag.putString(TAG_OWNER_NAME, entry.ownerName());
            entryTag.putString(TAG_DIMENSION, entry.dimension().location().toString());
            entryTag.putLong(TAG_POSITION, entry.position().asLong());
            if (entry.trackingPoint() != null) {
                entryTag.putUUID(TAG_TRACKING_POINT, entry.trackingPoint());
            }
            list.add(entryTag);
        }
        tag.put(TAG_LIST, list);
        return tag;
    }

    @Nullable
    public Entry get(UUID owner) {
        return anchors.get(owner);
    }

    public void set(UUID owner, Entry entry) {
        anchors.put(owner, entry);
        setDirty();
    }

    @Nullable
    public Entry remove(UUID owner) {
        Entry removed = anchors.remove(owner);
        if (removed != null) {
            setDirty();
        }
        return removed;
    }

    /** Удаляет запись, если она указывает на этот блок. Возвращает удалённую запись или null. */
    @Nullable
    public Entry removeIfMatches(ResourceKey<Level> dimension, BlockPos position) {
        Iterator<Map.Entry<UUID, Entry>> it = anchors.entrySet().iterator();
        while (it.hasNext()) {
            Entry entry = it.next().getValue();
            if (entry.dimension().equals(dimension) && entry.position().equals(position)) {
                it.remove();
                setDirty();
                return entry;
            }
        }
        return null;
    }

    public Map<UUID, Entry> all() {
        return anchors;
    }
}