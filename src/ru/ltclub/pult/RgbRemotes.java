package ru.ltclub.pult;

import java.util.ArrayList;
import java.util.List;

/**
 * Стандартные китайские пульты RGB-лент (протокол NEC, 38 кГц).
 * Коды в общепринятой записи (как выводит Arduino IRremote), по 4 кнопки в ряд — как на пульте.
 */
final class RgbRemotes {
    static final class Key {
        final String label;
        final long code;
        final int color; // 0 — служебная кнопка

        Key(String label, long code, int color) {
            this.label = label;
            this.code = code;
            this.color = color;
        }
    }

    static final class Layout {
        final String name;
        final String shortName;
        final List<Key> keys = new ArrayList<>();

        Layout(String name, String shortName) {
            this.name = name;
            this.shortName = shortName;
        }

        Layout k(String label, long code, int color) {
            keys.add(new Key(label, code, color));
            return this;
        }
    }

    private RgbRemotes() {}

    static final Layout KEYS24 = new Layout("Пульт на 24 кнопки", "24")
            .k("Ярче", 0x00F700FFL, 0).k("Темнее", 0x00F7807FL, 0).k("Выкл", 0x00F740BFL, 0).k("Вкл", 0x00F7C03FL, 0)
            .k("R", 0x00F720DFL, 0xFFE53935).k("G", 0x00F7A05FL, 0xFF43A047).k("B", 0x00F7609FL, 0xFF1E5BD8).k("W", 0x00F7E01FL, 0xFFEEEEEE)
            .k("", 0x00F710EFL, 0xFFF4511E).k("", 0x00F7906FL, 0xFF7CB342).k("", 0x00F750AFL, 0xFF3949AB).k("Flash", 0x00F7D02FL, 0)
            .k("", 0x00F730CFL, 0xFFFB8C00).k("", 0x00F7B04FL, 0xFF00ACC1).k("", 0x00F7708FL, 0xFF8E24AA).k("Strobe", 0x00F7F00FL, 0)
            .k("", 0x00F708F7L, 0xFFFFB300).k("", 0x00F78877L, 0xFF0097A7).k("", 0x00F748B7L, 0xFFAB47BC).k("Fade", 0x00F7C837L, 0)
            .k("", 0x00F728D7L, 0xFFFDD835).k("", 0x00F7A857L, 0xFF039BE5).k("", 0x00F76897L, 0xFFEC407A).k("Smooth", 0x00F7E817L, 0);

    static final Layout KEYS44 = new Layout("Пульт на 44 кнопки", "44")
            .k("Ярче", 0x00FF3AC5L, 0).k("Темнее", 0x00FFBA45L, 0).k("Пуск/пауза", 0x00FF827DL, 0).k("Вкл/выкл", 0x00FF02FDL, 0)
            .k("R", 0x00FF1AE5L, 0xFFE53935).k("G", 0x00FF9A65L, 0xFF43A047).k("B", 0x00FFA25DL, 0xFF1E5BD8).k("W", 0x00FF22DDL, 0xFFEEEEEE)
            .k("", 0x00FF2AD5L, 0xFFF4511E).k("", 0x00FFAA55L, 0xFF7CB342).k("", 0x00FF926DL, 0xFF3949AB).k("", 0x00FF12EDL, 0xFFF8BBD0)
            .k("", 0x00FF0AF5L, 0xFFFB8C00).k("", 0x00FF8A75L, 0xFF00ACC1).k("", 0x00FFB24DL, 0xFF8E24AA).k("", 0x00FF32CDL, 0xFFFCE4EC)
            .k("", 0x00FF38C7L, 0xFFFFB300).k("", 0x00FFB847L, 0xFF0097A7).k("", 0x00FF7887L, 0xFFAB47BC).k("", 0x00FFF807L, 0xFFB3E5FC)
            .k("", 0x00FF18E7L, 0xFFFDD835).k("", 0x00FF9867L, 0xFF039BE5).k("", 0x00FF58A7L, 0xFFEC407A).k("", 0x00FFD827L, 0xFF81D4FA)
            .k("R+", 0x00FF28D7L, 0).k("G+", 0x00FFA857L, 0).k("B+", 0x00FF6897L, 0).k("Быстрее", 0x00FFE817L, 0)
            .k("R−", 0x00FF08F7L, 0).k("G−", 0x00FF8877L, 0).k("B−", 0x00FF48B7L, 0).k("Медленнее", 0x00FFC837L, 0)
            .k("DIY1", 0x00FF30CFL, 0).k("DIY2", 0x00FFB04FL, 0).k("DIY3", 0x00FF708FL, 0).k("Auto", 0x00FFF00FL, 0)
            .k("DIY4", 0x00FF10EFL, 0).k("DIY5", 0x00FF906FL, 0).k("DIY6", 0x00FF50AFL, 0).k("Flash", 0x00FFD02FL, 0)
            .k("Jump3", 0x00FF20DFL, 0).k("Jump7", 0x00FFA05FL, 0).k("Fade3", 0x00FF609FL, 0).k("Fade7", 0x00FFE01FL, 0);

    static final Layout[] ALL = {KEYS24, KEYS44};

    /** Подпись для команды: у цветных кнопок без текста — "цвет 3" (номер в раскладке). */
    static String label(Layout l, int index) {
        Key k = l.keys.get(index);
        return k.label.isEmpty() ? "цвет " + (index + 1) : k.label;
    }

    static LtCommand cmd(Layout l, int index) {
        return LtCommand.nec("Лента " + l.shortName + ": " + label(l, index), l.keys.get(index).code);
    }
}
