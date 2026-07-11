package com.makisk.create_redstone_tweaks.gui;

import com.mojang.blaze3d.systems.RenderSystem;
import net.createmod.catnip.gui.widget.AbstractSimiWidget;
import net.createmod.catnip.theme.Color;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.chat.Component;
import java.util.List;

import com.simibubi.create.content.logistics.packagePort.frogport.FrogportBlockEntity;
import com.makisk.create_redstone_tweaks.content.IFrogportRedstoneExtension;
import com.makisk.create_redstone_tweaks.content.RedstoneMode;

public class RedstoneModeButton extends AbstractSimiWidget {

    private FrogportBlockEntity frogport;
    private RedstoneMode currentMode;
    private boolean isHoldingClick = false;

    public RedstoneModeButton(int x, int y, FrogportBlockEntity frogport) {
        super(x, y, 18, 18);
        this.frogport = frogport;
        this.currentMode = ((IFrogportRedstoneExtension) frogport).getRedstoneMode();
    }

    public RedstoneMode getCurrentMode() {
        return this.currentMode;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (this.active && this.visible) {
            boolean isHovered = mouseX >= getX() && mouseY >= getY() && mouseX < getX() + width && mouseY < getY() + height;
            if (isHovered && button == 0) {
                this.playDownSound(net.minecraft.client.Minecraft.getInstance().getSoundManager());
                this.onClick(mouseX, mouseY); // Trigger action instantly
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public void onClick(double pMouseX, double pMouseY) {
        int nextOrdinal = (this.currentMode.ordinal() + 1) % RedstoneMode.values().length;
        this.currentMode = RedstoneMode.values()[nextOrdinal];
        
        net.neoforged.neoforge.network.PacketDistributor.sendToServer(
            new com.makisk.create_redstone_tweaks.network.FrogportRedstonePacket(frogport.getBlockPos(), this.currentMode)
        );
    }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
        boolean isHovered = mouseX >= getX() && mouseY >= getY() && mouseX < getX() + width && mouseY < getY() + height;
        boolean pressed = isHovered && com.simibubi.create.AllKeys.isMouseButtonDown(0);
        
        String state;
        if (pressed) {
            state = "pressed";
        } else if (isHovered) {
            state = "hover";
        } else {
            state = "idle";
        }

        String modeName = switch (currentMode) {
            case DEFAULT -> "default";
            case DISABLED_ON_SIGNAL -> "disabled";
            case NO_RECEIVE_ON_SIGNAL -> "no_receive";
            case NO_SEND_ON_SIGNAL -> "no_send";
        };

        ResourceLocation texture = ResourceLocation.fromNamespaceAndPath("create_redstone_tweaks", 
                "textures/gui/redstone_modes/" + modeName + "_" + state + ".png");

        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        graphics.blit(texture, getX(), getY(), 0, 0, 18, 18, 18, 18);
    }

    @Override
    public List<Component> getToolTip() {
        Color highlightColor = new Color(0xFFC074); 
        
        Component title = Component.translatable("gui.create_redstone_tweaks.title").withStyle(net.minecraft.ChatFormatting.WHITE);
        Component modeLine = currentMode.getTranslatedName().copy().withStyle(style -> style.withColor(highlightColor.getRGB()));
        
        String descKey = switch (currentMode) {
            case DEFAULT -> "gui.create_redstone_tweaks.desc.default";
            case DISABLED_ON_SIGNAL -> "gui.create_redstone_tweaks.desc.disabled";
            case NO_RECEIVE_ON_SIGNAL -> "gui.create_redstone_tweaks.desc.no_receive";
            case NO_SEND_ON_SIGNAL -> "gui.create_redstone_tweaks.desc.no_send";
        };
        Component desc = Component.translatable(descKey).withStyle(net.minecraft.ChatFormatting.GRAY);
        Component action = Component.translatable("gui.create_redstone_tweaks.action").withStyle(net.minecraft.ChatFormatting.DARK_GRAY, net.minecraft.ChatFormatting.ITALIC);

        return List.of(title, modeLine, desc, action);
    }
}
