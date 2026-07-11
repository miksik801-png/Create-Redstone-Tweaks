package com.makisk.create_redstone_tweaks.client;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.minecraft.client.gui.screens.Screen;

import com.simibubi.create.content.logistics.packagePort.PackagePortScreen;
import com.simibubi.create.content.logistics.packagePort.frogport.FrogportBlockEntity;

import com.makisk.create_redstone_tweaks.gui.RedstoneModeButton;
import com.makisk.create_redstone_tweaks.content.RedstoneMode;
import com.makisk.create_redstone_tweaks.content.IFrogportRedstoneExtension;
import com.makisk.create_redstone_tweaks.network.FrogportRedstonePacket;

@EventBusSubscriber(modid = "create_redstone_tweaks", value = Dist.CLIENT)
public class CreateRedstoneTweaksClient {

    @SubscribeEvent
    public static void onScreenInit(ScreenEvent.Init.Post event) {
        Screen screen = event.getScreen();
        if (screen instanceof PackagePortScreen ppScreen) {
            if (ppScreen.getMenu().contentHolder instanceof FrogportBlockEntity frogport) {
                RedstoneMode initialMode = ((IFrogportRedstoneExtension) frogport).getRedstoneMode();
                
                int targetX = ppScreen.getGuiLeft() + 89; // 37 + 18 + 18 + 16
                int targetY = ppScreen.getGuiTop() + 82 - 24; // Default fallback
                
                // Try to find the existing button to align perfectly
                for (net.minecraft.client.gui.components.events.GuiEventListener listener : ppScreen.children()) {
                    if (listener instanceof net.minecraft.client.gui.components.AbstractWidget widget) {
                        // The acceptPackages button is at x + 37, dontAcceptPackages is at x + 55
                        // They have width 18. We can identify them by their position or class.
                        // We just grab the Y of any IconButton that is around Y ~ guiTop + 58
                        if (widget.getClass().getSimpleName().equals("IconButton")) {
                            if (widget.getY() > ppScreen.getGuiTop() && widget.getY() < ppScreen.getGuiTop() + 100) {
                                targetY = widget.getY();
                                // We can also base X off of the dontAcceptPackages button (which is at +55)
                                if (widget.getX() == ppScreen.getGuiLeft() + 55) {
                                    targetX = widget.getX() + 34; // 18 (width) + 16 (offset)
                                }
                            }
                        }
                    }
                }
                
                RedstoneModeButton button = new RedstoneModeButton(targetX, targetY, frogport);
                event.addListener(button);
            }
        }
    }

    @SubscribeEvent
    public static void onScreenRender(ScreenEvent.Render.Pre event) {
        if (event.getScreen() instanceof PackagePortScreen ppScreen) {
            if (ppScreen.getMenu().contentHolder instanceof FrogportBlockEntity frogport) {
                for (net.minecraft.client.gui.components.events.GuiEventListener listener : ppScreen.children()) {
                    if (listener instanceof RedstoneModeButton button) {
                        button.visible = frogport.target != null;
                    }
                }
            }
        }
    }
}
