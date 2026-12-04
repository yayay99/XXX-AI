package com.xxxai.app;

import android.app.Activity;
import android.content.Intent;
import android.content.ClipData;
import android.content.res.ColorStateList;
import android.database.Cursor;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.provider.Settings;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.util.ArrayList;

public class MainActivity extends Activity {
    private static final int PICK_FILES = 4102;
    private LinearLayout messages;
    private EditText prompt;
    private TextView attachmentInfo;
    private final ArrayList<Uri> attachments = new ArrayList<>();
    private final ArrayList<String> attachmentNames = new ArrayList<>();
    private final int bg = Color.rgb(8, 8, 8);
    private final int panel = Color.rgb(25, 25, 25);
    private final int white = Color.WHITE;
    private final int muted = Color.rgb(170, 170, 170);

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(bg);
        getWindow().setNavigationBarColor(bg);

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
        addMessage("XXX AI", "Halo! Kamu bisa memilih foto atau dokumen untuk dilampirkan. Analisis AI akan aktif setelah server dikonfigurasi.");

        attachmentInfo = new TextView(this);
        attachmentInfo.setText("Belum ada file dipilih.");
        attachmentInfo.setTextColor(muted);
        attachmentInfo.setTextSize(12);
        attachmentInfo.setPadding(2, 4, 2, 8);
        root.addView(attachmentInfo);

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

        Button attach = button("＋ Lampirkan foto / file");
        LinearLayout.LayoutParams attachParams = new LinearLayout.LayoutParams(-1, 48);
        attachParams.topMargin = 8;
        root.addView(attach, attachParams);
        attach.setOnClickListener(v -> openFilePicker());

        Button floatButton = button("Buka Jendela Mengambang");
        LinearLayout.LayoutParams floatParams = new LinearLayout.LayoutParams(-1, 50);
        floatParams.topMargin = 8;
        root.addView(floatButton, floatParams);
        floatButton.setOnClickListener(v -> openFloating());

        Button readerButton = button("Aktifkan Baca Soal Otomatis");
        LinearLayout.LayoutParams readerParams = new LinearLayout.LayoutParams(-1, 50);
        readerParams.topMargin = 8;
        root.addView(readerButton, readerParams);
        readerButton.setOnClickListener(v -> startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));

        addMessage("Sistem", "Lampiran saat ini baru dapat dipilih dan ditampilkan di aplikasi. Mengunggah serta menganalisis isi file membutuhkan server AI.");
    }

    private Button button(String text) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextColor(Color.BLACK);
        b.setAllCaps(false);
        b.setBackgroundTintList(ColorStateList.valueOf(white));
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

    private void openFilePicker() {
        Intent pick = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        pick.addCategory(Intent.CATEGORY_OPENABLE);
        pick.setType("*/*");
        pick.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
        pick.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
        startActivityForResult(Intent.createChooser(pick, "Pilih foto atau file"), PICK_FILES);
    }

    @Override protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != PICK_FILES || resultCode != RESULT_OK || data == null) return;
        if (data.getClipData() != null) {
            ClipData clip = data.getClipData();
            for (int i = 0; i < clip.getItemCount(); i++) addAttachment(clip.getItemAt(i).getUri(), data);
        } else if (data.getData() != null) {
            addAttachment(data.getData(), data);
        }
        refreshAttachmentInfo();
    }

    private void addAttachment(Uri uri, Intent source) {
        if (uri == null || attachments.contains(uri)) return;
        try {
            getContentResolver().takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
        } catch (Exception ignored) { }
        attachments.add(uri);
        attachmentNames.add(readDisplayName(uri));
    }

    private String readDisplayName(Uri uri) {
        String name = uri.getLastPathSegment();
        try (Cursor cursor = getContentResolver().query(uri, null, null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                int index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                if (index >= 0) name = cursor.getString(index);
            }
        } catch (Exception ignored) { }
        return name == null ? "File terlampir" : name;
    }

    private void refreshAttachmentInfo() {
        if (attachmentNames.isEmpty()) {
            attachmentInfo.setText("Belum ada file dipilih.");
            return;
        }
        StringBuilder text = new StringBuilder("Lampiran (" + attachmentNames.size() + "):");
        for (String name : attachmentNames) text.append("\n• ").append(name);
        attachmentInfo.setText(text.toString());
    }

    private void sendMessage() {
        String value = prompt.getText().toString().trim();
        if (value.isEmpty() && attachments.isEmpty()) return;
        addMessage("Kamu", (value.isEmpty() ? "" : value + "\n") +
                (attachmentNames.isEmpty() ? "" : "Lampiran: " + android.text.TextUtils.join(", ", attachmentNames)));
        prompt.setText("");
        if (!attachments.isEmpty()) {
            addMessage("XXX AI", "Lampiran sudah dipilih di perangkat, tetapi belum diunggah atau dianalisis. Server AI diperlukan untuk memprosesnya.");
            attachments.clear();
            attachmentNames.clear();
            refreshAttachmentInfo();
        } else {
            addMessage("XXX AI", "Pesan diterima. Sambungan AI belum aktif; server perlu dikonfigurasi terlebih dahulu.");
        }
    }

    private void openFloating() {
        if (Build.VERSION.SDK_INT >= 23 && !Settings.canDrawOverlays(this)) {
            Intent permission = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getPackageName()));
            startActivity(permission);
            return;
        }
        startService(new Intent(this, FloatingChatService.class));
    }
}
