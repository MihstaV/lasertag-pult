package ru.ltclub.pult;

import android.app.Activity;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Gravity;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/** Каркас экрана: верхняя панель (необязательна), прокручиваемое содержимое, строка состояния. */
abstract class BaseActivity extends Activity implements Remote.Listener {
    protected Remote remote;
    protected Store store;
    protected LinearLayout content;
    protected TextView status;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        remote = Remote.get(this);
        store = Store.get(this);
    }

    protected void page(String title) {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Ui.BG);

        if (title != null) root.addView(topBar(title));

        ScrollView scroll = new ScrollView(this);
        scroll.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));
        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        int pad = Ui.dp(this, 18);
        content.setPadding(pad, title == null ? Ui.dp(this, 14) : 0, pad, Ui.dp(this, 22));
        scroll.addView(content);
        root.addView(scroll);

        status = Ui.statusBar(this);
        status.setEllipsize(TextUtils.TruncateAt.END);
        status.setTextColor(Ui.MUTED);
        status.setText("Направьте телефон на датчик тагера");
        root.addView(status);

        setContentView(root);
    }

    private LinearLayout topBar(String title) {
        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(Ui.dp(this, 8), Ui.dp(this, 10), Ui.dp(this, 18), Ui.dp(this, 6));
        ImageView back = Ui.icon(this, R.drawable.ic_back, 48, Ui.TEXT);
        back.setPadding(Ui.dp(this, 12), Ui.dp(this, 12), Ui.dp(this, 12), Ui.dp(this, 12));
        back.setBackground(Ui.bg(this, 0x00000000, 0, 24));
        back.setOnClickListener(v -> finish());
        bar.addView(back);
        TextView t = Ui.text(this, title, 22, Ui.TEXT, true);
        t.setPadding(Ui.dp(this, 6), 0, 0, 0);
        bar.addView(t);
        return bar;
    }

    protected void send(LtCommand cmd) {
        remote.send(cmd, this);
    }

    @Override
    public void onResult(String text, boolean ok) {
        if (status != null) Ui.setStatus(status, text, ok);
    }
}
