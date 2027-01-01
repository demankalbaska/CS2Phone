package com.cs2phone.app;

import android.app.ActivityManager;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.BatteryManager;
import android.os.Build;
import android.os.Environment;
import android.os.PowerManager;
import android.os.StatFs;

/** One point-in-time reading of the things that decide whether CS2 will hold 60 fps. */
final class DeviceProbe {

    private static final String[] THERMAL_LABELS = {
            "none", "light", "moderate", "severe", "critical", "emergency", "shutdown"
    };

    private DeviceProbe() {
    }

    static final class Snapshot {
        final int batteryPercent;
        final float batteryTempC;
        final boolean charging;
        final int thermalStatus;
        final String thermalLabel;
        final float thermalHeadroom;
        final long freeRamMb;
        final long totalRamMb;
        final float freeStorageGb;
        final float totalStorageGb;

        Snapshot(int batteryPercent, float batteryTempC, boolean charging, int thermalStatus,
                 String thermalLabel, float thermalHeadroom, long freeRamMb, long totalRamMb,
                 float freeStorageGb, float totalStorageGb) {
            this.batteryPercent = batteryPercent;
            this.batteryTempC = batteryTempC;
            this.charging = charging;
            this.thermalStatus = thermalStatus;
            this.thermalLabel = thermalLabel;
            this.thermalHeadroom = thermalHeadroom;
            this.freeRamMb = freeRamMb;
            this.totalRamMb = totalRamMb;
            this.freeStorageGb = freeStorageGb;
            this.totalStorageGb = totalStorageGb;
        }
    }

    static String thermalLabel(int status) {
        if (status >= 0 && status < THERMAL_LABELS.length) {
            return THERMAL_LABELS[status];
        }
        return "unknown";
    }

    static Snapshot snapshot(Context context) {
        Intent battery = context.registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));

        int level = battery != null ? battery.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) : -1;
        int scale = battery != null ? battery.getIntExtra(BatteryManager.EXTRA_SCALE, -1) : -1;
        int percent = (level >= 0 && scale > 0) ? level * 100 / scale : -1;

        int tempRaw = battery != null ? battery.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, Integer.MIN_VALUE)
                : Integer.MIN_VALUE;
        float tempC = tempRaw == Integer.MIN_VALUE ? Float.NaN : tempRaw / 10f;

        int status = battery != null ? battery.getIntExtra(BatteryManager.EXTRA_STATUS, -1) : -1;
        boolean charging = status == BatteryManager.BATTERY_STATUS_CHARGING
                || status == BatteryManager.BATTERY_STATUS_FULL;

        PowerManager pm = (PowerManager) context.getSystemService(Context.POWER_SERVICE);
        int thermal = pm != null ? pm.getCurrentThermalStatus() : 0;
        float headroom = Float.NaN;
        if (pm != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            headroom = pm.getThermalHeadroom(0);
        }

        ActivityManager am = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
        ActivityManager.MemoryInfo mem = new ActivityManager.MemoryInfo();
        if (am != null) {
            am.getMemoryInfo(mem);
        }

        StatFs stat = new StatFs(Environment.getDataDirectory().getPath());
        float freeGb = stat.getAvailableBytes() / 1073741824f;
        float totalGb = stat.getTotalBytes() / 1073741824f;

        return new Snapshot(percent, tempC, charging, thermal, thermalLabel(thermal), headroom,
                mem.availMem / 1048576L, mem.totalMem / 1048576L, freeGb, totalGb);
    }
}
