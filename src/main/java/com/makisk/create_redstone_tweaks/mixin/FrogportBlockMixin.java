package com.makisk.create_redstone_tweaks.mixin;

import com.simibubi.create.content.logistics.packagePort.frogport.FrogportBlock;
import com.simibubi.create.content.logistics.packagePort.frogport.FrogportBlockEntity;
import com.makisk.create_redstone_tweaks.content.IFrogportRedstoneExtension;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(FrogportBlock.class)
public abstract class FrogportBlockMixin extends Block {

    public FrogportBlockMixin(Properties properties) {
        super(properties);
    }

    @Override
    public void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock, BlockPos neighborPos, boolean movedByPiston) {
        super.neighborChanged(state, level, pos, neighborBlock, neighborPos, movedByPiston);
        if (level.isClientSide) return;
        
        BlockEntity be = level.getBlockEntity(pos);
        if (be instanceof FrogportBlockEntity frogport) {
            boolean powered = level.hasNeighborSignal(pos);
            IFrogportRedstoneExtension ext = (IFrogportRedstoneExtension) frogport;
            if (ext.isPowered() != powered) {
                ext.setPowered(powered);
                frogport.filterChanged();
            }
        }
    }
}
