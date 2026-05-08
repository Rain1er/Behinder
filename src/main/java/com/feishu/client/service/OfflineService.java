package com.feishu.client.service;

import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import com.feishu.client.core.AppConstants;
import com.feishu.client.core.Constants;
import com.feishu.client.core.ICrypt;
import com.feishu.client.core.IShellService;
import com.feishu.client.entity.BShell;
import com.feishu.client.utils.Utils;
import org.json.JSONObject;

/**
 * 提供离线相关服务能力。
 */
public class OfflineService implements IShellService {
    public String currentUrl;
    public String currentPassword;
    public String currentKey;
    public String currentType;
    public String childType;
    public String effectType;
    public Map<String, String> currentHeaders;
    public int encryptType;
    public int beginIndex;
    public int endIndex;
    public JSONObject shellEntity;
    public static int BUFFSIZE = 46080;
    public static Map<String, Object> currentProxy;
    private boolean needTransfer;
    private BShell currentBShell;
    private JSONObject effectShellEntity;
    private OfflineHelper offlineHelper;
    private List<Map<String, Object>> childList;
    private List<JSONObject> shellChains;

    /**
     * 设置 setProxy 相关数据或状态。
     *
     * @param proxy proxy 参数
     */
    @Override // com.feishu.client.core.IShellService
    public void setProxy(Map<String, Object> proxy) {
    }

    @Override // com.feishu.client.core.IShellService
    public Map<String, Object> getProxy(Map<String, Object> proxy) {
        return null;
    }

    @Override // com.feishu.client.core.IShellService
    public List<Map<String, Object>> getChildList() {
        return this.childList;
    }

    @Override // com.feishu.client.core.IShellService
    public void setChildList(List<Map<String, Object>> childList) {
        this.childList = childList;
    }

    @Override // com.feishu.client.core.IShellService
    public ICrypt getCryptor() {
        return null;
    }

    public OfflineService(JSONObject shellEntity) throws Exception {
        this.encryptType = Constants.ENCRYPT_TYPE_AES;
        this.beginIndex = 0;
        this.endIndex = 0;
        this.needTransfer = false;
        this.shellChains = new ArrayList();
        this.shellEntity = shellEntity;
        this.effectShellEntity = shellEntity;
        this.currentUrl = shellEntity.getString("url");
        this.currentType = shellEntity.getString("type");
        this.currentPassword = shellEntity.getString("password");
        this.currentHeaders = new HashMap();
        this.effectType = this.currentType;
        this.offlineHelper = new OfflineHelper(shellEntity.getInt("id"));
    }

    public OfflineService(JSONObject shellEntity, List<Map<String, Object>> childList) throws Exception {
        this.encryptType = Constants.ENCRYPT_TYPE_AES;
        this.beginIndex = 0;
        this.endIndex = 0;
        this.needTransfer = false;
        this.shellChains = new ArrayList();
        this.shellEntity = shellEntity;
        this.currentUrl = shellEntity.getString("url");
        this.currentType = shellEntity.getString("type");
        this.currentPassword = shellEntity.getString("password");
        this.currentHeaders = new HashMap();
        this.needTransfer = true;
        this.childList = childList;
        this.shellChains.add(shellEntity);
        for (Map<String, Object> childObj : childList) {
            this.shellChains.add((JSONObject) childObj.get("childShellEntity"));
        }
        this.effectShellEntity = (JSONObject) ((Map) Utils.getLastOfList(childList)).get("childShellEntity");
        this.effectType = this.effectShellEntity.getString("type");
        this.currentBShell = (BShell) this.effectShellEntity.get("bShell");
        this.offlineHelper = new OfflineHelper(shellEntity.getInt("id"));
    }

    @Override // com.feishu.client.core.IShellService
    public JSONObject getShellEntity() {
        return this.shellEntity;
    }

    @Override // com.feishu.client.core.IShellService
    public JSONObject getEffectShellEntity() {
        return this.effectShellEntity;
    }

    /**
     * 处理 doConnect 业务逻辑。
     *
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    @Override // com.feishu.client.core.IShellService
    public boolean doConnect() throws Exception {
        return true;
    }

    /**
     * 处理 evalWithTransProtocol 业务逻辑。
     *
     * @param sourceCode sourceCode 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    @Override // com.feishu.client.core.IShellService
    public String evalWithTransProtocol(String sourceCode) throws Exception {
        return null;
    }

    /**
     * 处理 eval 业务逻辑。
     *
     * @param sourceCode sourceCode 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    @Override // com.feishu.client.core.IShellService
    public String eval(String sourceCode) throws Exception {
        Map<String, String> params = new LinkedHashMap<>();
        params.put("sourceCode", sourceCode);
        JSONObject record = this.offlineHelper.getRecord("eval", this.effectShellEntity.getString("url"), params);
        return record.getString("msg");
    }

    /**
     * 运行 runCmd 相关数据或状态。
     *
     * @param cmd cmd 参数
     * @param path path 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    @Override // com.feishu.client.core.IShellService
    public JSONObject runCmd(String cmd, String path) throws Exception {
        Map<String, String> params = new LinkedHashMap<>();
        params.put("cmd", cmd);
        params.put("path", path);
        JSONObject record = this.offlineHelper.getRecord("runCmd", this.effectShellEntity.getString("url"), params);
        return record;
    }

    /**
     * 创建 createBShell 相关数据或状态。
     *
     * @param target target 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    @Override // com.feishu.client.core.IShellService
    public JSONObject createBShell(String target) throws Exception {
        return null;
    }

    /**
     * 列出 listBShell 相关数据或状态。
     *
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    @Override // com.feishu.client.core.IShellService
    public JSONObject listBShell() throws Exception {
        return null;
    }

    /**
     * 列出 listReverseBShell 相关数据或状态。
     *
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    @Override // com.feishu.client.core.IShellService
    public JSONObject listReverseBShell() throws Exception {
        return null;
    }

    /**
     * 列出 listenBShell 相关数据或状态。
     *
     * @param listenPort listenPort 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    @Override // com.feishu.client.core.IShellService
    public JSONObject listenBShell(String listenPort) throws Exception {
        return null;
    }

    /**
     * 关闭 closeBShell 相关数据或状态。
     *
     * @param target target 参数
     * @param type type 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    @Override // com.feishu.client.core.IShellService
    public JSONObject closeBShell(String target, String type) throws Exception {
        return null;
    }

    /**
     * 停止 stopReverseBShell 相关数据或状态。
     *
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    @Override // com.feishu.client.core.IShellService
    public JSONObject stopReverseBShell() throws Exception {
        return null;
    }

    /**
     * 发送 sendBShellCommand 相关数据或状态。
     *
     * @param target target 参数
     * @param action action 参数
     * @param actionParams actionParams 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    @Override // com.feishu.client.core.IShellService
    public JSONObject sendBShellCommand(String target, String action, String actionParams) throws Exception {
        return null;
    }

    /**
     * 提交 submitPluginTask 相关数据或状态。
     *
     * @param taskID taskID 参数
     * @param payloadPath payloadPath 参数
     * @param pluginParams pluginParams 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    @Override // com.feishu.client.core.IShellService
    public JSONObject submitPluginTask(String taskID, String payloadPath, Map<String, String> pluginParams) throws Exception {
        return null;
    }

    /**
     * 执行 execPluginTask 相关数据或状态。
     *
     * @param taskID taskID 参数
     * @param payloadPath payloadPath 参数
     * @param pluginParams pluginParams 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    @Override // com.feishu.client.core.IShellService
    public JSONObject execPluginTask(String taskID, String payloadPath, Map<String, String> pluginParams) throws Exception {
        Map<String, String> params = new HashMap<>();
        params.put("taskID", taskID);
        params.put("action", "exec");
        byte[] pluginData = Utils.getPluginData(this.currentKey, payloadPath, pluginParams, this.currentType);
        params.put("payload", Base64.getEncoder().encodeToString(pluginData));
        JSONObject record = this.offlineHelper.getRecord("execPluginTask", this.effectShellEntity.getString("url"), params);
        return record;
    }

    /**
     * 获取 getPluginTaskResult 相关数据或状态。
     *
     * @param taskID taskID 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    @Override // com.feishu.client.core.IShellService
    public JSONObject getPluginTaskResult(String taskID) throws Exception {
        Map<String, String> params = new LinkedHashMap<>();
        params.put("taskID", taskID);
        params.put("action", "getResult");
        JSONObject record = this.offlineHelper.getRecord("getPluginTaskResult", this.effectShellEntity.getString("url"), params);
        return record;
    }

    /**
     * 停止 stopPluginTask 相关数据或状态。
     *
     * @param taskID taskID 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    @Override // com.feishu.client.core.IShellService
    public JSONObject stopPluginTask(String taskID) throws Exception {
        return null;
    }

    /**
     * 加载 loadJar 相关数据或状态。
     *
     * @param libPath libPath 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    @Override // com.feishu.client.core.IShellService
    public JSONObject loadJar(String libPath) throws Exception {
        return null;
    }

    /**
     * 创建 createRealCMD 相关数据或状态。
     *
     * @param bashPath bashPath 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    @Override // com.feishu.client.core.IShellService
    public JSONObject createRealCMD(String bashPath) throws Exception {
        return null;
    }

    /**
     * 停止 stopRealCMD 相关数据或状态。
     *
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    @Override // com.feishu.client.core.IShellService
    public JSONObject stopRealCMD() throws Exception {
        return null;
    }

    /**
     * 读取 readRealCMD 相关数据或状态。
     *
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    @Override // com.feishu.client.core.IShellService
    public JSONObject readRealCMD() throws Exception {
        return null;
    }

    /**
     * 写入 writeRealCMD 相关数据或状态。
     *
     * @param cmd cmd 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    @Override // com.feishu.client.core.IShellService
    public JSONObject writeRealCMD(String cmd) throws Exception {
        return null;
    }

    /**
     * 列出 listFiles 相关数据或状态。
     *
     * @param path path 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    @Override // com.feishu.client.core.IShellService
    public JSONObject listFiles(String path) throws Exception {
        Map<String, String> params = new LinkedHashMap<>();
        params.put("mode", AppConstants.ACTION_LIST);
        params.put("path", path);
        JSONObject record = this.offlineHelper.getRecord("listFiles", this.effectShellEntity.getString("url"), params);
        return record;
    }

    /**
     * 检查 checkFileHash 相关数据或状态。
     *
     * @param path path 参数
     * @param hash hash 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    @Override // com.feishu.client.core.IShellService
    public JSONObject checkFileHash(String path, String hash) throws Exception {
        Map<String, String> params = new LinkedHashMap<>();
        params.put("mode", "check");
        params.put("path", path);
        params.put("hash", hash);
        JSONObject record = this.offlineHelper.getRecord("checkFileHash", this.effectShellEntity.getString("url"), params);
        return record;
    }

    /**
     * 获取 getTimeStamp 相关数据或状态。
     *
     * @param path path 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    @Override // com.feishu.client.core.IShellService
    public JSONObject getTimeStamp(String path) throws Exception {
        Map<String, String> params = new LinkedHashMap<>();
        params.put("mode", "getTimeStamp");
        params.put("path", path);
        JSONObject record = this.offlineHelper.getRecord("getTimeStamp", this.effectShellEntity.getString("url"), params);
        return record;
    }

    /**
     * 更新 updateTimeStamp 相关数据或状态。
     *
     * @param path path 参数
     * @param createTimeStamp createTimeStamp 参数
     * @param modifyTimeStamp modifyTimeStamp 参数
     * @param accessTimeStamp accessTimeStamp 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    @Override // com.feishu.client.core.IShellService
    public JSONObject updateTimeStamp(String path, String createTimeStamp, String modifyTimeStamp, String accessTimeStamp) throws Exception {
        return null;
    }

    /**
     * 更新 updateModifyTimeStamp 相关数据或状态。
     *
     * @param path path 参数
     * @param modifyTimeStamp modifyTimeStamp 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    @Override // com.feishu.client.core.IShellService
    public JSONObject updateModifyTimeStamp(String path, String modifyTimeStamp) throws Exception {
        return null;
    }

    /**
     * 处理 compress 业务逻辑。
     *
     * @param path path 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    @Override // com.feishu.client.core.IShellService
    public JSONObject compress(String path) throws Exception {
        return null;
    }

    /**
     * 删除 deleteFile 相关数据或状态。
     *
     * @param path path 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    @Override // com.feishu.client.core.IShellService
    public JSONObject deleteFile(String path) throws Exception {
        return null;
    }

    /**
     * 处理 showFile 业务逻辑。
     *
     * @param path path 参数
     * @param charset charset 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    @Override // com.feishu.client.core.IShellService
    public JSONObject showFile(String path, String charset) throws Exception {
        Map<String, String> params = new LinkedHashMap<>();
        params.put("mode", "show");
        params.put("path", path);
        if (charset != null) {
            params.put("charset", charset);
        }
        JSONObject record = this.offlineHelper.getRecord("showFile", this.effectShellEntity.getString("url"), params);
        return record;
    }

    /**
     * 检查 checkFileExist 相关数据或状态。
     *
     * @param path path 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    @Override // com.feishu.client.core.IShellService
    public JSONObject checkFileExist(String path) throws Exception {
        Map<String, String> params = new LinkedHashMap<>();
        params.put("mode", "checkExist");
        params.put("path", path);
        JSONObject record = this.offlineHelper.getRecord("checkFileExist", this.effectShellEntity.getString("url"), params);
        return record;
    }

    /**
     * 处理 renameFile 业务逻辑。
     *
     * @param oldName oldName 参数
     * @param newName newName 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    @Override // com.feishu.client.core.IShellService
    public JSONObject renameFile(String oldName, String newName) throws Exception {
        return null;
    }

    /**
     * 创建 createFile 相关数据或状态。
     *
     * @param fileName fileName 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    @Override // com.feishu.client.core.IShellService
    public JSONObject createFile(String fileName) throws Exception {
        return null;
    }

    /**
     * 创建 createDirectory 相关数据或状态。
     *
     * @param dirName dirName 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    @Override // com.feishu.client.core.IShellService
    public JSONObject createDirectory(String dirName) throws Exception {
        return null;
    }

    /**
     * 下载 downloadFile 相关数据或状态。
     *
     * @param remotePath remotePath 参数
     * @param localPath localPath 参数
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    @Override // com.feishu.client.core.IShellService
    public void downloadFile(String remotePath, String localPath) throws Exception {
    }

    /**
     * 处理 downFilePart 业务逻辑。
     *
     * @param remotePath remotePath 参数
     * @param blockIndex blockIndex 参数
     * @param blockSize blockSize 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    @Override // com.feishu.client.core.IShellService
    public JSONObject downFilePart(String remotePath, long blockIndex, long blockSize) throws Exception {
        return null;
    }

    /**
     * 执行 execSQL 相关数据或状态。
     *
     * @param type type 参数
     * @param host host 参数
     * @param port port 参数
     * @param user user 参数
     * @param pass pass 参数
     * @param database database 参数
     * @param sql sql 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    @Override // com.feishu.client.core.IShellService
    public JSONObject execSQL(String type, String host, String port, String user, String pass, String database, String sql) throws Exception {
        Map<String, String> params = new LinkedHashMap<>();
        params.put("type", type);
        params.put("host", host);
        params.put(AppConstants.FIELD_PORT, port);
        params.put("user", user);
        params.put("pass", pass);
        params.put("database", database);
        params.put("sql", sql);
        JSONObject record = this.offlineHelper.getRecord("execSQL", this.effectShellEntity.getString("url"), params);
        return record;
    }

    /**
     * 上传 uploadFile 相关数据或状态。
     *
     * @param remotePath remotePath 参数
     * @param fileContent fileContent 参数
     * @param useBlock useBlock 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    @Override // com.feishu.client.core.IShellService
    public JSONObject uploadFile(String remotePath, byte[] fileContent, boolean useBlock) throws Exception {
        return null;
    }

    /**
     * 上传 uploadFile 相关数据或状态。
     *
     * @param remotePath remotePath 参数
     * @param fileContent fileContent 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    @Override // com.feishu.client.core.IShellService
    public JSONObject uploadFile(String remotePath, byte[] fileContent) throws Exception {
        return null;
    }

    /**
     * 处理 appendFile 业务逻辑。
     *
     * @param remotePath remotePath 参数
     * @param fileContent fileContent 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    @Override // com.feishu.client.core.IShellService
    public JSONObject appendFile(String remotePath, byte[] fileContent) throws Exception {
        return null;
    }

    /**
     * 上传 uploadFilePart 相关数据或状态。
     *
     * @param remotePath remotePath 参数
     * @param fileContent fileContent 参数
     * @param blockIndex blockIndex 参数
     * @param blockSize blockSize 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    @Override // com.feishu.client.core.IShellService
    public JSONObject uploadFilePart(String remotePath, byte[] fileContent, long blockIndex, long blockSize) throws Exception {
        return null;
    }

    /**
     * 检查 checkClassExist 相关数据或状态。
     *
     * @param className className 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    @Override // com.feishu.client.core.IShellService
    public boolean checkClassExist(String className) throws Exception {
        return false;
    }

    /**
     * 创建 createRemotePortMap 相关数据或状态。
     *
     * @param targetIP targetIP 参数
     * @param targetPort targetPort 参数
     * @param remoteIP remoteIP 参数
     * @param remotePort remotePort 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    @Override // com.feishu.client.core.IShellService
    public JSONObject createRemotePortMap(String targetIP, String targetPort, String remoteIP, String remotePort) throws Exception {
        return null;
    }

    /**
     * 创建 createRemoteSocks 相关数据或状态。
     *
     * @param targetIP targetIP 参数
     * @param targetPort targetPort 参数
     * @param remoteIP remoteIP 参数
     * @param remotePort remotePort 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    @Override // com.feishu.client.core.IShellService
    public JSONObject createRemoteSocks(String targetIP, String targetPort, String remoteIP, String remotePort) throws Exception {
        return null;
    }

    /**
     * 创建 createVPSSocks 相关数据或状态。
     *
     * @param remoteIP remoteIP 参数
     * @param remotePort remotePort 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    @Override // com.feishu.client.core.IShellService
    public JSONObject createVPSSocks(String remoteIP, String remotePort) throws Exception {
        return null;
    }

    /**
     * 停止 stopVPSSocks 相关数据或状态。
     *
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    @Override // com.feishu.client.core.IShellService
    public JSONObject stopVPSSocks() throws Exception {
        return null;
    }

    /**
     * 创建 createPortMap 相关数据或状态。
     *
     * @param targetIP targetIP 参数
     * @param targetPort targetPort 参数
     * @param socketHash socketHash 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    @Override // com.feishu.client.core.IShellService
    public JSONObject createPortMap(String targetIP, String targetPort, String socketHash) throws Exception {
        return null;
    }

    /**
     * 读取 readPortMapData 相关数据或状态。
     *
     * @param targetIP targetIP 参数
     * @param targetPort targetPort 参数
     * @param socketHash socketHash 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    @Override // com.feishu.client.core.IShellService
    public JSONObject readPortMapData(String targetIP, String targetPort, String socketHash) throws Exception {
        return null;
    }

    /**
     * 写入 writePortMapData 相关数据或状态。
     *
     * @param proxyData proxyData 参数
     * @param targetIP targetIP 参数
     * @param targetPort targetPort 参数
     * @param socketHash socketHash 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    @Override // com.feishu.client.core.IShellService
    public JSONObject writePortMapData(byte[] proxyData, String targetIP, String targetPort, String socketHash) throws Exception {
        return null;
    }

    /**
     * 关闭 closeLocalPortMap 相关数据或状态。
     *
     * @param targetIP targetIP 参数
     * @param targetPort targetPort 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    @Override // com.feishu.client.core.IShellService
    public JSONObject closeLocalPortMap(String targetIP, String targetPort) throws Exception {
        return null;
    }

    /**
     * 关闭 closeLocalPortMapWorker 相关数据或状态。
     *
     * @param socketHash socketHash 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    @Override // com.feishu.client.core.IShellService
    public boolean closeLocalPortMapWorker(String socketHash) throws Exception {
        return true;
    }

    /**
     * 关闭 closeRemotePortMap 相关数据或状态。
     *
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    @Override // com.feishu.client.core.IShellService
    public boolean closeRemotePortMap() throws Exception {
        return true;
    }

    /**
     * 读取 readProxyData 相关数据或状态。
     *
     * @param socketHash socketHash 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    @Override // com.feishu.client.core.IShellService
    public JSONObject readProxyData(String socketHash) throws Exception {
        return null;
    }

    /**
     * 写入 writeProxyData 相关数据或状态。
     *
     * @param proxyData proxyData 参数
     * @param socketHash socketHash 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    @Override // com.feishu.client.core.IShellService
    public JSONObject writeProxyData(byte[] proxyData, String socketHash) throws Exception {
        return null;
    }

    /**
     * 关闭 closeProxy 相关数据或状态。
     *
     * @param socketHash socketHash 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    @Override // com.feishu.client.core.IShellService
    public JSONObject closeProxy(String socketHash) throws Exception {
        return null;
    }

    /**
     * 处理 clearProxy 业务逻辑。
     *
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    @Override // com.feishu.client.core.IShellService
    public JSONObject clearProxy() throws Exception {
        return null;
    }

    /**
     * 打开 openProxy 相关数据或状态。
     *
     * @param destHost destHost 参数
     * @param destPort destPort 参数
     * @param socketHash socketHash 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    @Override // com.feishu.client.core.IShellService
    public JSONObject openProxy(String destHost, String destPort, String socketHash) throws Exception {
        return null;
    }

    /**
     * 打开 openProxyAsyc 相关数据或状态。
     *
     * @param destHost destHost 参数
     * @param destPort destPort 参数
     * @param socketHash socketHash 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    @Override // com.feishu.client.core.IShellService
    public JSONObject openProxyAsyc(String destHost, String destPort, String socketHash) throws Exception {
        return null;
    }

    /**
     * 处理 echo 业务逻辑。
     *
     * @param content content 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    @Override // com.feishu.client.core.IShellService
    public JSONObject echo(String content) throws Exception {
        return null;
    }

    /**
     * 获取 getBasicInfo 相关数据或状态。
     *
     * @param whatever whatever 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    @Override // com.feishu.client.core.IShellService
    public JSONObject getBasicInfo(String whatever) throws Exception {
        Map<String, String> params = new LinkedHashMap<>();
        params.put("whatever", whatever);
        JSONObject record = this.offlineHelper.getRecord("getBasicInfo", this.effectShellEntity.getString("url"), null);
        return record;
    }

    /**
     * 处理 keepAlive 业务逻辑。
     *
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    @Override // com.feishu.client.core.IShellService
    public void keepAlive() throws Exception {
    }

    /**
     * 建立连接 connectBack 相关数据或状态。
     *
     * @param type type 参数
     * @param ip ip 参数
     * @param port port 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    @Override // com.feishu.client.core.IShellService
    public JSONObject connectBack(String type, String ip, String port) throws Exception {
        return null;
    }

    /**
     * 加载 loadNativeLibrary 相关数据或状态。
     *
     * @param libraryPath libraryPath 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    @Override // com.feishu.client.core.IShellService
    public JSONObject loadNativeLibrary(String libraryPath) throws Exception {
        return null;
    }

    /**
     * 执行 executePayload 相关数据或状态。
     *
     * @param uploadLibPath uploadLibPath 参数
     * @param payload payload 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    @Override // com.feishu.client.core.IShellService
    public JSONObject executePayload(String uploadLibPath, String payload) throws Exception {
        return null;
    }

    /**
     * 加载 loadLibraryAndexecutePayload 相关数据或状态。
     *
     * @param fileContent fileContent 参数
     * @param payload payload 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    @Override // com.feishu.client.core.IShellService
    public JSONObject loadLibraryAndexecutePayload(String fileContent, String payload) throws Exception {
        return null;
    }

    /**
     * 加载 loadLibraryAndfreeFile 相关数据或状态。
     *
     * @param fileContent fileContent 参数
     * @param filePath filePath 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    @Override // com.feishu.client.core.IShellService
    public JSONObject loadLibraryAndfreeFile(String fileContent, String filePath) throws Exception {
        return null;
    }

    /**
     * 处理 freeFile 业务逻辑。
     *
     * @param uploadLibPath uploadLibPath 参数
     * @param filePath filePath 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    @Override // com.feishu.client.core.IShellService
    public JSONObject freeFile(String uploadLibPath, String filePath) throws Exception {
        return null;
    }

    /**
     * 加载 loadLibraryAndAntiAgent 相关数据或状态。
     *
     * @param fileContent fileContent 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    @Override // com.feishu.client.core.IShellService
    public JSONObject loadLibraryAndAntiAgent(String fileContent) throws Exception {
        return null;
    }

    /**
     * 处理 antiAgent 业务逻辑。
     *
     * @param uploadLibPath uploadLibPath 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    @Override // com.feishu.client.core.IShellService
    public JSONObject antiAgent(String uploadLibPath) throws Exception {
        return null;
    }

    /**
     * 加载 loadLibraryAndtest 相关数据或状态。
     *
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    @Override // com.feishu.client.core.IShellService
    public JSONObject loadLibraryAndtest() throws Exception {
        return null;
    }

    @Override // com.feishu.client.core.IShellService
    public JSONObject getMemShellTargetClass() throws Exception {
        return null;
    }

    /**
     * 处理 injectAgentNoFileMemShell 业务逻辑。
     *
     * @param className className 参数
     * @param classBody classBody 参数
     * @param isAntiAgent isAntiAgent 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    @Override // com.feishu.client.core.IShellService
    public JSONObject injectAgentNoFileMemShell(String className, String classBody, boolean isAntiAgent) throws Exception {
        return null;
    }

    /**
     * 处理 injectAgentMemShell 业务逻辑。
     *
     * @param libPath libPath 参数
     * @param path path 参数
     * @param password password 参数
     * @param isAntiAgent isAntiAgent 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    @Override // com.feishu.client.core.IShellService
    public JSONObject injectAgentMemShell(String libPath, String path, String password, boolean isAntiAgent) throws Exception {
        return null;
    }

    /**
     * 创建 createReversePortMap 相关数据或状态。
     *
     * @param listenPort listenPort 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    @Override // com.feishu.client.core.IShellService
    public JSONObject createReversePortMap(String listenPort) throws Exception {
        return null;
    }

    /**
     * 读取 readReversePortMapData 相关数据或状态。
     *
     * @param socketHash socketHash 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    @Override // com.feishu.client.core.IShellService
    public JSONObject readReversePortMapData(String socketHash) throws Exception {
        return null;
    }

    /**
     * 写入 writeReversePortMapData 相关数据或状态。
     *
     * @param proxyData proxyData 参数
     * @param socketHash socketHash 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    @Override // com.feishu.client.core.IShellService
    public boolean writeReversePortMapData(byte[] proxyData, String socketHash) throws Exception {
        return false;
    }

    /**
     * 列出 listReversePortMap 相关数据或状态。
     *
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    @Override // com.feishu.client.core.IShellService
    public JSONObject listReversePortMap() throws Exception {
        return null;
    }

    /**
     * 停止 stopReversePortMap 相关数据或状态。
     *
     * @param listenPort listenPort 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    @Override // com.feishu.client.core.IShellService
    public JSONObject stopReversePortMap(String listenPort) throws Exception {
        return null;
    }

    /**
     * 关闭 closeReversePortMap 相关数据或状态。
     *
     * @param socketHash socketHash 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    @Override // com.feishu.client.core.IShellService
    public JSONObject closeReversePortMap(String socketHash) throws Exception {
        return null;
    }

    /**
     * 处理 warpTransferPayload 业务逻辑。
     *
     * @param payloadBody payloadBody 参数
     * @param scriptType scriptType 参数
     * @param target target 参数
     * @param type type 参数
     * @param direction direction 参数
     * @param effectHeaders effectHeaders 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    @Override // com.feishu.client.core.IShellService
    public byte[] warpTransferPayload(byte[] payloadBody, String scriptType, String target, String type, String direction, String effectHeaders) throws Exception {
        return null;
    }

    /**
     * 处理 transferPayload 业务逻辑。
     *
     * @param payloadBody payloadBody 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    @Override // com.feishu.client.core.IShellService
    public Map<String, Object> transferPayload(byte[] payloadBody) throws Exception {
        return null;
    }

    /**
     * 处理 doProxy 业务逻辑。
     *
     * @param type type 参数
     * @param target target 参数
     * @param payloadBody payloadBody 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    @Override // com.feishu.client.core.IShellService
    public JSONObject doProxy(String type, String target, String payloadBody) throws Exception {
        return null;
    }

    /**
     * 设置 setCompareMode 相关数据或状态。
     *
     * @param compareMode compareMode 参数
     */
    @Override // com.feishu.client.core.IShellService
    public void setCompareMode(int compareMode) {
    }
}
