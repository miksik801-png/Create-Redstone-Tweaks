package com.makisk.create_redstone_tweaks.network;

import com.simibubi.create.content.logistics.packagePort.frogport.FrogportBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import com.makisk.create_redstone_tweaks.content.RedstoneMode;
import com.makisk.create_redstone_tweaks.content.IFrogportRedstoneExtension;

public record FrogportRedstonePacket(BlockPos pos, RedstoneMode mode) implements CustomPacketPayload {
    public static final Type<FrogportRedstonePacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("create_redstone_tweaks", "frogport_redstone"));

    public static final StreamCodec<FriendlyByteBuf, FrogportRedstonePacket> STREAM_CODEC = StreamCodec.ofMember(
        FrogportRedstonePacket::write,
        FrogportRedstonePacket::new
    );

    public FrogportRedstonePacket(FriendlyByteBuf buffer) {
        this(buffer.readBlockPos(), buffer.readEnum(RedstoneMode.class));
    }

    public void write(FriendlyByteBuf buffer) {
        buffer.writeBlockPos(pos);
        buffer.writeEnum(mode);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public void handle(IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                Level level = player.level();
                if (level == null || !level.isLoaded(pos)) return;
                
                BlockEntity be = level.getBlockEntity(pos);
                if (be instanceof FrogportBlockEntity frogport) {
                    ((IFrogportRedstoneExtension) frogport).setRedstoneMode(mode);
                    frogport.filterChanged();
                    frogport.setChanged();
                    level.sendBlockUpdated(pos, frogport.getBlockState(), frogport.getBlockState(), 3);
                }
            }
        });
    }
}
