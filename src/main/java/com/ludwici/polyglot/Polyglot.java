package com.ludwici.polyglot;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;

import java.util.List;
import java.util.ListIterator;

@Mod(Polyglot.MODID)
public class Polyglot
{
    public static final String MODID = "polyglot";
    public static final Logger LOGGER = LogUtils.getLogger();
    public static final Gson GSON = new GsonBuilder().registerTypeAdapter(ResourceLocation.class, new ResourceLocation.Serializer()).create();

    private static int ticks = 0;
    private static int lastTick = 0;

    public Polyglot(IEventBus modEventBus, ModContainer modContainer) {
        NeoForge.EVENT_BUS.addListener(Polyglot::onTooltip);
        NeoForge.EVENT_BUS.addListener(Polyglot::onKeyPress);
    }

    public static void onKeyPress(InputEvent.Key event) {
        if (event.getAction() == InputConstants.PRESS) {
            if (KeyRegistry.PRINT_TOOLTIP.getKey().getValue() == event.getKey()) {
                ticks++;
            } else {
                ticks = 0;
            }
        }
    }

    public static void onTooltip(ItemTooltipEvent event) {
        ItemStack pStack = event.getItemStack();
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {
            return;
        }
        ResourceLocation res = BuiltInRegistries.ITEM.getKey(pStack.getItem());
        if (res == null) {
            return;
        }
        if (res.getNamespace().equals("minecraft")) {
            return;
        }

        List<Component> orig = event.getToolTip();
        if (orig.isEmpty()) {
            return;
        }

        ListIterator<Component> iter = orig.listIterator();

        if (GLFW.glfwGetKey(mc.getWindow().getWindow(), KeyRegistry.PRINT_TOOLTIP.getKey().getValue()) == 1) {
            if (lastTick != ticks) {
                LOGGER.info("---Polyglot: [item.{}.{}]---", res.getNamespace(), res.getPath());
                orig.forEach(component -> {
                    LOGGER.info("|{}",component.getString());
                });
                LOGGER.info("---");
                lastTick = ticks;
            }
        }

        while (iter.hasNext()) {
            Component c = iter.next();
            int i = 0;
            do {
                String key = "item." + res.getNamespace() + "." + res.getPath() + ".polyglot.desc" + ++i;

                var entry = DataLoader.INSTANCE.translate.getOrDefault(key, "empty");

                if (entry.equals("empty")) {
                    break;
                } else {
                    String[] parts = entry.split("_&_", 2);
                    if (parts.length == 2) {
                        if (c.getString().equals(parts[0])) {
                            iter.set(Component.literal(parts[1]));
                        }
                    }
                }
            } while (true);
        }
    }

    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {}

    @EventBusSubscriber(modid = MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ClientModEvents {
        @SubscribeEvent
        public static void onClientSetup(FMLClientSetupEvent event) {
        }

        @SubscribeEvent
        public static void onRegisterReloadListeners(RegisterClientReloadListenersEvent event) {
            event.registerReloadListener(DataLoader.INSTANCE);
        }
    }
}
