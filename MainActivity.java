package com.desk.questtmpcleaner;

import android.app.Activity;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import io.github.muntashirakon.adb.AdbAuthenticationFailedException;
import io.github.muntashirakon.adb.AdbConnection;
import io.github.muntashirakon.adb.AdbPairingRequiredException;
import io.github.muntashirakon.adb.AdbStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import org.conscrypt.BuildConfig;

/* JADX INFO: loaded from: classes3.dex */
public class MainActivity extends Activity {
    private static final String[] CLEAN_COMMANDS = {"rm -rf /data/local/tmp/*", "rm -rf /data/local/tmp/.tiramisu"};
    private static final String HOST = "127.0.0.1";
    private static final String KEY_PAIR_PORT = "pair_port";
    private static final int LEGACY_PORT = 5555;
    private static final String PREFS = "reta_unroot";
    private static final String VERIFY_COMMAND = "ls -al /data/local/tmp";
    private AdbManager adb;
    private Button cleanButton;
    private Button pairButton;
    private EditText pairCodeField;
    private EditText pairPortField;
    private TextView statusView;
    private Button wirelessButton;
    private final ExecutorService worker = Executors.newSingleThreadExecutor();

    @Override // android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(C0000R.layout.activity_main);
        this.adb = new AdbManager(this);
        this.pairPortField = (EditText) findViewById(C0000R.id.field_pair_port);
        this.pairCodeField = (EditText) findViewById(C0000R.id.field_pair_code);
        this.statusView = (TextView) findViewById(C0000R.id.status);
        this.pairButton = (Button) findViewById(C0000R.id.btn_pair);
        this.cleanButton = (Button) findViewById(C0000R.id.btn_clean);
        this.wirelessButton = (Button) findViewById(C0000R.id.btn_wireless);
        String savedPort = getSharedPreferences(PREFS, 0).getString(KEY_PAIR_PORT, BuildConfig.FLAVOR);
        this.pairPortField.setText(savedPort);
        this.pairButton.setOnClickListener(new View.OnClickListener() { // from class: com.desk.questtmpcleaner.MainActivity$$ExternalSyntheticLambda4
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.lambda$onCreate$0(view);
            }
        });
        this.cleanButton.setOnClickListener(new View.OnClickListener() { // from class: com.desk.questtmpcleaner.MainActivity$$ExternalSyntheticLambda5
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.lambda$onCreate$1(view);
            }
        });
        this.wirelessButton.setOnClickListener(new View.OnClickListener() { // from class: com.desk.questtmpcleaner.MainActivity$$ExternalSyntheticLambda6
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.lambda$onCreate$2(view);
            }
        });
        showStatus("Tap Clean.", C0000R.color.text_dim);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$onCreate$0(View v) {
        pairOnly();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$onCreate$1(View v) {
        cleanTmp();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$onCreate$2(View v) {
        if (!SettingsLauncher.openWirelessDebugging(this)) {
            showStatus("No Android settings app found", C0000R.color.error);
        }
    }

    @Override // android.app.Activity
    protected void onDestroy() {
        super.onDestroy();
        try {
            if (this.adb.isConnected()) {
                this.adb.disconnect();
            }
        } catch (IOException e) {
        }
        this.worker.shutdownNow();
    }

    private void pairOnly() {
        final int pairPort = intOf(textOf(this.pairPortField), -1);
        final String pairCode = textOf(this.pairCodeField);
        if (pairPort <= 0 || pairCode.isEmpty()) {
            showStatus("Pairing needs the pairing port and the 6-digit code.", C0000R.color.error);
            return;
        }
        getSharedPreferences(PREFS, 0).edit().putString(KEY_PAIR_PORT, String.valueOf(pairPort)).apply();
        setBusy(true);
        showStatus("Pairing ...", C0000R.color.text_dim);
        this.worker.execute(new Runnable() { // from class: com.desk.questtmpcleaner.MainActivity$$ExternalSyntheticLambda3
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$pairOnly$4(pairPort, pairCode);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$pairOnly$4(int pairPort, String pairCode) {
        try {
            try {
                this.adb.setHostAddress(HOST);
                this.adb.setApi(Build.VERSION.SDK_INT);
                this.adb.setTimeout(120L, TimeUnit.SECONDS);
                this.adb.pair(HOST, pairPort, pairCode);
                showStatus("Paired", C0000R.color.success);
                runOnUiThread(new Runnable() { // from class: com.desk.questtmpcleaner.MainActivity$$ExternalSyntheticLambda2
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.lambda$pairOnly$3();
                    }
                });
            } catch (Exception e) {
                showStatus("Pairing failed: " + describe(e), C0000R.color.error);
            }
        } finally {
            setBusy(false);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$pairOnly$3() {
        this.pairCodeField.setText(BuildConfig.FLAVOR);
    }

    private void cleanTmp() {
        final int pairPort = intOf(textOf(this.pairPortField), -1);
        final String pairCode = textOf(this.pairCodeField);
        getSharedPreferences(PREFS, 0).edit().putString(KEY_PAIR_PORT, pairPort > 0 ? String.valueOf(pairPort) : BuildConfig.FLAVOR).apply();
        setBusy(true);
        showStatus("Working ...", C0000R.color.text_dim);
        this.worker.execute(new Runnable() { // from class: com.desk.questtmpcleaner.MainActivity$$ExternalSyntheticLambda1
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$cleanTmp$6(pairPort, pairCode);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$cleanTmp$6(int pairPort, String pairCode) {
        boolean clean;
        try {
            try {
                try {
                    this.adb.setHostAddress(HOST);
                    this.adb.setApi(Build.VERSION.SDK_INT);
                    this.adb.setTimeout(120L, TimeUnit.SECONDS);
                    if (!this.adb.isConnected() && pairPort > 0 && !pairCode.isEmpty()) {
                        showStatus("Pairing ...", C0000R.color.text_dim);
                        this.adb.pair(HOST, pairPort, pairCode);
                        runOnUiThread(new Runnable() { // from class: com.desk.questtmpcleaner.MainActivity$$ExternalSyntheticLambda0
                            @Override // java.lang.Runnable
                            public final void run() {
                                this.f$0.lambda$cleanTmp$5();
                            }
                        });
                    }
                    if (!this.adb.isConnected() && !ensureConnected()) {
                        showStatus("No ADB connection to the headset.", C0000R.color.error);
                        return;
                    }
                    try {
                        clean = runClean(this.adb.getAdbConnection());
                    } catch (Exception e) {
                        try {
                            if (this.adb.isConnected()) {
                                this.adb.disconnect();
                            }
                        } catch (IOException e2) {
                        }
                        if (!ensureConnected()) {
                            showStatus("Connection lost and could not reconnect.", C0000R.color.error);
                            return;
                        }
                        clean = runClean(this.adb.getAdbConnection());
                    }
                    if (clean) {
                        showStatus("Success", C0000R.color.success);
                    } else {
                        showStatus("Some files remained in /data/local/tmp.", C0000R.color.error);
                    }
                } catch (AdbAuthenticationFailedException e3) {
                    showStatus("Key rejected. Tap Allow on the headset, then Clean again.", C0000R.color.error);
                } catch (AdbPairingRequiredException e4) {
                    showStatus("Pairing needed. Enter the pairing port and code, then Clean again.", C0000R.color.error);
                }
            } catch (Exception e5) {
                showStatus("Failed: " + describe(e5), C0000R.color.error);
            }
        } finally {
            setBusy(false);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$cleanTmp$5() {
        this.pairCodeField.setText(BuildConfig.FLAVOR);
    }

    private boolean ensureConnected() {
        try {
            if (this.adb.connect(HOST, LEGACY_PORT)) {
                return true;
            }
        } catch (AdbAuthenticationFailedException e) {
            return false;
        } catch (AdbPairingRequiredException e2) {
        } catch (Exception e3) {
        }
        try {
            return this.adb.autoConnect(getApplicationContext(), 4000L);
        } catch (Exception e4) {
            return false;
        }
    }

    private boolean runClean(AdbConnection connection) throws Exception {
        if (connection == null) {
            throw new IOException("No connection handle");
        }
        for (String command : CLEAN_COMMANDS) {
            exec(connection, command);
        }
        String listing = exec(connection, VERIFY_COMMAND);
        return !hasEntries(listing);
    }

    private static boolean hasEntries(String listing) {
        if (listing == null) {
            return false;
        }
        for (String raw : listing.split("\\r?\\n")) {
            String line = raw.trim();
            if (!line.isEmpty() && !line.startsWith("total ")) {
                String[] tokens = line.split("\\s+");
                String name = tokens[tokens.length - 1];
                if (!".".equals(name) && !"..".equals(name)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static String exec(AdbConnection connection, String command) throws Exception {
        AdbStream stream = connection.open("shell:" + command);
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        try {
            InputStream in = stream.openInputStream();
            byte[] chunk = new byte[8192];
            while (true) {
                try {
                    int read = in.read(chunk);
                    if (read == -1) {
                        break;
                    }
                    buffer.write(chunk, 0, read);
                } catch (IOException e) {
                }
            }
            return buffer.toString("UTF-8");
            return buffer.toString("UTF-8");
        } finally {
            try {
                stream.close();
            } catch (IOException e2) {
            }
        }
    }

    private void showStatus(final String message, final int colorRes) {
        runOnUiThread(new Runnable() { // from class: com.desk.questtmpcleaner.MainActivity$$ExternalSyntheticLambda8
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$showStatus$7(message, colorRes);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$showStatus$7(String message, int colorRes) {
        this.statusView.setText(message);
        this.statusView.setTextColor(getColor(colorRes));
    }

    private void setBusy(final boolean busy) {
        runOnUiThread(new Runnable() { // from class: com.desk.questtmpcleaner.MainActivity$$ExternalSyntheticLambda7
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$setBusy$8(busy);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$setBusy$8(boolean busy) {
        this.pairButton.setEnabled(!busy);
        this.cleanButton.setEnabled(!busy);
        this.wirelessButton.setEnabled(!busy);
        this.cleanButton.setText(busy ? C0000R.string.btn_working : C0000R.string.btn_clean);
    }

    private static String textOf(EditText field) {
        return field.getText().toString().trim();
    }

    private static int intOf(String value, int fallback) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private static String describe(Throwable throwable) {
        String message = throwable.getMessage();
        return throwable.getClass().getSimpleName() + (message == null ? BuildConfig.FLAVOR : ": " + message);
    }
}
