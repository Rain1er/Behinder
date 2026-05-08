package com.feishu.client.core;

import com.unboundid.util.StaticUtils;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import com.feishu.client.dao.TransProtocolDao;
import com.feishu.client.entity.TransProtocol;
import com.feishu.client.utils.Utils;

/**
 * 封装CustomCryptor相关逻辑。
 */
public class CustomCryptor extends ClassLoader implements ICrypt {
    private TransProtocol transProtocol;
    private TransProtocol localTransProtocol;
    private String key;
    private Class encodeCls;
    private Class decodeCls;
    private TransProtocolDao transProtocolDao = new TransProtocolDao();
    private Map<String, TransProtocol> transProtocolMap = new HashMap();

    /**
     * 获取 getEncodeCls 相关数据或状态。
     *
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public Class getEncodeCls() throws Exception {
        if (this.encodeCls == null) {
            byte[] payload = Utils.getClassFromSourceCode(paddingCode(this.localTransProtocol.getEncode()));
            this.encodeCls = new CustomCryptor().define(payload);
        }
        return this.encodeCls;
    }

    /**
     * 获取 getDecodeCls 相关数据或状态。
     *
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public Class getDecodeCls() throws Exception {
        if (this.decodeCls == null) {
            byte[] payload = Utils.getClassFromSourceCode(paddingCode(this.localTransProtocol.getDecode()));
            this.decodeCls = new CustomCryptor().define(payload);
        }
        return this.decodeCls;
    }

    /**
     * 获取 getDecodeClsBytes 相关数据或状态。
     *
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    @Override // com.feishu.client.core.ICrypt
    public byte[] getDecodeClsBytes() throws Exception {
        byte[] payload = Utils.getClassFromSourceCode(paddingCode(this.localTransProtocol.getDecode()));
        payload[7] = 50;
        return payload;
    }

    @Override // com.feishu.client.core.ICrypt
    public boolean isCustomized() {
        return true;
    }

    /**
     * 处理 define 业务逻辑。
     *
     * @param bytes bytes 参数
     * @return 处理后的结果数据
     */
    public Class define(byte[] bytes) {
        return super.defineClass(bytes, 0, bytes.length);
    }

    public CustomCryptor(int transProtocolId, String key) throws Exception {
        this.transProtocol = this.transProtocolDao.findTransProtocolById(transProtocolId);
        this.key = key;
        List<TransProtocol> transProtocolList = this.transProtocolDao.findTransProtocolsById(transProtocolId);
        for (TransProtocol transProtocol : transProtocolList) {
            this.transProtocolMap.put(transProtocol.getType(), transProtocol);
            if (transProtocol.getType().equals("jsp")) {
                this.localTransProtocol = transProtocol;
            }
        }
        if (!verify()) {
        }
    }

    public CustomCryptor() {
    }

    /**
     * 加密 encrypt 相关数据或状态。
     *
     * @param clearContent clearContent 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    @Override // com.feishu.client.core.ICrypt
    public byte[] encrypt(byte[] clearContent) throws Exception {
        Class encodeCls = getEncodeCls();
        Method encodeMethod = encodeCls.getDeclaredMethod("Encrypt", byte[].class);
        encodeMethod.setAccessible(true);
        byte[] result = (byte[]) encodeMethod.invoke(encodeCls.newInstance(), clearContent);
        return result;
    }

    /**
     * 加密 encryptCompatible 相关数据或状态。
     *
     * @param clearContent clearContent 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    @Override // com.feishu.client.core.ICrypt
    public byte[] encryptCompatible(byte[] clearContent) throws Exception {
        byte[] raw = this.key.getBytes("utf-8");
        SecretKeySpec skeySpec = new SecretKeySpec(raw, AppConstants.AES_ALGORITHM);
        Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
        cipher.init(1, skeySpec);
        byte[] encrypted = cipher.doFinal(clearContent);
        return Utils.mergeBytes(Base64.getEncoder().encode(encrypted), StaticUtils.EOL_LF.getBytes());
    }

    /**
     * 解密 decryptCompatible 相关数据或状态。
     *
     * @param clearContent clearContent 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    @Override // com.feishu.client.core.ICrypt
    public byte[] decryptCompatible(byte[] clearContent) throws Exception {
        byte[] clearContent2 = Base64.getDecoder().decode(clearContent);
        byte[] raw = this.key.getBytes("utf-8");
        SecretKeySpec skeySpec = new SecretKeySpec(raw, AppConstants.AES_ALGORITHM);
        Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
        cipher.init(2, skeySpec);
        byte[] decrypted = cipher.doFinal(clearContent2);
        return decrypted;
    }

    /**
     * 解密 decrypt 相关数据或状态。
     *
     * @param decryptContent decryptContent 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    @Override // com.feishu.client.core.ICrypt
    public byte[] decrypt(byte[] decryptContent) throws Exception {
        Class decodeCls = getDecodeCls();
        Method decodeMethod = decodeCls.getDeclaredMethod("Decrypt", byte[].class);
        decodeMethod.setAccessible(true);
        byte[] result = (byte[]) decodeMethod.invoke(decodeCls.newInstance(), decryptContent);
        return result;
    }

    /**
     * 处理 verify 业务逻辑。
     *
     * @return 处理后的结果数据
     */
    @Override // com.feishu.client.core.ICrypt
    public boolean verify() {
        try {
            String clearContent = Utils.getRandomString(20);
            byte[] encryptContent = encrypt(clearContent.getBytes());
            byte[] decryptContent = decrypt(encryptContent);
            if (Arrays.equals(clearContent.getBytes(), decryptContent)) {
                return true;
            }
            return false;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * 获取 getTransProtocol 相关数据或状态。
     *
     * @param type type 参数
     * @return 处理后的结果数据
     */
    @Override // com.feishu.client.core.ICrypt
    public TransProtocol getTransProtocol(String type) {
        return this.transProtocolMap.get(type);
    }

    /**
     * 处理 paddingCode 业务逻辑。
     *
     * @param fuctionCode fuctionCode 参数
     * @return 处理后的结果数据
     */
    private String paddingCode(String fuctionCode) {
        return String.format(Constants.JAVA_CODE_TEMPLATE_SHORT, fuctionCode);
    }

    /**
     * 处理 main 业务逻辑。
     *
     * @param args args 参数
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public static void main(String[] args) throws Exception {
    }
}
