package ru.cmdpanel;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;
import ru.cmdpanel.gui.MainMenuScreen;
import ru.cmdpanel.gui.PanelScreen;

/**
 * Сочетания клавиш опрашиваются напрямую через GLFW, потому что обычные
 * KeyBinding не умеют различать левые и правые модификаторы.
 */
public final class Hotkeys {
    private static boolean prevOpen, prevLang;

    private Hotkeys() {}

    private static boolean down(long h, int key) {
        return InputUtil.isKeyPressed(h, key);
    }

    public static void tick(MinecraftClient mc) {
        Commands.tick(mc);
        if (mc.player == null) {
            prevOpen = prevLang = false;
            return;
        }
        long h = mc.getWindow().getHandle();
        boolean r = down(h, GLFW.GLFW_KEY_R);
        boolean rCtrl = down(h, GLFW.GLFW_KEY_RIGHT_CONTROL);
        boolean rShift = down(h, GLFW.GLFW_KEY_RIGHT_SHIFT);
        boolean left = down(h, GLFW.GLFW_KEY_LEFT);
        boolean noLeftMods = !down(h, GLFW.GLFW_KEY_LEFT_CONTROL) && !down(h, GLFW.GLFW_KEY_LEFT_SHIFT);

        boolean open = r && rCtrl && left && !rShift && noLeftMods;
        boolean lang = r && rCtrl && rShift && !left && noLeftMods;

        Screen s = mc.currentScreen;
        boolean allowed = s == null || s instanceof PanelScreen;
        if (allowed) {
            if (open && !prevOpen && s == null) mc.setScreen(new MainMenuScreen());
            if (lang && !prevLang) toggleLanguage(mc, s);
        }
        prevOpen = open;
        prevLang = lang;
    }

    private static void toggleLanguage(MinecraftClient mc, Screen s) {
        Config.dorev = !Config.dorev;
        Config.save();
        if (s instanceof PanelScreen p) p.rebuild();
        mc.inGameHud.setOverlayMessage(Text.literal(Lang.get(Config.dorev ? "ui.lang.dorev" : "ui.lang.modern")), false);
    }
}
