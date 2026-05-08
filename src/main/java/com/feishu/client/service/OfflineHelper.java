package com.feishu.client.service;

import com.unboundid.util.StaticUtils;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import com.feishu.client.utils.Utils;
import org.json.JSONObject;

/**
 * 提供离线辅助能力。
 */
public class OfflineHelper {
    private int shellId;
    private String rootPath = getRootPath();
    private Map<String, FileOutputStream> fileOutputStreamMap;

    public OfflineHelper(int shellId) throws Exception {
        this.shellId = shellId;
        File rootPathFile = new File(this.rootPath);
        if (!rootPathFile.exists()) {
            rootPathFile.mkdirs();
        }
        String str = this.rootPath + "cmd.json";
        this.fileOutputStreamMap = new HashMap();
    }

    /**
     * 获取 getRootPath 相关数据或状态。
     *
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    private String getRootPath() throws Exception {
        String rootPath = Utils.getSelfPath("UTF-8") + File.separator + "offline" + File.separator + this.shellId + File.separator;
        return rootPath;
    }

    /**
     * 新增 addRecord 相关数据或状态。
     *
     * @param ip ip 参数
     * @param params params 参数
     * @param result result 参数
     */
    public void addRecord(String ip, Map<String, String> params, JSONObject result) {
        try {
            String shellAction = Utils.getShellAction(4);
            doAddRecord(ip, shellAction, params, result);
        } catch (Exception e) {
        }
    }

    /**
     * 处理 doAddRecord 业务逻辑。
     *
     * @param ip ip 参数
     * @param shellAction shellAction 参数
     * @param params params 参数
     * @param result result 参数
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    private void doAddRecord(String ip, String shellAction, Map<String, String> params, JSONObject result) throws Exception {
        JSONObject record;
        record = new JSONObject();
        record.put("shellId", this.shellId);
        record.put("target", ip);
        record.put("shellAction", shellAction);
        record.put("params", (Map<?, ?>) params);
        record.put("result", result);
        switch (shellAction) {
            case "runCmd":
            case "getBasicInfo":
            case "listFiles":
            case "showFile":
                addCommonRecord(record);
                break;
        }
    }

    /**
     * 新增 addCommonRecord 相关数据或状态。
     *
     * @param record record 参数
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    private void addCommonRecord(JSONObject record) throws Exception {
        String shellAction = record.getString("shellAction");
        FileOutputStream fos = this.fileOutputStreamMap.get(shellAction);
        if (fos == null) {
            String filePath = this.rootPath + shellAction + ".json";
            fos = new FileOutputStream(filePath, true);
            this.fileOutputStreamMap.put(shellAction, fos);
        }
        fos.write((record.toString() + StaticUtils.EOL_LF).getBytes());
        fos.flush();
    }

    /**
     * 新增 addRunCmd 相关数据或状态。
     *
     * @param record record 参数
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    private void addRunCmd(JSONObject record) throws Exception {
        String shellAction = record.getString("shellAction");
        FileOutputStream fos = this.fileOutputStreamMap.get(shellAction);
        if (fos == null) {
            String filePath = this.rootPath + shellAction + ".json";
            fos = new FileOutputStream(filePath);
            this.fileOutputStreamMap.put(shellAction, fos);
        }
        fos.write((record.toString() + StaticUtils.EOL_LF).getBytes());
        fos.flush();
    }

    /**
     * 新增 addBasicInfo 相关数据或状态。
     *
     * @param record record 参数
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    private void addBasicInfo(JSONObject record) throws Exception {
        String shellAction = record.getString("shellAction");
        FileOutputStream fos = this.fileOutputStreamMap.get(shellAction);
        if (fos == null) {
            String filePath = this.rootPath + shellAction + ".json";
            fos = new FileOutputStream(filePath);
            this.fileOutputStreamMap.put(shellAction, fos);
        }
        fos.write((record.toString() + StaticUtils.EOL_LF).getBytes());
        fos.flush();
    }

    /**
     * 处理 finalize 业务逻辑。
     *
     */
    public void finalize() {
        for (String key : this.fileOutputStreamMap.keySet()) {
            FileOutputStream fos = this.fileOutputStreamMap.get(key);
            try {
                fos.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * 读取 readFile 相关数据或状态。
     *
     * @param filePath filePath 参数
     * @return 处理后的结果数据
     * @throws IOException 调用过程中发生业务处理异常时抛出
     */
    public byte[] readFile(String filePath) throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        FileInputStream fis = new FileInputStream(new File(filePath));
        byte[] buffer = new byte[10240000];
        while (true) {
            int length = fis.read(buffer);
            if (length > 0) {
                output.write(Arrays.copyOfRange(buffer, 0, length));
            } else {
                fis.close();
                return output.toByteArray();
            }
        }
    }

    /**
     * 获取 getRecord 相关数据或状态。
     *
     * @param shellAction shellAction 参数
     * @param target target 参数
     * @param params params 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public JSONObject getRecord(String shellAction, String target, Map<String, String> params) throws Exception {
        JSONObject result;
        switch (shellAction) {
            case "runCmd":
            case "getBasicInfo":
            case "listFiles":
            case "showFile":
                result = getCommonRecord(shellAction, target, params);
                break;
            default:
                result = getCommonRecord(shellAction, target, params);
                break;
        }
        return result;
    }

    /**
     * 获取 getCommonRecord 相关数据或状态。
     *
     * @param shellAction shellAction 参数
     * @param target target 参数
     * @param params params 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public JSONObject getCommonRecord(String shellAction, String target, Map<String, String> params) throws Exception {
        String lines = new String(readFile(this.rootPath + shellAction + ".json"));
        JSONObject record = null;
        String[] lineArr = lines.split(StaticUtils.EOL_LF);
        for (int i = lineArr.length - 1; i >= 0; i--) {
            record = new JSONObject(lineArr[i]);
            if (record.get("params").toString().equals(new JSONObject((Map<?, ?>) params).toString())) {
                return record.getJSONObject("result");
            }
        }
        record.put("status", "failed");
        record.put("msg", "该记录未在离线模式中缓存。");
        throw new Exception("该记录未在离线模式中缓存。");
    }
}
