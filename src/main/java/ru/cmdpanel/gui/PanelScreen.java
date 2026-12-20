package ru.cmdpanel.gui;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.text.OrderedText;
import net.minecraft.text.StringVisitable;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import ru.cmdpanel.Commands;
import ru.cmdpanel.Lang;

import java.util.ArrayList;
import java.util.List;

/** Базовый экран мода: рамка, заголовок, навигация, подсказки, строка ошибок. */
public abstract class PanelScreen extends Screen {
    protected record Nav(String label, Runnable action) {}
    private record Tip(ClickableWidget w, List<Text> lines) {}

    protected final Screen parent;
    protected int px, py, pw, ph;
    private String status = "";
    private final List<Tip> tips = new ArrayList<>();

    protected PanelScreen(Screen parent) {
        super(Text.empty());
        this.parent = parent;
    }

    protected abstract String titleText();
    protected abstract void build();

    protected int prefW() { return 340; }
    protected int prefH() { return 200; }
    protected List<Nav> leadingNav() { return List.of(); }
    protected String backLabel() { return Lang.get("ui.back"); }
    protected int statusY() { return py + ph - 46; }
    protected void renderContent(DrawContext ctx, int mx, int my) {}
    protected void renderOverlay(DrawContext ctx, int mx, int my) {}

    @Override
    protected void init() {
        clearChildren();
        tips.clear();
        pw = Math.min(width - 12, prefW());
        ph = Math.min(height - 12, prefH());
        px = (width - pw) / 2;
        py = (height - ph) / 2;
        build();

        List<Nav> navs = new ArrayList<>(leadingNav());
        if (parent != null) {
            navs.add(new Nav(backLabel(), () -> {
                client.setScreen(parent);
                if (parent instanceof PanelScreen p) p.rebuild();
            }));
        }
        navs.add(new Nav(Lang.get("ui.close"), () -> client.setScreen(null)));
        int gap = 4, n = navs.size();
        int bw = (pw - 20 - gap * (n - 1)) / n;
        for (int i = 0; i < n; i++) {
            Nav nav = navs.get(i);
            addDrawableChild(ButtonWidget.builder(Text.literal(nav.label()), b -> nav.action().run())
                    .dimensions(px + 10 + i * (bw + gap), py + ph - 28, bw, 20).build());
        }
    }

    /** Пересоздаёт виджеты (смена языка, смена страницы). */
    public void rebuild() {
        if (client != null) init();
    }

    protected ButtonWidget btn(Text label, int x, int y, int w, int h, List<Text> tip, Runnable r) {
        ButtonWidget b = ButtonWidget.builder(label, bb -> r.run()).dimensions(x, y, w, h).build();
        addDrawableChild(b);
        if (tip != null && !tip.isEmpty()) tips.add(new Tip(b, tip));
        return b;
    }

    protected static List<Text> tipLines(String title, String... rest) {
        List<Text> l = new ArrayList<>();
        l.add(Text.literal(title).formatted(Formatting.YELLOW));
        for (String s : rest) l.add(Text.literal(s).formatted(Formatting.GRAY));
        return l;
    }

    public void error(String s) {
        status = s;
    }

    /** Ставит команды в очередь после проверки прав и закрывает меню. */
    public boolean run(String... cmds) {
        if (!Commands.hasPermission()) {
            error(Lang.get("ui.noperm"));
            return false;
        }
        for (String c : cmds) Commands.queue(c);
        client.inGameHud.setOverlayMessage(Text.literal(Lang.fmt("ui.sent", cmds.length)), false);
        client.setScreen(null);
        return true;
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        ctx.fill(0, 0, width, height, 0x66000000);
        ctx.fill(px, py, px + pw, py + ph, 0xE6141414);
        ctx.drawBorder(px, py, pw, ph, 0xFF8B8B8B);
        ctx.drawCenteredTextWithShadow(textRenderer, titleText(), width / 2, py + 8, 0xFFFFFF);
        ctx.fill(px + 8, py + 20, px + pw - 8, py + 21, 0xFF555555);
        renderContent(ctx, mx, my);
        if (!status.isEmpty()) {
            ctx.drawTextWrapped(textRenderer, StringVisitable.plain(status), px + 10, statusY(), pw - 20, 0xFF6060);
        }
        super.render(ctx, mx, my, delta);
        renderOverlay(ctx, mx, my);
        for (Tip t : tips) {
            ClickableWidget w = t.w();
            if (w.visible && mx >= w.getX() && mx < w.getX() + w.getWidth()
                    && my >= w.getY() && my < w.getY() + w.getHeight()) {
                int maxW = Math.min(230, width / 2);
                List<OrderedText> lines = new ArrayList<>();
                for (Text l : t.lines()) lines.addAll(textRenderer.wrapLines(l, maxW));
                ctx.drawOrderedTooltip(textRenderer, lines, mx, my);
                break;
            }
        }
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
