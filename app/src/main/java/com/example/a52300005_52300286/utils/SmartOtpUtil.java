package com.example.a52300005_52300286.utils;

import android.util.Base64;

import java.nio.ByteBuffer;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
public class SmartOtpUtil {

    private static final int OTP_DIGITS = 6;
    private static final int TIME_STEP_SECONDS = 5;

    public static String generateTotp(String secretKey) {
        return generateHotp(secretKey, getTimeStep());
    }

    public static String generateTotp(String secretKey, long timeStep) {
        return generateHotp(secretKey, timeStep);
    }

    private static long getTimeStep() {
        return (System.currentTimeMillis() / 1000) / TIME_STEP_SECONDS;
    }

    private static String generateHotp(String key, long counter) {
        try {
            byte[] keyBytes = sha256(key); // OK cho banking nội bộ
            byte[] counterBytes = ByteBuffer.allocate(8).putLong(counter).array();

            Mac mac = Mac.getInstance("HmacSHA1");
            mac.init(new SecretKeySpec(keyBytes, "HmacSHA1"));
            byte[] hash = mac.doFinal(counterBytes);

            int offset = hash[hash.length - 1] & 0x0F;
            int binary =
                    ((hash[offset] & 0x7F) << 24) |
                            ((hash[offset + 1] & 0xFF) << 16) |
                            ((hash[offset + 2] & 0xFF) << 8) |
                            (hash[offset + 3] & 0xFF);

            int otp = binary % (int) Math.pow(10, OTP_DIGITS);
            return String.format("%06d", otp);

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static byte[] sha256(String input) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        return digest.digest(input.getBytes());
    }

    public static boolean verifyTotp(String secret, String otp) {
        long currentStep = getTimeStep();

        for (int i = -1; i <= 1; i++) {
            String expected = generateTotp(secret, currentStep + i);
            if (expected.equals(otp)) return true;
        }
        return false;
    }
}
