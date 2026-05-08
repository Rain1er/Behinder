package com.feishu.client.core;

import java.util.List;
import java.util.Map;
import org.json.JSONObject;

/**
 * 提供IShell相关服务能力。
 */
public interface IShellService {
    /**
     * 设置 setProxy 相关数据或状态。
     *
     * @param map map 参数
     */
    void setProxy(Map<String, Object> map);

    /**
     * 获取 getProxy 相关数据或状态。
     *
     * @param map map 参数
     * @return 处理后的结果数据
     */
    Map<String, Object> getProxy(Map<String, Object> map);

    /**
     * 获取 getChildList 相关数据或状态。
     *
     * @return 处理后的结果数据
     */
    List<Map<String, Object>> getChildList();

    /**
     * 设置 setChildList 相关数据或状态。
     *
     * @param list list 参数
     */
    void setChildList(List<Map<String, Object>> list);

    /**
     * 获取 getCryptor 相关数据或状态。
     *
     * @return 处理后的结果数据
     */
    ICrypt getCryptor();

    /**
     * 获取 getShellEntity 相关数据或状态。
     *
     * @return 处理后的结果数据
     */
    JSONObject getShellEntity();

    /**
     * 获取 getEffectShellEntity 相关数据或状态。
     *
     * @return 处理后的结果数据
     */
    JSONObject getEffectShellEntity();

    /**
     * 处理 doConnect 业务逻辑。
     *
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    boolean doConnect() throws Exception;

    /**
     * 处理 evalWithTransProtocol 业务逻辑。
     *
     * @param str str 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    String evalWithTransProtocol(String str) throws Exception;

    /**
     * 处理 eval 业务逻辑。
     *
     * @param str str 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    String eval(String str) throws Exception;

    /**
     * 运行 runCmd 相关数据或状态。
     *
     * @param str str 参数
     * @param str2 str2 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    JSONObject runCmd(String str, String str2) throws Exception;

    /**
     * 创建 createBShell 相关数据或状态。
     *
     * @param str str 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    JSONObject createBShell(String str) throws Exception;

    /**
     * 列出 listBShell 相关数据或状态。
     *
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    JSONObject listBShell() throws Exception;

    /**
     * 列出 listReverseBShell 相关数据或状态。
     *
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    JSONObject listReverseBShell() throws Exception;

    /**
     * 列出 listenBShell 相关数据或状态。
     *
     * @param str str 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    JSONObject listenBShell(String str) throws Exception;

    /**
     * 关闭 closeBShell 相关数据或状态。
     *
     * @param str str 参数
     * @param str2 str2 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    JSONObject closeBShell(String str, String str2) throws Exception;

    /**
     * 停止 stopReverseBShell 相关数据或状态。
     *
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    JSONObject stopReverseBShell() throws Exception;

    /**
     * 发送 sendBShellCommand 相关数据或状态。
     *
     * @param str str 参数
     * @param str2 str2 参数
     * @param str3 str3 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    JSONObject sendBShellCommand(String str, String str2, String str3) throws Exception;

    /**
     * 提交 submitPluginTask 相关数据或状态。
     *
     * @param str str 参数
     * @param str2 str2 参数
     * @param map map 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    JSONObject submitPluginTask(String str, String str2, Map<String, String> map) throws Exception;

    /**
     * 执行 execPluginTask 相关数据或状态。
     *
     * @param str str 参数
     * @param str2 str2 参数
     * @param map map 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    JSONObject execPluginTask(String str, String str2, Map<String, String> map) throws Exception;

    /**
     * 获取 getPluginTaskResult 相关数据或状态。
     *
     * @param str str 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    JSONObject getPluginTaskResult(String str) throws Exception;

    /**
     * 停止 stopPluginTask 相关数据或状态。
     *
     * @param str str 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    JSONObject stopPluginTask(String str) throws Exception;

    /**
     * 加载 loadJar 相关数据或状态。
     *
     * @param str str 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    JSONObject loadJar(String str) throws Exception;

    /**
     * 创建 createRealCMD 相关数据或状态。
     *
     * @param str str 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    JSONObject createRealCMD(String str) throws Exception;

    /**
     * 停止 stopRealCMD 相关数据或状态。
     *
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    JSONObject stopRealCMD() throws Exception;

    /**
     * 读取 readRealCMD 相关数据或状态。
     *
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    JSONObject readRealCMD() throws Exception;

    /**
     * 写入 writeRealCMD 相关数据或状态。
     *
     * @param str str 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    JSONObject writeRealCMD(String str) throws Exception;

    /**
     * 列出 listFiles 相关数据或状态。
     *
     * @param str str 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    JSONObject listFiles(String str) throws Exception;

    /**
     * 检查 checkFileHash 相关数据或状态。
     *
     * @param str str 参数
     * @param str2 str2 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    JSONObject checkFileHash(String str, String str2) throws Exception;

    /**
     * 获取 getTimeStamp 相关数据或状态。
     *
     * @param str str 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    JSONObject getTimeStamp(String str) throws Exception;

    /**
     * 更新 updateTimeStamp 相关数据或状态。
     *
     * @param str str 参数
     * @param str2 str2 参数
     * @param str3 str3 参数
     * @param str4 str4 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    JSONObject updateTimeStamp(String str, String str2, String str3, String str4) throws Exception;

    /**
     * 更新 updateModifyTimeStamp 相关数据或状态。
     *
     * @param str str 参数
     * @param str2 str2 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    JSONObject updateModifyTimeStamp(String str, String str2) throws Exception;

    /**
     * 处理 compress 业务逻辑。
     *
     * @param str str 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    JSONObject compress(String str) throws Exception;

    /**
     * 删除 deleteFile 相关数据或状态。
     *
     * @param str str 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    JSONObject deleteFile(String str) throws Exception;

    /**
     * 处理 showFile 业务逻辑。
     *
     * @param str str 参数
     * @param str2 str2 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    JSONObject showFile(String str, String str2) throws Exception;

    /**
     * 检查 checkFileExist 相关数据或状态。
     *
     * @param str str 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    JSONObject checkFileExist(String str) throws Exception;

    /**
     * 处理 renameFile 业务逻辑。
     *
     * @param str str 参数
     * @param str2 str2 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    JSONObject renameFile(String str, String str2) throws Exception;

    /**
     * 创建 createFile 相关数据或状态。
     *
     * @param str str 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    JSONObject createFile(String str) throws Exception;

    /**
     * 创建 createDirectory 相关数据或状态。
     *
     * @param str str 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    JSONObject createDirectory(String str) throws Exception;

    /**
     * 下载 downloadFile 相关数据或状态。
     *
     * @param str str 参数
     * @param str2 str2 参数
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    void downloadFile(String str, String str2) throws Exception;

    /**
     * 处理 downFilePart 业务逻辑。
     *
     * @param str str 参数
     * @param j j 参数
     * @param j2 j2 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    JSONObject downFilePart(String str, long j, long j2) throws Exception;

    /**
     * 执行 execSQL 相关数据或状态。
     *
     * @param str str 参数
     * @param str2 str2 参数
     * @param str3 str3 参数
     * @param str4 str4 参数
     * @param str5 str5 参数
     * @param str6 str6 参数
     * @param str7 str7 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    JSONObject execSQL(String str, String str2, String str3, String str4, String str5, String str6, String str7) throws Exception;

    /**
     * 上传 uploadFile 相关数据或状态。
     *
     * @param str str 参数
     * @param bArr bArr 参数
     * @param z z 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    JSONObject uploadFile(String str, byte[] bArr, boolean z) throws Exception;

    /**
     * 上传 uploadFile 相关数据或状态。
     *
     * @param str str 参数
     * @param bArr bArr 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    JSONObject uploadFile(String str, byte[] bArr) throws Exception;

    /**
     * 处理 appendFile 业务逻辑。
     *
     * @param str str 参数
     * @param bArr bArr 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    JSONObject appendFile(String str, byte[] bArr) throws Exception;

    /**
     * 上传 uploadFilePart 相关数据或状态。
     *
     * @param str str 参数
     * @param bArr bArr 参数
     * @param j j 参数
     * @param j2 j2 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    JSONObject uploadFilePart(String str, byte[] bArr, long j, long j2) throws Exception;

    /**
     * 检查 checkClassExist 相关数据或状态。
     *
     * @param str str 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    boolean checkClassExist(String str) throws Exception;

    /**
     * 创建 createRemotePortMap 相关数据或状态。
     *
     * @param str str 参数
     * @param str2 str2 参数
     * @param str3 str3 参数
     * @param str4 str4 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    JSONObject createRemotePortMap(String str, String str2, String str3, String str4) throws Exception;

    /**
     * 创建 createRemoteSocks 相关数据或状态。
     *
     * @param str str 参数
     * @param str2 str2 参数
     * @param str3 str3 参数
     * @param str4 str4 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    JSONObject createRemoteSocks(String str, String str2, String str3, String str4) throws Exception;

    /**
     * 创建 createVPSSocks 相关数据或状态。
     *
     * @param str str 参数
     * @param str2 str2 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    JSONObject createVPSSocks(String str, String str2) throws Exception;

    /**
     * 停止 stopVPSSocks 相关数据或状态。
     *
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    JSONObject stopVPSSocks() throws Exception;

    /**
     * 创建 createPortMap 相关数据或状态。
     *
     * @param str str 参数
     * @param str2 str2 参数
     * @param str3 str3 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    JSONObject createPortMap(String str, String str2, String str3) throws Exception;

    /**
     * 读取 readPortMapData 相关数据或状态。
     *
     * @param str str 参数
     * @param str2 str2 参数
     * @param str3 str3 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    JSONObject readPortMapData(String str, String str2, String str3) throws Exception;

    /**
     * 写入 writePortMapData 相关数据或状态。
     *
     * @param bArr bArr 参数
     * @param str str 参数
     * @param str2 str2 参数
     * @param str3 str3 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    JSONObject writePortMapData(byte[] bArr, String str, String str2, String str3) throws Exception;

    /**
     * 关闭 closeLocalPortMap 相关数据或状态。
     *
     * @param str str 参数
     * @param str2 str2 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    JSONObject closeLocalPortMap(String str, String str2) throws Exception;

    /**
     * 关闭 closeLocalPortMapWorker 相关数据或状态。
     *
     * @param str str 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    boolean closeLocalPortMapWorker(String str) throws Exception;

    /**
     * 关闭 closeRemotePortMap 相关数据或状态。
     *
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    boolean closeRemotePortMap() throws Exception;

    /**
     * 读取 readProxyData 相关数据或状态。
     *
     * @param str str 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    JSONObject readProxyData(String str) throws Exception;

    /**
     * 写入 writeProxyData 相关数据或状态。
     *
     * @param bArr bArr 参数
     * @param str str 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    JSONObject writeProxyData(byte[] bArr, String str) throws Exception;

    /**
     * 处理 clearProxy 业务逻辑。
     *
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    JSONObject clearProxy() throws Exception;

    /**
     * 关闭 closeProxy 相关数据或状态。
     *
     * @param str str 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    JSONObject closeProxy(String str) throws Exception;

    /**
     * 打开 openProxy 相关数据或状态。
     *
     * @param str str 参数
     * @param str2 str2 参数
     * @param str3 str3 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    JSONObject openProxy(String str, String str2, String str3) throws Exception;

    /**
     * 打开 openProxyAsyc 相关数据或状态。
     *
     * @param str str 参数
     * @param str2 str2 参数
     * @param str3 str3 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    JSONObject openProxyAsyc(String str, String str2, String str3) throws Exception;

    /**
     * 处理 echo 业务逻辑。
     *
     * @param str str 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    JSONObject echo(String str) throws Exception;

    /**
     * 获取 getBasicInfo 相关数据或状态。
     *
     * @param str str 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    JSONObject getBasicInfo(String str) throws Exception;

    /**
     * 处理 keepAlive 业务逻辑。
     *
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    void keepAlive() throws Exception;

    /**
     * 建立连接 connectBack 相关数据或状态。
     *
     * @param str str 参数
     * @param str2 str2 参数
     * @param str3 str3 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    JSONObject connectBack(String str, String str2, String str3) throws Exception;

    /**
     * 加载 loadNativeLibrary 相关数据或状态。
     *
     * @param str str 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    JSONObject loadNativeLibrary(String str) throws Exception;

    /**
     * 执行 executePayload 相关数据或状态。
     *
     * @param str str 参数
     * @param str2 str2 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    JSONObject executePayload(String str, String str2) throws Exception;

    /**
     * 加载 loadLibraryAndexecutePayload 相关数据或状态。
     *
     * @param str str 参数
     * @param str2 str2 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    JSONObject loadLibraryAndexecutePayload(String str, String str2) throws Exception;

    /**
     * 加载 loadLibraryAndfreeFile 相关数据或状态。
     *
     * @param str str 参数
     * @param str2 str2 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    JSONObject loadLibraryAndfreeFile(String str, String str2) throws Exception;

    /**
     * 处理 freeFile 业务逻辑。
     *
     * @param str str 参数
     * @param str2 str2 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    JSONObject freeFile(String str, String str2) throws Exception;

    /**
     * 加载 loadLibraryAndAntiAgent 相关数据或状态。
     *
     * @param str str 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    JSONObject loadLibraryAndAntiAgent(String str) throws Exception;

    /**
     * 处理 antiAgent 业务逻辑。
     *
     * @param str str 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    JSONObject antiAgent(String str) throws Exception;

    /**
     * 加载 loadLibraryAndtest 相关数据或状态。
     *
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    JSONObject loadLibraryAndtest() throws Exception;

    /**
     * 获取 getMemShellTargetClass 相关数据或状态。
     *
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    JSONObject getMemShellTargetClass() throws Exception;

    /**
     * 处理 injectAgentNoFileMemShell 业务逻辑。
     *
     * @param str str 参数
     * @param str2 str2 参数
     * @param z z 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    JSONObject injectAgentNoFileMemShell(String str, String str2, boolean z) throws Exception;

    /**
     * 处理 injectAgentMemShell 业务逻辑。
     *
     * @param str str 参数
     * @param str2 str2 参数
     * @param str3 str3 参数
     * @param z z 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    JSONObject injectAgentMemShell(String str, String str2, String str3, boolean z) throws Exception;

    /**
     * 创建 createReversePortMap 相关数据或状态。
     *
     * @param str str 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    JSONObject createReversePortMap(String str) throws Exception;

    /**
     * 读取 readReversePortMapData 相关数据或状态。
     *
     * @param str str 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    JSONObject readReversePortMapData(String str) throws Exception;

    /**
     * 写入 writeReversePortMapData 相关数据或状态。
     *
     * @param bArr bArr 参数
     * @param str str 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    boolean writeReversePortMapData(byte[] bArr, String str) throws Exception;

    /**
     * 列出 listReversePortMap 相关数据或状态。
     *
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    JSONObject listReversePortMap() throws Exception;

    /**
     * 停止 stopReversePortMap 相关数据或状态。
     *
     * @param str str 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    JSONObject stopReversePortMap(String str) throws Exception;

    /**
     * 关闭 closeReversePortMap 相关数据或状态。
     *
     * @param str str 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    JSONObject closeReversePortMap(String str) throws Exception;

    /**
     * 处理 warpTransferPayload 业务逻辑。
     *
     * @param bArr bArr 参数
     * @param str str 参数
     * @param str2 str2 参数
     * @param str3 str3 参数
     * @param str4 str4 参数
     * @param str5 str5 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    byte[] warpTransferPayload(byte[] bArr, String str, String str2, String str3, String str4, String str5) throws Exception;

    /**
     * 处理 transferPayload 业务逻辑。
     *
     * @param bArr bArr 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    Map<String, Object> transferPayload(byte[] bArr) throws Exception;

    /**
     * 处理 doProxy 业务逻辑。
     *
     * @param str str 参数
     * @param str2 str2 参数
     * @param str3 str3 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    JSONObject doProxy(String str, String str2, String str3) throws Exception;

    /**
     * 设置 setCompareMode 相关数据或状态。
     *
     * @param i i 参数
     */
    void setCompareMode(int i);
}
