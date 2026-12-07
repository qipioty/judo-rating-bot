package com.github.qipioty.judobot.service;

import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Component;

@Component
public class Transliterator {

    private static final Map<Character, String> MAP = Map.ofEntries(
            Map.entry('а', "a"), Map.entry('б', "b"), Map.entry('в', "v"),
            Map.entry('г', "g"), Map.entry('д', "d"), Map.entry('е', "e"),
            Map.entry('ё', "e"), Map.entry('ж', "zh"), Map.entry('з', "z"),
            Map.entry('и', "i"), Map.entry('й', "y"), Map.entry('к', "k"),
            Map.entry('л', "l"), Map.entry('м', "m"), Map.entry('н', "n"),
            Map.entry('о', "o"), Map.entry('п', "p"), Map.entry('р', "r"),
            Map.entry('с', "s"), Map.entry('т', "t"), Map.entry('у', "u"),
            Map.entry('ф', "f"), Map.entry('х', "kh"), Map.entry('ц', "ts"),
            Map.entry('ч', "ch"), Map.entry('ш', "sh"), Map.entry('щ', "shch"),
            Map.entry('ъ', ""), Map.entry('ы', "y"), Map.entry('ь', ""),
            Map.entry('э', "e"), Map.entry('ю', "yu"), Map.entry('я', "ya"));

    public boolean hasCyrillic(String text) {
        return text.matches(".*[а-яА-ЯёЁ].*");
    }

    public Set<String> candidates(String text) {
        String base = transliterate(text);
        Set<String> result = new LinkedHashSet<>();
        result.add(base);
        result.add(base.replace("kh", "h").replace("Kh", "H"));
        result.add(base.replace("ya", "ia").replace("yu", "iu"));
        return result;
    }

    private String transliterate(String text) {
        StringBuilder result = new StringBuilder();
        for (char ch : text.toCharArray()) {
            String latin = MAP.get(Character.toLowerCase(ch));
            if (latin == null) {
                result.append(ch);
            } else if (Character.isUpperCase(ch) && !latin.isEmpty()) {
                result.append(Character.toUpperCase(latin.charAt(0)))
                        .append(latin.substring(1));
            } else {
                result.append(latin);
            }
        }
        return result.toString();
    }
}