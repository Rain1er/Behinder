package com.feishu.client.ui.controller;

import com.unboundid.util.StaticUtils;
import java.io.BufferedInputStream;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipInputStream;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Accordion;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;
import javafx.stage.FileChooser;
import com.feishu.client.core.AppConstants;
import com.feishu.client.core.IShellService;
import com.feishu.client.dao.PluginDao;
import com.feishu.client.dao.ShellManager;
import com.feishu.client.entity.AlreadyExistException;
import com.feishu.client.entity.Host;
import com.feishu.client.entity.Plugin;
import com.feishu.client.entity.Service;
import com.feishu.client.service.PluginService;
import com.feishu.client.service.PluginTask;
import com.feishu.client.service.Task;
import com.feishu.client.service.callback.IPluginCallBack;
import com.feishu.client.utils.Utils;
import com.feishu.client.utils.ZipUtil;
import netscape.javascript.JSObject;
import org.json.JSONObject;

/**
 * 处理插件视图界面的交互逻辑。
 */
public class PluginViewController {
    private ShellManager shellManager;

    @FXML
    private WebView pluginWebView;

    @FXML
    private Hyperlink installLocalBtn;

    @FXML
    private Hyperlink installNetBtn;

    @FXML
    private Accordion pluginFlowPane;

    @FXML
    private GridPane pluginDetailGridPane;

    @FXML
    private Label pluginNameLabel;

    @FXML
    private Label pluginAuthorLabel;

    @FXML
    private Label pluginLinkLabel;

    @FXML
    private Label pluginCommentLabel;

    @FXML
    private ImageView qrcodeImageView;
    private JSONObject shellEntity;
    private JSONObject effectShellEntity;
    private Map<String, String> basicInfoMap;
    private IShellService currentShellService;
    private PluginService pluginService;
    private List<Thread> workList;
    private List<Task> taskList;
    private Label statusLabel;
    private String pluginBasePath;
    private String currentPluginName;
    private PluginDao pluginDao = new PluginDao();
    private String currentHost;
    private String currentPort;

    /**
     * 提供插件辅助能力。
     */
    public class PluginHelper {
        private JSObject pluginWindow;

        public PluginHelper() {
            this.pluginWindow = (JSObject) PluginViewController.this.pluginWebView.getEngine().executeScript("window");
        }

        /**
         * 上传 uploadFile 相关数据或状态。
         *
         * @param remotePath remotePath 参数
         * @param localPath localPath 参数
         * @return 处理后的结果数据
         */
        public JSONObject uploadFile(String remotePath, String localPath) {
            String fullLocalPath = PluginViewController.this.expandPluginPath(PluginViewController.this.currentPluginName, "file" + File.separator + localPath);
            JSONObject responseObj = null;
            try {
                byte[] content = Utils.getFileData(fullLocalPath);
                responseObj = PluginViewController.this.currentShellService.uploadFile(remotePath, content, true);
            } catch (Exception loadException) {
                loadException.printStackTrace();
            }
            return responseObj;
        }

        /**
         * 加载 loadJar 相关数据或状态。
         *
         * @param remotePath remotePath 参数
         * @return 处理后的结果数据
         */
        public JSONObject loadJar(String remotePath) {
            JSONObject responseObj = null;
            try {
                responseObj = PluginViewController.this.currentShellService.loadJar(remotePath);
            } catch (Exception e) {
                e.printStackTrace();
            }
            return responseObj;
        }

        /**
         * 获取 getCurrentDecryptClsBytes 相关数据或状态。
         *
         * @return 处理后的结果数据
         * @throws Exception 调用过程中发生业务处理异常时抛出
         */
        public String getCurrentDecryptClsBytes() throws Exception {
            return Base64.getEncoder().encodeToString(PluginViewController.this.currentShellService.getCryptor().getDecodeClsBytes());
        }

        /**
         * 发送 sendTask 相关数据或状态。
         *
         * @param paramStr paramStr 参数
         * @throws Exception 调用过程中发生业务处理异常时抛出
         */
        public void sendTask(String paramStr) throws Exception {
            String pluginName = PluginViewController.this.currentPluginName;
            PluginTask pluginTask = new PluginTask(pluginName, new JSONObject(paramStr));
            IPluginCallBack callBack = new IPluginCallBack() {
                /**
                 * 处理 onSuccess 业务逻辑。
                 *
                 * @param status status 参数
                 * @param message message 参数
                 */
                @Override // com.feishu.client.service.callback.IPluginCallBack
                public void onSuccess(String status, String message) {
                    Platform.runLater(() -> {
                        PluginViewController.this.statusLabel.setText(message);
                        PluginHelper.this.pluginWindow.call("onResult", new Object[]{Base64.getEncoder().encodeToString(URLEncoder.encode(message).getBytes())});
                    });
                }

                /**
                 * 处理 onFail 业务逻辑。
                 *
                 * @param message message 参数
                 */
                @Override // com.feishu.client.service.callback.IPluginCallBack
                public void onFail(String message) {
                    Platform.runLater(() -> {
                        PluginViewController.this.statusLabel.setText("插件运行失败:" + message);
                        PluginHelper.this.pluginWindow.call("onResult", new Object[]{Base64.getEncoder().encodeToString(URLEncoder.encode(message).getBytes())});
                    });
                }
            };
            PluginViewController.this.pluginService.sendTask(pluginName, paramStr, callBack);
            PluginViewController.this.taskList.add(pluginTask);
        }

        /**
         * 执行 execTask 相关数据或状态。
         *
         * @param paramStr paramStr 参数
         * @return 处理后的结果数据
         * @throws Exception 调用过程中发生业务处理异常时抛出
         */
        public String execTask(String paramStr) throws Exception {
            String pluginName = PluginViewController.this.currentPluginName;
            PluginViewController.this.statusLabel.setText("正在执行插件：" + pluginName + "...");
            JSONObject resObj = PluginViewController.this.pluginService.execTask(pluginName, paramStr);
            String status = resObj.getString("status");
            String msg = resObj.getString("msg");
            if (status.equals("success")) {
                PluginViewController.this.statusLabel.setText("插件执行成功。");
                JSONObject taskResultObj = Utils.DecodeJsonObj(new JSONObject(msg));
                return taskResultObj.getString("result");
            }
            PluginViewController.this.statusLabel.setText("插件运行失败:" + msg);
            return null;
        }

        /**
         * 检查 checkClassExist 相关数据或状态。
         *
         * @param className className 参数
         * @return 处理后的结果数据
         * @throws Exception 调用过程中发生业务处理异常时抛出
         */
        public boolean checkClassExist(String className) throws Exception {
            return PluginViewController.this.currentShellService.checkClassExist(className);
        }

        /**
         * 发送 sendHTTP 相关数据或状态。
         *
         * @param host host 参数
         * @param port port 参数
         * @param body body 参数
         * @throws Exception 调用过程中发生业务处理异常时抛出
         */
        public void sendHTTP(String host, String port, String body) throws Exception {
            PluginViewController.this.statusLabel.setText(String.format("正在发送请求至%s:%s...", host, port));
            IPluginCallBack callBack = new IPluginCallBack() {
                /**
                 * 处理 onSuccess 业务逻辑。
                 *
                 * @param status status 参数
                 * @param message message 参数
                 */
                @Override // com.feishu.client.service.callback.IPluginCallBack
                public void onSuccess(String status, String message) {
                    Platform.runLater(() -> {
                        PluginViewController.this.statusLabel.setText(message);
                        try {
                            PluginViewController.this.statusLabel.setText("请求已完成。");
                            PluginHelper.this.pluginWindow.call("onResult", new Object[]{message});
                        } catch (Exception e) {
                            PluginViewController.this.statusLabel.setText("结果刷新成功，但是插件解析结果失败，请检查插件:" + e.getMessage());
                        }
                    });
                }

                /**
                 * 处理 onFail 业务逻辑。
                 *
                 * @param message message 参数
                 */
                @Override // com.feishu.client.service.callback.IPluginCallBack
                public void onFail(String message) {
                    Platform.runLater(() -> {
                        PluginViewController.this.statusLabel.setText("插件运行失败:" + message);
                    });
                }
            };
            Thread runner = new Thread(() -> {
                try {
                    JSONObject resObj = PluginViewController.this.currentShellService.doProxy("TCP", host + ":" + port, Base64.getEncoder().encodeToString(body.replace(StaticUtils.EOL_LF, "\r\n").getBytes()));
                    String status = resObj.getString("status");
                    String msg = resObj.getString("msg");
                    if (status.equals("success")) {
                        callBack.onSuccess(status, msg);
                    } else {
                        callBack.onFail(msg);
                    }
                } catch (Exception e) {
                    Platform.runLater(() -> {
                        PluginViewController.this.statusLabel.setText("请求失败:" + e.getMessage());
                    });
                    e.printStackTrace();
                }
            });
            runner.start();
            PluginViewController.this.workList.add(runner);
        }

        /**
         * 发送 sendHTTPS 相关数据或状态。
         *
         * @param host host 参数
         * @param port port 参数
         * @param body body 参数
         * @throws Exception 调用过程中发生业务处理异常时抛出
         */
        public void sendHTTPS(String host, String port, String body) throws Exception {
            PluginViewController.this.statusLabel.setText(String.format("正在发送请求至%s:%s...", host, port));
            IPluginCallBack callBack = new IPluginCallBack() {
                /**
                 * 处理 onSuccess 业务逻辑。
                 *
                 * @param status status 参数
                 * @param message message 参数
                 */
                @Override // com.feishu.client.service.callback.IPluginCallBack
                public void onSuccess(String status, String message) {
                    Platform.runLater(() -> {
                        PluginViewController.this.statusLabel.setText(message);
                        try {
                            PluginViewController.this.statusLabel.setText("请求已完成。");
                            PluginHelper.this.pluginWindow.call("onResult", new Object[]{message});
                        } catch (Exception e) {
                            PluginViewController.this.statusLabel.setText("结果刷新成功，但是插件解析结果失败，请检查插件:" + e.getMessage());
                        }
                    });
                }

                /**
                 * 处理 onFail 业务逻辑。
                 *
                 * @param message message 参数
                 */
                @Override // com.feishu.client.service.callback.IPluginCallBack
                public void onFail(String message) {
                    Platform.runLater(() -> {
                        PluginViewController.this.statusLabel.setText("插件运行失败:" + message);
                    });
                }
            };
            Thread runner = new Thread(() -> {
                try {
                    JSONObject resObj = PluginViewController.this.currentShellService.doProxy("SSL", host + ":" + port, Base64.getEncoder().encodeToString(body.replace(StaticUtils.EOL_LF, "\r\n").getBytes()));
                    String status = resObj.getString("status");
                    String msg = resObj.getString("msg");
                    if (status.equals("success")) {
                        callBack.onSuccess(status, msg);
                    } else {
                        callBack.onFail(msg);
                    }
                } catch (Exception e) {
                    Platform.runLater(() -> {
                        PluginViewController.this.statusLabel.setText("请求失败:" + e.getMessage());
                    });
                    e.printStackTrace();
                }
            });
            runner.start();
            PluginViewController.this.workList.add(runner);
        }

        /**
         * 获取 getTaskResultSync 相关数据或状态。
         *
         * @return 处理后的结果数据
         * @throws Exception 调用过程中发生业务处理异常时抛出
         */
        public String getTaskResultSync() throws Exception {
            String pluginName = PluginViewController.this.currentPluginName;
            JSONObject responseObj = PluginViewController.this.pluginService.getTaskResultSync(pluginName);
            return responseObj.toString();
        }

        /**
         * 获取 getTaskResult 相关数据或状态。
         *
         */
        public void getTaskResult() {
            String pluginName = PluginViewController.this.currentPluginName;
            IPluginCallBack callBack = new IPluginCallBack() {
                /**
                 * 处理 onSuccess 业务逻辑。
                 *
                 * @param status status 参数
                 * @param message message 参数
                 */
                @Override // com.feishu.client.service.callback.IPluginCallBack
                public void onSuccess(String status, String message) {
                    JSONObject msgObj = new JSONObject(message);
                    try {
                        String pluginResult = new String(Base64.getDecoder().decode(msgObj.getString("result")), "UTF-8");
                        String pluginRunning = new String(Base64.getDecoder().decode(msgObj.getString("running")), "UTF-8");
                        Platform.runLater(() -> {
                            if (status.equals("success")) {
                                PluginViewController.this.statusLabel.setText("结果刷新成功");
                                try {
                                    PluginHelper.this.pluginWindow.call("onResult", new Object[]{status, pluginResult, pluginRunning});
                                    return;
                                } catch (Exception e) {
                                    PluginViewController.this.statusLabel.setText("结果刷新成功，但是插件解析结果失败，请检查插件:" + e.getMessage());
                                    return;
                                }
                            }
                            PluginViewController.this.statusLabel.setText("结果刷新失败");
                        });
                    } catch (UnsupportedEncodingException e) {
                        e.printStackTrace();
                    }
                }

                /**
                 * 处理 onFail 业务逻辑。
                 *
                 * @param message message 参数
                 */
                @Override // com.feishu.client.service.callback.IPluginCallBack
                public void onFail(String message) {
                    Platform.runLater(() -> {
                        PluginViewController.this.statusLabel.setText("插件运行失败:" + message);
                    });
                }
            };
            PluginViewController.this.pluginService.getTaskResult(pluginName, callBack);
        }
    }

    /**
     * 初始化 init 相关数据或状态。
     *
     * @param shellService shellService 参数
     * @param pluginService pluginService 参数
     * @param workList workList 参数
     * @param taskList taskList 参数
     * @param statusLabel statusLabel 参数
     * @param shellManager shellManager 参数
     * @param basicInfoMap basicInfoMap 参数
     */
    public void init(IShellService shellService, PluginService pluginService, List<Thread> workList, List<Task> taskList, Label statusLabel, ShellManager shellManager, Map<String, String> basicInfoMap) {
        this.currentShellService = shellService;
        this.basicInfoMap = basicInfoMap;
        this.pluginService = pluginService;
        this.shellEntity = shellService.getShellEntity();
        this.effectShellEntity = shellService.getEffectShellEntity();
        this.workList = workList;
        this.taskList = taskList;
        this.statusLabel = statusLabel;
        this.shellManager = shellManager;
        initPluginView();
    }

    /**
     * 初始化 initPluginView 相关数据或状态。
     *
     */
    private void initPluginView() {
        initPluginInstall();
        WebEngine webEngine = this.pluginWebView.getEngine();
        webEngine.documentProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue == null) {
                return;
            }
            JSObject win = (JSObject) webEngine.executeScript("window");
            win.setMember("PluginTools", new PluginHelper());
            if (this.currentHost != null && !this.currentHost.equals("")) {
                webEngine.executeScript(String.format("$('#host').val('%s');", this.currentHost));
                win.call("onSetHost", new Object[]{this.currentHost});
            }
            if (this.currentPort != null && !this.currentPort.equals("")) {
                webEngine.executeScript(String.format("$('#port').val('%s');", this.currentPort));
                win.call("onSetPort", new Object[]{this.currentPort});
            }
        });
        try {
            this.pluginBasePath = Utils.getSelfPath("UTF-8") + "/Plugins/";
            loadPlugins();
        } catch (Exception e) {
            e.printStackTrace();
        }
        this.pluginDetailGridPane.setOpacity(0.0d);
    }

    /**
     * 加载 loadPluginPage 相关数据或状态。
     *
     * @param plugin plugin 参数
     */
    private void loadPluginPage(Plugin plugin) {
        String entryFilePath = expandPluginPath(plugin.getName(), plugin.getEntryFile());
        this.pluginWebView.getEngine().load(new File(entryFilePath).toURI().toString());
        this.pluginDetailGridPane.setOpacity(1.0d);
        this.statusLabel.setText("插件加载完成。");
    }

    /**
     * 加载 loadPluginMetaInfo 相关数据或状态。
     *
     * @param plugin plugin 参数
     */
    private void loadPluginMetaInfo(Plugin plugin) {
        this.pluginNameLabel.setText(String.format(this.pluginNameLabel.getText(), plugin.getName(), plugin.getVersion()));
        this.pluginAuthorLabel.setText(String.format(this.pluginAuthorLabel.getText(), plugin.getAuthor()));
        this.pluginLinkLabel.setText(String.format(this.pluginLinkLabel.getText(), plugin.getLink()));
        this.pluginCommentLabel.setText(String.format(this.pluginCommentLabel.getText(), plugin.getComment()));
        try {
            String qrcodeFilePath = expandPluginPath(plugin.getName(), plugin.getQrcode());
            this.qrcodeImageView.setImage(new Image(new File(qrcodeFilePath).toURI().toString()));
        } catch (Exception e) {
            this.statusLabel.setText("插件开发者赞赏二维码加载失败");
            e.printStackTrace();
        }
    }

    /**
     * 加载 loadPlugins 相关数据或状态。
     *
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    private void loadPlugins() throws Exception {
        String scriptType = this.effectShellEntity.getString("type");
        List<Plugin> pluginList = this.pluginDao.findPluginByScriptType(scriptType);
        for (Plugin plugin : pluginList) {
            addPluginBox(plugin);
        }
    }

    /**
     * 加载 loadPluginFromHost 相关数据或状态。
     *
     * @param plugin plugin 参数
     * @param host host 参数
     */
    public void loadPluginFromHost(Plugin plugin, Host host) {
        this.currentHost = host.getIp();
        int type = plugin.getType();
        this.pluginFlowPane.getPanes().get(type).setExpanded(true);
        loadPlugin(plugin);
    }

    /**
     * 加载 loadPluginFromService 相关数据或状态。
     *
     * @param plugin plugin 参数
     * @param service service 参数
     */
    public void loadPluginFromService(Plugin plugin, Service service) {
        this.currentPort = service.getPort() + "";
        int type = plugin.getType();
        this.pluginFlowPane.getPanes().get(type).setExpanded(true);
        loadPlugin(plugin);
    }

    /**
     * 检查 checkPluginExist 相关数据或状态。
     *
     * @param pluginObj pluginObj 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    private boolean checkPluginExist(JSONObject pluginObj) throws Exception {
        String pluginName = pluginObj.getString("name");
        String scriptType = pluginObj.getString("scriptType");
        if (this.shellManager.findPluginByName(scriptType, pluginName) != null) {
            return true;
        }
        return false;
    }

    /**
     * 加载 loadPlugin 相关数据或状态。
     *
     * @param plugin plugin 参数
     */
    private void loadPlugin(Plugin plugin) {
        this.statusLabel.setText("正在加载插件……");
        loadPluginPage(plugin);
        loadPluginMetaInfo(plugin);
    }

    /**
     * 处理 expandPluginPath 业务逻辑。
     *
     * @param pluginName pluginName 参数
     * @param shortPath shortPath 参数
     * @return 处理后的结果数据
     */
    public String expandPluginPath(String pluginName, String shortPath) {
        this.currentPluginName = pluginName;
        String finalPath = "";
        try {
            String fullPath = String.format(this.pluginBasePath + "%s/%s", pluginName, shortPath);
            finalPath = new File(fullPath).getCanonicalFile().getAbsolutePath();
        } catch (Exception e) {
        }
        return finalPath;
    }

    /**
     * 新增 addPluginBox 相关数据或状态。
     *
     * @param plugin plugin 参数
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    private void addPluginBox(Plugin plugin) throws Exception {
        String pluginName = plugin.getName();
        String pluginCommnet = plugin.getComment();
        expandPluginPath(pluginName, plugin.getEntryFile());
        String iconFilePath = expandPluginPath(pluginName, plugin.getIcon());
        String iconFilePath2 = new File(iconFilePath).toURI().toString();
        int type = plugin.getType();
        FlowPane flowPane = (FlowPane) ((AnchorPane) this.pluginFlowPane.getPanes().get(type).getContent()).getChildren().get(0);
        flowPane.setHgap(20.0d);
        flowPane.setVgap(10.0d);
        VBox box = new VBox();
        ImageView pluginIcon = new ImageView(new Image(iconFilePath2));
        pluginIcon.setFitHeight(30.0d);
        pluginIcon.setPreserveRatio(true);
        Label pluginLabel = new Label(pluginName);
        box.getChildren().add(pluginIcon);
        box.getChildren().add(pluginLabel);
        box.setPadding(new Insets(5.0d));
        box.setAlignment(Pos.CENTER);
        box.setSpacing(10.0d);
        Tooltip tip = new Tooltip();
        tip.setText(pluginCommnet);
        Tooltip.install(box, tip);
        box.setOnMouseClicked(mouseEvent -> {
            try {
                if (pluginLabel.getText().indexOf("HTTP") >= 0) {
                    this.pluginWebView.getEngine().load("file://D:\\工作区\\workspace\\IdeaProjects\\Feishu\\Plugins\\HTTP助手\\index.htm");
                } else if (pluginLabel.getText().indexOf("SSH") >= 0) {
                    this.pluginWebView.getEngine().load("file://D:\\工作区\\workspace\\IdeaProjects\\Feishu\\Plugins\\SSH助手\\index.htm");
                } else if (pluginLabel.getText().indexOf("端口") >= 0) {
                    this.pluginWebView.getEngine().load("file://D:\\工作区\\workspace\\IdeaProjects\\Feishu\\Plugins\\端口扫描\\Scan.htm");
                }
                loadPlugin(plugin);
            } catch (Exception e) {
            }
        });
        box.hoverProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue.booleanValue()) {
                box.setStyle("-fx-background-color:green");
            } else {
                box.setStyle("-fx-background-color:transparent");
            }
        });
        flowPane.getChildren().add(box);
        this.pluginFlowPane.getPanes().get(type).setExpanded(true);
    }

    /**
     * 初始化 initPluginInstall 相关数据或状态。
     *
     */
    private void initPluginInstall() {
        this.installLocalBtn.setOnAction(event -> {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("请选择需要安装的插件包");
            fileChooser.getExtensionFilters().addAll(new FileChooser.ExtensionFilter("All ZIP Files", "*.zip"));
            File pluginFile = fileChooser.showOpenDialog(this.pluginFlowPane.getScene().getWindow());
            if (pluginFile == null) {
                return;
            }
            try {
                Plugin plugin = parsePluginZip(pluginFile.getAbsolutePath());
                try {
                    this.pluginDao.addEntity(plugin);
                    addPluginBox(plugin);
                    this.statusLabel.setText("插件安装成功。");
                } catch (AlreadyExistException e) {
                    Utils.showErrorMessage("错误", "安装失败，插件已存在");
                }
            } catch (Exception e2) {
                e2.printStackTrace();
                this.statusLabel.setText("插件安装失败:" + e2.getMessage());
            }
        });
        this.installNetBtn.setOnAction(event2 -> {
            this.pluginWebView.getEngine().load("https://www.rebeyond.net/Feishu/plugins.html");
        });
    }

    /**
     * 解析 parsePluginZip 相关数据或状态。
     *
     * @param zipFilePath zipFilePath 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    private Plugin parsePluginZip(String zipFilePath) throws Exception {
        String pluginRootPath = Utils.getSelfPath() + "/Plugins";
        String pluginName = "";
        ZipFile zf = new ZipFile(zipFilePath);
        InputStream in = new BufferedInputStream(new FileInputStream(zipFilePath));
        ZipInputStream zin = new ZipInputStream(in);
        while (true) {
            ZipEntry ze = zin.getNextEntry();
            if (ze != null) {
                if (ze.getName().equals("plugin.config")) {
                    BufferedReader br = new BufferedReader(new InputStreamReader(zf.getInputStream(ze)));
                    Properties pluginConfig = new Properties();
                    pluginConfig.load(br);
                    pluginName = pluginConfig.getProperty("name");
                    br.close();
                }
            } else {
                zin.closeEntry();
                String pluginPath = pluginRootPath + "/" + pluginName;
                ZipUtil.unZipFiles(zipFilePath, pluginPath);
                FileInputStream fis = new FileInputStream(pluginPath + "/plugin.config");
                Properties pluginConfig2 = new Properties();
                pluginConfig2.load(fis);
                Plugin plugin = new Plugin();
                plugin.setName(pluginName);
                plugin.setVersion(pluginConfig2.getProperty("version", "v1.0"));
                plugin.setEntryFile(pluginConfig2.getProperty("entry", "index.htm"));
                plugin.setIcon(pluginConfig2.getProperty("icon", "/Users/rebeyond/host.png"));
                plugin.setScriptType(pluginConfig2.getProperty("scriptType"));
                plugin.setType(Integer.parseInt(pluginConfig2.getProperty("type")));
                plugin.setAuthor(pluginConfig2.getProperty("author"));
                plugin.setLink(pluginConfig2.getProperty("link"));
                plugin.setQrcode(pluginConfig2.getProperty("qrcode"));
                plugin.setComment(pluginConfig2.getProperty(AppConstants.FIELD_COMMENT));
                return plugin;
            }
        }
    }
}
