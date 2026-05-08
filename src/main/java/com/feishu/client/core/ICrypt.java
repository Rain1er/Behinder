package com.feishu.client.core;

import com.feishu.client.entity.TransProtocol;

/**
 * 定义ICrypt相关接口。
 */
public interface ICrypt {
    /**
     * 加密 encrypt 相关数据或状态。
     *
     * @param bArr bArr 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    byte[] encrypt(byte[] bArr) throws Exception;

    /**
     * 解密 decrypt 相关数据或状态。
     *
     * @param bArr bArr 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    byte[] decrypt(byte[] bArr) throws Exception;

    /**
     * 处理 verify 业务逻辑。
     *
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    boolean verify() throws Exception;

    /**
     * 加密 encryptCompatible 相关数据或状态。
     *
     * @param bArr bArr 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    byte[] encryptCompatible(byte[] bArr) throws Exception;

    /**
     * 解密 decryptCompatible 相关数据或状态。
     *
     * @param bArr bArr 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    byte[] decryptCompatible(byte[] bArr) throws Exception;

    /**
     * 获取 getTransProtocol 相关数据或状态。
     *
     * @param str str 参数
     * @return 处理后的结果数据
     */
    TransProtocol getTransProtocol(String str);

    /**
     * 获取 getDecodeClsBytes 相关数据或状态。
     *
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    byte[] getDecodeClsBytes() throws Exception;

    /**
     * 判断 isCustomized 相关数据或状态。
     *
     * @return 处理后的结果数据
     */
    boolean isCustomized();
}
