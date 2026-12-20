package ru.cmdpanel.gui;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import ru.cmdpanel.Lang;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

/** Меню из кнопок выбора (режим игры, погода, время, kill, gamerule). */
public class ChoiceScreen extends PanelScreen {
    public record Choice(String label, List<Text> tip, Consumer<PanelScreen> action) {}

    private final String titleKey;
    private final Supplier<List<Choice>> supplier;
    private final Supplier<List<String>> info;

    public ChoiceScreen(Screen parent, String titleKey, Supplier<List<Choice>> supplier, Supplier<List<String>> info) {
        super(parent);
        this.titleKey = titleKey;
        this.supplier = supplier;
        this.info = info;
    }

    private int cols() { return supplier.get().size() > 6 ? 2 : 1; }
    private List<String> infoLines() { return info == null ? List.of() : info.get(); }
    private int infoH() { int n = infoLines().size(); return n == 0 ? 0 : n * 11 + 6; }

    @Override protected String titleText() { return Lang.get(titleKey); }
    @Override protected int prefW() { return cols() > 1 ? 380 : 270; }
    @Override protected int prefH() {
        int n = supplier.get().size();
        int rows = (n + cols() - 1) / cols();
        return 30 + infoH() + rows * 26 + 50;
    }
    @Override protected String backLabel() { return Lang.get("ui.back"); }

    @Override
    protected void build() {
        List<Choice> list = supplier.get();
        int cols = cols();
        int bw = (pw - 20 - (cols - 1) * 10) / cols;
        int top = py + 28 + infoH();
        for (int i = 0; i < list.size(); i++) {
            Choice c = list.get(i);
            btn(Text.literal(c.label()), px + 10 + (i % cols) * (bw + 10), top + (i / cols) * 26, bw, 20,
                    c.tip(), () -> c.action().accept(this));
        }
    }

    @Override
    protected void renderContent(DrawContext ctx, int mx, int my) {
        int y = py + 26;
        for (String s : infoLines()) {
            ctx.drawCenteredTextWithShadow(textRenderer, s, width / 2, y, 0xCCCCCC);
            y += 11;
        }
    }
}
