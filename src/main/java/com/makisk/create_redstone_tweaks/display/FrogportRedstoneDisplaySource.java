package com.makisk.create_redstone_tweaks.display;

import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.displayLink.source.SingleLineDisplaySource;
import com.simibubi.create.content.redstone.displayLink.target.DisplayTargetStats;
import com.makisk.create_redstone_tweaks.content.IFrogportRedstoneExtension;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.network.chat.MutableComponent;

public class FrogportRedstoneDisplaySource extends SingleLineDisplaySource {

    @Override
    protected MutableComponent provideLine(DisplayLinkContext context, DisplayTargetStats stats) {
        BlockEntity be = context.getSourceBlockEntity();
        if (be instanceof IFrogportRedstoneExtension frogport) {
            return frogport.getRedstoneMode().getTranslatedName().copy();
        }
        return EMPTY_LINE;
    }

    @Override
    protected boolean allowsLabeling(DisplayLinkContext context) {
        return true;
    }
}
