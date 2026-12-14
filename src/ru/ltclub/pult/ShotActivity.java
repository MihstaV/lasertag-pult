package ru.ltclub.pult;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

/** Имитация выстрела любого тагера: ID игрока, цвет команды, урон. */
public class ShotActivity extends BaseActivity {
    private final List<TextView> damageChips = new ArrayList<>();
    private final List<TextView> teamChips = new ArrayList<>();
    private EditText idField;
    private TextView codeLabel;
    private int team;
    private int damage;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        page("Выстрел");
        team = store.shotTeam();
        damage = store.shotDamage();

        content.addView(Ui.section(this, "ID игрока (0–127)"));
        LinearLayout idRow = new LinearLayout(this);
        idRow.setOrientation(LinearLayout.HORIZONTAL);
        idRow.setGravity(Gravity.CENTER_VERTICAL);
        TextView minus = stepButton("−");
        idField = Ui.numberField(this, store.shotId());
        LinearLayout.LayoutParams flp = new LinearLayout.LayoutParams(0, Ui.dp(this, 54), 1f);
        flp.leftMargin = Ui.dp(this, 10);
        flp.rightMargin = Ui.dp(this, 10);
        idField.setLayoutParams(flp);
        TextView plus = stepButton("+");
        minus.setOnClickListener(v -> setId(readId() - 1));
        plus.setOnClickListener(v -> setId(readId() + 1));
        idField.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            public void onTextChanged(CharSequence s, int a, int b, int c) {}
            public void afterTextChanged(Editable s) { save(); }
        });
        idRow.addView(minus);
        idRow.addView(idField);
        idRow.addView(plus);
        content.addView(idRow);

        content.addView(Ui.section(this, "Цвет команды стреляющего"));
        List<View> teams = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            final int t = i;
            TextView b = Ui.text(this, Commands.TEAM_NAMES[i], 15, Ui.TEXT, true);
            b.setGravity(Gravity.CENTER);
            b.setSingleLine(true);
            b.setOnClickListener(v -> {
                team = t;
                save();
            });
            teamChips.add(b);
            teams.add(b);
        }
        content.addView(Ui.grid(this, teams, 4, 54, 8));

        content.addView(Ui.section(this, "Урон"));
        List<View> dmg = new ArrayList<>();
        for (int i = 0; i < Commands.DAMAGE.length; i++) {
            final int d = i;
            TextView b = Ui.text(this, String.valueOf(Commands.DAMAGE[i]), 17, Ui.TEXT, true);
            b.setGravity(Gravity.CENTER);
            b.setOnClickListener(v -> {
                damage = d;
                save();
            });
            damageChips.add(b);
            dmg.add(b);
        }
        content.addView(Ui.grid(this, dmg, 4, 50, 8));

        TextView fire = Ui.button(this, "ОГОНЬ", 0xFFC62828, 120);
        fire.setTextSize(28);
        fire.setLayoutParams(Ui.lp(LinearLayout.LayoutParams.MATCH_PARENT, Ui.dp(this, 120), Ui.dp(this, 26)));
        fire.setOnClickListener(v -> send(store.shotCmd()));
        content.addView(fire);

        codeLabel = Ui.text(this, "", 13, Ui.MUTED, false);
        codeLabel.setGravity(Gravity.CENTER);
        codeLabel.setLayoutParams(Ui.fullWidth(this, 10));
        content.addView(codeLabel);

        TextView note = Ui.text(this,
                "Пакет выстрела MilesTag 2 (14 бит): ID игрока, цвет команды, урон — как в разделе «Тест» LASERTAG. "
                        + "Выстрел попадает в датчики так же, как из настоящего тагера с этими настройками.",
                13, Ui.MUTED, false);
        note.setLayoutParams(Ui.fullWidth(this, 18));
        content.addView(note);

        save();
    }

    private TextView stepButton(String s) {
        TextView b = Ui.text(this, s, 26, Ui.TEXT, true);
        b.setGravity(Gravity.CENTER);
        b.setBackground(Ui.bg(this, Ui.CARD, 0, 14));
        b.setLayoutParams(new LinearLayout.LayoutParams(Ui.dp(this, 64), Ui.dp(this, 54)));
        return b;
    }

    private int readId() {
        return Ui.readInt(idField, 0, 127, store.shotId());
    }

    private void setId(int id) {
        id = Math.max(0, Math.min(127, id));
        idField.setText(String.valueOf(id));
        idField.setSelection(idField.getText().length());
    }

    private void save() {
        store.setShot(readId(), team, damage);
        for (int i = 0; i < teamChips.size(); i++) {
            boolean sel = i == team;
            teamChips.get(i).setBackground(Ui.bg(this, Commands.TEAM_COLORS[i], sel ? Ui.TEXT : 0, 16));
            teamChips.get(i).setAlpha(sel ? 1f : 0.45f);
        }
        for (int i = 0; i < damageChips.size(); i++) {
            boolean sel = i == damage;
            damageChips.get(i).setBackground(Ui.bg(this, sel ? Ui.ACCENT : Ui.CELL, sel ? 0 : Ui.STROKE, 12));
        }
        LtCommand c = store.shotCmd();
        codeLabel.setText(c.title + "  ·  код " + c.hex());
    }
}
