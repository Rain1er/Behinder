package com.feishu.client.ui.controller;

import com.unboundid.util.StaticUtils;
import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import com.feishu.client.core.AppConstants;
import com.feishu.client.core.Constants;
import com.feishu.client.core.IShellService;
import com.feishu.client.dao.ShellManager;
import com.feishu.client.service.PortScanService;
import com.feishu.client.utils.Utils;
import org.json.JSONObject;

/**
 * 处理命令视图界面的交互逻辑。
 */
public class CmdViewController {
    private ShellManager shellManager;

    @FXML
    private TextArea cmdTextArea;
    private IShellService currentShellService;
    private JSONObject shellEntity;
    Map<String, String> basicInfoMap;
    private List<Thread> workList;
    private Label statusLabel;
    private int running;
    private int currentPos;
    private int historyIndex;
    private List<String> history = new ArrayList();

    /**
     * 初始化 init 相关数据或状态。
     *
     * @param shellService shellService 参数
     * @param workList workList 参数
     * @param statusLabel statusLabel 参数
     * @param basicInfoMap basicInfoMap 参数
     */
    public void init(IShellService shellService, List<Thread> workList, Label statusLabel, Map<String, String> basicInfoMap) {
        this.currentShellService = shellService;
        this.shellEntity = shellService.getShellEntity();
        this.basicInfoMap = basicInfoMap;
        this.workList = workList;
        this.statusLabel = statusLabel;
        initCmdView();
        new HashMap();
        try {
            new PortScanService();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 初始化 initCmdView 相关数据或状态。
     *
     */
    private void initCmdView() {
        String currentPath = this.basicInfoMap.get("currentPath");
        this.cmdTextArea.setText(currentPath + " >");
        this.currentPos = this.cmdTextArea.getLength();
        initHistory();
    }

    /**
     * 初始化 initHistory 相关数据或状态。
     *
     */
    private void initHistory() {
        String[] presetCmdWindows = {"ipconfig", "netstat -an", "whoami", "ver", "net user", "net localgroup administrators"};
        String[] presetCmdLinux = {"ifconfig", "id", "uname -a", "ps aux", "netstat -an"};
        if (getCurrentOSType() == Constants.OS_TYPE_WINDOWS) {
            this.history.addAll(Arrays.asList(presetCmdWindows));
        } else {
            this.history.addAll(Arrays.asList(presetCmdLinux));
        }
    }

    /**
     * 加载 loadHistoryCmd 相关数据或状态。
     *
     * @param index index 参数
     * @param direction direction 参数
     */
    private void loadHistoryCmd(int index, int direction) {
        String currentHistoryCmd = this.history.get(index);
        removeCurrentCmd();
        if (direction == Constants.HISTORY_DIRECTION_UP) {
            int maxHistory = this.history.size() - 1;
            this.cmdTextArea.appendText(currentHistoryCmd);
            if (this.historyIndex < maxHistory) {
                this.historyIndex++;
                return;
            }
            return;
        }
        if (direction == Constants.HISTORY_DIRECTION_DOWN) {
            this.cmdTextArea.appendText(currentHistoryCmd);
            if (this.historyIndex > 0) {
                this.historyIndex--;
            }
        }
    }

    /**
     * 新增 addHistory 相关数据或状态。
     *
     * @param cmd cmd 参数
     */
    private void addHistory(String cmd) {
        String cmd2 = cmd.trim();
        String lastCmd = this.history.get(0);
        if (!cmd2.equals(lastCmd) && !cmd2.equals("")) {
            this.history.add(0, cmd2);
        }
        this.historyIndex = 0;
    }

    /**
     * 处理 onCMDKeyPressed 业务逻辑。
     *
     * @param keyEvent keyEvent 参数
     */
    public void onCMDKeyPressed(KeyEvent keyEvent) {
        KeyCode keyCode = keyEvent.getCode();
        if (keyCode == KeyCode.BACK_SPACE) {
            if (this.currentPos >= this.cmdTextArea.getCaretPosition()) {
                keyEvent.consume();
            }
        } else if (keyCode == KeyCode.KP_UP || keyCode == KeyCode.UP) {
            loadHistoryCmd(this.historyIndex, Constants.HISTORY_DIRECTION_UP);
            keyEvent.consume();
            return;
        } else if (keyCode == KeyCode.KP_DOWN || keyCode == KeyCode.DOWN) {
            loadHistoryCmd(this.historyIndex, Constants.HISTORY_DIRECTION_DOWN);
            keyEvent.consume();
            return;
        }
        if (!isEditable()) {
            this.cmdTextArea.positionCaret(this.cmdTextArea.getLength());
        }
        if (keyCode == KeyCode.ENTER) {
            this.statusLabel.setText("[!]正在执行命令，请稍后……");
            String cmd = getCurrentCmd();
            String cdPath = "";
            if (cmd.startsWith("cd ")) {
                cdPath = cmd.substring(2).trim();
                if (cdPath.equals("..")) {
                    cdPath = getParentPath(getCurrnetPath());
                    setCurrnetPath(cdPath);
                } else {
                    if (cdPath.equals(AppConstants.PACKAGE_SEPARATOR)) {
                        this.cmdTextArea.appendText(StaticUtils.EOL_LF + getCurrnetPath() + " >");
                        keyEvent.consume();
                        return;
                    }
                    if (cdPath.equals(FXMLLoader.ESCAPE_PREFIX)) {
                        if (getCurrentOSType() == Constants.OS_TYPE_WINDOWS) {
                            cdPath = Utils.getRootPath(getCurrnetPath());
                        }
                    } else {
                        if (cdPath.equals("~")) {
                            String workPath = this.basicInfoMap.get("workPath");
                            this.cmdTextArea.appendText(StaticUtils.EOL_LF + workPath + " >");
                            setCurrnetPath(workPath);
                            keyEvent.consume();
                            return;
                        }
                        if (!cdPath.startsWith("/") && !cdPath.matches("[A-Za-z]:[\\S]*")) {
                            cdPath = Utils.formatPath(getCurrnetPath()) + cdPath;
                        } else {
                            cdPath = Utils.formatPath(cdPath);
                        }
                    }
                }
            }
            addHistory(cmd);
            String finalCdPath = cdPath;
            Runnable runner = () -> {
                try {
                    final JSONObject resultObj = this.currentShellService.runCmd(addPathInfo(cmd), getCurrnetPath());
                    final String statusText = resultObj.getString("status").equals("fail") ? "[-]命令执行失败。" : "[+]命令执行成功。";
                    if (cmd.startsWith("cd ") && resultObj.getString("status").equals("success")) {
                        setCurrnetPath(finalCdPath);
                    }
                    Platform.runLater(new Runnable() {
                        /**
                         * 运行 run 相关数据或状态。
                         *
                         */
                        @Override // java.lang.Runnable
                        public void run() {
                            CmdViewController.this.statusLabel.setText(statusText);
                            CmdViewController.this.cmdTextArea.appendText(StaticUtils.EOL_LF + resultObj.getString("msg") + StaticUtils.EOL_LF);
                            CmdViewController.this.cmdTextArea.appendText(CmdViewController.this.basicInfoMap.get("currentPath") + " >");
                            CmdViewController.this.currentPos = CmdViewController.this.cmdTextArea.getLength();
                        }
                    });
                } catch (Exception e) {
                    e.printStackTrace();
                    Platform.runLater(new Runnable() {
                        /**
                         * 运行 run 相关数据或状态。
                         *
                         */
                        @Override // java.lang.Runnable
                        public void run() {
                            CmdViewController.this.statusLabel.setText("[-]操作失败:" + e.getMessage());
                        }
                    });
                }
            };
            Thread workerThread = new Thread(runner);
            this.workList.add(workerThread);
            workerThread.start();
            keyEvent.consume();
        }
    }

    /**
     * 获取 getCurrentOSType 相关数据或状态。
     *
     * @return 处理后的结果数据
     */
    public int getCurrentOSType() {
        String osInfo = this.basicInfoMap.get("osInfo");
        if (osInfo.indexOf("windows") >= 0 || osInfo.indexOf("winnt") >= 0) {
            return Constants.OS_TYPE_WINDOWS;
        }
        return Constants.OS_TYPE_LINUX;
    }

    /**
     * 获取 getCurrentCmd 相关数据或状态。
     *
     * @return 处理后的结果数据
     */
    private String getCurrentCmd() {
        int lineCount = this.cmdTextArea.getParagraphs().size();
        String lastLine = this.cmdTextArea.getParagraphs().get(lineCount - 1).toString();
        if (lastLine.trim().length() == 0) {
            lastLine = this.cmdTextArea.getParagraphs().get(lineCount - 2).toString();
        }
        int cmdStart = lastLine.indexOf(">") + 1;
        String cmd = lastLine.substring(cmdStart).trim();
        return cmd;
    }

    /**
     * 判断 isEditable 相关数据或状态。
     *
     * @return 处理后的结果数据
     */
    private boolean isEditable() {
        int lineCount = this.cmdTextArea.getParagraphs().size();
        String lastLine = this.cmdTextArea.getParagraphs().get(lineCount - 1).toString();
        if (lastLine.trim().length() == 0) {
            lastLine = this.cmdTextArea.getParagraphs().get(lineCount - 2).toString();
        }
        int cmdStart = lastLine.indexOf(">") + 1;
        String cmd = lastLine.substring(cmdStart).trim();
        int totalLength = this.cmdTextArea.getText().length();
        if (this.cmdTextArea.getCaretPosition() < totalLength - cmd.length()) {
            return false;
        }
        return true;
    }

    /**
     * 移除 removeCurrentCmd 相关数据或状态。
     *
     */
    private void removeCurrentCmd() {
        int lineCount = this.cmdTextArea.getParagraphs().size();
        String lastLine = this.cmdTextArea.getParagraphs().get(lineCount - 1).toString();
        if (lastLine.trim().length() == 0) {
            lastLine = this.cmdTextArea.getParagraphs().get(lineCount - 2).toString();
        }
        int cmdStart = lastLine.indexOf(">") + 1;
        String cmd = lastLine.substring(cmdStart).trim();
        int totalLength = this.cmdTextArea.getText().length();
        this.cmdTextArea.deleteText(totalLength - cmd.length(), totalLength);
    }

    /**
     * 获取 getCurrnetPath 相关数据或状态。
     *
     * @return 处理后的结果数据
     */
    private String getCurrnetPath() {
        int lineCount = this.cmdTextArea.getParagraphs().size();
        String lastLine = this.cmdTextArea.getParagraphs().get(lineCount - 1).toString();
        if (lastLine.trim().length() == 0) {
            lastLine = this.cmdTextArea.getParagraphs().get(lineCount - 2).toString();
        }
        return lastLine.substring(0, lastLine.indexOf(">")).trim();
    }

    /**
     * 设置 setCurrnetPath 相关数据或状态。
     *
     * @param currentPath currentPath 参数
     */
    private void setCurrnetPath(String currentPath) {
        this.basicInfoMap.put("currentPath", currentPath);
    }

    /**
     * 获取 getParentPath 相关数据或状态。
     *
     * @param currentPath currentPath 参数
     * @return 处理后的结果数据
     */
    private String getParentPath(String currentPath) {
        File parentFile;
        String parentPath = currentPath;
        if (!isRootPath(currentPath) && (parentFile = new File(currentPath).getParentFile()) != null) {
            parentPath = parentFile.getPath();
        }
        return Utils.formatPath(parentPath);
    }

    /**
     * 判断 isRootPath 相关数据或状态。
     *
     * @param path path 参数
     * @return 处理后的结果数据
     */
    private boolean isRootPath(String path) {
        boolean result = false;
        if (path.equals("/") || path.matches("^[A-Za-z]:/$")) {
            result = true;
        }
        return result;
    }

    /**
     * 新增 addPathInfo 相关数据或状态。
     *
     * @param cmd cmd 参数
     * @return 处理后的结果数据
     */
    private String addPathInfo(String cmd) {
        String cmd2;
        if (getCurrentOSType() == Constants.OS_TYPE_WINDOWS) {
            cmd2 = String.format("cd /d \"%s\"&%s", getCurrnetPath().replace("/", FXMLLoader.ESCAPE_PREFIX), cmd);
        } else {
            cmd2 = "cd " + getCurrnetPath() + " ;" + cmd;
        }
        return cmd2;
    }
}
