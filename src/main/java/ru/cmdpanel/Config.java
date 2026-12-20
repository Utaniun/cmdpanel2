package ru.cmdpanel;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Хранит выбранную орфографию в config/cmdpanel.json. */
public final class Config {
    public static boolean dorev = false;

    private Config() {}

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("cmdpanel.json");
    }

    public static void load() {
        try {
            Path p = file();
            if (Files.exists(p)) {
                JsonObject o = JsonParser.parseString(Files.readString(p)).getAsJsonObject();
                dorev = o.has("dorev") && o.get("dorev").getAsBoolean();
            }
        } catch (Exception e) {
            dorev = false;
        }
    }

    public static void save() {
        try {
            JsonObject o = new JsonObject();
            o.addProperty("dorev", dorev);
            Files.writeString(file(), o.toString());
        } catch (IOException e) {
            CmdPanelClient.LOG.warn("Не удалось сохранить настройки", e);
        }
    }
}
