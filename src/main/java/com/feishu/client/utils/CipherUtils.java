package com.feishu.client.utils;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigInteger;
import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import java.security.KeyFactory;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.spec.RSAPrivateKeySpec;
import java.security.spec.RSAPublicKeySpec;
import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.Mac;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.NullCipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import com.feishu.client.core.AppConstants;

/**
 * 提供密码器工具方法。
 */
public class CipherUtils {
    public static final String TAG = "CipherUtils";

    /**
     * 处理 RSA_OAEPPaddingPublicKeyEncrpt 业务逻辑。
     *
     * @param data data 参数
     * @param publicKey publicKey 参数
     * @return 处理后的结果数据
     */
    static byte[] RSA_OAEPPaddingPublicKeyEncrpt(byte[] data, PublicKey publicKey) {
        if (data == null || publicKey == null) {
            return new byte[0];
        }
        try {
            Cipher cipher = Cipher.getInstance("RSA/NONE/OAEPWithSHA1AndMGF1Padding");
            cipher.init(1, publicKey);
            return cipher.doFinal(data);
        } catch (Exception e) {
            e.printStackTrace();
            return new byte[0];
        }
    }

    /**
     * 处理 RSA_OAEPPaddingPrivateKeyDecrpt 业务逻辑。
     *
     * @param data data 参数
     * @param privateKey privateKey 参数
     * @return 处理后的结果数据
     */
    static byte[] RSA_OAEPPaddingPrivateKeyDecrpt(byte[] data, PrivateKey privateKey) {
        if (data == null || privateKey == null) {
            return new byte[0];
        }
        try {
            Cipher cipher = Cipher.getInstance("RSA/NONE/OAEPWithSHA1AndMGF1Padding");
            cipher.init(2, privateKey);
            return cipher.doFinal(data);
        } catch (Exception e) {
            e.printStackTrace();
            return new byte[0];
        }
    }

    /**
     * 处理 generatePublicKey 业务逻辑。
     *
     * @param modulus modulus 参数
     * @param publicExponent publicExponent 参数
     * @return 处理后的结果数据
     */
    static PublicKey generatePublicKey(BigInteger modulus, BigInteger publicExponent) {
        try {
            KeyFactory keyFactory = KeyFactory.getInstance("RSA");
            return keyFactory.generatePublic(new RSAPublicKeySpec(modulus, publicExponent));
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * 处理 generatePrivateKey 业务逻辑。
     *
     * @param modulus modulus 参数
     * @param publicExponent publicExponent 参数
     * @return 处理后的结果数据
     */
    static PrivateKey generatePrivateKey(BigInteger modulus, BigInteger publicExponent) {
        try {
            RSAPrivateKeySpec keySpec = new RSAPrivateKeySpec(modulus, publicExponent);
            KeyFactory keyFactory = KeyFactory.getInstance("RSA");
            PrivateKey privateKey = keyFactory.generatePrivate(keySpec);
            return privateKey;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * 处理 AES_CBC_PKCS5PaddingDecrypt 业务逻辑。
     *
     * @param data data 参数
     * @param key key 参数
     * @param IV IV 参数
     * @return 处理后的结果数据
     */
    static byte[] AES_CBC_PKCS5PaddingDecrypt(byte[] data, byte[] key, byte[] IV) {
        if (key == null || key.length == 0) {
            return new byte[0];
        }
        try {
            SecretKeySpec skeySpec = new SecretKeySpec(key, AppConstants.AES_ALGORITHM);
            IvParameterSpec ivParameterSpec = new IvParameterSpec(IV);
            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
            cipher.init(2, skeySpec, ivParameterSpec);
            return cipher.doFinal(data);
        } catch (Exception e) {
            e.printStackTrace();
            return new byte[0];
        }
    }

    /**
     * 处理 AES_CBC_PKCS5PaddingEncrypt 业务逻辑。
     *
     * @param data data 参数
     * @param key key 参数
     * @param IV IV 参数
     * @return 处理后的结果数据
     */
    static byte[] AES_CBC_PKCS5PaddingEncrypt(byte[] data, byte[] key, byte[] IV) {
        if (key == null || key.length == 0) {
            return new byte[0];
        }
        try {
            SecretKeySpec skeySpec = new SecretKeySpec(key, AppConstants.AES_ALGORITHM);
            IvParameterSpec ivParameterSpec = new IvParameterSpec(IV);
            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
            cipher.init(1, skeySpec, ivParameterSpec);
            return cipher.doFinal(data);
        } catch (InvalidAlgorithmParameterException | InvalidKeyException | NoSuchAlgorithmException | BadPaddingException | IllegalBlockSizeException | NoSuchPaddingException e) {
            return new byte[0];
        }
    }

    /**
     * 处理 generateAES_CFB_NoPaddingEncryptCipher 业务逻辑。
     *
     * @param key key 参数
     * @param IV IV 参数
     * @return 处理后的结果数据
     */
    static Cipher generateAES_CFB_NoPaddingEncryptCipher(byte[] key, byte[] IV) {
        try {
            SecretKeySpec skeySpec = new SecretKeySpec(key, AppConstants.AES_ALGORITHM);
            IvParameterSpec ivParameterSpec = new IvParameterSpec(IV);
            Cipher cipher = Cipher.getInstance("AES/CFB/NoPadding");
            cipher.init(1, skeySpec, ivParameterSpec);
            return cipher;
        } catch (InvalidAlgorithmParameterException | InvalidKeyException | NoSuchAlgorithmException | NoSuchPaddingException e) {
            return new NullCipher();
        }
    }

    /**
     * 处理 generateAES_CFB_NoPaddingDecryptCipher 业务逻辑。
     *
     * @param key key 参数
     * @param IV IV 参数
     * @return 处理后的结果数据
     */
    static Cipher generateAES_CFB_NoPaddingDecryptCipher(byte[] key, byte[] IV) {
        try {
            SecretKeySpec skeySpec = new SecretKeySpec(key, AppConstants.AES_ALGORITHM);
            IvParameterSpec ivParameterSpec = new IvParameterSpec(IV);
            Cipher cipher = Cipher.getInstance("AES/CFB/NoPadding");
            cipher.init(2, skeySpec, ivParameterSpec);
            return cipher;
        } catch (InvalidAlgorithmParameterException | InvalidKeyException | NoSuchAlgorithmException | NoSuchPaddingException e) {
            return new NullCipher();
        }
    }

    /**
     * 处理 hmacSha256 业务逻辑。
     *
     * @param data data 参数
     * @param key key 参数
     * @return 处理后的结果数据
     */
    static byte[] hmacSha256(byte[] data, byte[] key) {
        if (key == null || key.length == 0) {
            return new byte[0];
        }
        try {
            SecretKeySpec secretKeySpec = new SecretKeySpec(key, "HmacSHA256");
            Mac mac = Mac.getInstance(secretKeySpec.getAlgorithm());
            mac.init(secretKeySpec);
            return mac.doFinal(data);
        } catch (InvalidKeyException | NoSuchAlgorithmException e) {
            return new byte[0];
        }
    }

    /**
     * 处理 bytesToHexStr 业务逻辑。
     *
     * @param data data 参数
     * @return 处理后的结果数据
     */
    public static String bytesToHexStr(byte[] data) {
        if (data == null || data.length == 0) {
            return "";
        }
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < data.length; i++) {
            builder.append("0123456789ABCDEF".charAt((data[i] & 240) >>> 4));
            builder.append("0123456789ABCDEF".charAt(data[i] & 15));
        }
        return builder.toString();
    }

    /**
     * 处理 hexStrToBytes 业务逻辑。
     *
     * @param hexStr hexStr 参数
     * @return 处理后的结果数据
     */
    public static byte[] hexStrToBytes(String hexStr) {
        byte[] result = null;
        if (hexStr != null) {
            try {
            } catch (Exception e) {
                e.printStackTrace();
            }
            if (hexStr.length() != 0) {
                char[] hexChars = hexStr.toCharArray();
                if ((hexChars.length & 1) != 0) {
                    throw new DecodeHexStrException("hexStr is Odd number");
                }
                result = new byte[hexChars.length / 2];
                int i = 0;
                int j = 0;
                while (i < hexChars.length) {
                    int h = Character.digit(hexChars[i], 16);
                    int i2 = i + 1;
                    int l = Character.digit(hexChars[i2], 16);
                    if (h == -1 || l == -1) {
                        throw new DecodeHexStrException("Illegal hexStr");
                    }
                    result[j] = (byte) ((h << 4) | l);
                    i = i2 + 1;
                    j++;
                }
                return result;
            }
        }
        return new byte[0];
    }

    /**
     * 处理 intToByte 业务逻辑。
     *
     * @param i i 参数
     * @return 处理后的结果数据
     */
    static byte[] intToByte(int i) {
        byte[] result = {(byte) ((i >>> 0) & 255), (byte) ((i >>> 8) & 255), (byte) ((i >>> 16) & 255), (byte) ((i >>> 24) & 255)};
        return result;
    }

    /**
     * 处理 mergeByteArray 业务逻辑。
     *
     * @param byteArray byteArray 参数
     * @return 处理后的结果数据
     */
    public static byte[] mergeByteArray(byte[]... byteArray) {
        int totalLength = 0;
        for (int i = 0; i < byteArray.length; i++) {
            if (byteArray[i] != null) {
                totalLength += byteArray[i].length;
            }
        }
        byte[] result = new byte[totalLength];
        int cur = 0;
        for (int i2 = 0; i2 < byteArray.length; i2++) {
            if (byteArray[i2] != null) {
                System.arraycopy(byteArray[i2], 0, result, cur, byteArray[i2].length);
                cur += byteArray[i2].length;
            }
        }
        return result;
    }

    /**
     * 封装Decode十六进制StrException相关逻辑。
     */
    static class DecodeHexStrException extends RuntimeException {
        private static final long serialVersionUID = 938776570614030665L;

        /**
         * 初始化Decode十六进制StrException对象。
         * 该方法会处理工具层输入输出。
         * @param string string
         */
        DecodeHexStrException(String string) {
            super(string);
        }
    }

    /**
     * 处理 sha256Hex 业务逻辑。
     *
     * @param is is 参数
     * @return 处理后的结果数据
     */
    public static String sha256Hex(InputStream is) {
        byte[] buffer = new byte[1024];
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            while (true) {
                int read = is.read(buffer);
                if (read > -1) {
                    digest.update(buffer, 0, read);
                } else {
                    byte[] result = digest.digest();
                    return bytesToHexStr(result);
                }
            }
        } catch (IOException | NoSuchAlgorithmException e) {
            return "";
        }
    }

    /**
     * 处理 sha256Hex 业务逻辑。
     *
     * @param data data 参数
     * @return 处理后的结果数据
     */
    public static String sha256Hex(byte[] data) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            digest.update(data);
            byte[] result = digest.digest();
            return bytesToHexStr(result);
        } catch (NoSuchAlgorithmException e) {
            return "";
        }
    }

    /**
     * 处理 bytesXor 业务逻辑。
     *
     * @param b1 b1 参数
     * @param b2 b2 参数
     * @return 处理后的结果数据
     */
    public static byte[] bytesXor(byte[] b1, byte[] b2) {
        byte[] longbytes;
        byte[] shortbytes;
        if (b1.length >= b2.length) {
            longbytes = b1;
            shortbytes = b2;
        } else {
            longbytes = b2;
            shortbytes = b1;
        }
        byte[] xorstr = new byte[longbytes.length];
        int i = 0;
        while (i < shortbytes.length) {
            xorstr[i] = (byte) (shortbytes[i] ^ longbytes[i]);
            i++;
        }
        while (i < longbytes.length) {
            xorstr[i] = longbytes[i];
            i++;
        }
        return xorstr;
    }
}
