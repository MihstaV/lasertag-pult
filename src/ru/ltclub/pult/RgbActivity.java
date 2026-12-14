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

/** Пульт RGB-ленты: стандартные раскладки 24/44 кнопки (NEC, 38 кГц) и свой код NEC. */
public class RgbActivity extends BaseActivity {
    private LinearLayout keysBox;
    private final List<TextView> tabs = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        page("RGB-лента");

        List<View> tabViews = new ArrayList<>();
        for (int i = 0; i < RgbRemotes.ALL.length; i++) {
            final int idx = i;
            TextView t = Ui.text(this, RgbRemotes.ALL[i].name, 15, Ui.TEXT, true);
            t.setGravity(Gravity.CENTER);
            t.setSingleLine(true);
            t.setOnClickListener(v -> {
                store.putInt("rgb_layout", idx);
                build();
            });
            tabs.add(t);
            tabViews.add(t);
        }
        LinearLayout tabGrid = Ui.grid(this, tabViews, 2, 48, 8);
        tabGrid.setLayoutParams(Ui.fullWidth(this, 6));
        content.addView(tabGrid);

        keysBox = new LinearLayout(this);
        keysBox.setOrientation(LinearLayout.VERTICAL);
        keysBox.setLayoutParams(Ui.fullWidth(this, 16));
        content.addView(keysBox);

        content.addView(Ui.section(this, "Свой код NEC (8 HEX-цифр)"));
        content.addView(customNec());

        TextView note = Ui.text(this,
                "Коды стандартных китайских пультов для лент (протокол NEC, 38 кГц). Выберите раскладку, похожую на ваш пульт. "
                        + "Если лента не реагирует, значит у пульта другие коды: снять их телефоном нельзя — в нём нет ИК-приёмника. "
                        + "Кнопки ленты можно добавлять в паки и в повтор сигнала.",
                13, Ui.MUTED, false);
        note.setLayoutParams(Ui.fullWidth(this, 18));
        content.addView(note);

        build();
    }

    private RgbRemotes.Layout current() {
        int i = store.getInt("rgb_layout", 0);
        return RgbRemotes.ALL[Math.max(0, Math.min(RgbRemotes.ALL.length - 1, i))];
    }

    private void build() {
        RgbRemotes.Layout l = current();
        for (int i = 0; i < tabs.size(); i++) {
            boolean sel = RgbRemotes.ALL[i] == l;
            tabs.get(i).setBackground(Ui.bg(this, sel ? Ui.ACCENT : Ui.CARD, 0, 14));
        }
        keysBox.removeAllViews();
        List<View> cells = new ArrayList<>();
        for (int i = 0; i < l.keys.size(); i++) {
            final LtCommand cmd = RgbRemotes.cmd(l, i);
            RgbRemotes.Key k = l.keys.get(i);
            TextView b = Ui.text(this, k.label, 14, k.color == 0 ? Ui.TEXT : textOn(k.color), true);
            b.setGravity(Gravity.CENTER);
            b.setMaxLines(2);
            b.setBackground(k.color == 0 ? Ui.bg(this, Ui.CELL, Ui.STROKE, 14) : Ui.bg(this, k.color, 0, 14));
            b.setOnClickListener(v -> send(cmd));
            b.setOnLongClickListener(v -> {
                status.setTextColor(Ui.MUTED);
                status.setText(cmd.title + "  ·  " + cmd.hex());
                return true;
            });
            cells.add(b);
        }
        keysBox.addView(Ui.grid(this, cells, 4, 54, 8));
    }

    private static int textOn(int color) {
        int r = (color >> 16) & 0xFF, g = (color >> 8) & 0xFF, b = color & 0xFF;
        return (r * 299 + g * 587 + b * 114) / 1000 > 150 ? 0xFF000000 : 0xFFFFFFFF;
    }

    private View customNec() {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);

        final EditText input = new EditText(this);
        input.setHint("например 00F7C03F");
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
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, Ui.dp(this, 54));
        slp.leftMargin = Ui.dp(this, 10);
        send.setLayoutParams(slp);
        send.setOnClickListener(v -> {
            Long value = parseNec(input.getText().toString());
            if (value == null) {
                onResult("Нужно 8 HEX-цифр (6 тоже можно — допишется 00 спереди)", false);
                return;
            }
            send(LtCommand.nec("NEC " + String.format("%08X", value), value));
        });
        row.addView(send);
        return row;
    }

    static Long parseNec(String s) {
        String t = s.replaceAll("(?i)0x", "").replaceAll("[^0-9A-Fa-f]", "");
        if (t.length() == 6) t = "00" + t;
        if (t.length() != 8) return null;
        return Long.parseLong(t, 16);
    }
}
