package com.quickcastpvp.input;

import com.mojang.blaze3d.platform.InputConstants;
import com.quickcastpvp.config.QuickCastConfigScreen;
import com.quickcastpvp.logic.QuickCastAction;
import com.quickcastpvp.logic.QuickCastEngine;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;

public class QuickCastKeybinds {
    public static final String CATEGORY = "key.categories.quickcastpvp";

    public static KeyMapping keyPearl;
    public static KeyMapping keyWindCharge;
    public static KeyMapping keyEndCrystal;
    public static KeyMapping keyOpenConfig;

    // Track previous isDown states to detect key release edges
    private static boolean wasPearlDown = false;
    private static boolean wasWindChargeDown = false;
    private static boolean wasEndCrystalDown = false;

    public static void register(QuickCastEngine engine) {
        // 1. Quick Ender Pearl: Mouse Middle Click by default
        keyPearl = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.quickcastpvp.pearl",
                InputConstants.Type.MOUSE,
                InputConstants.MOUSE_BUTTON_MIDDLE,
                CATEGORY
        ));

        // 2. Quick Wind Charge: Unbound by default
        keyWindCharge = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.quickcastpvp.wind_charge",
                InputConstants.Type.KEYSYM,
                InputConstants.UNKNOWN.getValue(),
                CATEGORY
        ));

        // 3. Quick End Crystal: Unbound by default
        keyEndCrystal = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.quickcastpvp.end_crystal",
                InputConstants.Type.KEYSYM,
                InputConstants.UNKNOWN.getValue(),
                CATEGORY
        ));

        // Fallback keybinding to open config screen if Mod Menu is absent
        keyOpenConfig = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.quickcastpvp.open_config",
                InputConstants.Type.KEYSYM,
                InputConstants.UNKNOWN.getValue(),
                CATEGORY
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            // Process Ender Pearl
            processKey(client, engine, QuickCastAction.PEARL, keyPearl, wasPearlDown, isDown -> wasPearlDown = isDown);

            // Process Wind Charge
            processKey(client, engine, QuickCastAction.WIND_CHARGE, keyWindCharge, wasWindChargeDown, isDown -> wasWindChargeDown = isDown);

            // Process End Crystal
            processKey(client, engine, QuickCastAction.END_CRYSTAL, keyEndCrystal, wasEndCrystalDown, isDown -> wasEndCrystalDown = isDown);

            // Config keybind
            while (keyOpenConfig != null && keyOpenConfig.consumeClick()) {
                client.setScreen(QuickCastConfigScreen.create(client.screen));
            }

            // Drive tick transitions (such as slot restore and hold timeout)
            engine.onClientTick(client);
        });
    }

    private static void processKey(
            Minecraft client,
            QuickCastEngine engine,
            QuickCastAction action,
            KeyMapping key,
            boolean wasDown,
            java.util.function.Consumer<Boolean> setWasDown
    ) {
        if (key == null) return;

        boolean isDown = key.isDown();

        // Key-down edge (consumeClick is true on initial press)
        while (key.consumeClick()) {
            KeyConflictDetector.checkOneTimePressNotice(client, action, key);
            engine.onKeyDown(client, action);
        }

        // Key-up edge (was down, now released)
        if (wasDown && !isDown) {
            engine.onKeyUp(client, action);
        }

        setWasDown.accept(isDown);
    }
}
