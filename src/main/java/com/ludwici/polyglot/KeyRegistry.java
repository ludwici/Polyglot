package com.ludwici.polyglot;

import net.minecraft.client.KeyMapping;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;

import static com.ludwici.polyglot.Polyglot.MODID;
import static org.lwjgl.glfw.GLFW.GLFW_KEY_P;

@EventBusSubscriber(modid = MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class KeyRegistry {
    private static final String CATEGORY = "Polyglot";

    public static final KeyMapping PRINT_TOOLTIP = new KeyMapping("key." + MODID + ".print_tooltip", GLFW_KEY_P, CATEGORY);

    @SubscribeEvent
    public static void onKeyBindingRegistry(RegisterKeyMappingsEvent event) {
        event.register(PRINT_TOOLTIP);
    }
}
