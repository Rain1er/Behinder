package com.feishu.client.core;

import java.util.Arrays;
import java.util.Base64;
import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

/**
 * 封装Crypt相关逻辑。
 */
public class Crypt {
    /**
     * 加密 Encrypt 相关数据或状态。
     *
     * @param bs bs 参数
     * @param key key 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public static byte[] Encrypt(byte[] bs, String key) throws Exception {
        byte[] raw = key.getBytes("utf-8");
        SecretKeySpec skeySpec = new SecretKeySpec(raw, AppConstants.AES_ALGORITHM);
        Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
        cipher.init(1, skeySpec);
        byte[] encrypted = cipher.doFinal(bs);
        return encrypted;
    }

    /**
     * 解密 Decrypt 相关数据或状态。
     *
     * @param bs bs 参数
     * @param key key 参数
     * @param encryptType encryptType 参数
     * @param type type 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public static byte[] Decrypt(byte[] bs, String key, int encryptType, String type) throws Exception {
        byte[] result = null;
        if (type.equals("jsp")) {
            try {
                result = DecryptForJava(bs, key);
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else if (type.equals("php")) {
            result = DecryptForPhp(bs, key, encryptType);
        } else if (type.equals("aspx")) {
            try {
                result = DecryptForCSharp(bs, key);
            } catch (Exception e2) {
                e2.printStackTrace();
            }
        } else if (type.equals("asp")) {
            result = DecryptForAsp(bs, key);
        } else if (type.equals("native")) {
            try {
                result = DecryptForNative(bs, key);
            } catch (Exception e3) {
                e3.printStackTrace();
            }
        }
        return result;
    }

    /**
     * 解密 DecryptForJava 相关数据或状态。
     *
     * @param bs bs 参数
     * @param key key 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public static byte[] DecryptForJava(byte[] bs, String key) throws Exception {
        int magicNum = getMagicNum(key);
        byte[] bs2 = Arrays.copyOfRange(bs, 0, bs.length - magicNum);
        byte[] raw = key.getBytes("utf-8");
        SecretKeySpec skeySpec = new SecretKeySpec(raw, AppConstants.AES_ALGORITHM);
        Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
        cipher.init(2, skeySpec);
        byte[] decrypted = cipher.doFinal(bs2);
        return decrypted;
    }

    /**
     * 解密 DecryptForNative 相关数据或状态。
     *
     * @param bs bs 参数
     * @param key key 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public static byte[] DecryptForNative(byte[] bs, String key) throws Exception {
        byte[] bs2 = Base64.getDecoder().decode(bs);
        byte[] raw = key.getBytes("utf-8");
        SecretKeySpec skeySpec = new SecretKeySpec(raw, AppConstants.AES_ALGORITHM);
        Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
        cipher.init(2, skeySpec);
        byte[] decrypted = cipher.doFinal(bs2);
        return decrypted;
    }

    /**
     * 加密 EncryptForCSharp 相关数据或状态。
     *
     * @param bs bs 参数
     * @param key key 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public static byte[] EncryptForCSharp(byte[] bs, String key) throws Exception {
        byte[] raw = key.getBytes("utf-8");
        IvParameterSpec iv = new IvParameterSpec(raw);
        SecretKeySpec skeySpec = new SecretKeySpec(raw, AppConstants.AES_ALGORITHM);
        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        cipher.init(1, skeySpec, iv);
        byte[] encrypted = cipher.doFinal(bs);
        return encrypted;
    }

    /**
     * 解密 DecryptForCSharp 相关数据或状态。
     *
     * @param bs bs 参数
     * @param key key 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public static byte[] DecryptForCSharp(byte[] bs, String key) throws Exception {
        byte[] raw = key.getBytes("utf-8");
        IvParameterSpec iv = new IvParameterSpec(raw);
        SecretKeySpec skeySpec = new SecretKeySpec(raw, AppConstants.AES_ALGORITHM);
        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        cipher.init(2, skeySpec, iv);
        byte[] decrypted = cipher.doFinal(bs);
        return decrypted;
    }

    /**
     * 加密 EncryptForPhp 相关数据或状态。
     *
     * @param bs bs 参数
     * @param key key 参数
     * @param encryptType encryptType 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public static byte[] EncryptForPhp(byte[] bs, String key, int encryptType) throws Exception {
        byte[] encrypted = null;
        if (encryptType == Constants.ENCRYPT_TYPE_AES) {
            byte[] raw = key.getBytes("utf-8");
            SecretKeySpec skeySpec = new SecretKeySpec(raw, AppConstants.AES_ALGORITHM);
            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
            cipher.init(1, skeySpec, new IvParameterSpec(new byte[]{0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0}));
            encrypted = cipher.doFinal(bs);
        } else if (encryptType == Constants.ENCRYPT_TYPE_XOR) {
            encrypted = DecryptForAsp(bs, key);
        }
        return encrypted;
    }

    /**
     * 加密 EncryptForAsp 相关数据或状态。
     *
     * @param bs bs 参数
     * @param key key 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public static byte[] EncryptForAsp(byte[] bs, String key) throws Exception {
        for (int i = 0; i < bs.length; i++) {
            bs[i] = (byte) (bs[i] ^ key.getBytes()[(i + 1) & 15]);
        }
        return bs;
    }

    /**
     * 解密 DecryptForPhp 相关数据或状态。
     *
     * @param bs bs 参数
     * @param key key 参数
     * @param encryptType encryptType 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public static byte[] DecryptForPhp(byte[] bs, String key, int encryptType) throws Exception {
        byte[] decrypted = null;
        if (encryptType == Constants.ENCRYPT_TYPE_AES) {
            byte[] raw = key.getBytes("utf-8");
            byte[] bs2 = Base64.getDecoder().decode(bs);
            SecretKeySpec skeySpec = new SecretKeySpec(raw, AppConstants.AES_ALGORITHM);
            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
            cipher.init(2, skeySpec, new IvParameterSpec(new byte[]{0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0}));
            decrypted = cipher.doFinal(bs2);
        } else if (encryptType == Constants.ENCRYPT_TYPE_XOR) {
            decrypted = DecryptForAsp(bs, key);
        }
        return decrypted;
    }

    /**
     * 解密 DecryptForAsp 相关数据或状态。
     *
     * @param bs bs 参数
     * @param key key 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public static byte[] DecryptForAsp(byte[] bs, String key) throws Exception {
        for (int i = 0; i < bs.length; i++) {
            bs[i] = (byte) (bs[i] ^ key.getBytes()[(i + 1) & 15]);
        }
        return bs;
    }

    /**
     * 加密 Encrypt 相关数据或状态。
     *
     * @param bs bs 参数
     * @param key key 参数
     * @param scriptType scriptType 参数
     * @param encryptType encryptType 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public static byte[] Encrypt(byte[] bs, String key, String scriptType, int encryptType) throws Exception {
        byte[] result;
        result = null;
        switch (scriptType) {
            case "jsp":
                result = Encrypt(bs, key);
                break;
            case "php":
                result = EncryptForPhp(bs, key, encryptType);
                if (encryptType == Constants.ENCRYPT_TYPE_AES) {
                    result = Base64.getEncoder().encode(result);
                    break;
                }
                break;
            case "aspx":
                result = EncryptForCSharp(bs, key);
                break;
            case "asp":
                result = EncryptForAsp(bs, key);
                break;
        }
        return result;
    }

    /**
     * 获取 getMagicNum 相关数据或状态。
     *
     * @param key key 参数
     * @return 处理后的结果数据
     */
    private static int getMagicNum(String key) {
        int magicNum = Integer.parseInt(key.substring(0, 2), 16) % 16;
        return magicNum;
    }
}
