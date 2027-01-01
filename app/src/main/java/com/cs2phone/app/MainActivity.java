package com.cs2phone.app;

import android.Manifest;
import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.provider.Settings;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity {

    private static final int REQ_NOTIFICATIONS = 1;

    private final Handler handler = new Handler(Looper.getMainLooper());

    private TextView tempValue;
    private TextView thermalValue;
    private TextView ramValue;
    private TextView storageValue;
    private Button launchButton;
    private Button overlayButton;

    private static final String[][] WINLATOR_PACKAGES = {
            {"com.winlator", "Winlator"},
            {"com.winlator.cmod", "Winlator Cmod"},
            {"com.winlator.bionic", "Winlator Bionic"},
            {"com.gamehub", "GameHub"},
    };

    private final Runnable refreshTiles = new Runnable() {
        @Override
        public void run() {
            renderSnapshot(DeviceProbe.snapshot(MainActivity.this));
            handler.postDelayed(this, 2000L);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, REQ_NOTIFICATIONS);
        }
        setContentView(buildUi());
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateButtons();
        handler.removeCallbacks(refreshTiles);
        handler.post(refreshTiles);
    }

    @Override
    protected void onPause() {
        super.onPause();
        handler.removeCallbacks(refreshTiles);
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacks(refreshTiles);
        super.onDestroy();
    }

    // ------------------------------------------------------------------ UI

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density);
    }

    private TextView label(String text, float sizeSp, int color, boolean bold, boolean mono) {
        TextView view = new TextView(this);
        view.setText(text);
        view.setTextSize(sizeSp);
        view.setTextColor(color);
        if (bold) {
            view.setTypeface(Typeface.DEFAULT_BOLD);
        }
        if (mono) {
            view.setTypeface(Typeface.MONOSPACE);
        }
        return view;
    }

    private LinearLayout card() {
        float density = getResources().getDisplayMetrics().density;
        LinearLayout view = new LinearLayout(this);
        view.setOrientation(LinearLayout.VERTICAL);
        view.setPadding(dp(14), dp(12), dp(14), dp(12));
        GradientDrawable background = new GradientDrawable();
        background.setColor(getColor(R.color.card));
        background.setCornerRadius(14f * density);
        background.setStroke(dp(1), Color.parseColor("#2B3440"));
        view.setBackground(background);
        return view;
    }

    private LinearLayout.LayoutParams cardParams() {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(10);
        return lp;
    }

    private Button button(String text, boolean primary, final Runnable onClick) {
        float density = getResources().getDisplayMetrics().density;
        Button btn = new Button(this);
        btn.setText(text);
        btn.setAllCaps(false);
        btn.setTextSize(primary ? 17f : 15f);
        btn.setTextColor(primary ? Color.parseColor("#0D1117") : getColor(R.color.text));
        GradientDrawable background = new GradientDrawable();
        background.setColor(primary ? getColor(R.color.accent) : Color.parseColor("#21262D"));
        background.setCornerRadius(14f * density);
        if (!primary) {
            background.setStroke(dp(1), Color.parseColor("#30363D"));
        }
        btn.setBackground(background);
        btn.setStateListAnimator(null);
        btn.setMinimumHeight(0);
        btn.setMinHeight(0);
        btn.setMinimumWidth(0);
        btn.setMinWidth(0);
        btn.setPadding(dp(14), dp(15), dp(14), dp(15));
        btn.setLayoutParams(cardParams());
        btn.setOnClickListener(v -> onClick.run());
        return btn;
    }

    private interface ValueSink {
        void accept(TextView view);
    }

    private LinearLayout gridTile(String title, final ValueSink sink) {
        LinearLayout tile = card();
        TextView header = label(title, 11f, getColor(R.color.dim), true, false);
        header.setLetterSpacing(0.08f);
        final TextView value = label("—", 17f, getColor(R.color.text), true, false);
        tile.addView(header);
        tile.addView(value);
        sink.accept(value);
        return tile;
    }

    private LinearLayout gridRow(LinearLayout left, LinearLayout right) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams lpLeft = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lpLeft.topMargin = dp(10);
        lpLeft.rightMargin = dp(5);
        LinearLayout.LayoutParams lpRight = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lpRight.topMargin = dp(10);
        lpRight.leftMargin = dp(5);
        row.addView(left, lpLeft);
        row.addView(right, lpRight);
        return row;
    }

    private TextView sectionTitle(String text) {
        TextView header = label(text, 13f, getColor(R.color.accent), true, false);
        header.setLetterSpacing(0.06f);
        header.setPadding(dp(2), dp(26), 0, dp(2));
        return header;
    }

    private String readAsset(String name) {
        try (InputStream in = getAssets().open(name)) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buffer = new byte[4096];
            int n;
            while ((n = in.read(buffer)) > 0) {
                out.write(buffer, 0, n);
            }
            return new String(out.toByteArray(), StandardCharsets.UTF_8).trim();
        } catch (Exception e) {
            return "(файл " + name + " відсутній в APK)";
        }
    }

    private void addConfigCard(LinearLayout parent, String title, String body,
                               String[] actionLabels, Runnable[] actions) {
        parent.addView(sectionTitle(title));
        LinearLayout box = card();
        TextView content = label(body, 12f, getColor(R.color.text), false, true);
        content.setTextIsSelectable(true);
        content.setLineSpacing(0f, 1.15f);
        box.addView(content);
        if (actionLabels.length > 0) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setLayoutParams(cardParams());
            for (int i = 0; i < actionLabels.length; i++) {
                Button btn = button(actionLabels[i], false, actions[i]);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                        0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                if (i > 0) {
                    lp.leftMargin = dp(8);
                }
                btn.setLayoutParams(lp);
                row.addView(btn);
            }
            box.addView(row);
        }
        parent.addView(box, cardParams());
    }

    private ScrollView buildUi() {
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(getColor(R.color.bg));
        scroll.setFitsSystemWindows(true);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(14), dp(16), dp(28));
        scroll.addView(root);

        // Header
        root.addView(label("CS2Phone", 28f, getColor(R.color.accent), true, false));
        DeviceProbe.Snapshot sn = DeviceProbe.snapshot(this);
        String device = Build.MANUFACTURER + " " + Build.MODEL + " · Android " + Build.VERSION.RELEASE + " · "
                + String.format(Locale.US, "%.1f GB RAM", sn.totalRamMb / 1024f);
        root.addView(label(device, 12f, getColor(R.color.dim), false, false));

        // Live status grid
        LinearLayout tileTemp = gridTile("БАТАРЕЯ", view -> tempValue = view);
        LinearLayout tileThermal = gridTile("THERMAL", view -> thermalValue = view);
        LinearLayout tileRam = gridTile("ВІЛЬНО RAM", view -> ramValue = view);
        LinearLayout tileStorage = gridTile("ВІЛЬНО НА ДИСКУ", view -> storageValue = view);
        root.addView(gridRow(tileTemp, tileThermal));
        root.addView(gridRow(tileRam, tileStorage));

        // Primary actions
        launchButton = button("▶ Запустити Winlator", true, this::launchWinlator);
        root.addView(launchButton);
        overlayButton = button("Монітор поверх гри", false, this::toggleOverlay);
        root.addView(overlayButton);

        TextView hint = label(
                "Монітор — плаваюча плашка поверх Winlator: температура батареї, заряд, вільна RAM, thermal-статус. "
                        + "Перетягуй пальцем, тап — згорнути.",
                12f, getColor(R.color.dim), false, false);
        hint.setPadding(dp(4), dp(8), dp(4), 0);
        root.addView(hint);

        // Config assets (bundled from repo config/)
        final String preset = readAsset("winlator-preset.md");
        addConfigCard(root, "КОНТЕЙНЕР WINLATOR — ПРЕСЕТ ПІД POCO F7", preset,
                new String[]{"Скопіювати"},
                new Runnable[]{() -> copyToClipboard("Winlator preset", preset)});

        final String launchArgs = readAsset("launch-args.txt");
        addConfigCard(root, "ПАРАМЕТРИ ЗАПУСКУ CS2 (SHORTCUT)", readAsset("launch-options.txt"),
                new String[]{"Скопіювати", "Зберегти"},
                new Runnable[]{
                        () -> copyToClipboard("CS2 launch args", launchArgs),
                        () -> saveToDownloads("cs2-launch-args.txt", "text/plain", launchArgs)
                });

        final String autoexec = readAsset("autoexec.cfg");
        addConfigCard(root, "autoexec.cfg", autoexec,
                new String[]{"Скопіювати", "В Downloads"},
                new Runnable[]{
                        () -> copyToClipboard("autoexec.cfg", autoexec),
                        () -> saveToDownloads("autoexec.cfg", "text/plain", autoexec)
                });

        TextView footer = label("CS2Phone 1.0.0 · конфіги вбудовано з config/ репозиторію",
                11f, getColor(R.color.dim), false, false);
        footer.setPadding(0, dp(22), 0, 0);
        root.addView(footer);

        return scroll;
    }

    // ------------------------------------------------------------------ status

    private void renderSnapshot(DeviceProbe.Snapshot s) {
        if (tempValue != null) {
            String temp = Float.isNaN(s.batteryTempC) ? "— °C"
                    : String.format(Locale.US, "%.1f °C", s.batteryTempC);
            tempValue.setText(temp + (s.charging ? " +" : ""));
        }
        if (thermalValue != null) {
            thermalValue.setText(s.thermalLabel);
            int color;
            if (s.thermalStatus >= 4) {
                color = getColor(R.color.bad);
            } else if (s.thermalStatus == 3) {
                color = getColor(R.color.accent);
            } else {
                color = getColor(R.color.ok);
            }
            thermalValue.setTextColor(color);
        }
        if (ramValue != null) {
            ramValue.setText(String.format(Locale.US, "%.1f GB", s.freeRamMb / 1024f));
        }
        if (storageValue != null) {
            storageValue.setText(String.format(Locale.US, "%.0f GB", s.freeStorageGb));
        }
    }

    private void updateButtons() {
        String[] found = findWinlator();
        if (launchButton != null) {
            launchButton.setText(found != null ? "▶ Запустити " + found[1] : "▶ Завантажити Winlator");
        }
        if (overlayButton != null) {
            overlayButton.setText(OverlayService.isRunning() ? "Зупинити монітор" : "Монітор поверх гри");
        }
    }

    // ------------------------------------------------------------------ actions

    /** Returns {packageName, label} for the first installed Winlator-family app, or null. */
    private String[] findWinlator() {
        PackageManager pm = getPackageManager();
        for (String[] candidate : WINLATOR_PACKAGES) {
            if (pm.getLaunchIntentForPackage(candidate[0]) != null) {
                return candidate;
            }
        }
        try {
            List<ApplicationInfo> installed = pm.getInstalledApplications(0);
            for (ApplicationInfo app : installed) {
                String name = app.packageName.toLowerCase(Locale.US);
                if ((name.contains("winlator") || name.contains("gamehub"))
                        && pm.getLaunchIntentForPackage(app.packageName) != null) {
                    return new String[]{app.packageName, String.valueOf(pm.getApplicationLabel(app))};
                }
            }
        } catch (RuntimeException ignored) {
            // Package manager unavailable; fall through.
        }
        return null;
    }

    private void launchWinlator() {
        String[] found = findWinlator();
        if (found == null) {
            toast("Winlator не знайдено — відкриваю сторінку завантаження");
            try {
                startActivity(new Intent(Intent.ACTION_VIEW,
                        Uri.parse("https://github.com/brunodev85/winlator/releases/latest")));
            } catch (RuntimeException e) {
                toast("Немає браузера для відкриття посилання");
            }
            return;
        }
        Intent intent = getPackageManager().getLaunchIntentForPackage(found[0]);
        if (intent == null) {
            toast("Не вдалося відкрити " + found[1]);
            return;
        }
        try {
            startActivity(intent);
        } catch (RuntimeException e) {
            toast("Помилка запуску: " + e.getMessage());
        }
    }

    private void toggleOverlay() {
        if (OverlayService.isRunning()) {
            startService(new Intent(this, OverlayService.class).setAction(OverlayService.ACTION_STOP));
            handler.postDelayed(this::updateButtons, 350L);
            return;
        }
        if (!Settings.canDrawOverlays(this)) {
            toast("Дай дозвіл «Поверх інших застосунків» і повернись");
            try {
                startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:" + getPackageName())));
            } catch (RuntimeException e) {
                toast("Не вдалося відкрити налаштування дозволу");
            }
            return;
        }
        try {
            startForegroundService(new Intent(this, OverlayService.class));
        } catch (RuntimeException e) {
            toast("Не вдалося стартувати монітор: " + e.getMessage());
            return;
        }
        handler.postDelayed(this::updateButtons, 350L);
    }

    private void copyToClipboard(String label, String text) {
        ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        if (cm == null) {
            toast("Буфер обміну недоступний");
            return;
        }
        cm.setPrimaryClip(ClipData.newPlainText(label, text));
        toast("Скопійовано: " + label);
    }

    private void saveToDownloads(String name, String mime, String text) {
        try {
            ContentValues values = new ContentValues();
            values.put(MediaStore.MediaColumns.DISPLAY_NAME, name);
            values.put(MediaStore.MediaColumns.MIME_TYPE, mime);
            values.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/CS2Phone");
            Uri uri = getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
            if (uri == null) {
                toast("Не вдалося створити файл");
                return;
            }
            try (java.io.OutputStream out = getContentResolver().openOutputStream(uri)) {
                if (out == null) {
                    toast("Не вдалося відкрити файл для запису");
                    return;
                }
                out.write(text.getBytes(StandardCharsets.UTF_8));
            }
            toast("Збережено: Downloads/CS2Phone/" + name);
        } catch (Exception e) {
            toast("Помилка запису: " + e.getMessage());
        }
    }

    private void toast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}
