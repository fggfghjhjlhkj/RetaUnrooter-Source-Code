package com.desk.questtmpcleaner;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.ComponentName;
import android.content.Intent;

/* JADX INFO: loaded from: classes3.dex */
final class SettingsLauncher {
    private SettingsLauncher() {
    }

    static boolean openWirelessDebugging(Activity activity) {
        Intent[] candidates = {new Intent().setComponent(new ComponentName("com.android.settings", "com.android.settings.Settings$WirelessDebuggingActivity")), new Intent("android.settings.WIRELESS_DEBUGGING_SETTINGS"), new Intent().setComponent(new ComponentName("com.android.settings", "com.android.settings.Settings$DevelopmentSettingsDashboardActivity")), new Intent("android.settings.APPLICATION_DEVELOPMENT_SETTINGS"), new Intent("android.settings.SETTINGS")};
        for (Intent intent : candidates) {
            intent.addFlags(402653184);
            try {
                activity.startActivity(intent);
                return true;
            } catch (ActivityNotFoundException | SecurityException e) {
            }
        }
        return false;
    }
}
