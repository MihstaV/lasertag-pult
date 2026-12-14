package ru.ltclub.pult;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.List;

/** Список паков: отправить целиком или открыть на редактирование. */
public class PacksActivity extends BaseActivity {
    private LinearLayout list;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        page("Паки команд");

        TextView hint = Ui.text(this,
                "Пак — несколько команд подряд одним нажатием. Держите телефон направленным на тагер, пока идёт отправка.",
                13, Ui.MUTED, false);
        hint.setLayoutParams(Ui.fullWidth(this, 4));
        content.addView(hint);

        list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        content.addView(list);

        TextView add = Ui.button(this, "+ Новый пак", Ui.CARD, 56);
        add.setLayoutParams(Ui.lp(LinearLayout.LayoutParams.MATCH_PARENT, Ui.dp(this, 56), Ui.dp(this, 16)));
        add.setOnClickListener(v -> openEditor(-1));
        content.addView(add);
    }

    @Override
    protected void onResume() {
        super.onResume();
        build();
    }

    private void build() {
        list.removeAllViews();
        List<Store.Pack> packs = store.packs();
        for (int i = 0; i < packs.size(); i++) {
            final int index = i;
            final Store.Pack pk = packs.get(i);

            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setBackground(Ui.bg(this, Ui.CARD, 0, 18));
            card.setPadding(Ui.dp(this, 16), Ui.dp(this, 14), Ui.dp(this, 16), Ui.dp(this, 14));
            card.setLayoutParams(Ui.fullWidth(this, 14));

            card.addView(Ui.text(this, pk.name, 18, Ui.TEXT, true));
            StringBuilder sb = new StringBuilder();
            for (int j = 0; j < pk.steps.size(); j++) {
                sb.append(j + 1).append(". ").append(pk.steps.get(j).title);
                if (j < pk.steps.size() - 1) sb.append('\n');
            }
            TextView steps = Ui.text(this, pk.steps.isEmpty() ? "Пусто — добавьте команды" : sb.toString(),
                    14, Ui.MUTED, false);
            steps.setLayoutParams(Ui.fullWidth(this, 6));
            steps.setMaxLines(12);
            steps.setEllipsize(TextUtils.TruncateAt.END);
            card.addView(steps);

            LinearLayout buttons = new LinearLayout(this);
            buttons.setOrientation(LinearLayout.HORIZONTAL);
            buttons.setGravity(Gravity.CENTER_VERTICAL);
            buttons.setLayoutParams(Ui.fullWidth(this, 12));
            TextView send = Ui.button(this, "Отправить", Ui.ACCENT, 50);
            send.setLayoutParams(new LinearLayout.LayoutParams(0, Ui.dp(this, 50), 1f));
            send.setOnClickListener(v -> remote.sendAll(pk.name, pk.steps, pk.gapMs, this));
            buttons.addView(send);
            TextView edit = Ui.button(this, "Изменить", 0xFF2C2C2E, 50);
            LinearLayout.LayoutParams elp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, Ui.dp(this, 50));
            elp.leftMargin = Ui.dp(this, 10);
            edit.setLayoutParams(elp);
            edit.setOnClickListener(v -> openEditor(index));
            buttons.addView(edit);
            TextView del = Ui.button(this, "✕", 0xFF3A1A1C, 50);
            del.setTextColor(Ui.ERR);
            del.setPadding(0, 0, 0, 0);
            LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(Ui.dp(this, 50), Ui.dp(this, 50));
            dlp.leftMargin = Ui.dp(this, 10);
            del.setLayoutParams(dlp);
            del.setOnClickListener(v -> confirmDelete(index, pk));
            buttons.addView(del);
            card.addView(buttons);

            list.addView(card);
        }
    }

    private void confirmDelete(final int index, final Store.Pack pk) {
        Ui.dialog(this)
                .setTitle("Удалить пак «" + pk.name + "»?")
                .setMessage("Команд в паке: " + pk.steps.size() + ". Отменить удаление нельзя.")
                .setPositiveButton("Удалить", (d, w) -> {
                    List<Store.Pack> packs = store.packs();
                    if (index < packs.size()) {
                        packs.remove(index);
                        store.savePacks(packs);
                    }
                    build();
                    onResult("Пак «" + pk.name + "» удалён", true);
                })
                .setNegativeButton("Отмена", null)
                .show();
    }

    private void openEditor(int index) {
        startActivity(new Intent(this, PackEditActivity.class).putExtra("index", index));
    }
}
