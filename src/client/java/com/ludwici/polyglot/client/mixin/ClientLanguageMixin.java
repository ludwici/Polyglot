package com.ludwici.polyglot.client.mixin;

import com.ludwici.polyglot.client.ResLoader;
import net.minecraft.client.resources.language.ClientLanguage;
import net.minecraft.server.packs.resources.ResourceManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Mixin(ClientLanguage.class)
public class ClientLanguageMixin {

    @Inject(method = "loadFrom", at = @At("RETURN"))
    private static void polyglot$loadTranslations(ResourceManager resourceManager, List<String> languages, boolean defaultRightToLeft, CallbackInfoReturnable<ClientLanguage> cir) {
        if (languages.isEmpty()) {
            return;
        }

        String language = languages.get(languages.size() - 1);
        Map<String, String> translations = ResLoader.load(language);
        if (translations.isEmpty()) {
            return;
        }

        ClientLanguageAccessor storage = (ClientLanguageAccessor) (Object) cir.getReturnValue();
        Map<String, String> merged = new HashMap<>(storage.polyglot$getStorage());
        merged.putAll(translations);
        storage.polyglot$setStorage(Map.copyOf(merged));
    }
}
