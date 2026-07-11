package com.makisk.create_redstone_tweaks.content;

import net.minecraft.network.chat.Component;

public enum RedstoneMode {
    DEFAULT("gui.create_redstone_tweaks.mode.default"),
    DISABLED_ON_SIGNAL("gui.create_redstone_tweaks.mode.disabled"),
    NO_RECEIVE_ON_SIGNAL("gui.create_redstone_tweaks.mode.no_receive"),
    NO_SEND_ON_SIGNAL("gui.create_redstone_tweaks.mode.no_send");

    private final String translationKey;

    RedstoneMode(String translationKey) {
        this.translationKey = translationKey;
    }

    public Component getTranslatedName() {
        return Component.translatable(translationKey);
    }
}
