package ru.cmdpanel.gui;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import ru.cmdpanel.Lang;

/** Экран со списком строк и переключением страниц (колесо мыши тоже листает). */
public abstract class PagedScreen extends PanelScreen {
    protected static final int RH = 22;
    protected int page, pages = 1;

    protected PagedScreen(Screen parent) { super(parent); }

    protected abstract int count();
    protected abstract void row(int index, int x, int y, int w);

    protected int headerH() { return 14; }
    @Override protected int statusY() { return py + ph - 74; }
    @Override protected String backLabel() { return Lang.get("ui.cancel"); }

    protected int perPage() {
        return Math.max(1, (ph - 26 - headerH() - 80) / RH);
    }

    @Override
    protected void build() {
        int per = perPage(), n = count();
        pages = Math.max(1, (n + per - 1) / per);
        page = Math.max(0, Math.min(page, pages - 1));
        int top = py + 26 + headerH();
        for (int i = page * per; i < Math.min(n, (page + 1) * per); i++) {
            row(i, px + 10, top + (i - page * per) * RH, pw - 20);
        }
        int by = py + ph - 50;
        ButtonWidget prev = btn(Text.literal("<"), px + 10, by, 30, 18, null, () -> go(-1));
        prev.active = page > 0;
        ButtonWidget next = btn(Text.literal(">"), px + pw - 40, by, 30, 18, null, () -> go(1));
        next.active = page < pages - 1;
    }

    private void go(int d) {
        page = Math.max(0, Math.min(pages - 1, page + d));
        rebuild();
    }

    @Override
    protected void renderContent(DrawContext ctx, int mx, int my) {
        ctx.drawCenteredTextWithShadow(textRenderer, Lang.fmt("ui.page", page + 1, pages), width / 2, py + ph - 45, 0xAAAAAA);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double amount) {
        if (amount > 0) go(-1);
        else if (amount < 0) go(1);
        return true;
    }
}
