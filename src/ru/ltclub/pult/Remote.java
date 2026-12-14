package ru.ltclub.pult;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.os.Vibrator;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Частота передачи и отправка команд в фоне (по одной или пачкой). */
final class Remote {
    interface Listener {
        void onResult(String text, boolean ok);
    }

    static final int[] FREQS = {56000, 40000};

    private static Remote instance;

    private final IrSender ir;
    private final SharedPreferences prefs;
    private final Vibrator vibrator;
    private final ExecutorService exec = Executors.newSingleThreadExecutor();
    private final Handler main = new Handler(Looper.getMainLooper());

    static synchronized Remote get(Context c) {
        if (instance == null) instance = new Remote(c.getApplicationContext());
        return instance;
    }

    private Remote(Context app) {
        ir = new IrSender(app);
        prefs = app.getSharedPreferences("pult", Context.MODE_PRIVATE);
        vibrator = (Vibrator) app.getSystemService(Context.VIBRATOR_SERVICE);
    }

    boolean available() {
        return ir.available();
    }

    int freq() {
        return prefs.getInt("freq", FREQS[0]);
    }

    void setFreq(int f) {
        prefs.edit().putInt("freq", f).apply();
    }

    String frequencyProblem() {
        return ir.frequencyProblem(freq());
    }

    static String freqLabel(int f) {
        return (f / 1000) + " кГц";
    }

    void send(LtCommand cmd, Listener listener) {
        sendAll(null, Collections.singletonList(cmd), 0, listener);
    }

    /** Отправляет команды по очереди с паузой gapMs между ними. title != null — подпись пака. */
    void sendAll(final String title, final List<LtCommand> cmds, final int gapMs, final Listener listener) {
        if (!ir.available()) {
            listener.onResult("ИК-передатчик не найден на этом телефоне", false);
            return;
        }
        if (cmds.isEmpty()) {
            listener.onResult("Нет команд для отправки", false);
            return;
        }
        buzz();
        final int f = freq();
        exec.execute(() -> {
            String text;
            boolean ok;
            try {
                int used = f;
                for (int i = 0; i < cmds.size(); i++) {
                    if (i > 0 && gapMs > 0) Thread.sleep(gapMs);
                    used = ir.transmit(f, cmds.get(i));
                    if (title != null) {
                        final String progress = "… " + title + ": " + (i + 1) + "/" + cmds.size()
                                + "  ·  " + cmds.get(i).title;
                        main.post(() -> listener.onResult(progress, true));
                    }
                }
                LtCommand last = cmds.get(cmds.size() - 1);
                text = title == null
                        ? "✓ " + last.title + "  ·  " + last.hex() + "  ·  " + freqLabel(used)
                        : "✓ " + title + ": отправлено " + cmds.size() + " команд";
                ok = true;
            } catch (Exception e) {
                text = "Ошибка отправки: " + e.getMessage();
                ok = false;
            }
            final String t = text;
            final boolean o = ok;
            main.post(() -> listener.onResult(t, o));
        });
    }

    @SuppressWarnings("deprecation")
    private void buzz() {
        try {
            if (vibrator != null && vibrator.hasVibrator()) vibrator.vibrate(18);
        } catch (RuntimeException ignored) {
        }
    }
}
