package ru.ltclub.pult;

import android.app.AlertDialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.List;

/** Мелкие помощники для вёрстки кодом (без XML и без библиотек). */
final class Ui {
    static final int BG = 0xFF000000;
    static final int CARD = 0xFF1C1C1E;
    static final int CELL = 0xFF0B0B0C;
    static final int STROKE = 0xFF2A2A2D;
    static final int TEXT = 0xFFFFFFFF;
    static final int MUTED = 0xFF8E8E93;
    static final int OK = 0xFF66BB6A;
    static final int ERR = 0xFFFF6B6B;
    static final int ACCENT = 0xFF3A7BD5;

    private Ui() {}

    static int dp(Context c, float v) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v,
                c.getResources().getDisplayMetrics()));
    }

    static Drawable bg(Context c, int fill, int stroke, float radiusDp) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(fill);
        g.setCornerRadius(dp(c, radiusDp));
        if (stroke != 0) g.setStroke(dp(c, 1.5f), stroke);
        return new RippleDrawable(ColorStateList.valueOf(0x40FFFFFF), g, null);
    }

    static TextView text(Context c, String s, float sp, int color, boolean bold) {
        TextView t = new TextView(c);
        t.setText(s);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        return t;
    }

    static TextView section(Context c, String s) {
        TextView t = text(c, s, 17, MUTED, false);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(c, 22);
        lp.bottomMargin = dp(c, 12);
        t.setLayoutParams(lp);
        return t;
    }

    static ImageView icon(Context c, int res, int sizeDp, int tint) {
        ImageView iv = new ImageView(c);
        iv.setImageResource(res);
        iv.setColorFilter(tint);
        iv.setLayoutParams(new LinearLayout.LayoutParams(dp(c, sizeDp), dp(c, sizeDp)));
        return iv;
    }

    static View divider(Context c, int topDp, int bottomDp) {
        View v = new View(c);
        v.setBackgroundColor(STROKE);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(c, 1));
        lp.topMargin = dp(c, topDp);
        lp.bottomMargin = dp(c, bottomDp);
        v.setLayoutParams(lp);
        return v;
    }

    /** Сетка из одинаковых ячеек: cols колонок, фиксированная высота, зазор gapDp. */
    static LinearLayout grid(Context c, List<View> cells, int cols, int heightDp, int gapDp) {
        LinearLayout box = new LinearLayout(c);
        box.setOrientation(LinearLayout.VERTICAL);
        int gap = dp(c, gapDp);
        for (int i = 0; i < cells.size(); i += cols) {
            LinearLayout row = new LinearLayout(c);
            row.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, dp(c, heightDp));
            if (i > 0) rlp.topMargin = gap;
            row.setLayoutParams(rlp);
            for (int j = 0; j < cols; j++) {
                View cell = i + j < cells.size() ? cells.get(i + j) : new View(c);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0,
                        LinearLayout.LayoutParams.MATCH_PARENT, 1f);
                if (j > 0) lp.leftMargin = gap;
                cell.setLayoutParams(lp);
                row.addView(cell);
            }
            box.addView(row);
        }
        return box;
    }

    /** Ячейка с иконкой и подписью (главный экран). */
    static LinearLayout iconCell(Context c, LtCommand cmd) {
        LinearLayout cell = new LinearLayout(c);
        cell.setOrientation(LinearLayout.VERTICAL);
        cell.setGravity(Gravity.CENTER);
        cell.setBackground(bg(c, CELL, STROKE, 20));
        cell.setPadding(dp(c, 8), dp(c, 8), dp(c, 8), dp(c, 8));
        cell.addView(icon(c, cmd.icon, 30, TEXT));
        TextView label = text(c, cmd.title, 16, TEXT, true);
        label.setGravity(Gravity.CENTER);
        label.setMaxLines(2);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(c, 10);
        label.setLayoutParams(lp);
        cell.addView(label);
        return cell;
    }

    /** Текстовая ячейка с кодом команды (расширенные команды). */
    static LinearLayout textCell(Context c, LtCommand cmd) {
        LinearLayout cell = new LinearLayout(c);
        cell.setOrientation(LinearLayout.VERTICAL);
        cell.setGravity(Gravity.CENTER);
        cell.setBackground(bg(c, CELL, STROKE, 16));
        cell.setPadding(dp(c, 8), dp(c, 6), dp(c, 8), dp(c, 6));
        TextView label = text(c, cmd.title, 15, TEXT, true);
        label.setGravity(Gravity.CENTER);
        label.setMaxLines(2);
        cell.addView(label);
        TextView code = text(c, cmd.hex(), 11, MUTED, false);
        code.setTypeface(Typeface.MONOSPACE);
        code.setGravity(Gravity.CENTER);
        cell.addView(code);
        return cell;
    }

    /** Строка состояния снизу экрана. */
    static TextView statusBar(Context c) {
        TextView t = text(c, "", 13, MUTED, false);
        t.setTypeface(Typeface.MONOSPACE);
        t.setGravity(Gravity.CENTER);
        t.setBackgroundColor(0xFF0E0E10);
        t.setPadding(dp(c, 12), dp(c, 12), dp(c, 12), dp(c, 12));
        t.setSingleLine(true);
        return t;
    }

    static void setStatus(TextView status, String text, boolean ok) {
        status.setText(text);
        status.setTextColor(ok ? OK : ERR);
    }

    static LinearLayout.LayoutParams lp(int width, int height, int topMarginPx) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(width, height);
        lp.topMargin = topMarginPx;
        return lp;
    }

    static LinearLayout.LayoutParams fullWidth(Context c, int topDp) {
        return lp(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT, dp(c, topDp));
    }

    /** Заливная кнопка с текстом. */
    static TextView button(Context c, String text, int color, int heightDp) {
        TextView b = text(c, text, 16, TEXT, true);
        b.setGravity(Gravity.CENTER);
        b.setSingleLine(true);
        b.setBackground(bg(c, color, 0, 14));
        b.setPadding(dp(c, 16), 0, dp(c, 16), 0);
        b.setLayoutParams(lp(LinearLayout.LayoutParams.MATCH_PARENT, dp(c, heightDp), 0));
        return b;
    }

    /** Поле ввода целого числа. */
    static EditText numberField(Context c, int value) {
        EditText e = new EditText(c);
        e.setText(String.valueOf(value));
        e.setTextColor(TEXT);
        e.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        e.setGravity(Gravity.CENTER);
        e.setSingleLine(true);
        e.setInputType(InputType.TYPE_CLASS_NUMBER);
        e.setSelectAllOnFocus(true);
        e.setBackground(bg(c, CARD, STROKE, 12));
        e.setPadding(dp(c, 8), 0, dp(c, 8), 0);
        return e;
    }

    static int readInt(EditText e, int min, int max, int def) {
        try {
            int v = Integer.parseInt(e.getText().toString().trim());
            return Math.max(min, Math.min(max, v));
        } catch (NumberFormatException ex) {
            return def;
        }
    }

    /** Плитка-переход: иконка + подпись. */
    static LinearLayout navTile(Context c, int icon, String title) {
        LinearLayout cell = new LinearLayout(c);
        cell.setOrientation(LinearLayout.HORIZONTAL);
        cell.setGravity(Gravity.CENTER_VERTICAL);
        cell.setBackground(bg(c, CARD, 0, 16));
        cell.setPadding(dp(c, 14), 0, dp(c, 10), 0);
        cell.addView(icon(c, icon, 24, 0xFFBDBDBD));
        TextView t = text(c, title, 15, TEXT, true);
        t.setMaxLines(2);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        lp.leftMargin = dp(c, 12);
        t.setLayoutParams(lp);
        cell.addView(t);
        return cell;
    }

    /** Блок с заголовком, который сворачивается по нажатию; состояние запоминается. */
    static LinearLayout collapsible(Context c, final Store store, final String key, String title, final View body) {
        LinearLayout box = new LinearLayout(c);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setLayoutParams(fullWidth(c, 10));

        LinearLayout head = new LinearLayout(c);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setGravity(Gravity.CENTER_VERTICAL);
        head.setBackground(bg(c, CARD, 0, 16));
        head.setPadding(dp(c, 16), dp(c, 15), dp(c, 12), dp(c, 15));
        TextView t = text(c, title, 17, TEXT, true);
        t.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        head.addView(t);
        final ImageView arrow = icon(c, R.drawable.ic_expand, 24, MUTED);
        head.addView(arrow);
        box.addView(head);

        body.setLayoutParams(fullWidth(c, 10));
        box.addView(body);

        boolean open = store.expanded(key);
        body.setVisibility(open ? View.VISIBLE : View.GONE);
        arrow.setRotation(open ? 180 : 0);
        head.setOnClickListener(v -> {
            boolean now = body.getVisibility() != View.VISIBLE;
            body.setVisibility(now ? View.VISIBLE : View.GONE);
            arrow.animate().rotation(now ? 180 : 0).setDuration(150).start();
            store.setExpanded(key, now);
        });
        return box;
    }

    static AlertDialog.Builder dialog(Context c) {
        return new AlertDialog.Builder(c, android.R.style.Theme_Material_Dialog_Alert);
    }
}
