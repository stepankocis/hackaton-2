package com.example.modid.proxy;

import com.example.modid.client.ClientEventHandler;
import com.example.modid.client.modules.AntiKnockback;
import com.example.modid.client.modules.Criticals;
import com.example.modid.client.modules.ESP;
import com.example.modid.client.modules.Fullbright;
import com.example.modid.client.modules.Fly;
import com.example.modid.client.modules.KillAura;
import com.example.modid.client.modules.NoFall;
import com.example.modid.client.modules.Reach;
import com.example.modid.client.modules.XRay;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.ClientRegistry;

public class ClientProxy extends CommonProxy {
    @Override
    public void preInit() {
        super.preInit();
        // Only the GUI key is a Forge KeyBinding
        ClientRegistry.registerKeyBinding(ClientEventHandler.GUI_KEY);
        // Register all module event listeners
        MinecraftForge.EVENT_BUS.register(new Fly());
        MinecraftForge.EVENT_BUS.register(new ESP());
        MinecraftForge.EVENT_BUS.register(new Reach());
        MinecraftForge.EVENT_BUS.register(new XRay());
        MinecraftForge.EVENT_BUS.register(new KillAura());
        MinecraftForge.EVENT_BUS.register(new Criticals());
        MinecraftForge.EVENT_BUS.register(new AntiKnockback());
        MinecraftForge.EVENT_BUS.register(new NoFall());
        MinecraftForge.EVENT_BUS.register(new Fullbright());
    }
}
