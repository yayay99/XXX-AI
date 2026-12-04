package com.xxxai.app;

import android.app.Service;
import android.content.Intent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.IntentFilter;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.os.Build;
import android.os.IBinder;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

public class FloatingChatService extends Service {
    private WindowManager manager;
    private View panel;
    private WindowManager.LayoutParams params;
    private TextView screenText;
    private final BroadcastReceiver textReceiver = new BroadcastReceiver() {
        @Override public void onReceive(Context context, Intent intent) {
            if (screenText != null) {
                String text = getSharedPreferences(QuestionReaderService.PREFS, MODE_PRIVATE)
                        .getString(QuestionReaderService.KEY_TEXT, "Belum ada teks yang terbaca.");
                screenText.setText(text.length() > 2200 ? text.substring(0, 2200) : text);
            }
        }
    };

    @Override public IBinder onBind(Intent intent) { return null; }

    @Override public void onCreate() {
        super.onCreate();
        manager = (WindowManager) getSystemService(WINDOW_SERVICE);
        int type = Build.VERSION.SDK_INT >= 26
                ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                : WindowManager.LayoutParams.TYPE_PHONE;

        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(14, 10, 14, 12);
        box.setBackgroundColor(Color.rgb(22, 22, 22));

        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        box.addView(header);

        TextView title = new TextView(this);
        title.setText("XXX AI");
        title.setTextColor(Color.WHITE);
        title.setTextSize(18);
        title.setTypeface(null, 1);
        header.addView(title, new LinearLayout.LayoutParams(0, 44, 1));

        Button close = new Button(this);
        close.setText("X");
        close.setTextColor(Color.BLACK);
        close.setOnClickListener(v -> stopSelf());
        header.addView(close, new LinearLayout.LayoutParams(52, 44));

        TextView info = new TextView(this);
        info.setText("Jendela mengambang aktif. AI menunggu konfigurasi server.");
        info.setTextColor(Color.WHITE);
        info.setPadding(4, 12, 4, 12);
        box.addView(info);

        TextView readerTitle = new TextView(this);
        readerTitle.setText("Teks yang terbaca dari layar");
        readerTitle.setTextColor(Color.WHITE);
        readerTitle.setTextSize(14);
        readerTitle.setPadding(4, 10, 4, 4);
        box.addView(readerTitle);

        screenText = new TextView(this);
        screenText.setText("Aktifkan layanan aksesibilitas XXX AI untuk membaca teks yang tersedia di aplikasi lain.");
        screenText.setTextColor(Color.LTGRAY);
        screenText.setTextSize(13);
        screenText.setMaxHeight(220);
        box.addView(screenText);

        EditText input = new EditText(this);
        input.setSingleLine(true);
        input.setHint("Tulis pesan...");
        input.setTextColor(Color.WHITE);
        input.setHintTextColor(Color.LTGRAY);
        box.addView(input);

        Button send = new Button(this);
        send.setText("Kirim");
        send.setOnClickListener(v -> {
            info.setText("Pesan: " + input.getText().toString()
                    + "\nBalasan AI belum tersedia sampai server API disambungkan.");
            input.setText("");
        });
        box.addView(send);

        panel = box;
        params = new WindowManager.LayoutParams(
                310, WindowManager.LayoutParams.WRAP_CONTENT, type,
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT);
        params.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
        params.y = 120;

        title.setOnTouchListener(new View.OnTouchListener() {
            private int startX, startY;
            private float touchX, touchY;
            @Override public boolean onTouch(View v, MotionEvent e) {
                if (e.getAction() == MotionEvent.ACTION_DOWN) {
                    startX = params.x; startY = params.y;
                    touchX = e.getRawX(); touchY = e.getRawY();
                    return true;
                }
                if (e.getAction() == MotionEvent.ACTION_MOVE) {
                    params.x = startX + (int)(e.getRawX() - touchX);
                    params.y = startY + (int)(e.getRawY() - touchY);
                    manager.updateViewLayout(panel, params);
                    return true;
                }
                return e.getAction() == MotionEvent.ACTION_UP;
            }
        });
        manager.addView(panel, params);
        IntentFilter filter = new IntentFilter(QuestionReaderService.ACTION_TEXT_UPDATED);
        if (Build.VERSION.SDK_INT >= 33) registerReceiver(textReceiver, filter, Context.RECEIVER_NOT_EXPORTED);
        else registerReceiver(textReceiver, filter);
        textReceiver.onReceive(this, null);
    }

    @Override public void onDestroy() {
        if (panel != null && manager != null) manager.removeView(panel);
        super.onDestroy();
    }
}
