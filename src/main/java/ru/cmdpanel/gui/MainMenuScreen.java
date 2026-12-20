package ru.cmdpanel.gui;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import ru.cmdpanel.CmdPanelClient;
import ru.cmdpanel.Lang;

import java.util.List;
import java.util.function.Function;

public class MainMenuScreen extends PanelScreen {
    private record Entry(String key, Function<Screen, Screen> make) {}

    private static final List<Entry> ENTRIES = List.of(
            new Entry("gamemode", Menus::gamemode),
            new Entry("gamerule", Menus::gamerule),
            new Entry("kill", Menus::kill),
            new Entry("give", GiveScreen::new),
            new Entry("enchant", EnchantScreen::new),
            new Entry("weather", Menus::weather),
            new Entry("time", Menus::time),
            new Entry("effect", EffectScreen::new));

    public MainMenuScreen() { super(null); }

    @Override protected String titleText() { return Lang.get("title.main"); }
    @Override protected int prefW() { return 340; }
    @Override protected int prefH() { return 200; }

    @Override
    protected void build() {
        int bw = (pw - 30) / 2;
        for (int i = 0; i < ENTRIES.size(); i++) {
            Entry e = ENTRIES.get(i);
            String base = "menu." + e.key();
            List<Text> tip = List.of(
                    Text.literal(Lang.get(base + ".name")).formatted(Formatting.YELLOW),
                    Text.literal(Lang.get(base + ".desc")).formatted(Formatting.GRAY),
                    Text.literal(Lang.get(base + ".act")).formatted(Formatting.GREEN));
            btn(Text.literal(Lang.get(base + ".name")), px + 10 + (i % 2) * (bw + 10), py + 28 + (i / 2) * 26,
                    bw, 20, tip, () -> open(e));
        }
    }

    private void open(Entry e) {
        try {
            client.setScreen(e.make().apply(this));
        } catch (Throwable t) {
            CmdPanelClient.LOG.error("Не удалось открыть меню " + e.key(), t);
            error(Lang.get("ui.fail"));
        }
    }

    @Override
    protected void renderContent(DrawContext ctx, int mx, int my) {
        ctx.drawCenteredTextWithShadow(textRenderer, Lang.get("hint.lang"), width / 2, py + ph - 42, 0x888888);
    }
}
