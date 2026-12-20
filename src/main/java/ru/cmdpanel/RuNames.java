package ru.cmdpanel;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.client.MinecraftClient;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.item.Item;
import net.minecraft.resource.Resource;
import net.minecraft.resource.ResourceManager;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.io.BufferedReader;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Русские названия берутся из файлов lang/ru_ru.json самой игры и установленных модов,
 * поэтому не зависят от выбранного в Minecraft языка. Если файла нет, берётся
 * название на текущем языке игры.
 */
public final class RuNames {
    private static Map<String, String> map;

    private RuNames() {}

    private static void load() {
        map = new HashMap<>();
        try {
            ResourceManager rm = MinecraftClient.getInstance().getResourceManager();
            for (String ns : rm.getAllNamespaces()) {
                Optional<Resource> res = rm.getResource(new Identifier(ns, "lang/ru_ru.json"));
                if (res.isEmpty()) continue;
                try (BufferedReader br = res.get().getReader()) {
                    JsonObject o = JsonParser.parseReader(br).getAsJsonObject();
                    for (Map.Entry<String, JsonElement> e : o.entrySet()) {
                        if (e.getValue().isJsonPrimitive()) map.putIfAbsent(e.getKey(), e.getValue().getAsString());
                    }
                } catch (Exception ex) {
                    CmdPanelClient.LOG.warn("Не удалось прочитать ru_ru.json из " + ns, ex);
                }
            }
        } catch (Throwable t) {
            CmdPanelClient.LOG.warn("Русские названия недоступны, будет использован язык игры", t);
        }
        CmdPanelClient.LOG.info("Загружено русских названий: {}", map.size());
    }

    public static String byKey(String key) {
        if (map == null) load();
        String ru = map.get(key);
        return ru != null ? ru : Text.translatable(key).getString();
    }

    public static String item(Item item) { return byKey(item.getTranslationKey()); }
    public static String enchant(Enchantment e) { return byKey(e.getTranslationKey()); }
    public static String effect(StatusEffect e) { return byKey(e.getTranslationKey()); }
}
