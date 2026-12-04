package com.xxxai.app;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

public class MainActivity extends Activity {
    private LinearLayout messages;
    private EditText prompt;
    private final int bg = Color.rgb(8, 8, 8);
    private final int panel = Color.rgb(25, 25, 25);
    private final int white = Color.WHITE;
    private final int muted = Color.rgb(170, 170, 170);

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(bg);
        getWindow().setNavigationBarColor(bg);
        getWindow().getDecorView().setSystemUiVisibility(0);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(18, 18, 18, 14);
        root.setBackgroundColor(bg);
        setContentView(root);

        TextView title = new TextView(this);
        title.setText("XXX AI");
        title.setTextColor(white);
        title.setTextSize(28);
        title.setTypeface(null, 1);
        root.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("Asisten AI pribadi");
        subtitle.setTextColor(muted);
        subtitle.setTextSize(14);
        root.addView(subtitle);

        ScrollView scroll = new ScrollView(this);
        LinearLayout.LayoutParams scrollParams = new LinearLayout.LayoutParams(-1, 0, 1);
        scrollParams.topMargin = 18;
        scrollParams.bottomMargin = 12;
        root.addView(scroll, scrollParams);

        messages = new LinearLayout(this);
        messages.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(messages);
        addMessage("XXX AI", "Halo! Tampilan aplikasi sudah siap. Layanan AI akan aktif setelah server API dikonfigurasi.");

        LinearLayout composer = new LinearLayout(this);
        composer.setOrientation(LinearLayout.HORIZONTAL);
        root.addView(composer);

        prompt = new EditText(this);
        prompt.setSingleLine(true);
        prompt.setHint("Tulis pesan...");
        prompt.setHintTextColor(muted);
        prompt.setTextColor(white);
        prompt.setBackgroundColor(panel);
        composer.addView(prompt, new LinearLayout.LayoutParams(0, 54, 1));

        Button send = button("Kirim");
        LinearLayout.LayoutParams sendParams = new LinearLayout.LayoutParams(-2, 54);
        sendParams.leftMargin = 8;
        composer.addView(send, sendParams);
        send.setOnClickListener(v -> sendMessage());

        Button floatButton = button("Buka Jendela Mengambang");
        LinearLayout.LayoutParams floatParams = new LinearLayout.LayoutParams(-1, 50);
        floatParams.topMargin = 12;
        root.addView(floatButton, floatParams);
        floatButton.setOnClickListener(v -> openFloating());

        Button readerButton = button("Aktifkan Baca Soal Otomatis");
        LinearLayout.LayoutParams readerParams = new LinearLayout.LayoutParams(-1, 50);
        readerParams.topMargin = 8;
        root.addView(readerButton, readerParams);
        readerButton.setOnClickListener(v -> startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));

        addMessage("Sistem", "Catatan: balasan AI sungguhan belum tersambung karena endpoint server dan akses API belum tersedia.");
    }

    private Button button(String text) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextColor(Color.BLACK);
        b.setAllCaps(false);
        b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(white));
        return b;
    }

    private void addMessage(String who, String body) {
        TextView item = new TextView(this);
        item.setText(who + "\n" + body);
        item.setTextColor(white);
        item.setTextSize(15);
        item.setPadding(14, 12, 14, 12);
        item.setBackgroundColor(panel);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.bottomMargin = 10;
        messages.addView(item, p);
    }

    private void sendMessage() {
        String value = prompt.getText().toString().trim();
        if (value.isEmpty()) return;
        addMessage("Kamu", value);
        prompt.setText("");
        addMessage("XXX AI", "Pesan diterima. Sambungan AI belum aktif; server OpenAI perlu dikonfigurasi terlebih dahulu.");
    }

    private void openFloating() {
        if (Build.VERSION.SDK_INT >= 23 && !Settings.canDrawOverlays(this)) {
            Intent permission = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getPackageName()));
            startActivity(permission);
            return;
        }
        Intent service = new Intent(this, FloatingChatService.class);
        startService(service);
    }
}
