package ru.cmdpanel.gui;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;
import ru.cmdpanel.ItemIndex;
import ru.cmdpanel.Lang;

import java.util.List;

public class GiveScreen extends PanelScreen {
    private static final int ROW = 12, MAX_COUNT = 10000;

    private TextFieldWidget item, count;
    private String countText = "1";
    private String itemText = "";
    private List<ItemIndex.Entry> results = List.of();
    private int sel;
    private ItemIndex.Entry chosen;
    private boolean suppress;

    public GiveScreen(Screen parent) { super(parent); }

    @Override protected String titleText() { return Lang.get("title.give"); }
    @Override protected int prefW() { return 360; }
    @Override protected int prefH() { return 190; }
    @Override protected String backLabel() { return Lang.get("ui.cancel"); }
    @Override protected List<Nav> leadingNav() { return List.of(new Nav(Lang.get("ui.confirm"), this::doGive)); }

    @Override
    protected void build() {
        suppress = true;
        item = new TextFieldWidget(textRenderer, px + 10, py + 39, pw - 20, 18, Text.empty());
        item.setMaxLength(64);
        item.setText(itemText);
        item.setSuggestion(itemText.isEmpty() ? Lang.get("give.hint") : null);
        item.setChangedListener(this::onItem);
        suppress = false;
        addDrawableChild(item);
        setInitialFocus(item);

        count = new TextFieldWidget(textRenderer, px + 10, py + 79, 90, 18, Text.empty());
        count.setMaxLength(6);
        count.setTextPredicate(s -> s.matches("\\d*"));
        count.setText(countText);
        count.setChangedListener(s -> countText = s);
        addDrawableChild(count);
    }

    private void onItem(String s) {
        if (suppress) return;
        itemText = s;
        chosen = null;
        item.setSuggestion(s.isEmpty() ? Lang.get("give.hint") : null);
        results = ItemIndex.search(s, 6);
        sel = 0;
        error("");
    }

    private void accept(ItemIndex.Entry e) {
        chosen = e;
        suppress = true;
        item.setText(e.display());
        item.setSuggestion(null);
        suppress = false;
        itemText = e.display();
        results = List.of();
    }

    private ItemIndex.Entry resolve() {
        String t = item.getText().trim();
        if (t.isEmpty()) { error(Lang.get("give.err.empty")); return null; }
        if (chosen != null && t.equals(chosen.display())) return chosen;
        ItemIndex.Entry ex = ItemIndex.exact(t);
        if (ex != null) return ex;
        results = ItemIndex.search(t, 6);
        sel = 0;
        error(results.isEmpty() ? Lang.fmt("give.err.notfound", t) : Lang.get("give.err.pick"));
        return null;
    }

    private void doGive() {
        ItemIndex.Entry e = resolve();
        if (e == null) return;
        int n;
        try {
            n = Integer.parseInt(countText.trim());
        } catch (NumberFormatException ex) {
            n = -1;
        }
        if (n < 1 || n > MAX_COUNT) { error(Lang.get("give.err.count")); return; }
        run("give @s " + e.id() + " " + n);
    }

    @Override
    public boolean keyPressed(int key, int sc, int mod) {
        boolean enter = key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER;
        if (item != null && item.isFocused() && !results.isEmpty()) {
            if (key == GLFW.GLFW_KEY_DOWN) { sel = (sel + 1) % results.size(); return true; }
            if (key == GLFW.GLFW_KEY_UP) { sel = (sel - 1 + results.size()) % results.size(); return true; }
            if (key == GLFW.GLFW_KEY_TAB || enter) { accept(results.get(sel)); return true; }
        }
        if (enter) { doGive(); return true; }
        return super.keyPressed(key, sc, mod);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button == 0 && !results.isEmpty()) {
            int x = px + 10, w = pw - 20, y = py + 58;
            for (int i = 0; i < results.size(); i++) {
                int ry = y + 1 + i * ROW;
                if (mx >= x && mx < x + w && my >= ry && my < ry + ROW) {
                    accept(results.get(i));
                    return true;
                }
            }
            results = List.of();
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    protected void renderContent(DrawContext ctx, int mx, int my) {
        ctx.drawTextWithShadow(textRenderer, Lang.get("give.name"), px + 10, py + 28, 0xFFFFFF);
        ctx.drawTextWithShadow(textRenderer, Lang.get("give.count") + " (1–" + MAX_COUNT + ")", px + 10, py + 68, 0xFFFFFF);
        ctx.drawTextWithShadow(textRenderer, Lang.get("give.keys"), px + 10, py + ph - 62, 0x888888);
    }

    @Override
    protected void renderOverlay(DrawContext ctx, int mx, int my) {
        if (results.isEmpty()) return;
        ctx.getMatrices().push();
        ctx.getMatrices().translate(0, 0, 400);
        int x = px + 10, w = pw - 20, y = py + 58, h = results.size() * ROW + 2;
        ctx.fill(x, y, x + w, y + h, 0xF0000000);
        ctx.drawBorder(x, y, w, h, 0xFF888888);
        for (int i = 0; i < results.size(); i++) {
            ItemIndex.Entry e = results.get(i);
            int ry = y + 1 + i * ROW;
            if (i == sel) ctx.fill(x + 1, ry, x + w - 1, ry + ROW, 0xFF334455);
            String id = e.id().getNamespace().equals("minecraft") ? e.id().getPath() : e.id().toString();
            int idW = textRenderer.getWidth(id);
            String name = textRenderer.trimToWidth(e.display(), Math.max(20, w - idW - 14));
            ctx.drawTextWithShadow(textRenderer, name, x + 3, ry + 2, i == sel ? 0xFFFF55 : 0xFFFFFF);
            ctx.drawTextWithShadow(textRenderer, id, x + w - 3 - idW, ry + 2, 0x888888);
        }
        ctx.getMatrices().pop();
    }
}
