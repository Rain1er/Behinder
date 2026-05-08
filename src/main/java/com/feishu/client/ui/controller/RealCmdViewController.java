package com.feishu.client.ui.controller;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Label;
import javafx.scene.control.MenuItem;
import javafx.scene.control.SeparatorMenuItem;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseButton;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;
import com.feishu.client.core.AppConstants;
import com.feishu.client.core.Constants;
import com.feishu.client.core.IShellService;
import com.feishu.client.dao.ShellManager;
import com.feishu.client.utils.Utils;
import netscape.javascript.JSObject;
import org.json.JSONObject;

/**
 * 处理实时命令视图界面的交互逻辑。
 */
public class RealCmdViewController {
    private ShellManager shellManager;

    @FXML
    private TextField shellPathText;

    @FXML
    private Button realCmdBtn;
    private IShellService currentShellService;
    private JSONObject shellEntity;
    private List<Thread> workList;
    Map<String, String> basicInfoMap;
    private Label statusLabel;

    @FXML
    private WebView mywebview;
    private LinkedBlockingQueue<String> commandQueue;
    private List<Thread> cmdWorkList = new ArrayList();
    private RealCmdViewController me = this;
    private boolean immediatelyRead = false;
    private int running = Constants.REALCMD_STOPPED;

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
        initRealCmdView();
    }

    /**
     * 接收 receive 相关数据或状态。
     *
     * @param input input 参数
     */
    public void receive(String input) {
        if (this.running != Constants.REALCMD_RUNNING) {
            this.statusLabel.setText("虚拟终端已停止，请先启动虚拟终端.");
            return;
        }
        String osInfo = this.basicInfoMap.get("osInfo");
        if (Utils.getOSType(osInfo) == Constants.OS_TYPE_WINDOWS && input.getBytes()[0] == 127) {
            input = "\b \b";
        }
        this.commandQueue.offer(input);
    }

    /**
     * 停止 stopWorkers 相关数据或状态。
     *
     */
    private void stopWorkers() {
        for (Thread worker : this.cmdWorkList) {
            while (worker.isAlive()) {
                worker.stop();
            }
        }
        this.cmdWorkList.clear();
    }

    /**
     * 初始化 initWorkers 相关数据或状态。
     *
     */
    private void initWorkers() {
        Runnable cmdWriter = () -> {
            StringBuilder windowsCommondBuf = new StringBuilder();
            while (true) {
                try {
                    String commandToExecute = this.commandQueue.poll(10000L, TimeUnit.MILLISECONDS);
                    if (commandToExecute != null) {
                        String osInfo = this.basicInfoMap.get("osInfo");
                        if (Utils.getOSType(osInfo) == Constants.OS_TYPE_WINDOWS) {
                            if (commandToExecute.charAt(commandToExecute.length() - 1) == '\r' || commandToExecute.charAt(commandToExecute.length() - 1) == '\n') {
                                String commandToExecute2 = commandToExecute.replace(new StringBuilder().append('\r'), new StringBuilder().append('\r').append('\n').toString());
                                windowsCommondBuf.append(commandToExecute2);
                                Platform.runLater(() -> {
                                    write(commandToExecute2);
                                });
                                commandToExecute = windowsCommondBuf.toString();
                                windowsCommondBuf.setLength(0);
                            } else {
                                int delIndex = commandToExecute.indexOf("\b \b");
                                if (delIndex == 0) {
                                    windowsCommondBuf.setLength(windowsCommondBuf.length() - 1);
                                    if (commandToExecute.length() > 2) {
                                        windowsCommondBuf.append(commandToExecute.substring(3));
                                    }
                                } else if (delIndex > 0) {
                                    windowsCommondBuf.append(commandToExecute.substring(0, delIndex - 1) + commandToExecute.substring(delIndex + 3));
                                } else {
                                    windowsCommondBuf.append(commandToExecute);
                                }
                                String commandText = commandToExecute;
                                Platform.runLater(() -> {
                                    write(commandText);
                                });
                            }
                        } else if (commandToExecute.charAt(commandToExecute.length() - 1) == '\r' || commandToExecute.charAt(commandToExecute.length() - 1) == '\n') {
                            commandToExecute = commandToExecute.replace('\n', '\r');
                        }
                        this.currentShellService.writeRealCMD(commandToExecute);
                        this.immediatelyRead = true;
                    }
                } catch (Exception e) {
                }
            }
        };
        Thread cmdWriterWorker = new Thread(cmdWriter);
        cmdWriterWorker.setName("cmdWriterWorker");
        this.cmdWorkList.add(cmdWriterWorker);
        this.workList.add(cmdWriterWorker);
        cmdWriterWorker.start();
        Runnable cmdReader = () -> {
            int blankCount = 0;
            int sleepCount = 0;
            while (true) {
                try {
                    JSONObject resultObj = this.currentShellService.readRealCMD();
                    String status = resultObj.getString("status");
                    String msg = resultObj.getString("msg");
                    if (status.equals("fail")) {
                        Platform.runLater(() -> {
                            this.statusLabel.setText(msg);
                        });
                        Thread.sleep(200L);
                    } else if (msg.length() < 1) {
                        Thread.sleep(20L);
                        blankCount++;
                        while (blankCount > 10 && sleepCount < 20 && !this.immediatelyRead) {
                            Thread.sleep(10 * new Random().nextInt(5));
                            sleepCount++;
                        }
                        sleepCount = 0;
                        if (this.immediatelyRead) {
                            blankCount = 0;
                            this.immediatelyRead = false;
                        }
                        if (blankCount > 15) {
                            while (sleepCount < 1000 && !this.immediatelyRead) {
                                Thread.sleep(10 * new Random().nextInt(5));
                                sleepCount++;
                            }
                            sleepCount = 0;
                            this.immediatelyRead = false;
                        }
                    } else {
                        blankCount = 0;
                        Platform.runLater(() -> {
                            write(msg);
                        });
                    }
                } catch (InterruptedException e) {
                } catch (Exception e2) {
                }
            }
        };
        Thread cmdReaderWorker = new Thread(cmdReader);
        cmdReaderWorker.setName("cmdReaderWorker");
        this.cmdWorkList.add(cmdReaderWorker);
        this.workList.add(cmdReaderWorker);
        cmdReaderWorker.start();
    }

    /**
     * 设置 setBtnIcon 相关数据或状态。
     *
     * @param type type 参数
     */
    private void setBtnIcon(String type) {
        try {
            ImageView icon = new ImageView();
            if (type.equals(AppConstants.ACTION_START)) {
                icon.setImage(new Image((InputStream) new ByteArrayInputStream(Utils.getResourceData("com/feishu/client/resource/start.png"))));
            } else if (type.equals("stop")) {
                icon.setImage(new Image((InputStream) new ByteArrayInputStream(Utils.getResourceData("com/feishu/client/resource/stop.png"))));
            }
            icon.setFitHeight(14.0d);
            icon.setPreserveRatio(true);
            this.realCmdBtn.setGraphic(icon);
        } catch (Exception e) {
        }
    }

    /**
     * 初始化 initRealCmdView 相关数据或状态。
     *
     */
    private void initRealCmdView() {
        String osInfo = this.basicInfoMap.get("osInfo");
        if (osInfo.indexOf("windows") >= 0 || osInfo.indexOf("winnt") >= 0) {
            this.shellPathText.setText("cmd.exe");
        } else {
            this.shellPathText.setText("/bin/bash");
        }
        setBtnIcon(AppConstants.ACTION_START);
        this.realCmdBtn.setOnAction(event -> {
            if (this.realCmdBtn.getText().equals("启动")) {
                this.statusLabel.setText("正在启动虚拟终端……");
                initCmdQueue();
                createRealCmd();
            } else {
                stopRealCmd();
                stopWorkers();
                destroyCmdQueue();
            }
        });
        WebEngine webEngine = this.mywebview.getEngine();
        this.mywebview.setContextMenuEnabled(false);
        createContextMenu(this.mywebview);
        webEngine.documentProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue == null) {
                return;
            }
            JSObject window = (JSObject) webEngine.executeScript("window");
            window.setMember("app", this.me);
        });
        this.mywebview.getEngine().load(getClass().getResource("/com/feishu/client/resource/x.htm").toExternalForm());
    }

    /**
     * 初始化 initCmdQueue 相关数据或状态。
     *
     */
    private void initCmdQueue() {
        this.commandQueue = new LinkedBlockingQueue<>();
    }

    /**
     * 处理 destroyCmdQueue 业务逻辑。
     *
     */
    private void destroyCmdQueue() {
        if (this.commandQueue != null) {
            this.commandQueue = null;
        }
    }

    /**
     * 处理 copyText 业务逻辑。
     *
     * @param text text 参数
     */
    public void copyText(String text) {
        Utils.setClipboardString(text);
    }

    /**
     * 处理 pasteText 业务逻辑。
     *
     */
    private void pasteText() {
        JSObject window = (JSObject) this.mywebview.getEngine().executeScript("window");
        JSObject terminal = (JSObject) window.getMember("term");
        terminal.call("paste", new Object[]{Utils.getClipboardString()});
    }

    /**
     * 写入 write 相关数据或状态。
     *
     * @param text text 参数
     */
    private void write(String text) {
        try {
            JSObject window = (JSObject) this.mywebview.getEngine().executeScript("window");
            JSObject terminal = (JSObject) window.getMember("term");
            String osInfo = this.basicInfoMap.get("osInfo");
            if (Utils.getOSType(osInfo) != Constants.OS_TYPE_WINDOWS) {
                text = text.replaceFirst("\r[^\n]", "\r\n");
            }
            terminal.call("write", new Object[]{text});
        } catch (Exception e) {
        }
    }

    /**
     * 删除 delete 相关数据或状态。
     *
     * @param text text 参数
     */
    private void delete(String text) {
        try {
            JSObject window = (JSObject) this.mywebview.getEngine().executeScript("window");
            JSObject terminal = (JSObject) window.getMember(AppConstants.LEGACY_TERMINAL_MEMBER);
            JSObject htermIO = (JSObject) terminal.getMember("io");
            htermIO.call("print", new Object[]{text});
        } catch (Exception e) {
        }
    }

    /**
     * 创建 createRealCmd 相关数据或状态。
     *
     */
    @FXML
    private void createRealCmd() {
        Runnable runner = () -> {
            try {
                final String bashPath = this.shellPathText.getText();
                new Thread() {
                    /**
                     * 运行 run 相关数据或状态。
                     *
                     */
                    @Override // java.lang.Thread, java.lang.Runnable
                    public void run() {
                        try {
                            RealCmdViewController.this.currentShellService.createRealCMD(bashPath);
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                }.start();
                Thread.sleep(2000L);
                this.running = Constants.REALCMD_RUNNING;
                JSONObject resultObj = this.currentShellService.readRealCMD();
                String status = resultObj.getString("status");
                String msg = resultObj.getString("msg");
                Platform.runLater(() -> {
                    if (status.equals("success")) {
                        this.statusLabel.setText("虚拟终端启动完成。");
                        initWorkers();
                        this.mywebview.requestFocus();
                        this.realCmdBtn.setText("停止");
                        setBtnIcon("stop");
                        this.running = Constants.REALCMD_RUNNING;
                        write(msg);
                        return;
                    }
                    this.statusLabel.setText("虚拟终端启动失败:" + msg);
                });
            } catch (Exception e) {
                e.printStackTrace();
                Platform.runLater(() -> {
                    this.statusLabel.setText("虚拟终端启动失败:" + e.getMessage());
                });
            }
        };
        Thread workerThread = new Thread(runner);
        this.workList.add(workerThread);
        workerThread.start();
    }

    /**
     * 停止 stopRealCmd 相关数据或状态。
     *
     */
    private void stopRealCmd() {
        this.statusLabel.setText("正在停止虚拟终端……");
        Runnable runner = () -> {
            try {
                JSONObject resultObj = this.currentShellService.stopRealCMD();
                String status = resultObj.getString("status");
                String msg = resultObj.getString("msg");
                Platform.runLater(() -> {
                    if (status.equals("success")) {
                        this.statusLabel.setText("虚拟终端已停止。");
                        this.realCmdBtn.setText("启动");
                        this.running = Constants.REALCMD_STOPPED;
                        setBtnIcon(AppConstants.ACTION_START);
                        return;
                    }
                    this.statusLabel.setText("虚拟终端启动失败:" + msg);
                });
            } catch (Exception e) {
                Platform.runLater(() -> {
                    this.statusLabel.setText("操作失败:" + e.getMessage());
                });
            }
        };
        Thread workerThread = new Thread(runner);
        this.workList.add(workerThread);
        workerThread.start();
    }

    /**
     * 创建 createContextMenu 相关数据或状态。
     *
     * @param webView webView 参数
     */
    private void createContextMenu(WebView webView) {
        ContextMenu contextMenu = new ContextMenu();
        MenuItem copyItem = new MenuItem("复制");
        copyItem.setOnAction(e -> {
            copyText(webView.getEngine().executeScript("window.term.getSelection()").toString());
        });
        MenuItem pastItem = new MenuItem("粘贴");
        pastItem.setOnAction(e2 -> {
            pasteText();
        });
        SeparatorMenuItem sep = new SeparatorMenuItem();
        MenuItem reload = new MenuItem("清屏");
        reload.setOnAction(e3 -> {
            webView.getEngine().reload();
        });
        contextMenu.getItems().addAll(copyItem, pastItem, sep, reload);
        webView.setOnMousePressed(e4 -> {
            if (e4.getButton() == MouseButton.SECONDARY) {
                contextMenu.show(webView, e4.getScreenX(), e4.getScreenY());
            } else {
                contextMenu.hide();
            }
        });
    }
}
