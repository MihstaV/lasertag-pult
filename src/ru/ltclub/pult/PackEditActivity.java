package ru.ltclub.pult;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.List;

/** Редактор пака: название, пауза между командами, список шагов. Сохраняется сразу. */
public class PackEditActivity extends BaseActivity {
    private List<Store.Pack> packs;
    private Store.Pack pack;
    private LinearLayout stepsBox;
    private boolean isNew;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        packs = store.packs();
        int index = getIntent().getIntExtra("index", -1);
        if (index < 0 || index >= packs.size()) {
            isNew = true;
            pack = new Store.Pack("Новый пак", Store.DEFAULT_GAP_MS);
            packs.add(pack);
            store.savePacks(packs);
        } else {
            pack = packs.get(index);
        }
        page("Пак команд");

        content.addView(Ui.section(this, "Название"));
        final EditText name = new EditText(this);
        name.setText(pack.name);
        name.setTextColor(Ui.TEXT);
        name.setSingleLine(true);
        name.setBackground(Ui.bg(this, Ui.CARD, Ui.STROKE, 14));
        name.setPadding(Ui.dp(this, 14), 0, Ui.dp(this, 14), 0);
        name.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, Ui.dp(this, 54)));
        name.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            public void onTextChanged(CharSequence s, int a, int b, int c) {}
            public void afterTextChanged(Editable s) {
                String n = s.toString().trim();
                pack.name = n.isEmpty() ? "Пак" : n;
                save();
            }
        });
        content.addView(name);

        content.addView(Ui.section(this, "Пауза между командами, мс"));
        final EditText gap = Ui.numberField(this, pack.gapMs);
        gap.setLayoutParams(new LinearLayout.LayoutParams(Ui.dp(this, 140), Ui.dp(this, 50)));
        gap.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            public void onTextChanged(CharSequence s, int a, int b, int c) {}
            public void afterTextChanged(Editable s) {
                pack.gapMs = Ui.readInt(gap, 100, 10000, Store.DEFAULT_GAP_MS);
                save();
            }
        });
        content.addView(gap);

        content.addView(Ui.section(this, "Команды по порядку"));
        stepsBox = new LinearLayout(this);
        stepsBox.setOrientation(LinearLayout.VERTICAL);
        content.addView(stepsBox);

        TextView add = Ui.button(this, "+ Добавить команду", Ui.CARD, 54);
        add.setLayoutParams(Ui.lp(LinearLayout.LayoutParams.MATCH_PARENT, Ui.dp(this, 54), Ui.dp(this, 12)));
        add.setOnClickListener(v -> Picker.show(this, cmd -> {
            pack.steps.add(cmd);
            save();
            buildSteps();
        }));
        content.addView(add);

        TextView send = Ui.button(this, "Отправить пак", Ui.ACCENT, 56);
        send.setLayoutParams(Ui.lp(LinearLayout.LayoutParams.MATCH_PARENT, Ui.dp(this, 56), Ui.dp(this, 12)));
        send.setOnClickListener(v -> remote.sendAll(pack.name, pack.steps, pack.gapMs, this));
        content.addView(send);

        TextView del = Ui.button(this, "Удалить пак", 0xFF3A1A1C, 54);
        del.setTextColor(Ui.ERR);
        del.setLayoutParams(Ui.lp(LinearLayout.LayoutParams.MATCH_PARENT, Ui.dp(this, 54), Ui.dp(this, 22)));
        del.setOnClickListener(v -> Ui.dialog(this)
                .setTitle("Удалить «" + pack.name + "»?")
                .setPositiveButton("Удалить", (d, w) -> {
                    packs.remove(pack);
                    store.savePacks(packs);
                    finish();
                })
                .setNegativeButton("Отмена", null)
                .show());
        content.addView(del);

        buildSteps();
    }

    /** Новый пак, в который так и не добавили команд, не сохраняем. */
    @Override
    protected void onPause() {
        super.onPause();
        if (isFinishing() && isNew && pack.steps.isEmpty() && packs.contains(pack)) {
            packs.remove(pack);
            save();
        }
    }

    private void save() {
        store.savePacks(packs);
    }

    private void buildSteps() {
        stepsBox.removeAllViews();
        if (pack.steps.isEmpty()) {
            stepsBox.addView(Ui.text(this, "Пока пусто", 14, Ui.MUTED, false));
            return;
        }
        for (int i = 0; i < pack.steps.size(); i++) {
            final int idx = i;
            LtCommand c = pack.steps.get(i);
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setBackground(Ui.bg(this, Ui.CELL, Ui.STROKE, 14));
            row.setPadding(Ui.dp(this, 14), Ui.dp(this, 6), Ui.dp(this, 4), Ui.dp(this, 6));
            row.setLayoutParams(Ui.fullWidth(this, i == 0 ? 0 : 8));

            LinearLayout texts = new LinearLayout(this);
            texts.setOrientation(LinearLayout.VERTICAL);
            texts.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
            texts.addView(Ui.text(this, (i + 1) + ". " + c.title, 15, Ui.TEXT, true));
            texts.addView(Ui.text(this, c.hex(), 12, Ui.MUTED, false));
            row.addView(texts);

            ImageView up = smallIcon(R.drawable.ic_up);
            up.setAlpha(i == 0 ? 0.25f : 1f);
            up.setOnClickListener(v -> {
                if (idx == 0) return;
                LtCommand t = pack.steps.remove(idx);
                pack.steps.add(idx - 1, t);
                save();
                buildSteps();
            });
            row.addView(up);
            ImageView del = smallIcon(R.drawable.ic_close);
            del.setOnClickListener(v -> {
                pack.steps.remove(idx);
                save();
                buildSteps();
            });
            row.addView(del);
            stepsBox.addView(row);
        }
    }

    private ImageView smallIcon(int res) {
        ImageView iv = Ui.icon(this, res, 44, 0xFFBDBDBD);
        iv.setPadding(Ui.dp(this, 10), Ui.dp(this, 10), Ui.dp(this, 10), Ui.dp(this, 10));
        iv.setBackground(Ui.bg(this, 0x00000000, 0, 22));
        return iv;
    }
}
