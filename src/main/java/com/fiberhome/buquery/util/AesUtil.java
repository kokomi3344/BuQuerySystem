package com.fiberhome.buquery.util;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

public class AesUtil {

    private static final String ALGORITHM = "AES";
    private static final String TRANSFORMATION = "AES/CBC/PKCS5Padding";
    private static final String IV = "1234567890abcdef";
    private static final String URL_PARAM_KEY = "UrlParamEncKey16";

    public static String decrypt(String encryptedBase64, byte[] aesKeyBytes) throws Exception {
        byte[] encryptedBytes = Base64.getDecoder().decode(encryptedBase64);

        SecretKeySpec secretKey = new SecretKeySpec(aesKeyBytes, ALGORITHM);
        IvParameterSpec ivParameterSpec = new IvParameterSpec(IV.getBytes(StandardCharsets.UTF_8));

        Cipher cipher = Cipher.getInstance(TRANSFORMATION);
        cipher.init(Cipher.DECRYPT_MODE, secretKey, ivParameterSpec);

        byte[] decryptedBytes = cipher.doFinal(encryptedBytes);
        return new String(decryptedBytes, StandardCharsets.UTF_8);
    }

    public static String decrypt(String encryptedBase64, String aesKeyBase64) throws Exception {
        byte[] keyBytes = Base64.getDecoder().decode(aesKeyBase64);
        return decrypt(encryptedBase64, keyBytes);
    }

    public static String decryptWithFixedKey(String encryptedBase64) throws Exception {
        byte[] keyBytes = URL_PARAM_KEY.getBytes(StandardCharsets.UTF_8);
        return decrypt(encryptedBase64, keyBytes);
    }
}
