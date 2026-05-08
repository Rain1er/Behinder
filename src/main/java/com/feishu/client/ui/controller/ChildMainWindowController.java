package com.feishu.client.ui.controller;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import javafx.application.Platform;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.GridPane;
import javafx.scene.paint.Color;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;
import com.feishu.client.core.AppConstants;
import com.feishu.client.core.Constants;
import com.feishu.client.core.ShellService;
import com.feishu.client.dao.ShellManager;
import com.feishu.client.service.PluginService;
import com.feishu.client.service.Task;
import com.feishu.client.utils.Utils;
import org.json.JSONObject;

/**
 * 处理子主窗口界面的交互逻辑。
 */
public class ChildMainWindowController {

    @FXML
    private GridPane bShellGuiGridPane;

    @FXML
    private TabPane mainTabPane;

    @FXML
    private WebView basicInfoView;

    @FXML
    private TextField urlText;

    @FXML
    private Label statusLabel;

    @FXML
    private Label connStatusLabel;

    @FXML
    private TextArea sourceCodeTextArea;

    @FXML
    private TextArea sourceResultArea;

    @FXML
    private Button runCodeBtn;

    @FXML
    private Tab realCmdTab;
    private JSONObject shellEntity;
    private ShellService currentShellService;
    private PluginService pluginService;
    private ShellManager shellManager;

    @FXML
    private AnchorPane pluginView;

    @FXML
    private PluginViewController pluginViewController;

    @FXML
    private FileManagerViewController fileManagerViewController;

    @FXML
    private ParallelViewController parallelViewController;

    @FXML
    private ReverseViewController reverseViewController;

    @FXML
    private DatabaseViewController databaseViewController;

    @FXML
    private CmdViewController cmdViewController;

    @FXML
    private RealCmdViewController realCmdViewController;

    @FXML
    private TunnelViewController tunnelViewController;

    @FXML
    private UserCodeViewController userCodeViewController;

    @FXML
    private MemoViewController memoViewController;
    private Map<String, String> basicInfoMap = new HashMap();
    private List<Thread> workList = new ArrayList();
    private List<Task> taskList = new ArrayList();

    /**
     * 初始化 initialize 相关数据或状态。
     *
     */
    public void initialize() {
        initControls();
    }

    public List<Thread> getWorkList() {
        return this.workList;
    }

    /**
     * 初始化 initControls 相关数据或状态。
     *
     */
    private void initControls() {
        this.urlText.textProperty().addListener((observable, oldValue, newValue) -> {
            try {
                this.statusLabel.setText("正在获取基本信息，请稍后……");
                this.connStatusLabel.setText("正在连接");
                WebEngine webengine = this.basicInfoView.getEngine();
                Runnable runner = () -> {
                    try {
                        doConnect();
                        int randStringLength = new SecureRandom().nextInt(3000);
                        String randString = Utils.getRandomString(randStringLength);
                        JSONObject basicInfoObj = new JSONObject(this.currentShellService.getBasicInfo(randString));
                        if (basicInfoObj.has("msg")) {
                            basicInfoObj = Utils.DecodeAndJson(basicInfoObj.getString("msg"));
                        }
                        final String basicInfoStr = new String(Base64.getDecoder().decode(basicInfoObj.getString("basicInfo")), "UTF-8");
                        String driveList = new String(Base64.getDecoder().decode(basicInfoObj.getString("driveList")), "UTF-8").replace(":\\", ":/");
                        String currentPath = new String(Base64.getDecoder().decode(basicInfoObj.getString("currentPath")), "UTF-8");
                        String osInfo = new String(Base64.getDecoder().decode(basicInfoObj.getString("osInfo")), "UTF-8").toLowerCase();
                        String arch = new String(Base64.getDecoder().decode(basicInfoObj.getString("arch")), "UTF-8").toLowerCase();
                        String localIp = new String(Base64.getDecoder().decode(basicInfoObj.optString("localIp", "")), "UTF-8").toLowerCase();
                        this.basicInfoMap.put("basicInfo", basicInfoStr);
                        this.basicInfoMap.put("driveList", driveList);
                        this.basicInfoMap.put("currentPath", Utils.formatPath(currentPath));
                        this.basicInfoMap.put("workPath", Utils.formatPath(currentPath));
                        this.basicInfoMap.put("osInfo", osInfo.replace("winnt", "windows"));
                        this.basicInfoMap.put("arch", arch);
                        this.basicInfoMap.put("localIp", localIp);
                        this.shellManager.updateOsInfo(this.shellEntity.getInt("id"), osInfo);
                        Platform.runLater(new Runnable() {
                            /**
                             * 运行 run 相关数据或状态。
                             *
                             */
                            @Override // java.lang.Runnable
                            public void run() {
                                webengine.loadContent(basicInfoStr);
                                try {
                                    ChildMainWindowController.this.cmdViewController.init(ChildMainWindowController.this.currentShellService, ChildMainWindowController.this.workList, ChildMainWindowController.this.statusLabel, ChildMainWindowController.this.basicInfoMap);
                                    ChildMainWindowController.this.realCmdViewController.init(ChildMainWindowController.this.currentShellService, ChildMainWindowController.this.workList, ChildMainWindowController.this.statusLabel, ChildMainWindowController.this.basicInfoMap);
                                    ChildMainWindowController.this.pluginViewController.init(ChildMainWindowController.this.currentShellService, ChildMainWindowController.this.pluginService, ChildMainWindowController.this.workList, ChildMainWindowController.this.taskList, ChildMainWindowController.this.statusLabel, ChildMainWindowController.this.shellManager, ChildMainWindowController.this.basicInfoMap);
                                    ChildMainWindowController.this.fileManagerViewController.init(ChildMainWindowController.this.currentShellService, ChildMainWindowController.this.workList, ChildMainWindowController.this.statusLabel, ChildMainWindowController.this.basicInfoMap);
                                    ChildMainWindowController.this.parallelViewController.init(ChildMainWindowController.this.currentShellService, ChildMainWindowController.this.pluginViewController, ChildMainWindowController.this.pluginService, ChildMainWindowController.this.workList, ChildMainWindowController.this.taskList, ChildMainWindowController.this.statusLabel, ChildMainWindowController.this.shellManager, ChildMainWindowController.this.basicInfoMap);
                                    ChildMainWindowController.this.reverseViewController.init(ChildMainWindowController.this.currentShellService, ChildMainWindowController.this.workList, ChildMainWindowController.this.statusLabel, ChildMainWindowController.this.basicInfoMap);
                                    ChildMainWindowController.this.databaseViewController.init(ChildMainWindowController.this.currentShellService, ChildMainWindowController.this.workList, ChildMainWindowController.this.statusLabel, ChildMainWindowController.this.shellManager);
                                    ChildMainWindowController.this.tunnelViewController.init(ChildMainWindowController.this.currentShellService, ChildMainWindowController.this.workList, ChildMainWindowController.this.statusLabel, ChildMainWindowController.this.basicInfoMap);
                                    ChildMainWindowController.this.userCodeViewController.init(ChildMainWindowController.this.currentShellService, ChildMainWindowController.this.workList, ChildMainWindowController.this.statusLabel);
                                    ChildMainWindowController.this.memoViewController.init(ChildMainWindowController.this.currentShellService, ChildMainWindowController.this.workList, ChildMainWindowController.this.statusLabel, ChildMainWindowController.this.shellManager);
                                } catch (Exception e) {
                                }
                                ChildMainWindowController.this.connStatusLabel.setText("已连接");
                                ChildMainWindowController.this.connStatusLabel.setTextFill(Color.BLUE);
                                ChildMainWindowController.this.statusLabel.setText("[OK]连接成功，基本信息获取完成。");
                            }
                        });
                        this.shellManager.setShellStatus(this.shellEntity.getInt("id"), Constants.SHELL_STATUS_ALIVE);
                        Runnable worker = new Runnable() {
                            /**
                             * 运行 run 相关数据或状态。
                             *
                             */
                            @Override // java.lang.Runnable
                            public void run() {
                                while (true) {
                                    try {
                                        Thread.sleep((new Random().nextInt(5) + 5) * 60 * AppConstants.MILLISECONDS_PER_SECOND);
                                        int randomStringLength = new SecureRandom().nextInt(3000);
                                        ChildMainWindowController.this.currentShellService.echo(Utils.getRandomString(randomStringLength));
                                    } catch (Exception e) {
                                        if (e instanceof InterruptedException) {
                                            return;
                                        }
                                        Platform.runLater(() -> {
                                            Utils.showErrorMessage("提示", "由于您长时间未操作，当前连接会话已超时，请重新打开该网站。");
                                        });
                                        return;
                                    }
                                }
                            }
                        };
                        Thread keepAliveWorker = new Thread(worker);
                        keepAliveWorker.start();
                        this.workList.add(keepAliveWorker);
                    } catch (Exception e) {
                        e.printStackTrace();
                        Platform.runLater(new Runnable() {
                            /**
                             * 运行 run 相关数据或状态。
                             *
                             */
                            @Override // java.lang.Runnable
                            public void run() {
                                ChildMainWindowController.this.connStatusLabel.setText("连接失败");
                                ChildMainWindowController.this.connStatusLabel.setTextFill(Color.RED);
                                ChildMainWindowController.this.statusLabel.setText("[ERROR]连接失败：" + e.getClass().getName() + ":" + e.getMessage());
                                try {
                                    ChildMainWindowController.this.shellManager.setShellStatus(ChildMainWindowController.this.shellEntity.getInt("id"), Constants.SHELL_STATUS_DEAD);
                                } catch (Exception e2) {
                                }
                            }
                        });
                    }
                };
                Thread workerThread = new Thread(runner);
                this.workList.add(workerThread);
                workerThread.start();
            } catch (Exception e) {
            }
        });
        this.mainTabPane.getSelectionModel().selectedItemProperty().addListener(new ChangeListener<Tab>() {
            /**
             * 处理 changed 业务逻辑。
             *
             * @param observable2 observable2 参数
             * @param oldTab oldTab 参数
             * @param newTab newTab 参数
             */
            @Override // javafx.beans.value.ChangeListener
            public void changed(ObservableValue<? extends Tab> observable2, Tab oldTab, Tab newTab) {
                String tabId = newTab.getId();
                switch (tabId) {
                }
            }
        });
    }

    /**
     * 处理 doConnect 业务逻辑。
     *
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    private void doConnect() throws Exception {
        this.currentShellService.doConnect();
    }

    /**
     * 初始化 initTabs 相关数据或状态。
     *
     */
    private void initTabs() {
        if (this.shellEntity.getString("type").equals("asp")) {
            for (Tab tab : this.mainTabPane.getTabs()) {
                if (tab.getId().equals("realCmdTab") || tab.getId().equals("tunnelTab") || tab.getId().equals("reverseTab")) {
                    tab.setDisable(true);
                }
            }
        }
    }
}
