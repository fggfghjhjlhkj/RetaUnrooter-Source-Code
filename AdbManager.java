package com.desk.questtmpcleaner;

import android.content.Context;
import io.github.muntashirakon.adb.AbsAdbConnectionManager;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.math.BigInteger;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PrivateKey;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.security.spec.PKCS8EncodedKeySpec;
import java.util.Date;
import org.bouncycastle.asn1.x500.X500Name;
import org.bouncycastle.cert.jcajce.JcaX509CertificateConverter;
import org.bouncycastle.cert.jcajce.JcaX509v3CertificateBuilder;
import org.bouncycastle.operator.ContentSigner;
import org.bouncycastle.operator.jcajce.JcaContentSignerBuilder;

/* JADX INFO: loaded from: classes3.dex */
public final class AdbManager extends AbsAdbConnectionManager {
    private static final String CERT_FILE = "adb_cert.der";
    private static final String CERT_SUBJECT = "CN=QuestTmpCleaner";
    private static final String KEY_FILE = "adb_private.der";
    private X509Certificate certificate;
    private final Context context;
    private PrivateKey privateKey;

    public AdbManager(Context context) {
        this.context = context.getApplicationContext();
        loadOrGenerate();
    }

    @Override // io.github.muntashirakon.adb.AbsAdbConnectionManager
    protected PrivateKey getPrivateKey() {
        return this.privateKey;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // io.github.muntashirakon.adb.AbsAdbConnectionManager
    public X509Certificate getCertificate() {
        return this.certificate;
    }

    @Override // io.github.muntashirakon.adb.AbsAdbConnectionManager
    protected String getDeviceName() {
        return "QuestTmpCleaner";
    }

    private void loadOrGenerate() {
        File keyFile = new File(this.context.getFilesDir(), KEY_FILE);
        File certFile = new File(this.context.getFilesDir(), CERT_FILE);
        if (keyFile.exists() && certFile.exists()) {
            try {
                KeyFactory keyFactory = KeyFactory.getInstance("RSA");
                this.privateKey = keyFactory.generatePrivate(new PKCS8EncodedKeySpec(readAll(keyFile)));
                CertificateFactory certificateFactory = CertificateFactory.getInstance("X.509");
                this.certificate = (X509Certificate) certificateFactory.generateCertificate(new ByteArrayInputStream(readAll(certFile)));
                return;
            } catch (Exception e) {
            }
        }
        try {
            generate();
        } catch (Exception e2) {
            throw new IllegalStateException("Unable to create the ADB key pair", e2);
        }
    }

    private void generate() throws Exception {
        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);
        KeyPair keyPair = generator.generateKeyPair();
        X500Name subject = new X500Name(CERT_SUBJECT);
        long now = System.currentTimeMillis();
        JcaX509v3CertificateBuilder builder = new JcaX509v3CertificateBuilder(subject, BigInteger.valueOf(now), new Date(now - 86400000), new Date(315360000000L + now), subject, keyPair.getPublic());
        ContentSigner signer = new JcaContentSignerBuilder("SHA256withRSA").build(keyPair.getPrivate());
        X509Certificate cert = new JcaX509CertificateConverter().getCertificate(builder.build(signer));
        writeAll(new File(this.context.getFilesDir(), KEY_FILE), keyPair.getPrivate().getEncoded());
        writeAll(new File(this.context.getFilesDir(), CERT_FILE), cert.getEncoded());
        this.privateKey = keyPair.getPrivate();
        this.certificate = cert;
    }

    private static byte[] readAll(File file) throws IOException {
        int read;
        byte[] data = new byte[(int) file.length()];
        FileInputStream in = new FileInputStream(file);
        int offset = 0;
        while (offset < data.length && (read = in.read(data, offset, data.length - offset)) != -1) {
            try {
                offset += read;
            } catch (Throwable th) {
                try {
                    in.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
                throw th;
            }
        }
        in.close();
        return data;
    }

    private static void writeAll(File file, byte[] data) throws IOException {
        FileOutputStream out = new FileOutputStream(file);
        try {
            out.write(data);
            out.flush();
            out.close();
        } catch (Throwable th) {
            try {
                out.close();
            } catch (Throwable th2) {
                th.addSuppressed(th2);
            }
            throw th;
        }
    }
}
