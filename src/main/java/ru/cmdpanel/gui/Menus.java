package ru.cmdpanel.gui;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.entity.Entity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.world.GameRules;
import ru.cmdpanel.Lang;
import ru.cmdpanel.gui.ChoiceScreen.Choice;

import java.util.List;

/** Фабрика простых меню выбора. */
final class Menus {
    private Menus() {}

    private static List<Text> tip(String key) {
        return List.of(Text.literal(Lang.get(key)).formatted(Formatting.YELLOW),
                Text.literal(Lang.get(key + ".d")).formatted(Formatting.GRAY));
    }

    private static Choice cmd(String key, String command) {
        return new Choice(Lang.get(key), tip(key), s -> s.run(command));
    }

    private static Choice mass(String key, String command) {
        return new Choice(Lang.get(key), tip(key),
                s -> MinecraftClient.getInstance().setScreen(new ConfirmScreen(s, command)));
    }

    static Screen gamemode(Screen p) {
        return new ChoiceScreen(p, "title.gamemode", () -> List.of(
                cmd("mode.survival", "gamemode survival"),
                cmd("mode.creative", "gamemode creative"),
                cmd("mode.adventure", "gamemode adventure"),
                cmd("mode.spectator", "gamemode spectator")), null);
    }

    static Screen gamerule(Screen p) {
        return new ChoiceScreen(p, "title.gamerule", () -> List.of(
                cmd("rule.on", "gamerule keepInventory true"),
                cmd("rule.off", "gamerule keepInventory false")),
                () -> {
                    MinecraftServer srv = MinecraftClient.getInstance().getServer();
                    String cur = srv == null ? Lang.get("rule.unknown")
                            : Lang.fmt("rule.current", Lang.get(srv.getGameRules().getBoolean(GameRules.KEEP_INVENTORY)
                            ? "rule.on" : "rule.off"));
                    return List.of(Lang.get("rule.info"), cur);
                });
    }

    static Screen weather(Screen p) {
        return new ChoiceScreen(p, "title.weather", () -> List.of(
                cmd("wx.clear", "weather clear"),
                cmd("wx.rain", "weather rain"),
                cmd("wx.thunder", "weather thunder")), null);
    }

    static Screen time(Screen p) {
        return new ChoiceScreen(p, "title.time", () -> List.of(
                cmd("tm.dawn", "time set 23000"),
                cmd("tm.day", "time set 1000"),
                cmd("tm.dusk", "time set 12000"),
                cmd("tm.night", "time set 13000")), null);
    }

    static Screen kill(Screen p) {
        return new ChoiceScreen(p, "title.kill", () -> List.of(
                cmd("kill.self", "kill @s"),
                new Choice(Lang.get("kill.look"), tip("kill.look"), s -> {
                    Entity t = MinecraftClient.getInstance().targetedEntity;
                    if (t == null || t.isRemoved()) {
                        s.error(Lang.get("kill.nolook"));
                        return;
                    }
                    s.run("kill " + t.getUuidAsString());
                }),
                cmd("kill.near", "kill @e[type=!player,sort=nearest,limit=1]"),
                mass("kill.radius", "kill @e[type=!player,distance=..16]"),
                mass("kill.items", "kill @e[type=item]"),
                cmd("kill.orbs", "kill @e[type=experience_orb]"),
                mass("kill.mobs", "kill @e[type=!player]"),
                mass("kill.players", "kill @a"),
                mass("kill.all", "kill @e")), null);
    }
}
