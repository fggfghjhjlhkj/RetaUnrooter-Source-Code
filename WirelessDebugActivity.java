package com.desk.questtmpcleaner;

import android.app.Activity;
import android.os.Bundle;
import android.widget.Toast;

/* JADX INFO: loaded from: classes3.dex */
public class WirelessDebugActivity extends Activity {
    @Override // android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!SettingsLauncher.openWirelessDebugging(this)) {
            Toast.makeText(this, "No Android settings app found", 0).show();
        }
        finish();
    }
}
