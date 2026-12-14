package ru.ltclub.pult;

import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends BaseActivity {
    private TextView warning;
    private LinearLayout presetsBox;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        page(null);

        content.addView(header());

        warning = Ui.text(this, "", 14, Ui.ERR, false);
        warning.setBackground(Ui.bg(this, 0xFF2A1416, 0, 14));
        warning.setPadding(Ui.dp(this, 14), Ui.dp(this, 10), Ui.dp(this, 14), Ui.dp(this, 10));
        warning.setLayoutParams(Ui.fullWidth(this, 14));
        content.addView(warning);

        content.addView(Ui.section(this, "Управление игрой"));
        List<View> cells = new ArrayList<>();
        for (final LtCommand cmd : Commands.MAIN) {
            View cell = Ui.iconCell(this, cmd);
            cell.setOnClickListener(v -> send(cmd));
            cell.setOnLongClickListener(v -> showCode(cmd));
            cells.add(cell);
        }
        content.addView(Ui.grid(this, cells, 2, 104, 12));

        content.addView(Ui.section(this, "Назначение команды"));
        List<View> teams = new ArrayList<>();
        for (final Commands.Team team : Commands.TEAMS) {
            TextView b = Ui.text(this, team.title, 15, Ui.TEXT, true);
            b.setGravity(Gravity.CENTER);
            b.setSingleLine(true);
            b.setBackground(Ui.bg(this, team.color, 0, 16));
            b.setOnClickListener(v -> send(team.cmd));
            teams.add(b);
        }
        content.addView(Ui.grid(this, teams, 4, 58, 8));

        content.addView(Ui.section(this, "Настройки тагера"));
        content.addView(taggerCard());

        content.addView(Ui.section(this, "Инструменты"));
        List<View> tiles = new ArrayList<>();
        tiles.add(tile(R.drawable.ic_bolt, "Выстрел", ShotActivity.class));
        tiles.add(tile(R.drawable.ic_layers, "Паки команд", PacksActivity.class));
        tiles.add(tile(R.drawable.ic_repeat, "Повтор сигнала", RepeatActivity.class));
        tiles.add(tile(R.drawable.ic_tune, "Расширенные", AdvancedActivity.class));
        tiles.add(tile(R.drawable.ic_bulb, "RGB-лента", RgbActivity.class));
        content.addView(Ui.grid(this, tiles, 2, 64, 10));

        LinearLayout presetHead = new LinearLayout(this);
        presetHead.setOrientation(LinearLayout.HORIZONTAL);
        presetHead.setGravity(Gravity.CENTER_VERTICAL);
        TextView ps = Ui.section(this, "Пресеты");
        ps.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        LinearLayout.LayoutParams pslp = (LinearLayout.LayoutParams) ps.getLayoutParams();
        pslp.topMargin = Ui.dp(this, 22);
        pslp.bottomMargin = Ui.dp(this, 12);
        presetHead.addView(ps);
        TextView add = Ui.text(this, "+ Добавить", 15, Ui.ACCENT, true);
        add.setPadding(Ui.dp(this, 10), Ui.dp(this, 22), Ui.dp(this, 4), Ui.dp(this, 10));
        add.setOnClickListener(v -> editPreset(null));
        presetHead.addView(add);
        content.addView(presetHead);

        presetsBox = new LinearLayout(this);
        presetsBox.setOrientation(LinearLayout.VERTICAL);
        content.addView(presetsBox);

        TextView hint = Ui.text(this, "Долгое нажатие на пресет — переименовать или удалить.", 13, Ui.MUTED, false);
        hint.setLayoutParams(Ui.fullWidth(this, 10));
        content.addView(hint);
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh();
        buildPresets();
    }

    private boolean showCode(LtCommand cmd) {
        status.setTextColor(Ui.MUTED);
        status.setText(cmd.title + "  ·  код " + cmd.hex());
        return true;
    }

    private View tile(int icon, String title, final Class<?> target) {
        View t = Ui.navTile(this, icon, title);
        t.setOnClickListener(v -> startActivity(new Intent(this, target)));
        return t;
    }

    private View header() {
        LinearLayout h = new LinearLayout(this);
        h.setOrientation(LinearLayout.HORIZONTAL);
        h.setGravity(Gravity.CENTER_VERTICAL);
        h.addView(Ui.icon(this, R.drawable.ic_target, 52, 0xFFBDBDBD));
        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.setPadding(Ui.dp(this, 14), 0, 0, 0);
        texts.addView(Ui.text(this, "LT Пульт — ИК", 28, 0xFFE0E0E0, false));
        texts.addView(Ui.text(this, "LASERWAR · 8 / 9 Gen · MilesTag 2", 15, Ui.MUTED, false));
        h.addView(texts);
        return h;
    }

    /** Огонь по своим и мощность ИК-выстрела. */
    private View taggerCard() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(Ui.bg(this, Ui.CARD, 0, 18));
        int p = Ui.dp(this, 14);
        card.setPadding(p, p, p, p);

        card.addView(Ui.text(this, "Огонь по своим", 14, Ui.MUTED, false));
        List<View> ff = new ArrayList<>();
        TextView on = Ui.button(this, "Включить", 0xFFC62828, 50);
        on.setOnClickListener(v -> send(Commands.FRIENDLY_FIRE_ON));
        on.setOnLongClickListener(v -> showCode(Commands.FRIENDLY_FIRE_ON));
        TextView off = Ui.button(this, "Выключить", Ui.CELL, 50);
        off.setBackground(Ui.bg(this, Ui.CELL, Ui.STROKE, 14));
        off.setOnClickListener(v -> send(Commands.FRIENDLY_FIRE_OFF));
        off.setOnLongClickListener(v -> showCode(Commands.FRIENDLY_FIRE_OFF));
        ff.add(on);
        ff.add(off);
        LinearLayout ffGrid = Ui.grid(this, ff, 2, 50, 8);
        ffGrid.setLayoutParams(Ui.fullWidth(this, 6));
        card.addView(ffGrid);

        TextView pl = Ui.text(this, "Мощность ИК-выстрела, % (1–10 по 1, дальше по 5)", 14, Ui.MUTED, false);
        pl.setLayoutParams(Ui.fullWidth(this, 14));
        card.addView(pl);
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setLayoutParams(Ui.fullWidth(this, 6));
        TextView minus = Ui.button(this, "−", Ui.CELL, 50);
        minus.setTextSize(24);
        minus.setPadding(0, 0, 0, 0);
        minus.setLayoutParams(new LinearLayout.LayoutParams(Ui.dp(this, 50), Ui.dp(this, 50)));
        final EditText field = Ui.numberField(this, store.getInt("power", 5));
        LinearLayout.LayoutParams flp = new LinearLayout.LayoutParams(0, Ui.dp(this, 50), 1f);
        flp.leftMargin = Ui.dp(this, 8);
        flp.rightMargin = Ui.dp(this, 8);
        field.setLayoutParams(flp);
        TextView plus = Ui.button(this, "+", Ui.CELL, 50);
        plus.setTextSize(24);
        plus.setPadding(0, 0, 0, 0);
        plus.setLayoutParams(new LinearLayout.LayoutParams(Ui.dp(this, 50), Ui.dp(this, 50)));
        minus.setOnClickListener(v -> field.setText(String.valueOf(Commands.powerStep(Ui.readInt(field, 1, 100, 5), -1))));
        plus.setOnClickListener(v -> field.setText(String.valueOf(Commands.powerStep(Ui.readInt(field, 1, 100, 5), +1))));
        TextView set = Ui.button(this, "Установить", Ui.ACCENT, 50);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, Ui.dp(this, 50));
        slp.leftMargin = Ui.dp(this, 10);
        set.setLayoutParams(slp);
        set.setOnClickListener(v -> {
            int value = Ui.readInt(field, 1, 100, 5);
            field.setText(String.valueOf(value));
            store.putInt("power", value);
            send(Commands.power(value));
        });
        set.setOnLongClickListener(v -> showCode(Commands.power(Ui.readInt(field, 1, 100, 5))));
        row.addView(minus);
        row.addView(field);
        row.addView(plus);
        row.addView(set);
        card.addView(row);
        return card;
    }

    private void buildPresets() {
        presetsBox.removeAllViews();
        List<View> cells = new ArrayList<>();
        for (final Store.Preset p : store.presets()) {
            TextView b = Ui.text(this, p.number + ". " + p.name, 15, Ui.TEXT, true);
            b.setGravity(Gravity.CENTER_VERTICAL);
            b.setMaxLines(2);
            b.setPadding(Ui.dp(this, 14), 0, Ui.dp(this, 8), 0);
            b.setBackground(Ui.bg(this, Ui.CELL, Ui.STROKE, 14));
            b.setOnClickListener(v -> send(p.cmd()));
            b.setOnLongClickListener(v -> {
                editPreset(p);
                return true;
            });
            cells.add(b);
        }
        presetsBox.addView(Ui.grid(this, cells, 2, 54, 8));
    }

    /** p == null — добавить новый пресет. */
    private void editPreset(final Store.Preset p) {
        final List<Store.Preset> list = store.presets();
        int nextNumber = 1;
        for (Store.Preset x : list) nextNumber = Math.max(nextNumber, x.number + 1);

        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        final EditText number = Ui.numberField(this, p == null ? nextNumber : p.number);
        number.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, Ui.dp(this, 50)));
        final EditText name = new EditText(this);
        name.setSingleLine(true);
        name.setHint("Название");
        if (p != null) name.setText(p.name);
        TextView nl = Ui.text(this, "Номер пресета в тагере", 13, Ui.MUTED, false);
        TextView tl = Ui.text(this, "Название", 13, Ui.MUTED, false);
        tl.setPadding(0, Ui.dp(this, 12), 0, 0);
        box.addView(nl);
        box.addView(number);
        box.addView(tl);
        box.addView(name);

        android.app.AlertDialog.Builder d = Ui.dialog(this)
                .setTitle(p == null ? "Новый пресет" : "Пресет " + p.number)
                .setView(Picker.wrap(this, box))
                .setPositiveButton("Сохранить", (di, w) -> {
                    int n = Ui.readInt(number, 1, 255, p == null ? 1 : p.number);
                    String nm = name.getText().toString().trim();
                    if (nm.isEmpty()) nm = "Пресет " + n;
                    if (p != null) removeNumber(list, p.number);
                    removeNumber(list, n);
                    list.add(new Store.Preset(n, nm));
                    store.savePresets(list);
                    buildPresets();
                })
                .setNegativeButton("Отмена", null);
        if (p != null) {
            d.setNeutralButton("Удалить", (di, w) -> {
                removeNumber(list, p.number);
                store.savePresets(list);
                buildPresets();
            });
        }
        d.show();
    }

    private static void removeNumber(List<Store.Preset> list, int n) {
        for (int i = list.size() - 1; i >= 0; i--) if (list.get(i).number == n) list.remove(i);
    }

    private void refresh() {
        String problem = null;
        if (!remote.available()) {
            problem = "ИК-передатчик не найден. Команды отправляться не будут.";
        } else {
            String f = remote.frequencyProblem();
            if (f != null) problem = "Частота " + Remote.freqLabel(remote.freq()) + " может не поддерживаться. " + f
                    + " Сменить: Расширенные → Частота передачи.";
        }
        warning.setVisibility(problem == null ? View.GONE : View.VISIBLE);
        if (problem != null) warning.setText(problem);
    }
}
