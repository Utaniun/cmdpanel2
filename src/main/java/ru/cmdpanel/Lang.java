package ru.cmdpanel;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * Собственная система локализации мода: переключение современной и дореформенной
 * орфографии без перезапуска игры. Строки, которых нет в ru_dorev.json,
 * автоматически конвертируются из современной орфографии.
 */
public final class Lang {
    private static final Map<String, String> MODERN = new HashMap<>();
    private static final Map<String, String> OLD = new HashMap<>();

    private Lang() {}

    public static void load() {
        read("/assets/cmdpanel/panel/ru.json", MODERN);
        read("/assets/cmdpanel/panel/ru_dorev.json", OLD);
    }

    private static void read(String path, Map<String, String> out) {
        out.clear();
        try (InputStream in = Lang.class.getResourceAsStream(path)) {
            if (in == null) {
                CmdPanelClient.LOG.error("Не найден файл локализации {}", path);
                return;
            }
            JsonObject o = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
            for (Map.Entry<String, JsonElement> e : o.entrySet()) {
                out.put(e.getKey(), e.getValue().getAsString());
            }
        } catch (Exception ex) {
            CmdPanelClient.LOG.error("Ошибка чтения " + path, ex);
        }
    }

    public static String get(String key) {
        String m = MODERN.get(key);
        if (!Config.dorev) return m != null ? m : key;
        String o = OLD.get(key);
        if (o != null) return o;
        return m != null ? Dorev.convert(m) : key;
    }

    public static String fmt(String key, Object... args) {
        String s = get(key);
        try {
            return String.format(s, args);
        } catch (Exception e) {
            return s;
        }
    }

    /** Приводит динамический текст (названия из игры) к выбранной орфографии. */
    public static String conv(String s) {
        return Config.dorev ? Dorev.convert(s) : s;
    }
}
