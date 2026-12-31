package lolous.studio.sunshine_rewrite.client;

import com.mojang.blaze3d.platform.InputConstants;
import lolous.studio.sunshine_rewrite.client.config.SunshineConfig;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

public class Sunshine_rewriteClient implements ClientModInitializer {
    private static KeyMapping keyBinding;
    private static KeyMapping shortcutKeyBinding1;
    private static KeyMapping shortcutKeyBinding2;
    private static KeyMapping shortcutKeyBinding3;
    private static KeyMapping customTimeCycleKeyBinding;
    private static KeyMapping scrollTimeModifierKeyBinding;

    @Override
    public void onInitializeClient() {
        // Load config
        getConfig().load();

        // Setup keybinding
        keyBinding = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "sunshine.keybindings.freezeToggle",
                InputConstants.Type.KEYBOARD,
                InputConstants.KEY_Y,
                KEY_CATEGORY
        ));

        customTimeCycleKeyBinding = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "sunshine.keybindings.customTimeCycle",
                InputConstants.Type.KEYBOARD,
                InputConstants.KEY_M,
                KEY_CATEGORY
        ));

        shortcutKeyBinding1 = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "sunshine.keybindings.shortcut1",
                InputConstants.Type.KEYBOARD,
                InputConstants.KEY_N,
                KEY_CATEGORY
        ));

        shortcutKeyBinding2 = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "sunshine.keybindings.shortcut2",
                InputConstants.Type.KEYBOARD,
                InputConstants.KEY_COMMA,
                KEY_CATEGORY
        ));

        shortcutKeyBinding3 = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "sunshine.keybindings.shortcut3",
                InputConstants.Type.KEYBOARD,
                InputConstants.KEY_SEMICOLON,
                KEY_CATEGORY
        ));

        scrollTimeModifierKeyBinding = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "sunshine.keybindings.scrollTimeModifier",
                InputConstants.Type.KEYBOARD,
                InputConstants.KEY_K,
                KEY_CATEGORY
        ));

        // Listen for keybinding
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (keyBinding.consumeClick()) {
                getConfig().freezeTime = !getConfig().freezeTime;
                getConfig().save();
                if (client.player != null) {
                    if (getConfig().freezeTime) {
                        client.player.sendSystemMessage(Component.translatable("sunshine.chat.frozen"));
                    } else {
                        client.player.sendSystemMessage(Component.translatable("sunshine.chat.unfrozen"));
                    }
                }
            }

            if (shortcutKeyBinding1.consumeClick()) {
                getConfig().freezeTime = true;
                getConfig().customTimeCycle = false;
                getConfig().timeTick = getConfig().shortcut1TimeTick;
                getConfig().save();
            }
            if (shortcutKeyBinding2.consumeClick()) {
                getConfig().freezeTime = true;
                getConfig().customTimeCycle = false;
                getConfig().timeTick = getConfig().shortcut2TimeTick;
                getConfig().save();
            }
            if (shortcutKeyBinding3.consumeClick()) {
                getConfig().freezeTime = true;
                getConfig().customTimeCycle = false;
                getConfig().timeTick = getConfig().shortcut3TimeTick;
                getConfig().save();
            }

            if (customTimeCycleKeyBinding.consumeClick()) {
                getConfig().freezeTime = true;
                getConfig().customTimeCycle = !getConfig().customTimeCycle;
                getConfig().save();
            }

            if (getConfig().customTimeCycle) {
                if (getConfig().timeTick + getConfig().customTimeCycleSpeed >= 24_000) {
                    getConfig().timeTick = 0;
                } else {
                    if (getConfig().timeTick + getConfig().customTimeCycleSpeed < 0 && getConfig().customTimeCycleSpeed < 0) {
                        getConfig().timeTick = 24_000;
                    } else {
                        getConfig().timeTick += getConfig().customTimeCycleSpeed;
                    }
                }

                if (getConfig().freezeTime && client.level != null) {
                    client.level.environmentAttributes().invalidateTickCache();
                }
            }
        });
    }

    public static boolean isScrollTimeModifierPressed(Minecraft client) {
        if (scrollTimeModifierKeyBinding == null) {
            return false;
        }
        InputConstants.Key boundKey = KeyMappingHelper.getBoundKeyOf(scrollTimeModifierKeyBinding);
        if (boundKey.equals(InputConstants.UNKNOWN)) {
            return false;
        }
        if (boundKey.getType() == InputConstants.Type.KEYBOARD) {
            return InputConstants.isKeyDown(client.getWindow(), boundKey.getValue());
        }
        return scrollTimeModifierKeyBinding.isDown();
    }

    public static SunshineConfig getConfig() {
        return SunshineConfig.DEFAULT;
    }
}