package com.feishu.client.service;

import java.io.File;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.FutureTask;
import javafx.application.Platform;
import com.feishu.client.core.IShellService;
import com.feishu.client.service.callback.IPluginCallBack;
import com.feishu.client.utils.Utils;
import org.json.JSONObject;

/**
 * 提供插件相关服务能力。
 */
public class PluginService {
    private IShellService currentShellService;
    private String pluginBasePath;
    private JSONObject shellEntity;
    private List<Thread> workList;

    public PluginService(IShellService shellService, JSONObject shellEntity, List<Thread> workList) {
        this.currentShellService = shellService;
        this.shellEntity = shellEntity;
        this.workList = workList;
        this.pluginBasePath = resolvePluginBasePath();
    }

    /**
     * 发送 sendTask 相关数据或状态。
     *
     * @param pluginName pluginName 参数
     * @param paramStr paramStr 参数
     * @param callBack callBack 参数
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public void sendTask(String pluginName, String paramStr, IPluginCallBack callBack) throws Exception {
        String type = this.shellEntity.getString("type");
        String payloadPath = getPayloadPath(pluginName, type);
        JSONObject paramObj = new JSONObject(paramStr);
        Map<String, String> params = Utils.jsonToMap(paramObj);
        params.put("taskID", pluginName);
        Runnable runner = () -> {
            JSONObject resultObj;
            try {
                if (type.equals("php")) {
                    new Thread(() -> {
                        try {
                            this.currentShellService.submitPluginTask(pluginName, payloadPath, params);
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }).start();
                    Thread.sleep(2000L);
                    resultObj = new JSONObject();
                    resultObj.put("status", "success");
                    resultObj.put("msg", "ok");
                } else {
                    resultObj = this.currentShellService.submitPluginTask(pluginName, payloadPath, params);
                }
                String status = resultObj.getString("status");
                String msg = resultObj.getString("msg");
                if (status.equals("success")) {
                    callBack.onSuccess(status, msg);
                } else {
                    callBack.onFail(msg);
                }
            } catch (Exception e) {
                e.printStackTrace();
                callBack.onFail(e.getMessage());
            }
        };
        Thread workerThread = new Thread(runner);
        this.workList.add(workerThread);
        workerThread.start();
    }

    /**
     * 获取 getPayloadPath 相关数据或状态。
     *
     * @param pluginName pluginName 参数
     * @param type type 参数
     * @return 处理后的结果数据
     */
    private String getPayloadPath(String pluginName, String type) {
        if (type.equals("jsp")) {
            type = "java";
        }
        String payloadPath = this.pluginBasePath + File.separator + pluginName + File.separator + "payload" + File.separator + "payload." + type;
        return payloadPath;
    }

    /**
     * 处理 resolvePluginBasePath 业务逻辑。
     *
     * @return 处理后的结果数据
     */
    private String resolvePluginBasePath() {
        try {
            return Utils.getSelfPath("UTF-8") + File.separator + "Plugins";
        } catch (Exception e) {
            return new File("Plugins").getAbsolutePath();
        }
    }

    /**
     * 执行 execTask 相关数据或状态。
     *
     * @param pluginName pluginName 参数
     * @param paramStr paramStr 参数
     * @param callBack callBack 参数
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public void execTask(String pluginName, String paramStr, IPluginCallBack callBack) throws Exception {
        String type = this.shellEntity.getString("type");
        String payloadPath = getPayloadPath(pluginName, type);
        JSONObject paramObj = new JSONObject(paramStr);
        Map<String, String> params = Utils.jsonToMap(paramObj);
        params.put("taskID", pluginName);
        Runnable runner = () -> {
            try {
                JSONObject resultObj = this.currentShellService.execPluginTask(pluginName, payloadPath, params);
                String status = resultObj.getString("status");
                String msg = resultObj.getString("msg");
                if (status.equals("success")) {
                    callBack.onSuccess(status, msg);
                } else {
                    callBack.onFail(msg);
                    throw new Exception(msg);
                }
            } catch (Exception e) {
                e.printStackTrace();
                callBack.onFail(e.getMessage());
            }
        };
        Thread workerThread = new Thread(runner);
        this.workList.add(workerThread);
        workerThread.start();
    }

    /**
     * 执行 execTask 相关数据或状态。
     *
     * @param pluginName pluginName 参数
     * @param paramStr paramStr 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public JSONObject execTask(String pluginName, String paramStr) throws Exception {
        String type = this.shellEntity.getString("type");
        String payloadPath = getPayloadPath(pluginName, type);
        JSONObject paramObj = new JSONObject(paramStr);
        Map<String, String> params = Utils.jsonToMap(paramObj);
        params.put("taskID", pluginName);
        return this.currentShellService.execPluginTask(pluginName, payloadPath, params);
    }

    /**
     * 获取 getTaskResultSync 相关数据或状态。
     *
     * @param pluginName pluginName 参数
     * @return 处理后的结果数据
     * @throws ExecutionException, InterruptedException 调用过程中发生业务处理异常时抛出
     */
    public JSONObject getTaskResultSync(String pluginName) throws ExecutionException, InterruptedException {
        Callable<JSONObject> runner = () -> {
            JSONObject resultObj = null;
            try {
                resultObj = this.currentShellService.getPluginTaskResult(pluginName);
                String msg = resultObj.getString("msg");
                JSONObject msgObj = new JSONObject(msg);
                String pluginResult = new String(Base64.getDecoder().decode(msgObj.getString("result")), "UTF-8");
                String pluginRunning = new String(Base64.getDecoder().decode(msgObj.getString("running")), "UTF-8");
                msgObj.put("result", pluginResult);
                msgObj.put("running", pluginRunning);
                resultObj.put("msg", msgObj);
                return resultObj;
            } catch (Exception e) {
                e.printStackTrace();
                resultObj.put("status", "fail");
                resultObj.put("status", e.getMessage());
                return resultObj;
            }
        };
        FutureTask futureTask = new FutureTask(runner);
        Thread workerThread = new Thread(futureTask);
        this.workList.add(workerThread);
        workerThread.start();
        return (JSONObject) futureTask.get();
    }

    /**
     * 获取 getTaskResult 相关数据或状态。
     *
     * @param pluginName pluginName 参数
     * @param callBack callBack 参数
     */
    public void getTaskResult(String pluginName, IPluginCallBack callBack) {
        Runnable runner = () -> {
            try {
                JSONObject resultObj = this.currentShellService.getPluginTaskResult(pluginName);
                String status = resultObj.getString("status");
                String msg = resultObj.getString("msg");
                JSONObject msgObj = new JSONObject(msg);
                new String(Base64.getDecoder().decode(msgObj.getString("result")), "UTF-8");
                new String(Base64.getDecoder().decode(msgObj.getString("running")), "UTF-8");
                Platform.runLater(() -> {
                    if (status.equals("success")) {
                        callBack.onSuccess(status, msg);
                    } else {
                        callBack.onFail(msg);
                    }
                });
            } catch (Exception e) {
                callBack.onFail(e.getMessage());
            }
        };
        Thread workerThread = new Thread(runner);
        this.workList.add(workerThread);
        workerThread.start();
    }

    /**
     * 停止 stopTask 相关数据或状态。
     *
     * @param pluginName pluginName 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public JSONObject stopTask(String pluginName) throws Exception {
        JSONObject result = this.currentShellService.stopPluginTask(pluginName);
        return result;
    }
}
