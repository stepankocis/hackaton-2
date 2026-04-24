package com.example.modid.client.modules;

import net.minecraft.client.Minecraft;
import net.minecraft.util.text.TextComponentString;
import org.lwjgl.input.Keyboard;

import java.util.ArrayList;
import java.util.List;

/**
 * Centralized registry of all cheat modules with their keybindings.
 * The ClickGUI reads and writes to this registry.
 */
public class ModuleManager {

    public static final List<ModuleEntry> MODULES = new ArrayList<>();

    public static class ModuleEntry {
        public final String name;
        public final String description;
        public int keyCode;
        
        public ModuleEntry(String name, String description, int keyCode) {
            this.name = name;
            this.description = description;
            this.keyCode = keyCode;
        }

        public boolean isEnabled() {
            switch (name) {
                case "Fly": return Fly.isEnabled;
                case "ESP": return ESP.isEnabled;
                case "Reach": return Reach.isEnabled;
                case "XRay": return XRay.isEnabled;
                case "KillAura": return KillAura.isEnabled;
                case "Criticals": return Criticals.isEnabled;
                case "AntiKB": return AntiKnockback.isEnabled;
                case "NoFall": return NoFall.isEnabled;
                case "Fullbright": return Fullbright.isEnabled;
            }
            return false;
        }

        public void toggle() {
            Minecraft mc = Minecraft.getMinecraft();
            if (mc.player == null) return;
            switch (name) {
                case "Fly":
                    Fly.onToggle();
                    mc.player.sendMessage(new TextComponentString("Fly: " + (Fly.isEnabled ? "ON" : "OFF")));
                    break;
                case "ESP":
                    ESP.isEnabled = !ESP.isEnabled;
                    mc.player.sendMessage(new TextComponentString("ESP: " + (ESP.isEnabled ? "ON" : "OFF")));
                    break;
                case "Reach":
                    Reach.isEnabled = !Reach.isEnabled;
                    mc.player.sendMessage(new TextComponentString("Reach: " + (Reach.isEnabled ? "ON" : "OFF")));
                    break;
                case "XRay":
                    XRay.isEnabled = !XRay.isEnabled;
                    mc.player.sendMessage(new TextComponentString("XRay: " + (XRay.isEnabled ? "ON" : "OFF")));
                    break;
                case "KillAura":
                    KillAura.isEnabled = !KillAura.isEnabled;
                    mc.player.sendMessage(new TextComponentString("KillAura: " + (KillAura.isEnabled ? "ON" : "OFF")));
                    break;
                case "Criticals":
                    Criticals.isEnabled = !Criticals.isEnabled;
                    mc.player.sendMessage(new TextComponentString("Criticals: " + (Criticals.isEnabled ? "ON" : "OFF")));
                    break;
                case "AntiKB":
                    AntiKnockback.isEnabled = !AntiKnockback.isEnabled;
                    mc.player.sendMessage(new TextComponentString("AntiKB: " + (AntiKnockback.isEnabled ? "ON" : "OFF")));
                    break;
                case "NoFall":
                    NoFall.isEnabled = !NoFall.isEnabled;
                    mc.player.sendMessage(new TextComponentString("NoFall: " + (NoFall.isEnabled ? "ON" : "OFF")));
                    break;
                case "Fullbright":
                    Fullbright.isEnabled = !Fullbright.isEnabled;
                    mc.player.sendMessage(new TextComponentString("Fullbright: " + (Fullbright.isEnabled ? "ON" : "OFF")));
                    break;
            }
        }

        public String getKeyName() {
            if (keyCode == 0) return "NONE";
            return Keyboard.getKeyName(keyCode);
        }
    }

    static {
        MODULES.add(new ModuleEntry("Fly",       "Toggle creative flight",      Keyboard.KEY_F));
        MODULES.add(new ModuleEntry("ESP",       "See entities through walls",  Keyboard.KEY_V));
        MODULES.add(new ModuleEntry("Reach",     "Extended interaction range",  Keyboard.KEY_R));
        MODULES.add(new ModuleEntry("XRay",      "Highlight ores underground",  Keyboard.KEY_X));
        MODULES.add(new ModuleEntry("KillAura",  "Auto-attack nearby hostiles", Keyboard.KEY_K));
        MODULES.add(new ModuleEntry("Criticals", "Spoof critical hits",         Keyboard.KEY_C));
        MODULES.add(new ModuleEntry("AntiKB",    "Cancel knockback",            Keyboard.KEY_B));
        MODULES.add(new ModuleEntry("NoFall",    "No fall damage",              Keyboard.KEY_N));
        MODULES.add(new ModuleEntry("Fullbright", "Maximum brightness in darkness", Keyboard.KEY_G));
    }

    /**
     * Called from ClientEventHandler on every key input event.
     * Checks all module keybinds against the currently pressed key.
     */
    public static void onKeyPressed(int keyCode) {
        for (ModuleEntry entry : MODULES) {
            if (entry.keyCode != 0 && entry.keyCode == keyCode) {
                entry.toggle();
            }
        }
    }
}
