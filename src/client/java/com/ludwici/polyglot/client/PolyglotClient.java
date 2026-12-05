package com.ludwici.polyglot.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.resource.IdentifiableResourceReloadListener;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.ProfilerFiller;
import org.lwjgl.glfw.GLFW;

import java.util.List;
import java.util.ListIterator;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

import static com.ludwici.polyglot.Polyglot.LOGGER;
import static com.ludwici.polyglot.Polyglot.MODID;

public class PolyglotClient implements ClientModInitializer {

    private static int ticks = 0;
    private static int lastTick = 0;
    private String lastItem = "";

    public static KeyMapping PRINT_TOOLTIP = KeyBindingHelper.registerKeyBinding(new KeyMapping(
            "key." + MODID + ".print_tooltip",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_P,
            "Polyglot"
    ));

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (GLFW.glfwGetKey(client.getWindow().getWindow(), PRINT_TOOLTIP.getDefaultKey().getValue()) == 1) {
                ticks++;
            } else {
                ticks = 0;
            }

            if (ticks == 0) {
                lastItem = "";
            }
        });

        ItemTooltipCallback.EVENT.register((pStack, context, flag, orig) -> {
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

            if (orig.isEmpty()) {
                return;
            }

            ListIterator<Component> iter = orig.listIterator();

            if (ticks == 1 && lastItem.isEmpty()) {
                String item = "item." + res.getNamespace() + "." + res.getPath();

                LOGGER.info("---Polyglot: [item.{}.{}]---", res.getNamespace(), res.getPath());
                orig.forEach(component -> {
                    LOGGER.info("|{}", component.getString());
                });
                LOGGER.info("---");
                lastItem = item;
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
        });

        ResourceManagerHelper.get(PackType.CLIENT_RESOURCES).registerReloadListener(new IdentifiableResourceReloadListener() {
            private static final ResourceLocation id = ResourceLocation.fromNamespaceAndPath(MODID, "polyglot_reload_hook");

            @Override
            public ResourceLocation getFabricId() {
                return id;
            }

            @Override
            public CompletableFuture<Void> reload(PreparationBarrier preparationBarrier, ResourceManager resourceManager, ProfilerFiller preparationsProfiler, ProfilerFiller reloadProfiler, Executor backgroundExecutor, Executor gameExecutor) {
                return DataLoader.INSTANCE.reload(preparationBarrier, resourceManager, preparationsProfiler, reloadProfiler, backgroundExecutor, gameExecutor);
            }
        });
    }
}
