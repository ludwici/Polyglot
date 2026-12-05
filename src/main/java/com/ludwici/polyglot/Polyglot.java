package com.ludwici.polyglot;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.mojang.logging.LogUtils;
import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;

public class Polyglot implements ModInitializer {
    public static final String MODID = "polyglot";
    public static final Gson GSON = new GsonBuilder().registerTypeAdapter(ResourceLocation.class, new ResourceLocation.Serializer()).create();

    public static final Logger LOGGER = LogUtils.getLogger();

    @Override
    public void onInitialize() {
    }
}
