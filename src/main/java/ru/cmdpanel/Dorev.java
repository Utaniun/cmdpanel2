package ru.cmdpanel;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Упрощённый конвертер в орфографию до 1918 года: ъ на конце слов после
 * твёрдых согласных, і перед гласными, ѣ и ѳ по словарю основ.
 * Основной интерфейс переведён вручную (ru_dorev.json); конвертер нужен
 * для названий из игры и описаний.
 */
public final class Dorev {
    private static final String VOWELS = "аеёиіоуыэюяйѣ";
    private static final String CONSONANTS = "бвгджзклмнпрстфхцчшщѳ";
    private static final Pattern WORD = Pattern.compile("[\\u0400-\\u04FF]+");
    private static final Map<String, String> STEMS = new LinkedHashMap<>();
    private static final Map<String, String> WORDS = new HashMap<>();
    /** Слова, которые в старину назывались иначе (форма современная -> форма старая). */
    private static final Map<String, String> LEXICON = new HashMap<>();

    static {
        String[][] st = {
            {"бел", "бѣл"}, {"ветр", "вѣтр"}, {"ветк", "вѣтк"}, {"снег", "снѣг"}, {"снеж", "снѣж"},
            {"свет", "свѣт"}, {"цвет", "цвѣт"}, {"лес", "лѣс"}, {"хлеб", "хлѣб"}, {"звезд", "звѣзд"},
            {"мест", "мѣст"}, {"сетк", "сѣтк"}, {"сено", "сѣно"}, {"цел", "цѣл"}, {"след", "слѣд"},
            {"метк", "мѣтк"}, {"эфир", "эѳир"}, {"миф", "миѳ"}, {"федор", "ѳедор"},
            {"орфограф", "орѳограф"}, {"арифметик", "ариѳметик"}, {"кафедр", "каѳедр"}
        };
        for (String[] s : st) STEMS.put(s[0], s[1]);
        String[][] w = {
            {"нет", "нѣт"}, {"где", "гдѣ"}, {"тебе", "тебѣ"}, {"себе", "себѣ"}, {"мне", "мнѣ"},
            {"после", "послѣ"}, {"слева", "слѣва"}, {"налево", "налѣво"}, {"цена", "цѣна"},
            {"серый", "сѣрый"}, {"серая", "сѣрая"}, {"серое", "сѣрое"}, {"серые", "сѣрые"}
        };
        for (String[] s : w) WORDS.put(s[0], s[1]);
        String[][] lex = {
            // правило -> законъ
            {"правило", "закон"}, {"правила", "законы"}, {"правил", "законов"}, {"правилу", "закону"},
            {"правилом", "законом"}, {"правиле", "законѣ"}, {"правилами", "законами"},
            {"правилам", "законам"}, {"правилах", "законах"},
            // команда -> приказъ
            {"команда", "приказ"}, {"команды", "приказы"}, {"команд", "приказов"}, {"команду", "приказ"},
            {"командой", "приказом"}, {"команде", "приказѣ"}, {"командами", "приказами"},
            {"командам", "приказам"}, {"командах", "приказах"},
            // инвентарь -> имущество
            {"инвентарь", "имущество"}, {"инвентаря", "имущества"}, {"инвентарю", "имуществу"},
            {"инвентарём", "имуществом"}, {"инвентарем", "имуществом"}, {"инвентаре", "имуществѣ"}
        };
        for (String[] s : lex) LEXICON.put(s[0], s[1]);
    }

    private Dorev() {}

    public static String convert(String s) {
        Matcher m = WORD.matcher(s);
        StringBuilder sb = new StringBuilder();
        while (m.find()) m.appendReplacement(sb, Matcher.quoteReplacement(word(m.group())));
        m.appendTail(sb);
        return sb.toString();
    }

    private static String word(String w) {
        String low = w.toLowerCase(Locale.ROOT);
        char[] o = low.toCharArray();
        String lexical = LEXICON.get(low);
        if (lexical != null) {
            o = lexical.toCharArray();
        }
        String whole = lexical != null ? null : WORDS.get(low);
        if (whole != null) {
            o = whole.toCharArray();
        } else {
            for (Map.Entry<String, String> e : lexical != null ? Map.<String, String>of().entrySet() : STEMS.entrySet()) {
                if (low.startsWith(e.getKey())) {
                    String r = e.getValue();
                    for (int i = 0; i < r.length(); i++) o[i] = r.charAt(i);
                    break;
                }
            }
        }
        for (int i = 0; i + 1 < o.length; i++) {
            if (o[i] == 'и' && VOWELS.indexOf(o[i + 1]) >= 0) o[i] = 'і';
        }
        boolean addHard = CONSONANTS.indexOf(o[o.length - 1]) >= 0;
        char[] out = new char[o.length + (addHard ? 1 : 0)];
        System.arraycopy(o, 0, out, 0, o.length);
        if (addHard) out[o.length] = 'ъ';
        for (int i = 0; i < w.length() && i < out.length; i++) {
            if (Character.isUpperCase(w.charAt(i))) out[i] = Character.toUpperCase(out[i]);
        }
        if (addHard && w.length() > 1 && w.equals(w.toUpperCase(Locale.ROOT))) out[out.length - 1] = 'Ъ';
        return new String(out);
    }

    /** Приводит текст к виду для поиска: без ё, ѣ, і, ѳ и конечных ъ. */
    public static String normalize(String s) {
        String t = s.toLowerCase(Locale.ROOT)
                .replace('ё', 'е').replace('ѣ', 'е').replace('і', 'и').replace('ѳ', 'ф').replace('ѵ', 'и');
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < t.length(); i++) {
            char c = t.charAt(i);
            if (c == 'ъ' && (i + 1 == t.length() || !Character.isLetter(t.charAt(i + 1)))) continue;
            sb.append(c);
        }
        return sb.toString().replaceAll("\\s+", " ").trim();
    }
}
