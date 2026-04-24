package com.example.modid.client;

import com.example.modid.Tags;
import com.example.modid.client.gui.ClickGUI;
import com.example.modid.client.modules.ModuleManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import net.minecraftforge.fml.relauncher.Side;
import org.lwjgl.input.Keyboard;

@Mod.EventBusSubscriber(value = Side.CLIENT, modid = Tags.MOD_ID)
public class ClientEventHandler {

    // Only the GUI key stays as a Forge KeyBinding (so it shows in Controls menu).
    // All module keybinds are managed dynamically by ModuleManager.
    public static final KeyBinding GUI_KEY = new KeyBinding("ClickGUI", Keyboard.KEY_RSHIFT, "Cheats");

    @SubscribeEvent
    public static void onKeyInput(InputEvent.KeyInputEvent event) {
        if (GUI_KEY.isPressed()) {
            Minecraft.getMinecraft().displayGuiScreen(new ClickGUI());
            return;
        }

        // Delegate all module toggles to the ModuleManager
        if (Keyboard.getEventKeyState()) {
            int keyCode = Keyboard.getEventKey();
            if (keyCode != 0) {
                ModuleManager.onKeyPressed(keyCode);
            }
        }
    }
}
