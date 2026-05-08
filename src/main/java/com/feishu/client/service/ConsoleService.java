package com.feishu.client.service;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import com.feishu.client.core.AppConstants;
import com.feishu.client.core.IShellService;
import com.feishu.client.utils.Utils;
import org.json.JSONObject;

/**
 * 提供Console相关服务能力。
 */
public class ConsoleService {
    private IShellService currentShellService;
    private JSONObject shellEntity;
    private List<Thread> workList;
    private int historyIndex;
    private Map<String, Method> methodCache = new HashMap();
    private List<String> history = new ArrayList();

    public ConsoleService(IShellService shellService, JSONObject shellEntity, List<Thread> workList) {
        this.currentShellService = shellService;
        this.shellEntity = shellEntity;
        this.workList = workList;
        initMethodCache();
        initHistory();
    }

    /**
     * 初始化 initMethodCache 相关数据或状态。
     *
     */
    private void initMethodCache() {
        for (Method shellMethod : this.currentShellService.getClass().getDeclaredMethods()) {
            this.methodCache.put(shellMethod.getName().toLowerCase(), shellMethod);
        }
    }

    /**
     * 初始化 initHistory 相关数据或状态。
     *
     */
    private void initHistory() {
        this.history.add("help");
    }

    /**
     * 处理 showHelp 业务逻辑。
     *
     * @return 处理后的结果数据
     */
    public String showHelp() {
        StringBuilder helpContent = new StringBuilder();
        helpContent.append("Commands:\n");
        for (Method shellMethod : this.currentShellService.getClass().getDeclaredMethods()) {
            helpContent.append(shellMethod.getName() + "\t");
        }
        return helpContent.toString();
    }

    /**
     * 解析 parseParams 相关数据或状态。
     *
     * @return 处理后的结果数据
     */
    public String parseParams() {
        return "";
    }

    /**
     * 解析 parseCommand 相关数据或状态。
     *
     * @param command command 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public String parseCommand(String command) throws Exception {
        String[] params;
        Pattern pattern = Pattern.compile("[\"]([^\"]+)[\"]([\\s]+|$)|([\\S]+)");
        Matcher matcher = pattern.matcher(command);
        List<String> paramList = new ArrayList<>();
        while (matcher.find()) {
            String value = matcher.group(1);
            if (value == null) {
                value = matcher.group(0);
            }
            paramList.add(value);
        }
        String shellAction = paramList.get(0);
        List<String> subList = paramList.subList(1, paramList.size());
        params = (String[]) subList.toArray(new String[subList.size()]);
        switch (shellAction) {
            case "runcmd":
                if (params.length == 1) {
                    params = (String[]) Utils.appendArray(params, AppConstants.PACKAGE_SEPARATOR);
                    break;
                }
                break;
        }
        String result = doInvoke(shellAction, params);
        return result + "\nBShell >";
    }

    /**
     * 获取 getBasicInfo 相关数据或状态。
     *
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    private String getBasicInfo() throws Exception {
        JSONObject responseObj = this.currentShellService.getBasicInfo(Utils.getRandomString(new Random().nextInt(20)));
        String status = responseObj.getString("status");
        String msg = responseObj.getString("msg");
        if (status.equals("success")) {
            JSONObject basicInfoObj = Utils.DecodeJsonObj(new JSONObject(responseObj.getString("msg")));
            return basicInfoObj.toString();
        }
        throw new Exception(msg);
    }

    /**
     * 处理 doInvoke 业务逻辑。
     *
     * @param shellAction shellAction 参数
     * @param params params 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    private String doInvoke(String shellAction, String... params) throws Exception {
        Method shellMethod = this.methodCache.get(shellAction);
        if (shellMethod == null) {
            throw new Exception("invalid command");
        }
        JSONObject responseObj = (JSONObject) shellMethod.invoke(this.currentShellService, params);
        String status = responseObj.getString("status");
        String msg = responseObj.getString("msg");
        if (status.equals("success")) {
            String result = responseObj.getString("msg");
            return result;
        }
        throw new Exception(msg);
    }

    /**
     * 新增 addHistory 相关数据或状态。
     *
     * @param cmd cmd 参数
     */
    public void addHistory(String cmd) {
        String cmd2 = cmd.trim();
        String lastCmd = this.history.get(0);
        if (!cmd2.equals(lastCmd) && !cmd2.equals("")) {
            this.history.add(0, cmd2);
        }
        this.historyIndex = 0;
    }

    /**
     * 加载 loadHistoryCmd 相关数据或状态。
     *
     * @param direction direction 参数
     * @return 处理后的结果数据
     */
    public String loadHistoryCmd(int direction) {
        String currentHistoryCmd = this.history.get(this.historyIndex);
        if (direction == com.feishu.client.core.Constants.HISTORY_DIRECTION_UP) {
            int maxHistory = this.history.size() - 1;
            if (this.historyIndex < maxHistory) {
                this.historyIndex++;
            }
        } else if (direction == com.feishu.client.core.Constants.HISTORY_DIRECTION_DOWN && this.historyIndex > 0) {
            this.historyIndex--;
        }
        return currentHistoryCmd;
    }
}
