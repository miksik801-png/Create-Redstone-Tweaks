package com.makisk.create_redstone_tweaks.content;

public interface IFrogportRedstoneExtension {
    RedstoneMode getRedstoneMode();
    void setRedstoneMode(RedstoneMode mode);
    boolean isPowered();
    void setPowered(boolean powered);
}
