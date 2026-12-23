package com.example.carrental.data;

import android.util.Base64;
import java.security.*;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public final class PasswordUtil {
    public static String hacher(String mdp) {
        byte[] sel = new byte[16];
        new SecureRandom().nextBytes(sel);
        return Base64.encodeToString(sel, Base64.NO_WRAP) + ":" + calculer(mdp, sel);
    }

    public static boolean verifier(String mdp, String stocke) {
        String[] p = stocke.split(":");
        byte[] sel = Base64.decode(p[0], Base64.NO_WRAP);
        return MessageDigest.isEqual(calculer(mdp, sel).getBytes(), p[1].getBytes());
    }

    private static String calculer(String mdp, byte[] sel) {
        try {
            PBEKeySpec spec = new PBEKeySpec(mdp.toCharArray(), sel, 100000, 256);
            byte[] h = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1")
                    .generateSecret(spec).getEncoded();
            return Base64.encodeToString(h, Base64.NO_WRAP);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }
}