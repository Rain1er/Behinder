package com.feishu.client.ui.controller;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import javafx.application.Platform;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Orientation;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.Separator;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;
import javafx.stage.Window;
import com.feishu.client.core.AppConstants;
import com.feishu.client.core.Constants;
import com.feishu.client.core.IShellService;
import com.feishu.client.core.ShellService;
import com.feishu.client.dao.ShellManager;
import com.feishu.client.entity.BShell;
import com.feishu.client.entity.DecryptException;
import com.feishu.client.service.OfflineService;
import com.feishu.client.service.PluginService;
import com.feishu.client.service.Task;
import com.feishu.client.utils.Utils;
import org.json.JSONObject;

/**
 * 处理主窗口界面的交互逻辑。
 */
public class MainWindowController {

    @FXML
    private GridPane mainGridPane;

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
    private Label versionLabel;

    @FXML
    private Label authorLabel;

    @FXML
    private TextArea sourceCodeTextArea;

    @FXML
    private TextArea sourceResultArea;

    @FXML
    private Button runCodeBtn;

    @FXML
    private Tab realCmdTab;
    private JSONObject shellEntity;
    private JSONObject effectShellEntity;
    private IShellService currentShellService;
    private PluginService pluginService;
    private ShellManager shellManager;
    private boolean offline;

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
    private UpdateInfoViewController updateInfoViewController;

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
        this.statusLabel.textProperty().addListener(new ChangeListener<String>() {
            /**
             * 处理 changed 业务逻辑。
             *
             * @param ov ov 参数
             * @param t t 参数
             * @param t1 t1 参数
             */
            @Override // javafx.beans.value.ChangeListener
            public void changed(ObservableValue<? extends String> ov, String t, String t1) {
                MainWindowController.this.statusLabel.setTooltip(new Tooltip(t1));
            }
        });
        int labelCount = ((GridPane) this.statusLabel.getParent()).getChildren().size();
        if (labelCount > 1) {
            Label taskCenterLabel = (Label) ((HBox) ((GridPane) this.statusLabel.getParent()).getChildren().get(1)).getChildren().get(0);
            taskCenterLabel.setOnMouseClicked(event -> {
                showTaskCenter();
            });
        }
        if (this.versionLabel != null) {
            this.versionLabel.setText(String.format(this.versionLabel.getText(), Constants.VERSION));
        }
        this.authorLabel.setText(Constants.AUTHOR);
        this.urlText.textProperty().addListener((observable, oldValue, newValue) -> {
            try {
                this.statusLabel.setText("正在获取基本信息，请稍后……");
                this.connStatusLabel.setText("正在连接");
                WebEngine webengine = this.basicInfoView.getEngine();
                webengine.setJavaScriptEnabled(false);
                Runnable runner = () -> {
                    JSONObject basicInfoObj;
                    try {
                        doConnect();
                        int randStringLength = new SecureRandom().nextInt(3000);
                        String randString = Utils.getRandomString(randStringLength);
                        try {
                            basicInfoObj = this.currentShellService.getBasicInfo(randString);
                        } catch (Exception e) {
                            this.currentShellService.setCompareMode(Constants.COMPARE_MODE_BYTES);
                            basicInfoObj = this.currentShellService.getBasicInfo(randString);
                        }
                        if (basicInfoObj.has("msg")) {
                            basicInfoObj = new JSONObject(basicInfoObj.getString("msg"));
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
                                    MainWindowController.this.cmdViewController.init(MainWindowController.this.currentShellService, MainWindowController.this.workList, MainWindowController.this.statusLabel, MainWindowController.this.basicInfoMap);
                                    MainWindowController.this.realCmdViewController.init(MainWindowController.this.currentShellService, MainWindowController.this.workList, MainWindowController.this.statusLabel, MainWindowController.this.basicInfoMap);
                                    MainWindowController.this.pluginViewController.init(MainWindowController.this.currentShellService, MainWindowController.this.pluginService, MainWindowController.this.workList, MainWindowController.this.taskList, MainWindowController.this.statusLabel, MainWindowController.this.shellManager, MainWindowController.this.basicInfoMap);
                                    MainWindowController.this.fileManagerViewController.init(MainWindowController.this.currentShellService, MainWindowController.this.workList, MainWindowController.this.statusLabel, MainWindowController.this.basicInfoMap);
                                    MainWindowController.this.parallelViewController.init(MainWindowController.this.currentShellService, MainWindowController.this.pluginViewController, MainWindowController.this.pluginService, MainWindowController.this.workList, MainWindowController.this.taskList, MainWindowController.this.statusLabel, MainWindowController.this.shellManager, MainWindowController.this.basicInfoMap);
                                    MainWindowController.this.reverseViewController.init(MainWindowController.this.currentShellService, MainWindowController.this.workList, MainWindowController.this.statusLabel, MainWindowController.this.basicInfoMap);
                                    MainWindowController.this.databaseViewController.init(MainWindowController.this.currentShellService, MainWindowController.this.workList, MainWindowController.this.statusLabel, MainWindowController.this.shellManager);
                                    MainWindowController.this.tunnelViewController.init(MainWindowController.this.currentShellService, MainWindowController.this.workList, MainWindowController.this.statusLabel, MainWindowController.this.basicInfoMap);
                                    MainWindowController.this.updateInfoViewController.init(MainWindowController.this.currentShellService, MainWindowController.this.workList, MainWindowController.this.statusLabel);
                                    MainWindowController.this.userCodeViewController.init(MainWindowController.this.currentShellService, MainWindowController.this.workList, MainWindowController.this.statusLabel);
                                    MainWindowController.this.memoViewController.init(MainWindowController.this.currentShellService, MainWindowController.this.workList, MainWindowController.this.statusLabel, MainWindowController.this.shellManager);
                                } catch (Exception e2) {
                                    e2.printStackTrace();
                                }
                                MainWindowController.this.connStatusLabel.setText("已连接");
                                MainWindowController.this.connStatusLabel.setTextFill(Color.BLUE);
                                MainWindowController.this.statusLabel.setText("[OK]连接成功，基本信息获取完成。");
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
                                        MainWindowController.this.currentShellService.echo(Utils.getRandomString(randomStringLength));
                                    } catch (Exception e2) {
                                        if (e2 instanceof InterruptedException) {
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
                    } catch (DecryptException decryptException) {
                        Platform.runLater(() -> {
                            this.connStatusLabel.setText("连接失败");
                            this.connStatusLabel.setTextFill(Color.RED);
                            this.statusLabel.setText(decryptException.getMessage());
                            Hyperlink detailLink = new Hyperlink("点击查看响应详情");
                            detailLink.setOnMouseClicked(event2 -> {
                                Utils.showErrorMessage("响应内容", decryptException.getResponseBody());
                            });
                            Separator separator = new Separator();
                            separator.setOrientation(Orientation.VERTICAL);
                            separator.setPrefHeight(20.0d);
                            HBox statusContainer = (HBox) ((GridPane) this.statusLabel.getParent()).getChildren().get(1);
                            statusContainer.getChildren().add(0, separator);
                            statusContainer.getChildren().add(0, detailLink);
                        });
                        try {
                            this.shellManager.setShellStatus(this.shellEntity.getInt("id"), Constants.SHELL_STATUS_DEAD);
                        } catch (Exception e2) {
                        }
                    } catch (Exception e3) {
                        e3.printStackTrace();
                        Platform.runLater(() -> {
                            this.connStatusLabel.setText("连接失败");
                            this.connStatusLabel.setTextFill(Color.RED);
                            this.statusLabel.setText("[ERROR]连接失败：" + e3.getClass().getName() + ":" + e3.getMessage());
                        });
                        try {
                            this.shellManager.setShellStatus(this.shellEntity.getInt("id"), Constants.SHELL_STATUS_DEAD);
                        } catch (Exception e4) {
                        }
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
     * 初始化 init 相关数据或状态。
     *
     * @param shellEntity shellEntity 参数
     * @param shellManager shellManager 参数
     * @param currentProxy currentProxy 参数
     * @param offline offline 参数
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public void init(JSONObject shellEntity, ShellManager shellManager, Map<String, Object> currentProxy, boolean offline) throws Exception {
        this.shellEntity = shellEntity;
        this.effectShellEntity = shellEntity;
        this.shellManager = shellManager;
        this.offline = offline;
        if (offline) {
            this.currentShellService = new OfflineService(shellEntity);
        } else {
            this.currentShellService = new ShellService(shellEntity);
        }
        this.pluginService = new PluginService(this.currentShellService, shellEntity, this.workList);
        this.currentShellService.setProxy(currentProxy);
        this.urlText.setText(shellEntity.getString("url"));
        initTabs();
    }

    /**
     * 初始化 init 相关数据或状态。
     *
     * @param shellEntity shellEntity 参数
     * @param bShell bShell 参数
     * @param shellManager shellManager 参数
     * @param currentProxy currentProxy 参数
     * @param childList childList 参数
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public void init(JSONObject shellEntity, BShell bShell, ShellManager shellManager, Map<String, Object> currentProxy, List<Map<String, Object>> childList) throws Exception {
        this.shellEntity = shellEntity;
        this.effectShellEntity = (JSONObject) ((Map) Utils.getLastOfList(childList)).get("childShellEntity");
        this.shellManager = shellManager;
        this.currentShellService = new ShellService(shellEntity, childList);
        this.pluginService = new PluginService(this.currentShellService, shellEntity, this.workList);
        this.currentShellService.setProxy(currentProxy);
        this.urlText.setText(this.effectShellEntity.getString("url"));
        initTabs();
    }

    /**
     * 初始化 initTabs 相关数据或状态。
     *
     */
    private void initTabs() {
        if (this.effectShellEntity.getString("type").equals("asp")) {
            for (Tab tab : this.mainTabPane.getTabs()) {
                if (tab.getId().equals("realCmdTab") || tab.getId().equals("tunnelTab") || tab.getId().equals("parallelViewTab") || tab.getId().equals("reverseTab")) {
                    tab.setDisable(true);
                }
            }
        } else if (this.effectShellEntity.getString("type").equals("native")) {
            for (Tab tab2 : this.mainTabPane.getTabs()) {
                if (tab2.getId().equals("tunnelTab") || tab2.getId().equals("reverseTab") || tab2.getId().equals("parallelViewTab") || tab2.getId().equals("pluginViewTab") || tab2.getId().equals("databaseTab") || tab2.getId().equals("sourceCodeTab")) {
                    tab2.setDisable(true);
                }
            }
        }
        if (this.offline) {
            for (Tab tab3 : this.mainTabPane.getTabs()) {
                if (tab3.getId().equals("realCmdTab") || tab3.getId().equals("tunnelTab") || tab3.getId().equals("reverseTab")) {
                    tab3.setDisable(true);
                }
            }
        }
    }

    /**
     * 处理 showTaskCenter 业务逻辑。
     *
     */
    private void showTaskCenter() {
        Alert inputDialog = Utils.getAlert(Alert.AlertType.NONE);
        inputDialog.setTitle("运行中的任务");
        inputDialog.setWidth(800.0d);
        inputDialog.setResizable(true);
        Window window = inputDialog.getDialogPane().getScene().getWindow();
        window.setOnCloseRequest(e -> {
            window.hide();
        });
        VBox taskBox = new VBox();
        taskBox.setPrefWidth(600.0d);
        taskBox.setFillWidth(true);
        taskBox.setSpacing(10.0d);
        for (Task task : this.taskList) {
            if (task.getProgress() < 1.0d) {
                VBox taskContainer = new VBox();
                taskContainer.setSpacing(10.0d);
                HBox taskItem = new HBox();
                taskItem.setSpacing(20.0d);
                Label taskName = new Label("任务名称：" + task.getName());
                StackPane progressPane = new StackPane();
                ProgressBar taskProgress = new ProgressBar(task.getProgress());
                taskProgress.setPrefWidth(300.0d);
                Label taskPercent = new Label((((int) task.getProgress()) * 100) + FXMLLoader.RESOURCE_KEY_PREFIX);
                taskPercent.textProperty().bind(new SimpleIntegerProperty(((int) task.getProgress()) * 100).asString());
                progressPane.getChildren().addAll(taskProgress, taskPercent);
                Label taskStatus = new Label("");
                taskStatus.setTextFill(Color.RED);
                Label taskDetail = new Label("任务参数：" + task.getParamObj().toString());
                taskDetail.setGraphic(new Label("?"));
                taskStatus.setOnMouseClicked(event -> {
                    Optional<ButtonType> buttonType = Utils.showConfirmMessage("提示", "是否确认终止该任务");
                    if (buttonType.isPresent() && buttonType.get() == ButtonType.OK) {
                        try {
                            JSONObject stopResonse = this.pluginService.stopTask(task.getName());
                            if (stopResonse.getString("status").equals("success")) {
                                VBox currentTaskBox = (VBox) ((Label) event.getSource()).getParent().getParent();
                                this.taskList.remove(task);
                                taskBox.getChildren().remove(currentTaskBox);
                            }
                        } catch (Exception e2) {
                            e2.printStackTrace();
                        }
                    }
                });
                taskItem.getChildren().addAll(taskName, progressPane, taskStatus);
                Separator separator = new Separator();
                taskContainer.getChildren().addAll(taskItem, taskDetail, separator);
                taskBox.getChildren().add(taskContainer);
            }
        }
        inputDialog.getDialogPane().setContent(taskBox);
        inputDialog.showAndWait();
    }
}
