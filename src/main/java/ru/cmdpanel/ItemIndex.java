package ru.cmdpanel;

import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/** Поиск предметов по русскому названию, названию на языке игры и идентификатору. */
public final class ItemIndex {
    public record Entry(Identifier id, String ru, String nRu, String nCur, String nId) {
        public String display() { return Lang.conv(ru); }
    }

    private static List<Entry> all;

    private ItemIndex() {}

    private static List<Entry> all() {
        if (all == null) {
            List<Entry> list = new ArrayList<>();
            for (Item it : Registries.ITEM) {
                if (it == Items.AIR) continue;
                Identifier id = Registries.ITEM.getId(it);
                String key = it.getTranslationKey();
                String ru = RuNames.item(it);
                String cur = Text.translatable(key).getString();
                list.add(new Entry(id, ru, norm(ru), norm(cur), id.getPath().toLowerCase(Locale.ROOT)));
            }
            all = list;
        }
        return all;
    }

    public static String norm(String s) {
        return Dorev.normalize(s);
    }

    private static int score(Entry e, String q, String qId) {
        String qUnd = q.replace(' ', '_');
        if (e.nRu.equals(q) || e.nCur.equals(q) || e.nId.equals(qId) || e.nId.equals(qUnd)) return 0;
        if (e.nRu.startsWith(q) || e.nCur.startsWith(q) || e.nId.startsWith(qId) || e.nId.startsWith(qUnd)) return 1;
        if (e.nRu.contains(q) || e.nCur.contains(q) || e.nId.contains(qId) || e.nId.contains(qUnd)) return 2;
        String[] tokens = q.split(" ");
        if (tokens.length > 1) {
            boolean ru = true, cur = true;
            for (String t : tokens) {
                if (!e.nRu.contains(t)) ru = false;
                if (!e.nCur.contains(t)) cur = false;
            }
            if (ru || cur) return 3;
        }
        return -1;
    }

    private record Scored(Entry e, int s) {}

    public static List<Entry> search(String query, int limit) {
        String q = norm(query);
        if (q.isEmpty()) return List.of();
        String qId = q.startsWith("minecraft:") ? q.substring(10) : q;
        List<Scored> found = new ArrayList<>();
        for (Entry e : all()) {
            int s = score(e, q, qId);
            if (s >= 0) found.add(new Scored(e, s));
        }
        found.sort(Comparator.comparingInt(Scored::s).thenComparingInt(x -> x.e().nRu().length()));
        List<Entry> out = new ArrayList<>();
        for (int i = 0; i < Math.min(limit, found.size()); i++) out.add(found.get(i).e());
        return out;
    }

    /** Точное совпадение с русским названием, названием на языке игры или идентификатором. */
    public static Entry exact(String query) {
        String q = norm(query);
        if (q.isEmpty()) return null;
        String qId = q.startsWith("minecraft:") ? q.substring(10) : q;
        String qUnd = q.replace(' ', '_');
        for (Entry e : all()) {
            if (e.nRu.equals(q) || e.nCur.equals(q) || e.nId.equals(qId) || e.nId.equals(qUnd)) return e;
        }
        return null;
    }
}
