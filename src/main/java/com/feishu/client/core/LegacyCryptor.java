package com.feishu.client.core;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.feishu.client.dao.TransProtocolDao;
import com.feishu.client.entity.TransProtocol;
import com.feishu.client.utils.Utils;

/**
 * 封装LegacyCryptor相关逻辑。
 */
public class LegacyCryptor implements ICrypt {
    private TransProtocolDao transProtocolDao = new TransProtocolDao();
    private Map<String, TransProtocol> transProtocolMap = new HashMap();
    private String type;
    private int encryptType;
    private String key;
    private TransProtocol localTransProtocol;
    private Class encodeCls;
    private Class decodeCls;

    public LegacyCryptor(String type, int encryptType, String key) throws Exception {
        this.type = type;
        this.encryptType = encryptType;
        this.key = key;
        if (this.type.equals("asp")) {
            this.encryptType = Constants.ENCRYPT_TYPE_XOR;
        }
        if (this.encryptType == Constants.ENCRYPT_TYPE_AES) {
            this.localTransProtocol = this.transProtocolDao.findLegacyTransProtocolByTypeAndName("jsp", type + "_aes");
        } else if (this.encryptType == Constants.ENCRYPT_TYPE_XOR) {
            this.localTransProtocol = this.transProtocolDao.findLegacyTransProtocolByTypeAndName("jsp", type + "_xor");
        }
        updateKey(this.localTransProtocol);
        List<TransProtocol> transProtocolList = this.transProtocolDao.findTransProtocolsById(this.localTransProtocol.getId());
        for (TransProtocol transProtocol : transProtocolList) {
            this.transProtocolMap.put(transProtocol.getType(), transProtocol);
            updateKey(transProtocol);
        }
    }

    /**
     * 更新 updateKey 相关数据或状态。
     *
     * @param transProtocol transProtocol 参数
     */
    private void updateKey(TransProtocol transProtocol) {
        transProtocol.setCryptor(this);
        if (transProtocol.getEncode() != null) {
            transProtocol.setEncode(transProtocol.getEncode().replace("e45e329feb5d925b", this.key));
        }
        if (transProtocol.getDecode() != null) {
            transProtocol.setDecode(transProtocol.getDecode().replace("e45e329feb5d925b", this.key));
        }
    }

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
     * 处理 paddingCode 业务逻辑。
     *
     * @param fuctionCode fuctionCode 参数
     * @return 处理后的结果数据
     */
    private String paddingCode(String fuctionCode) {
        return String.format(Constants.JAVA_CODE_TEMPLATE_SHORT, fuctionCode);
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
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    @Override // com.feishu.client.core.ICrypt
    public boolean verify() throws Exception {
        return true;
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
        return new byte[0];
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
        return new byte[0];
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
        return false;
    }

    public String getKey() {
        return this.key;
    }
}
