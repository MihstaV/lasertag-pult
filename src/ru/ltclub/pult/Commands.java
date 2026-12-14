package ru.ltclub.pult;

import java.util.Arrays;
import java.util.List;

/**
 * Коды команд взяты из программы LASERWAR LASERTAG (класс LASERTAG.Devices.Commands,
 * страница TestGun для выстрела). Системное сообщение MilesTag 2: [тип][значение][0xE8].
 */
final class Commands {
    private Commands() {}

    static final class Group {
        final String key;
        final String title;
        final List<LtCommand> items;

        Group(String key, String title, LtCommand... items) {
            this.key = key;
            this.title = title;
            this.items = Arrays.asList(items);
        }
    }

    static final class Team {
        final String title;
        final int color;
        final LtCommand cmd;

        Team(String title, int color, LtCommand cmd) {
            this.title = title;
            this.color = color;
            this.cmd = cmd;
        }
    }

    static final List<LtCommand> MAIN = Arrays.asList(
            new LtCommand("Новая игра", R.drawable.ic_play, 0x83, 0x05, 0xE8),
            new LtCommand("Полный боезапас", R.drawable.ic_ammo, 0x83, 0x06, 0xE8),
            new LtCommand("Убить игрока", R.drawable.ic_kill, 0x83, 0x00, 0xE8),
            new LtCommand("Двойное здоровье", R.drawable.ic_shield, 0x83, 0x22, 0xE8)
    );

    static final String[] TEAM_NAMES = {"Красные", "Синие", "Жёлтые", "Зелёные"};
    static final int[] TEAM_COLORS = {0xFFD0353A, 0xFF2F6FD0, 0xFFB08A00, 0xFF2E8B45};

    static final List<Team> TEAMS = Arrays.asList(
            new Team(TEAM_NAMES[0], TEAM_COLORS[0], new LtCommand("Команда: красные", 0, 0xA9, 0x00, 0xE8)),
            new Team(TEAM_NAMES[1], TEAM_COLORS[1], new LtCommand("Команда: синие", 0, 0xA9, 0x01, 0xE8)),
            new Team(TEAM_NAMES[2], TEAM_COLORS[2], new LtCommand("Команда: жёлтые", 0, 0xA9, 0x02, 0xE8)),
            new Team(TEAM_NAMES[3], TEAM_COLORS[3], new LtCommand("Команда: зелёные", 0, 0xA9, 0x03, 0xE8))
    );

    /**
     * Команда из двух байтов; третий — как в прошивке пульта Smart PRO:
     * первый байт меньше 0xB0 → 0xE8, иначе XOR первых двух.
     */
    static LtCommand cmd(String title, int b0, int b1) {
        int b2 = b0 < 0xB0 ? 0xE8 : (b0 ^ b1) & 0xFF;
        return new LtCommand(title, 0, b0 & 0xFF, b1 & 0xFF, b2);
    }

    static final List<Group> ADVANCED = Arrays.asList(
            new Group("game", "Игра",
                    new LtCommand("Очистить статистику", 0, 0x83, 0x14, 0xE8),
                    new LtCommand("Старт с задержкой", 0, 0x83, 0x0C, 0xE8),
                    new LtCommand("Возрождение", 0, 0x83, 0x04, 0xE8),
                    new LtCommand("Полное здоровье", 0, 0x83, 0x0D, 0xE8),
                    new LtCommand("Конец игры", 0, 0x83, 0x07, 0xE8),
                    new LtCommand("Сбросить часы игрока", 0, 0x83, 0x08, 0xE8),
                    new LtCommand("Тест датчиков", 0, 0x83, 0x15, 0xE8)),
            new Group("player", "Игрок",
                    new LtCommand("Оглушить", 0, 0x83, 0x16, 0xE8),
                    new LtCommand("Обезоружить", 0, 0x83, 0x17, 0xE8),
                    new LtCommand("Ярость (+урон)", 0, 0x83, 0x20, 0xE8),
                    new LtCommand("Перевязка", 0, 0x83, 0x23, 0xE8),
                    new LtCommand("Взорвать игрока", 0, 0x83, 0x0B, 0xE8),
                    new LtCommand("Цвет синий ⇄ красный", 0, 0x83, 0x09, 0xE8),
                    new LtCommand("Вампир: вкл", 0, 0x83, 0xFD, 0xE8),
                    new LtCommand("Вампир: выкл", 0, 0x83, 0xFC, 0xE8)),
            new Group("scenario", "Сценарии",
                    new LtCommand("Захват точки", 0, 0x83, 0x11, 0xE8),
                    new LtCommand("Разминировать бомбу", 0, 0x83, 0x12, 0xE8)),
            new Group("health", "Здоровье",
                    new LtCommand("+1 здоровья", 0, 0x80, 0x01, 0xE8),
                    new LtCommand("+5 здоровья", 0, 0x80, 0x05, 0xE8),
                    new LtCommand("+10 здоровья", 0, 0x80, 0x0A, 0xE8),
                    new LtCommand("+50 здоровья", 0, 0x80, 0x32, 0xE8),
                    new LtCommand("+100 здоровья", 0, 0x80, 0x64, 0xE8)),
            new Group("ammo", "Патроны и магазины",
                    new LtCommand("+10 патронов", 0, 0x81, 0x0A, 0xE8),
                    new LtCommand("+50 патронов", 0, 0x81, 0x32, 0xE8),
                    new LtCommand("+100 патронов", 0, 0x81, 0x64, 0xE8),
                    new LtCommand("+1 магазин", 0, 0x8A, 0x01, 0xE8),
                    new LtCommand("+2 магазина", 0, 0x8A, 0x02, 0xE8),
                    new LtCommand("+5 магазинов", 0, 0x8A, 0x05, 0xE8),
                    new LtCommand("+10 магазинов", 0, 0x8A, 0x0A, 0xE8)),
            new Group("tagger", "Настройки тагера",
                    new LtCommand("Мощность: помещение (49%)", 0, 0x83, 0xF8, 0xE8),
                    new LtCommand("Мощность: улица (99%)", 0, 0x83, 0xF9, 0xE8),
                    new LtCommand("Мощность 49 ⇄ 99%", 0, 0x83, 0x0E, 0xE8),
                    new LtCommand("Скорострельность 750 в/мин", 0, 0x83, 0x21, 0xE8),
                    new LtCommand("Wi-Fi: вкл", 0, 0x83, 0xFB, 0xE8),
                    new LtCommand("Wi-Fi: выкл", 0, 0x83, 0xFA, 0xE8))
    );

    /** Огонь по своим (на главном экране). */
    static final LtCommand FRIENDLY_FIRE_ON = new LtCommand("Огонь по своим: вкл", 0, 0xC4, 0xFF, 0x3B);
    static final LtCommand FRIENDLY_FIRE_OFF = new LtCommand("Огонь по своим: выкл", 0, 0xC4, 0x00, 0xC4);

    static final int RADIATION = 0xA0;
    static final int ANOMALY = 0xA1;

    /** Радиация: отнимает n здоровья у игроков рядом. */
    static LtCommand radiation(int n) {
        return new LtCommand("Радиация −" + n, 0, RADIATION, n & 0xFF, 0xE8);
    }

    /** Аномалия: добавляет n здоровья игрокам рядом. */
    static LtCommand anomaly(int n) {
        return new LtCommand("Аномалия +" + n, 0, ANOMALY, n & 0xFF, 0xE8);
    }

    /** Ступени мощности как на пульте Pro: 1..10 по 1%, дальше по 5% до 100. */
    static final int[] POWER_STEPS = {1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 15, 20, 25, 30, 35, 40, 45, 50,
            55, 60, 65, 70, 75, 80, 85, 90, 95, 100};

    /** Мощность выстрела 1..100%: A5 NN E8 (из прошивки Smart PRO Remote v1.14). */
    static LtCommand power(int percent) {
        return cmd("Мощность выстрела " + percent + "%", 0xA5, percent);
    }

    /** Следующая/предыдущая ступень мощности (dir = +1 / −1). */
    static int powerStep(int value, int dir) {
        int[] s = POWER_STEPS;
        if (dir > 0) {
            for (int v : s) if (v > value) return v;
            return s[s.length - 1];
        }
        for (int i = s.length - 1; i >= 0; i--) if (s[i] < value) return s[i];
        return s[0];
    }

    /** Действия для одного цвета команды (B4..B7) и одного игрока по ID (B8..BB). */
    static final String[] TARGET_ACTIONS = {"Возродить", "Пауза", "Убить", "Полный боезапас"};

    static LtCommand teamAction(int action, int team) {
        return cmd(TARGET_ACTIONS[action] + ": " + TEAM_NAMES[team & 3].toLowerCase(), 0xB4 + action, team & 3);
    }

    static LtCommand playerAction(int action, int playerId) {
        return cmd(TARGET_ACTIONS[action] + ": игрок ID " + (playerId & 0x7F), 0xB8 + action, playerId & 0x7F);
    }

    /** Здоровье всем игрокам одного цвета: B0..B3, значение со знаком (старший бит — минус). */
    static LtCommand teamHealth(int team, int delta) {
        int v = delta >= 0 ? Math.min(delta, 127) : 0x80 | Math.min(-delta, 127);
        String sign = delta >= 0 ? "+" : "−";
        return cmd(TEAM_NAMES[team & 3] + ": " + sign + Math.abs(delta) + " здоровья", 0xB0 + (team & 3), v);
    }

    /** Подбор с игровой базы (MilesTag 2): 8A магазин, 8B аптечка, 8C флаг; NN = номер базы 0..15. */
    static final String[] PICKUPS = {"Магазин", "Аптечка", "Флаг"};

    static LtCommand pickup(int kind, int baseId) {
        return cmd("Подбор: " + PICKUPS[kind].toLowerCase() + " · база " + (baseId & 0x0F), 0x8A + kind, baseId & 0x0F);
    }

    /** Проиграть звук на тагере: AA NN E8. */
    static LtCommand sound(int n) {
        return cmd("Звук №" + n, 0xAA, n);
    }

    static LtCommand preset(int number, String name) {
        return new LtCommand("Пресет " + number + ". " + name, 0, 0xA8, number & 0xFF, 0xE8);
    }

    /** Таблица урона MilesTag 2 (индекс 0..15 передаётся в выстреле). */
    static final int[] DAMAGE = {1, 2, 4, 5, 7, 10, 15, 17, 20, 25, 30, 35, 40, 50, 75, 100};

    /**
     * Выстрел MilesTag 2, 14 бит: 0 + ID игрока (7 бит), команда (2 бита), индекс урона (4 бита).
     * Так же формирует пакет LASERTAG (TestGun): [ID][команда*64 + урон*4].
     */
    static LtCommand shot(int playerId, int team, int damageIndex) {
        int b0 = playerId & 0x7F;
        int b1 = ((team & 3) << 6) | ((damageIndex & 0x0F) << 2);
        String title = "Выстрел · ID " + (playerId & 0x7F) + " · " + TEAM_NAMES[team & 3]
                + " · урон " + DAMAGE[damageIndex & 0x0F];
        return new LtCommand(title, new byte[]{(byte) b0, (byte) b1}, 14);
    }
}
