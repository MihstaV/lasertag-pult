package ru.ltclub.pult;

import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

/**
 * Повторяющийся сигнал: команда каждые N секунд, заданное число импульсов (0 — без ограничения).
 * Например, аптечка: «Аномалия +10» каждые 10 секунд. Экран держится включённым, пока идёт повтор.
 */
public class RepeatActivity extends BaseActivity {
    private final Handler handler = new Handler(Looper.getMainLooper());
    private LtCommand cmd;
    private TextView cmdLabel;
    private EditText interval;
    private EditText count;
    private TextView startStop;
    private TextView progress;
    private boolean running;
    private int sent;
    private int total;
    private int periodSec;
    private long nextAt;
    private long startedAt;
    private LinearLayout timerCard;
    private TextView timerBig;
    private TextView timerSub;
    private ProgressBar bar;

    private final Runnable tick = new Runnable() {
        @Override
        public void run() {
            if (!running) return;
            long now = System.currentTimeMillis();
            if (now >= nextAt) {
                send(cmd);
                sent++;
                if (total > 0 && sent >= total) {
                    stop("Готово: отправлено " + sent + " импульсов");
                    return;
                }
                nextAt = now + periodSec * 1000L;
            }
            updateTimer(now);
            handler.postDelayed(this, 100);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        page("Повтор сигнала");
        cmd = store.repeatCmd();

        content.addView(Ui.section(this, "Команда"));
        LinearLayout pick = new LinearLayout(this);
        pick.setOrientation(LinearLayout.HORIZONTAL);
        pick.setGravity(Gravity.CENTER_VERTICAL);
        pick.setBackground(Ui.bg(this, Ui.CARD, 0, 16));
        pick.setPadding(Ui.dp(this, 16), Ui.dp(this, 14), Ui.dp(this, 12), Ui.dp(this, 14));
        cmdLabel = Ui.text(this, "", 17, Ui.TEXT, true);
        cmdLabel.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        pick.addView(cmdLabel);
        pick.addView(Ui.icon(this, R.drawable.ic_chevron, 24, Ui.MUTED));
        pick.setOnClickListener(v -> {
            if (running) return;
            Picker.show(this, c -> {
                cmd = c;
                store.setRepeatCmd(c);
                showCmd();
            });
        });
        content.addView(pick);
        showCmd();

        LinearLayout fields = new LinearLayout(this);
        fields.setOrientation(LinearLayout.HORIZONTAL);
        fields.setLayoutParams(Ui.fullWidth(this, 22));
        LinearLayout c1 = column("Интервал, сек");
        interval = Ui.numberField(this, store.getInt("rep_interval", 10));
        interval.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, Ui.dp(this, 54)));
        c1.addView(interval);
        LinearLayout c2 = column("Импульсов (0 — без конца)");
        ((LinearLayout.LayoutParams) c2.getLayoutParams()).leftMargin = Ui.dp(this, 12);
        count = Ui.numberField(this, store.getInt("rep_count", 0));
        count.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, Ui.dp(this, 54)));
        c2.addView(count);
        fields.addView(c1);
        fields.addView(c2);
        content.addView(fields);

        startStop = Ui.button(this, "", Ui.ACCENT, 64);
        startStop.setTextSize(20);
        startStop.setLayoutParams(Ui.lp(LinearLayout.LayoutParams.MATCH_PARENT, Ui.dp(this, 64), Ui.dp(this, 24)));
        startStop.setOnClickListener(v -> {
            if (running) stop("Остановлено: отправлено " + sent);
            else start();
        });
        content.addView(startStop);

        content.addView(timerCard());

        progress = Ui.text(this, "", 15, Ui.MUTED, false);
        progress.setGravity(Gravity.CENTER);
        progress.setLayoutParams(Ui.fullWidth(this, 12));
        content.addView(progress);

        TextView note = Ui.text(this,
                "Пример аптечки: «Аномалия +10», интервал 10 сек, импульсов 0. Оставьте телефон датчиками к игрокам. "
                        + "Пока повтор идёт, экран не гаснет; при выходе с этого экрана повтор останавливается.",
                13, Ui.MUTED, false);
        note.setLayoutParams(Ui.fullWidth(this, 18));
        content.addView(note);

        updateButton();
    }

    private View timerCard() {
        timerCard = new LinearLayout(this);
        timerCard.setOrientation(LinearLayout.VERTICAL);
        timerCard.setGravity(Gravity.CENTER_HORIZONTAL);
        timerCard.setBackground(Ui.bg(this, Ui.CARD, 0, 20));
        timerCard.setPadding(Ui.dp(this, 18), Ui.dp(this, 16), Ui.dp(this, 18), Ui.dp(this, 18));
        timerCard.setLayoutParams(Ui.fullWidth(this, 16));

        timerCard.addView(Ui.text(this, "До следующего импульса", 14, Ui.MUTED, false));
        timerBig = Ui.text(this, "0:00", 64, Ui.TEXT, true);
        timerBig.setTypeface(Typeface.create("sans-serif-light", Typeface.NORMAL));
        timerBig.setGravity(Gravity.CENTER);
        timerCard.addView(timerBig);

        bar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        bar.setMax(1000);
        bar.setProgressTintList(ColorStateList.valueOf(Ui.ACCENT));
        bar.setProgressBackgroundTintList(ColorStateList.valueOf(0xFF3A3A3E));
        bar.setLayoutParams(Ui.lp(LinearLayout.LayoutParams.MATCH_PARENT, Ui.dp(this, 8), Ui.dp(this, 6)));
        timerCard.addView(bar);

        timerSub = Ui.text(this, "", 16, 0xFFD0D0D5, false);
        timerSub.setGravity(Gravity.CENTER);
        timerSub.setLayoutParams(Ui.fullWidth(this, 12));
        timerCard.addView(timerSub);

        timerCard.setVisibility(View.GONE);
        return timerCard;
    }

    private void updateTimer(long now) {
        long toNext = Math.max(0, nextAt - now);
        long period = periodSec * 1000L;
        timerBig.setText(clock((toNext + 999) / 1000));
        bar.setProgress((int) (1000 - Math.min(1000, toNext * 1000 / Math.max(1, period))));
        if (total > 0) {
            int remaining = total - sent;
            long endIn = toNext + (long) (remaining - 1) * period;
            timerSub.setText("Импульс " + sent + " из " + total + "  ·  осталось " + remaining
                    + "\nДо конца: " + clock((endIn + 999) / 1000));
        } else {
            timerSub.setText("Отправлено импульсов: " + sent
                    + "\nРаботает: " + clock((now - startedAt) / 1000));
        }
    }

    /** Секунды -> "м:сс" или "ч:мм:сс". */
    private static String clock(long sec) {
        long h = sec / 3600, m = (sec % 3600) / 60, s = sec % 60;
        return h > 0 ? String.format("%d:%02d:%02d", h, m, s) : String.format("%d:%02d", m, s);
    }

    private LinearLayout column(String label) {
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        TextView t = Ui.text(this, label, 14, Ui.MUTED, false);
        t.setPadding(0, 0, 0, Ui.dp(this, 6));
        col.addView(t);
        return col;
    }

    private void showCmd() {
        cmdLabel.setText(cmd.title);
    }

    private void start() {
        periodSec = Ui.readInt(interval, 1, 3600, 10);
        total = Ui.readInt(count, 0, 100000, 0);
        interval.setText(String.valueOf(periodSec));
        count.setText(String.valueOf(total));
        store.putInt("rep_interval", periodSec);
        store.putInt("rep_count", total);
        sent = 0;
        nextAt = 0;
        startedAt = System.currentTimeMillis();
        running = true;
        progress.setText("");
        timerCard.setVisibility(View.VISIBLE);
        interval.setEnabled(false);
        count.setEnabled(false);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        updateButton();
        handler.post(tick);
    }

    private void stop(String message) {
        running = false;
        handler.removeCallbacks(tick);
        interval.setEnabled(true);
        count.setEnabled(true);
        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        timerCard.setVisibility(View.GONE);
        progress.setText(message);
        updateButton();
    }

    private void updateButton() {
        startStop.setText(running ? "■  Стоп" : "▶  Запустить");
        startStop.setBackground(Ui.bg(this, running ? 0xFFC62828 : Ui.ACCENT, 0, 14));
    }

    @Override
    protected void onDestroy() {
        running = false;
        handler.removeCallbacks(tick);
        super.onDestroy();
    }
}
