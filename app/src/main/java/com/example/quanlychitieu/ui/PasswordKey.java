package com.example.quanlychitieu.ui;

import java.security.GeneralSecurityException;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

final class PasswordKey {
    static byte[] derive(char[] password, byte[] salt, String algorithm) throws GeneralSecurityException {
        PBEKeySpec spec = new PBEKeySpec(password, salt,
                algorithm.equals("PBKDF2WithHmacSHA256") ? 600000 : 1300000, 256);
        try {
            return SecretKeyFactory.getInstance(algorithm).generateSecret(spec).getEncoded();
        } finally {
            spec.clearPassword();
        }
    }
}
