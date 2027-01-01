package com.cs2phone.app;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.Locale;

/**
 * Draggable status chip drawn over Winlator: battery temperature, charge, free RAM,
 * Android thermal bucket. Tap toggles the detail line, drag moves it, survives app switch.
 */
public class OverlayService extends Service {

    public static final String ACTION_STOP = "com.cs2phone.app.action.STOP_OVERLAY";
    private static final String CHANNEL_ID = "cs2phone_overlay";
    private static final int NOTIFICATION_ID = 42;
    private static final long TICK_MS = 2000L;
    private static final int DRAG_SLOP_PX = 8;

    private static volatile boolean sRunning = false;

    public static boolean isRunning() {
        return sRunning;
    }

    private WindowManager windowManager;
    private View overlayView;
    private TextView primaryLine;
    private TextView detailLine;
    private boolean compact = false;
    private final Handler handler = new Handler(Looper.getMainLooper());

    private final Runnable tick = new Runnable() {
        @Override
        public void run() {
            refresh();
            handler.postDelayed(this, TICK_MS);
        }
    };

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onCreate() {
        super.onCreate();
        windowManager = (WindowManager) getSystemService(Context.WINDOW_SERVICE);
        createChannel();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null && ACTION_STOP.equals(intent.getAction())) {
            stopSelf();
            return START_NOT_STICKY;
        }
        Notification notification = buildNotification();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE);
        } else {
            startForeground(NOTIFICATION_ID, notification);
        }
        if (overlayView == null) {
            addOverlay();
        }
        sRunning = true;
        handler.removeCallbacks(tick);
        handler.post(tick);
        return START_NOT_STICKY;
    }

    @Override
    public void onDestroy() {
        handler.removeCallbacks(tick);
        if (overlayView != null) {
            try {
                windowManager.removeView(overlayView);
            } catch (RuntimeException ignored) {
                // Window already detached by the system (permission revoked / display change).
            }
        }
        overlayView = null;
        primaryLine = null;
        detailLine = null;
        sRunning = false;
        super.onDestroy();
    }

    private void createChannel() {
        NotificationManager nm = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID, getString(R.string.channel_overlay), NotificationManager.IMPORTANCE_LOW);
        channel.setShowBadge(false);
        if (nm != null) {
            nm.createNotificationChannel(channel);
        }
    }

    private Notification buildNotification() {
        PendingIntent open = PendingIntent.getActivity(
                this, 0, new Intent(this, MainActivity.class), PendingIntent.FLAG_IMMUTABLE);
        return new Notification.Builder(this, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_stat_monitor)
                .setContentTitle("CS2Phone")
                .setContentText("Monitor: battery temp, RAM, thermal")
                .setOngoing(true)
                .setContentIntent(open)
                .build();
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density);
    }

    private void addOverlay() {
        final float density = getResources().getDisplayMetrics().density;

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(12), dp(7), dp(12), dp(7));
        GradientDrawable background = new GradientDrawable();
        background.setColor(Color.parseColor("#CC161B22"));
        background.setCornerRadius(12f * density);
        background.setStroke(dp(1), Color.parseColor("#F0883E"));
        root.setBackground(background);

        TextView first = new TextView(this);
        first.setTextColor(Color.parseColor("#E6EDF3"));
        first.setTextSize(13f);
        first.setTypeface(Typeface.DEFAULT_BOLD);
        TextView second = new TextView(this);
        second.setTextColor(Color.parseColor("#8B949E"));
        second.setTextSize(11f);
        root.addView(first);
        root.addView(second);
        primaryLine = first;
        detailLine = second;

        final WindowManager.LayoutParams params = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT);
        params.gravity = Gravity.TOP | Gravity.START;
        params.x = dp(16);
        params.y = dp(140);

        final View view = root;
        root.setOnTouchListener(new View.OnTouchListener() {
            private int downX;
            private int downY;
            private float rawX;
            private float rawY;
            private boolean dragged;

            @Override
            public boolean onTouch(View v, MotionEvent event) {
                switch (event.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        downX = params.x;
                        downY = params.y;
                        rawX = event.getRawX();
                        rawY = event.getRawY();
                        dragged = false;
                        return true;
                    case MotionEvent.ACTION_MOVE: {
                        int dx = (int) (event.getRawX() - rawX);
                        int dy = (int) (event.getRawY() - rawY);
                        if (Math.abs(dx) > DRAG_SLOP_PX || Math.abs(dy) > DRAG_SLOP_PX) {
                            dragged = true;
                        }
                        if (dragged) {
                            params.x = downX + dx;
                            params.y = downY + dy;
                            try {
                                windowManager.updateViewLayout(view, params);
                            } catch (RuntimeException ignored) {
                                // View detached mid-drag.
                            }
                        }
                        return true;
                    }
                    case MotionEvent.ACTION_UP:
                        if (!dragged) {
                            compact = !compact;
                            refresh();
                        }
                        return true;
                    default:
                        return false;
                }
            }
        });

        windowManager.addView(root, params);
        overlayView = root;
        refresh();
    }

    private void refresh() {
        DeviceProbe.Snapshot s = DeviceProbe.snapshot(this);
        String temp = Float.isNaN(s.batteryTempC) ? "--.-" : String.format(Locale.US, "%.1f", s.batteryTempC);
        String ramGb = String.format(Locale.US, "%.1f", s.freeRamMb / 1024f);
        String charge = s.batteryPercent >= 0 ? s.batteryPercent + "%" : "--%";
        String plug = s.charging ? " +" : "";
        if (primaryLine != null) {
            primaryLine.setText(temp + "°C  " + charge + plug + "  " + ramGb + " GB");
        }

        TextView detail = detailLine;
        if (detail == null) {
            return;
        }
        detail.setVisibility(compact ? View.GONE : View.VISIBLE);
        String headroom = Float.isNaN(s.thermalHeadroom) ? ""
                : String.format(Locale.US, "  hr %.2f", s.thermalHeadroom);
        detail.setText("thermal: " + s.thermalLabel + headroom + "  free " + (int) s.freeStorageGb + " GB");
        int color;
        if (s.thermalStatus >= 4) {
            color = Color.parseColor("#F85149");
        } else if (s.thermalStatus == 3) {
            color = Color.parseColor("#F0883E");
        } else {
            color = Color.parseColor("#8B949E");
        }
        detail.setTextColor(color);
    }
}
