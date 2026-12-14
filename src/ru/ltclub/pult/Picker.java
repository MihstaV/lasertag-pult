package ru.ltclub.pult;

import android.app.Activity;
import android.widget.EditText;
import android.widget.LinearLayout;

import java.util.ArrayList;
import java.util.List;

/** Диалог выбора команды для паков и повторяющегося сигнала. */
final class Picker {
    interface Callback {
        void onPicked(LtCommand cmd);
    }

    interface IntCallback {
        void onValue(int v);
    }

    private Picker() {}

    static void show(final Activity a, final Callback cb) {
        final Store store = Store.get(a);
        final List<String> labels = new ArrayList<>();
        final List<Runnable> actions = new ArrayList<>();

        labels.add("Управление игрой");
        actions.add(() -> pickFrom(a, "Управление игрой", Commands.MAIN, cb));

        labels.add("Назначение команды");
        actions.add(() -> {
            List<LtCommand> l = new ArrayList<>();
            for (Commands.Team t : Commands.TEAMS) l.add(t.cmd);
            pickFrom(a, "Назначение команды", l, cb);
        });

        labels.add("Пресеты");
        actions.add(() -> {
            List<LtCommand> l = new ArrayList<>();
            for (Store.Preset p : store.presets()) l.add(p.cmd());
            pickFrom(a, "Пресеты", l, cb);
        });

        labels.add("Огонь по своим");
        actions.add(() -> pickFrom(a, "Огонь по своим",
                java.util.Arrays.asList(Commands.FRIENDLY_FIRE_ON, Commands.FRIENDLY_FIRE_OFF), cb));

        labels.add("Выстрел (настройки с экрана «Выстрел»)");
        actions.add(() -> cb.onPicked(store.shotCmd()));

        labels.add("Аномалия: +здоровье…");
        actions.add(() -> askNumber(a, "Аномалия: сколько здоровья добавить", 1, 255,
                store.getInt("anomaly", 10), v -> cb.onPicked(Commands.anomaly(v))));

        labels.add("Радиация: −здоровье…");
        actions.add(() -> askNumber(a, "Радиация: сколько здоровья отнять", 1, 255,
                store.getInt("radiation", 10), v -> cb.onPicked(Commands.radiation(v))));

        labels.add("Мощность выстрела…");
        actions.add(() -> askNumber(a, "Мощность выстрела, %", 1, 100, store.getInt("power", 5),
                v -> cb.onPicked(Commands.power(v))));

        labels.add("Подбор с базы…");
        actions.add(() -> askNumber(a, "Номер базы", 0, 15, store.getInt("pickup_base", 0), base -> {
            List<LtCommand> l = new ArrayList<>();
            for (int k = 0; k < Commands.PICKUPS.length; k++) l.add(Commands.pickup(k, base));
            pickFrom(a, "База " + base, l, cb);
        }));

        labels.add("Для одного цвета команды");
        actions.add(() -> {
            List<LtCommand> l = new ArrayList<>();
            for (int act = 0; act < Commands.TARGET_ACTIONS.length; act++)
                for (int t = 0; t < 4; t++) l.add(Commands.teamAction(act, t));
            pickFrom(a, "Для одного цвета команды", l, cb);
        });

        labels.add("Для одного игрока (ID)…");
        actions.add(() -> askNumber(a, "ID игрока", 0, 127, store.getInt("target_id", 1), id -> {
            List<LtCommand> l = new ArrayList<>();
            for (int act = 0; act < Commands.TARGET_ACTIONS.length; act++) l.add(Commands.playerAction(act, id));
            pickFrom(a, "Игрок ID " + id, l, cb);
        }));

        labels.add("Звук на тагере…");
        actions.add(() -> askNumber(a, "Номер звука", 0, 255, store.getInt("sound", 1),
                v -> cb.onPicked(Commands.sound(v))));

        for (final Commands.Group g : Commands.ADVANCED) {
            labels.add(g.title);
            actions.add(() -> pickFrom(a, g.title, g.items, cb));
        }

        for (final RgbRemotes.Layout l : RgbRemotes.ALL) {
            labels.add("RGB-лента: " + l.name.toLowerCase());
            actions.add(() -> {
                List<LtCommand> cmds = new ArrayList<>();
                for (int i = 0; i < l.keys.size(); i++) cmds.add(RgbRemotes.cmd(l, i));
                pickFrom(a, l.name, cmds, cb);
            });
        }

        labels.add("RGB-лента: свой код NEC…");
        actions.add(() -> {
            final EditText e = new EditText(a);
            e.setHint("например 00F7C03F");
            e.setSingleLine(true);
            Ui.dialog(a)
                    .setTitle("Код NEC (8 HEX-цифр)")
                    .setView(wrap(a, e))
                    .setPositiveButton("OK", (d, w) -> {
                        Long v = RgbActivity.parseNec(e.getText().toString());
                        if (v != null) cb.onPicked(LtCommand.nec("NEC " + String.format("%08X", v), v));
                    })
                    .setNegativeButton("Отмена", null)
                    .show();
        });

        labels.add("Своя команда (HEX)…");
        actions.add(() -> askHex(a, cb));

        Ui.dialog(a)
                .setTitle("Выберите команду")
                .setItems(labels.toArray(new String[0]), (d, which) -> actions.get(which).run())
                .setNegativeButton("Отмена", null)
                .show();
    }

    private static void pickFrom(Activity a, String title, final List<LtCommand> items, final Callback cb) {
        String[] names = new String[items.size()];
        for (int i = 0; i < names.length; i++) names[i] = items.get(i).title;
        Ui.dialog(a)
                .setTitle(title)
                .setItems(names, (d, which) -> cb.onPicked(items.get(which)))
                .setNegativeButton("Отмена", null)
                .show();
    }

    static void askNumber(Activity a, String title, final int min, final int max, int def, final IntCallback cb) {
        final EditText e = Ui.numberField(a, def);
        e.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, Ui.dp(a, 52)));
        Ui.dialog(a)
                .setTitle(title + " (" + min + "–" + max + ")")
                .setView(wrap(a, e))
                .setPositiveButton("OK", (d, w) -> cb.onValue(Ui.readInt(e, min, max, def)))
                .setNegativeButton("Отмена", null)
                .show();
    }

    private static void askHex(Activity a, final Callback cb) {
        final EditText e = new EditText(a);
        e.setHint("например 83 05 E8");
        e.setSingleLine(true);
        Ui.dialog(a)
                .setTitle("Своя команда (HEX)")
                .setView(wrap(a, e))
                .setPositiveButton("OK", (d, w) -> {
                    byte[] b = LtCommand.parseHex(e.getText().toString());
                    if (b != null) cb.onPicked(new LtCommand("HEX " + LtCommand.hex(b), b, b.length * 8));
                })
                .setNegativeButton("Отмена", null)
                .show();
    }

    static LinearLayout wrap(Activity a, android.view.View v) {
        LinearLayout box = new LinearLayout(a);
        int p = Ui.dp(a, 22);
        box.setPadding(p, Ui.dp(a, 8), p, 0);
        box.addView(v);
        return box;
    }
}
