package ru.cmdpanel.gui;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;
import net.minecraft.registry.Registries;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import ru.cmdpanel.Lang;
import ru.cmdpanel.RuNames;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class EffectScreen extends PagedScreen {
    private static final int LVL_W = 40, DUR_W = 56, GAP = 4;

    private static final class Row {
        StatusEffect e;
        String name;
        boolean sel, instant;
        String lvl = "1", dur = "30";
    }

    private final List<Row> rows = new ArrayList<>();

    public EffectScreen(Screen parent) {
        super(parent);
        for (StatusEffect e : Registries.STATUS_EFFECT) {
            Row r = new Row();
            r.e = e;
            r.name = RuNames.effect(e);
            r.instant = e.isInstant();
            rows.add(r);
        }
        rows.sort(Comparator.comparing(r -> r.name));
    }

    @Override protected String titleText() { return Lang.get("title.effect"); }
    @Override protected int prefW() { return 440; }
    @Override protected int prefH() { return 290; }
    @Override protected int count() { return rows.size(); }

    @Override
    protected List<Nav> leadingNav() {
        return List.of(new Nav(Lang.get("ui.apply"), this::apply),
                new Nav(Lang.get("eff.clear"), () -> run("effect clear @s")));
    }

    private int dx() { return px + 10 + (pw - 20) - DUR_W; }
    private int lx() { return dx() - GAP - LVL_W; }

    private List<Text> tipFor(Row r) {
        String key = "eff." + Registries.STATUS_EFFECT.getId(r.e).getPath();
        String d = Lang.get(key);
        if (d.equals(key)) d = Lang.get("ench.unknown");
        StatusEffectCategory c = r.e.getCategory();
        Formatting col = c == StatusEffectCategory.BENEFICIAL ? Formatting.GREEN
                : c == StatusEffectCategory.HARMFUL ? Formatting.RED : Formatting.GRAY;
        String cat = Lang.get(c == StatusEffectCategory.BENEFICIAL ? "eff.cat.good"
                : c == StatusEffectCategory.HARMFUL ? "eff.cat.bad" : "eff.cat.neutral");
        List<Text> t = new ArrayList<>();
        t.add(Text.literal(Lang.conv(r.name)).formatted(Formatting.YELLOW));
        t.add(Text.literal(d).formatted(Formatting.GRAY));
        t.add(Text.literal(cat).formatted(col));
        if (r.instant) t.add(Text.literal(Lang.get("eff.instant")).formatted(Formatting.AQUA));
        return t;
    }

    @Override
    protected void row(int i, int x, int y, int w) {
        Row r = rows.get(i);
        int nameW = lx() - GAP - x;
        MutableText label = Text.literal((r.sel ? "[x] " : "[ ] ") + Lang.conv(r.name));
        if (r.sel) label.formatted(Formatting.GREEN);
        btn(label, x, y, nameW, 20, tipFor(r), () -> { r.sel = !r.sel; rebuild(); });

        TextFieldWidget lf = new TextFieldWidget(textRenderer, lx(), y + 1, LVL_W, 18, Text.empty());
        lf.setMaxLength(3);
        lf.setTextPredicate(s -> s.matches("\\d*"));
        lf.setText(r.lvl);
        lf.setChangedListener(s -> r.lvl = s);
        addDrawableChild(lf);

        TextFieldWidget df = new TextFieldWidget(textRenderer, dx(), y + 1, DUR_W, 18, Text.empty());
        if (r.instant) {
            df.setText("-");
            df.setEditable(false);
        } else {
            df.setMaxLength(7);
            df.setTextPredicate(s -> s.matches("\\d*"));
            df.setText(r.dur);
            df.setChangedListener(s -> r.dur = s);
        }
        addDrawableChild(df);
    }

    @Override
    protected void renderContent(DrawContext ctx, int mx, int my) {
        ctx.drawCenteredTextWithShadow(textRenderer, Lang.get("eff.level"), lx() + LVL_W / 2, py + 25, 0xAAAAAA);
        ctx.drawCenteredTextWithShadow(textRenderer, Lang.get("eff.dur"), dx() + DUR_W / 2, py + 25, 0xAAAAAA);
        super.renderContent(ctx, mx, my);
    }

    private static int parse(String s) {
        try {
            return Integer.parseInt(s.trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private void apply() {
        List<Row> sel = new ArrayList<>();
        for (Row r : rows) if (r.sel) sel.add(r);
        if (sel.isEmpty()) { error(Lang.get("eff.err.none")); return; }
        String[] cmds = new String[sel.size()];
        for (int i = 0; i < cmds.length; i++) {
            Row r = sel.get(i);
            String nm = Lang.conv(r.name);
            int lvl = parse(r.lvl);
            if (lvl < 1 || lvl > 255) { error(Lang.fmt("eff.err.level", nm)); return; }
            int dur = r.instant ? 1 : parse(r.dur);
            if (dur < 1 || dur > 1000000) { error(Lang.fmt("eff.err.dur", nm)); return; }
            cmds[i] = "effect give @s " + Registries.STATUS_EFFECT.getId(r.e) + " " + dur + " " + (lvl - 1);
        }
        run(cmds);
    }
}
