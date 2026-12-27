package com.banzaicraft.anchor.block;

import com.banzaicraft.anchor.data.PersonalAnchorData;
import com.banzaicraft.anchor.util.ShipTeleport;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.sublevel.tracking_points.SubLevelTrackingPointSavedData;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/**
 * Персональный якорь. Владелец — тот, кто поставил блок.
 * ПКМ пустой рукой на корабле — сделать якорь активным (один активный на игрока).
 */
public class PersonalAnchorBlock extends Block implements EntityBlock {

    public PersonalAnchorBlock(Properties properties) {
        super(properties);
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new PersonalAnchorBlockEntity(pos, state);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (!level.isClientSide && placer instanceof ServerPlayer player
                && level.getBlockEntity(pos) instanceof PersonalAnchorBlockEntity blockEntity) {
            blockEntity.setOwner(player.getUUID(), player.getGameProfile().getName());
        }
    }

    @Override
    public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        if (!(level instanceof ServerLevel serverLevel) || !(player instanceof ServerPlayer serverPlayer)) {
            return InteractionResult.PASS;
        }
        if (!(level.getBlockEntity(pos) instanceof PersonalAnchorBlockEntity blockEntity)) {
            return InteractionResult.PASS;
        }

        UUID owner = blockEntity.owner();
        if (owner == null) {
            serverPlayer.displayClientMessage(
                    Component.translatable("message.banzaicraftanchor.personal.unbound").withStyle(ChatFormatting.RED),
                    true);
            return InteractionResult.CONSUME;
        }
        if (!owner.equals(serverPlayer.getUUID())) {
            serverPlayer.displayClientMessage(
                    Component.translatable("message.banzaicraftanchor.personal.not_owner", blockEntity.ownerName())
                            .withStyle(ChatFormatting.RED),
                    true);
            return InteractionResult.CONSUME;
        }
        if (Sable.HELPER.getContaining(serverLevel, pos) == null) {
            serverPlayer.displayClientMessage(
                    Component.translatable("message.banzaicraftanchor.not_on_ship").withStyle(ChatFormatting.RED),
                    true);
            return InteractionResult.CONSUME;
        }

        PersonalAnchorData data = PersonalAnchorData.get(serverLevel);
        PersonalAnchorData.Entry existing = data.get(owner);
        if (existing != null && existing.dimension().equals(serverLevel.dimension()) && existing.position().equals(pos)) {
            serverPlayer.displayClientMessage(
                    Component.translatable("message.banzaicraftanchor.personal.already_active").withStyle(ChatFormatting.AQUA),
                    true);
            return InteractionResult.CONSUME;
        }

        // У игрока может быть только один активный якорь: старый деактивируем (блок остаётся в мире).
        if (existing != null) {
            data.remove(owner);
            ServerLevel oldLevel = serverLevel.getServer().getLevel(existing.dimension());
            if (oldLevel != null && existing.trackingPoint() != null) {
                SubLevelTrackingPointSavedData.getOrLoad(oldLevel).removeTrackingPoint(existing.trackingPoint());
            }
            serverPlayer.displayClientMessage(
                    Component.translatable("message.banzaicraftanchor.personal.deactivated").withStyle(ChatFormatting.YELLOW),
                    false);
        }

        UUID trackingPoint = ShipTeleport.createTrackingPoint(serverLevel, pos);
        if (trackingPoint == null) {
            serverPlayer.displayClientMessage(
                    Component.translatable("message.banzaicraftanchor.not_on_ship").withStyle(ChatFormatting.RED),
                    true);
            return InteractionResult.CONSUME;
        }

        data.set(owner, new PersonalAnchorData.Entry(
                serverLevel.dimension(), pos.immutable(), blockEntity.ownerName(), trackingPoint));

        serverPlayer.displayClientMessage(
                Component.translatable("message.banzaicraftanchor.personal.activated").withStyle(ChatFormatting.AQUA),
                true);
        return InteractionResult.CONSUME;
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && level instanceof ServerLevel serverLevel) {
            PersonalAnchorData data = PersonalAnchorData.get(serverLevel);
            PersonalAnchorData.Entry removed = data.removeIfMatches(serverLevel.dimension(), pos);
            if (removed != null && removed.trackingPoint() != null) {
                SubLevelTrackingPointSavedData.getOrLoad(serverLevel).removeTrackingPoint(removed.trackingPoint());
            }
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }
}