package ru.cmdpanel.gui;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.registry.Registries;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Arm;
import net.minecraft.util.Formatting;
import ru.cmdpanel.Lang;
import ru.cmdpanel.RuNames;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class EnchantScreen extends PagedScreen {
    /** Предел уровня зачарования в панели (как в командах с NBT). */
    private static final int MAX_LEVEL = 255;

    private static final class Row {
        Enchantment e;
        String name;
        boolean sel;
        int level = 1;
    }

    private final List<Row> rows = new ArrayList<>();

    public EnchantScreen(Screen parent) {
        super(parent);
        for (Enchantment e : Registries.ENCHANTMENT) {
            Row r = new Row();
            r.e = e;
            r.name = RuNames.enchant(e);
            rows.add(r);
        }
        ItemStack held = held();
        rows.sort(Comparator.comparing((Row r) -> held.isEmpty() || !r.e.isAcceptableItem(held))
                .thenComparing(r -> r.name));
    }

    private static boolean rightIsMain() {
        ClientPlayerEntity p = MinecraftClient.getInstance().player;
        return p != null && p.getMainArm() == Arm.RIGHT;
    }

    /** Предмет в правой руке: основная рука для правши, вторая рука для левши. */
    private static ItemStack held() {
        ClientPlayerEntity p = MinecraftClient.getInstance().player;
        if (p == null) return ItemStack.EMPTY;
        return rightIsMain() ? p.getMainHandStack() : p.getOffHandStack();
    }

    @Override protected String titleText() { return Lang.get("title.enchant"); }
    @Override protected int prefW() { return 400; }
    @Override protected int prefH() { return 280; }
    @Override protected int count() { return rows.size(); }
    @Override protected List<Nav> leadingNav() { return List.of(new Nav(Lang.get("ui.apply"), this::apply)); }

    private String name(Enchantment e) {
        for (Row r : rows) if (r.e == e) return Lang.conv(r.name);
        return Lang.conv(RuNames.enchant(e));
    }

    private String desc(Enchantment e) {
        String key = "ench." + Registries.ENCHANTMENT.getId(e).getPath();
        String d = Lang.get(key);
        return d.equals(key) ? Lang.get("ench.unknown") : d;
    }

    @Override
    protected void row(int i, int x, int y, int w) {
        Row r = rows.get(i);
        ItemStack held = held();
        boolean fit = !held.isEmpty() && r.e.isAcceptableItem(held);
        int max = Math.max(1, r.e.getMaxLevel());
        int ctrl = 26 + 20 + 30 + 20 + 26 + 30 + 5 * 2 + 4;
        int nameW = w - ctrl;

        List<Text> tip = new ArrayList<>();
        tip.add(Text.literal(Lang.conv(r.name)).formatted(Formatting.YELLOW));
        tip.add(Text.literal(desc(r.e)).formatted(Formatting.GRAY));
        tip.add(Text.literal(Lang.fmt("ench.maxlevel", max)).formatted(Formatting.AQUA));
        if (!fit) tip.add(Text.literal(Lang.get("ench.notfit")).formatted(Formatting.RED));

        MutableText label = Text.literal((r.sel ? "[x] " : "[ ] ") + Lang.conv(r.name));
        if (r.sel) label.formatted(Formatting.GREEN);
        else if (!fit) label.formatted(Formatting.GRAY);
        btn(label, x, y, nameW, 20, tip, () -> { r.sel = !r.sel; rebuild(); });

        int cx = x + nameW + 4;
        btn(Text.literal("-10"), cx, y, 26, 20, null, () -> { r.level = Math.max(1, r.level - 10); rebuild(); });
        cx += 28;
        btn(Text.literal("-"), cx, y, 20, 20, null, () -> { r.level = Math.max(1, r.level - 1); rebuild(); });
        cx += 22;
        btn(Text.literal(String.valueOf(r.level)), cx, y, 30, 20, null, () -> {}).active = false;
        cx += 32;
        btn(Text.literal("+"), cx, y, 20, 20, null, () -> { r.level = Math.min(MAX_LEVEL, r.level + 1); rebuild(); });
        cx += 22;
        btn(Text.literal("+10"), cx, y, 26, 20, null, () -> { r.level = Math.min(MAX_LEVEL, r.level + 10); rebuild(); });
        cx += 28;
        btn(Text.literal(String.valueOf(MAX_LEVEL)), cx, y, 30, 20, null, () -> { r.level = MAX_LEVEL; rebuild(); });
    }

    @Override
    protected void renderContent(DrawContext ctx, int mx, int my) {
        ItemStack h = held();
        String nm = h.isEmpty() ? Lang.get("ench.empty") : Lang.conv(RuNames.item(h.getItem()));
        ctx.drawTextWithShadow(textRenderer, Lang.fmt("ench.hand", nm), px + 10, py + 26, 0xFFFFFF);
        super.renderContent(ctx, mx, my);
    }

    /**
     * Любые зачарования любого предмета до 255 уровня. Команда /enchant так не умеет
     * (она проверяет совместимость и обычный максимум), поэтому предмет в руке
     * заменяется командой /item replace с теми же данными и новыми зачарованиями.
     */
    private void apply() {
        ItemStack h = held();
        if (h.isEmpty()) { error(Lang.get("ench.err.noitem")); return; }
        List<Row> sel = new ArrayList<>();
        for (Row r : rows) if (r.sel) sel.add(r);
        if (sel.isEmpty()) { error(Lang.get("ench.err.none")); return; }

        Map<Enchantment, Integer> all = new LinkedHashMap<>(EnchantmentHelper.get(h));
        for (Row r : sel) all.put(r.e, Math.max(1, Math.min(r.level, MAX_LEVEL)));

        NbtCompound tag = h.hasNbt() ? h.getNbt().copy() : new NbtCompound();
        NbtList list = new NbtList();
        for (Map.Entry<Enchantment, Integer> en : all.entrySet()) {
            NbtCompound c = new NbtCompound();
            c.putString("id", String.valueOf(Registries.ENCHANTMENT.getId(en.getKey())));
            c.putShort("lvl", (short) (int) en.getValue());
            list.add(c);
        }
        tag.put(h.isOf(Items.ENCHANTED_BOOK) ? "StoredEnchantments" : "Enchantments", list);

        String slot = rightIsMain() ? "weapon.mainhand" : "weapon.offhand";
        String cmd = "item replace entity @s " + slot + " with "
                + Registries.ITEM.getId(h.getItem()) + tag + " " + h.getCount();
        if (cmd.length() > 256) { error(Lang.fmt("ench.err.long", cmd.length())); return; }
        run(cmd);
    }
}
