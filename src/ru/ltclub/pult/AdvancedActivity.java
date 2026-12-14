package ru.ltclub.pult;

import android.graphics.Typeface;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

public class AdvancedActivity extends BaseActivity {

    interface ValueCommand {
        LtCommand make(int value);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        page("Расширенные команды");

        content.addView(Ui.collapsible(this, store, "radanom", "Радиация и аномалия", radAnomBody()));
        content.addView(Ui.collapsible(this, store, "pickup", "Подбор с базы", pickupBody()));
        content.addView(Ui.collapsible(this, store, "team", "Для одного цвета команды", teamBody()));
        content.addView(Ui.collapsible(this, store, "target", "Для одного игрока (по ID)", playerBody()));

        for (Commands.Group g : Commands.ADVANCED) {
            List<View> cells = new ArrayList<>();
            for (final LtCommand cmd : g.items) {
                View cell = Ui.textCell(this, cmd);
                cell.setOnClickListener(v -> send(cmd));
                cells.add(cell);
            }
            content.addView(Ui.collapsible(this, store, g.key, g.title, Ui.grid(this, cells, 2, 72, 10)));
        }

        content.addView(Ui.collapsible(this, store, "sound", "Звук на тагере",
                valueRow("Номер звука", "sound", 1, 0, 255, Commands::sound, Ui.ACCENT)));
        content.addView(Ui.collapsible(this, store, "hex", "Своя команда (HEX)", customCommand()));
        content.addView(Ui.collapsible(this, store, "freq", "Частота передачи", freqBody()));

        TextView note = Ui.text(this,
                "Коды взяты из программы LASERWAR LASERTAG и прошивки пульта Smart PRO Remote v1.14.",
                13, Ui.MUTED, false);
        note.setLayoutParams(Ui.fullWidth(this, 18));
        content.addView(note);
    }

    // ---------- радиация / аномалия ----------

    private View radAnomBody() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.addView(valueRow("Аномалия: +здоровье", "anomaly", 10, 1, 255, Commands::anomaly, 0xFF2E7D32));
        View r = valueRow("Радиация: −здоровье", "radiation", 10, 1, 255, Commands::radiation, 0xFFC62828);
        r.setLayoutParams(Ui.fullWidth(this, 12));
        box.addView(r);
        TextView hint = Ui.text(this,
                "Действует на игроков рядом, как точка «Аномалия»/«Радиация». Для аптечки — «Повтор сигнала».",
                13, Ui.MUTED, false);
        hint.setLayoutParams(Ui.fullWidth(this, 10));
        box.addView(hint);
        return box;
    }

    /** Строка: подпись, поле с числом и кнопка «Отправить». */
    private View valueRow(String label, final String key, int def, final int min, final int max,
                          final ValueCommand make, int color) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.addView(Ui.text(this, label, 15, Ui.TEXT, true));
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setLayoutParams(Ui.fullWidth(this, 8));
        final EditText field = Ui.numberField(this, store.getInt(key, def));
        field.setLayoutParams(new LinearLayout.LayoutParams(0, Ui.dp(this, 54), 1f));
        row.addView(field);
        TextView send = Ui.button(this, "Отправить", color, 54);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, Ui.dp(this, 54));
        slp.leftMargin = Ui.dp(this, 10);
        send.setLayoutParams(slp);
        send.setOnClickListener(v -> {
            int value = Ui.readInt(field, min, max, def);
            field.setText(String.valueOf(value));
            store.putInt(key, value);
            send(make.make(value));
        });
        row.addView(send);
        box.addView(row);
        return box;
    }

    // ---------- частота ----------

    private View freqBody() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        final List<TextView> chips = new ArrayList<>();
        List<View> views = new ArrayList<>();
        final Runnable paint = () -> {
            for (int i = 0; i < chips.size(); i++) {
                boolean sel = Remote.FREQS[i] == remote.freq();
                chips.get(i).setBackground(Ui.bg(this, sel ? Ui.ACCENT : Ui.CELL, sel ? 0 : Ui.STROKE, 14));
            }
        };
        for (int i = 0; i < Remote.FREQS.length; i++) {
            final int f = Remote.FREQS[i];
            TextView c = Ui.button(this, Remote.freqLabel(f), Ui.CELL, 52);
            c.setOnClickListener(v -> {
                remote.setFreq(f);
                paint.run();
                String problem = remote.frequencyProblem();
                onResult(problem == null ? "Частота: " + Remote.freqLabel(f)
                        : "Частота " + Remote.freqLabel(f) + " может не поддерживаться. " + problem, problem == null);
            });
            chips.add(c);
            views.add(c);
        }
        box.addView(Ui.grid(this, views, Remote.FREQS.length, 52, 8));
        paint.run();
        TextView hint = Ui.text(this, "Для тагеров LASERWAR — 56 кГц. RGB-лента всегда шлётся на 38 кГц.",
                13, Ui.MUTED, false);
        hint.setLayoutParams(Ui.fullWidth(this, 10));
        box.addView(hint);
        return box;
    }

    // ---------- для одного цвета команды ----------

    private int targetTeam;

    private View teamBody() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        targetTeam = store.getInt("target_team", 0);

        final List<TextView> chips = new ArrayList<>();
        List<View> chipViews = new ArrayList<>();
        final Runnable paint = () -> {
            for (int i = 0; i < chips.size(); i++) {
                boolean sel = i == targetTeam;
                chips.get(i).setBackground(Ui.bg(this, Commands.TEAM_COLORS[i], sel ? Ui.TEXT : 0, 14));
                chips.get(i).setAlpha(sel ? 1f : 0.45f);
            }
        };
        for (int i = 0; i < 4; i++) {
            final int t = i;
            TextView c = Ui.text(this, Commands.TEAM_NAMES[i], 14, Ui.TEXT, true);
            c.setGravity(Gravity.CENTER);
            c.setSingleLine(true);
            c.setOnClickListener(v -> {
                targetTeam = t;
                store.putInt("target_team", t);
                paint.run();
            });
            chips.add(c);
            chipViews.add(c);
        }
        box.addView(Ui.grid(this, chipViews, 4, 48, 8));
        paint.run();

        List<View> acts = new ArrayList<>();
        for (int a = 0; a < Commands.TARGET_ACTIONS.length; a++) {
            final int act = a;
            TextView b = Ui.button(this, Commands.TARGET_ACTIONS[a], Ui.CELL, 56);
            b.setBackground(Ui.bg(this, Ui.CELL, Ui.STROKE, 14));
            b.setOnClickListener(v -> send(Commands.teamAction(act, targetTeam)));
            acts.add(b);
        }
        LinearLayout actGrid = Ui.grid(this, acts, 2, 56, 8);
        actGrid.setLayoutParams(Ui.fullWidth(this, 10));
        box.addView(actGrid);

        TextView hpLabel = Ui.text(this, "Здоровье всем игрокам этого цвета (1–127)", 14, Ui.MUTED, false);
        hpLabel.setLayoutParams(Ui.fullWidth(this, 14));
        box.addView(hpLabel);
        LinearLayout hpRow = new LinearLayout(this);
        hpRow.setOrientation(LinearLayout.HORIZONTAL);
        hpRow.setLayoutParams(Ui.fullWidth(this, 6));
        final EditText hp = Ui.numberField(this, store.getInt("team_hp", 10));
        hp.setLayoutParams(new LinearLayout.LayoutParams(0, Ui.dp(this, 54), 1f));
        hpRow.addView(hp);
        TextView plus = Ui.button(this, "+ здоровье", 0xFF2E7D32, 54);
        LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, Ui.dp(this, 54));
        plp.leftMargin = Ui.dp(this, 8);
        plus.setLayoutParams(plp);
        TextView minus = Ui.button(this, "− здоровье", 0xFFC62828, 54);
        LinearLayout.LayoutParams mlp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, Ui.dp(this, 54));
        mlp.leftMargin = Ui.dp(this, 8);
        minus.setLayoutParams(mlp);
        plus.setOnClickListener(v -> sendTeamHp(hp, +1));
        minus.setOnClickListener(v -> sendTeamHp(hp, -1));
        hpRow.addView(plus);
        hpRow.addView(minus);
        box.addView(hpRow);
        return box;
    }

    private void sendTeamHp(EditText field, int sign) {
        int value = Ui.readInt(field, 1, 127, 10);
        field.setText(String.valueOf(value));
        store.putInt("team_hp", value);
        send(Commands.teamHealth(targetTeam, sign * value));
    }

    // ---------- подбор с базы ----------

    private View pickupBody() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.addView(Ui.text(this, "Номер базы (0–15)", 14, Ui.MUTED, false));
        final EditText id = Ui.numberField(this, store.getInt("pickup_base", 0));
        id.setLayoutParams(Ui.lp(LinearLayout.LayoutParams.MATCH_PARENT, Ui.dp(this, 54), Ui.dp(this, 6)));
        box.addView(id);
        int[] colors = {0xFF6D4C41, 0xFF2E7D32, 0xFF1565C0};
        List<View> btns = new ArrayList<>();
        for (int k = 0; k < Commands.PICKUPS.length; k++) {
            final int kind = k;
            TextView b = Ui.button(this, Commands.PICKUPS[k], colors[k], 56);
            b.setOnClickListener(v -> {
                int base = Ui.readInt(id, 0, 15, 0);
                id.setText(String.valueOf(base));
                store.putInt("pickup_base", base);
                send(Commands.pickup(kind, base));
            });
            btns.add(b);
        }
        LinearLayout grid = Ui.grid(this, btns, 3, 56, 8);
        grid.setLayoutParams(Ui.fullWidth(this, 10));
        box.addView(grid);
        TextView hint = Ui.text(this,
                "Сигнал игровой базы: тагер получает магазин, аптечку или флаг. Чтобы телефон работал как база, "
                        + "выберите эту команду в «Повторе сигнала». Код магазина (8A) совпадает с «+N магазинов» "
                        + "из LASERTAG — проверьте, как ваши тагеры его понимают.",
                13, Ui.MUTED, false);
        hint.setLayoutParams(Ui.fullWidth(this, 10));
        box.addView(hint);
        return box;
    }

    // ---------- для одного игрока ----------

    private View playerBody() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.addView(Ui.text(this, "ID игрока (0–127)", 14, Ui.MUTED, false));
        final EditText id = Ui.numberField(this, store.getInt("target_id", 1));
        id.setLayoutParams(Ui.lp(LinearLayout.LayoutParams.MATCH_PARENT, Ui.dp(this, 54), Ui.dp(this, 6)));
        box.addView(id);
        List<View> acts = new ArrayList<>();
        for (int a = 0; a < Commands.TARGET_ACTIONS.length; a++) {
            final int act = a;
            TextView b = Ui.button(this, Commands.TARGET_ACTIONS[a], Ui.CELL, 56);
            b.setBackground(Ui.bg(this, Ui.CELL, Ui.STROKE, 14));
            b.setOnClickListener(v -> {
                int pid = Ui.readInt(id, 0, 127, 1);
                id.setText(String.valueOf(pid));
                store.putInt("target_id", pid);
                send(Commands.playerAction(act, pid));
            });
            acts.add(b);
        }
        LinearLayout grid = Ui.grid(this, acts, 2, 56, 8);
        grid.setLayoutParams(Ui.fullWidth(this, 10));
        box.addView(grid);
        TextView hint = Ui.text(this, "Сработает только у тагера с этим ID — остальные команду проигнорируют.",
                13, Ui.MUTED, false);
        hint.setLayoutParams(Ui.fullWidth(this, 10));
        box.addView(hint);
        return box;
    }

    // ---------- своя команда ----------

    private View customCommand() {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);

        final EditText input = new EditText(this);
        input.setHint("например 83 05 E8");
        input.setHintTextColor(0xFF5A5A60);
        input.setTextColor(Ui.TEXT);
        input.setTypeface(Typeface.MONOSPACE);
        input.setSingleLine(true);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS
                | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        input.setBackground(Ui.bg(this, Ui.CARD, Ui.STROKE, 14));
        input.setPadding(Ui.dp(this, 14), 0, Ui.dp(this, 14), 0);
        input.setLayoutParams(new LinearLayout.LayoutParams(0, Ui.dp(this, 54), 1f));
        row.addView(input);

        TextView send = Ui.button(this, "Отправить", Ui.ACCENT, 54);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, Ui.dp(this, 54));
        slp.leftMargin = Ui.dp(this, 10);
        send.setLayoutParams(slp);
        send.setOnClickListener(v -> {
            byte[] data = LtCommand.parseHex(input.getText().toString());
            if (data == null) {
                onResult("Введите байты в HEX, например 83 05 E8", false);
                return;
            }
            send(new LtCommand("HEX " + LtCommand.hex(data), data, data.length * 8));
        });
        row.addView(send);
        return row;
    }
}
