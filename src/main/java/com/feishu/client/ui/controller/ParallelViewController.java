package com.feishu.client.ui.controller;

import com.unboundid.util.StaticUtils;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.Set;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Label;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuItem;
import javafx.scene.control.OverrunStyle;
import javafx.scene.control.RadioButton;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.SeparatorMenuItem;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.control.ToggleGroup;
import javafx.scene.control.Tooltip;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Window;
import javafx.util.converter.NumberStringConverter;
import com.feishu.client.core.AppConstants;
import com.feishu.client.core.IShellService;
import com.feishu.client.core.ShellService;
import com.feishu.client.dao.BShellDao;
import com.feishu.client.dao.HostDao;
import com.feishu.client.dao.PluginDao;
import com.feishu.client.dao.ServiceDao;
import com.feishu.client.dao.ShellManager;
import com.feishu.client.dao.TunnelDao;
import com.feishu.client.entity.AlreadyExistException;
import com.feishu.client.entity.BShell;
import com.feishu.client.entity.Host;
import com.feishu.client.entity.Plugin;
import com.feishu.client.entity.Service;
import com.feishu.client.entity.Tunnel;
import com.feishu.client.service.ConsoleService;
import com.feishu.client.service.PluginService;
import com.feishu.client.service.PluginTask;
import com.feishu.client.service.Task;
import com.feishu.client.service.TunnelService;
import com.feishu.client.service.callback.IPluginCallBack;
import com.feishu.client.service.callback.ITunnelCallBack;
import com.feishu.client.utils.Utils;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * 处理并行视图界面的交互逻辑。
 */
public class ParallelViewController {

    @FXML
    private FlowPane hostFlowPane;

    @FXML
    private FlowPane serviceFlowPane;

    @FXML
    private MenuItem addHostBtn;

    @FXML
    private MenuItem doScanBtn;

    @FXML
    private MenuItem fastServiceScanBtn;

    @FXML
    private MenuItem custServiceScanBtn;

    @FXML
    private RadioButton hostViewRadio;

    @FXML
    private RadioButton serviceViewRadio;

    @FXML
    private GridPane hostDetailGridPane;

    @FXML
    private GridPane hostListGridPane;

    @FXML
    private GridPane serviceListGridPane;

    @FXML
    private GridPane childMainWindow;

    @FXML
    private GridPane bShellConsoleGridPane;

    @FXML
    private FlowPane serviceDetailFlowPane;

    @FXML
    private FlowPane tunnelFlowPane;

    @FXML
    private FlowPane bShellFlowPane;

    @FXML
    private ScrollPane hostFlowScrollPane;

    @FXML
    private ScrollPane bShellScrollPane;

    @FXML
    private ScrollPane serviceDetailScrollPane;

    @FXML
    private Button returnListBtn;

    @FXML
    private TextField filterTxt;

    @FXML
    private StackPane bShellStackPane;

    @FXML
    private TextArea bShellConsoleTextArea;

    @FXML
    private TableColumn idCol;

    @FXML
    public MainWindowController childMainWindowController;
    private IShellService currentShellService;
    private IShellService currentConsoleShellService;
    private PluginService pluginService;
    private TunnelService tunnelService;
    private ConsoleService consoleService;
    private ShellManager shellManager;
    private JSONObject shellEntity;
    private List<Thread> workList;
    private List<Task> taskList;
    private Map<String, String> basicInfoMap;
    private Label statusLabel;
    private ContextMenu mainContextMenu;
    private ContextMenu hostContextMenu;
    private ContextMenu serviceContextMenu;
    private ContextMenu bShellContextMenu;
    private ContextMenu tunnelItemContextMenu;
    private ContextMenu tunnelViewContextMenu;
    private PluginViewController pluginViewController;
    private int shellID;
    private HostDao hostDao = new HostDao();
    private ServiceDao serviceDao = new ServiceDao();
    private TunnelDao tunnelDao = new TunnelDao();
    private BShellDao bShellDao = new BShellDao();
    private PluginDao pluginDao = new PluginDao();
    private String defautThreadSize = "500";
    private String probeFilePath = "/tmp/probes.ser";
    private boolean waitReverse;
    private String listenPort;

    /**
     * 初始化 init 相关数据或状态。
     *
     * @param shellService shellService 参数
     * @param pluginViewController pluginViewController 参数
     * @param pluginService pluginService 参数
     * @param workList workList 参数
     * @param taskList taskList 参数
     * @param statusLabel statusLabel 参数
     * @param shellManager shellManager 参数
     * @param basicInfoMap basicInfoMap 参数
     */
    public void init(IShellService shellService, PluginViewController pluginViewController, PluginService pluginService, List<Thread> workList, List<Task> taskList, Label statusLabel, ShellManager shellManager, Map<String, String> basicInfoMap) {
        this.currentShellService = shellService;
        this.pluginViewController = pluginViewController;
        this.pluginService = pluginService;
        this.shellEntity = shellService.getShellEntity();
        this.shellID = this.shellEntity.getInt("id");
        this.shellManager = shellManager;
        this.workList = workList;
        this.taskList = taskList;
        this.basicInfoMap = basicInfoMap;
        this.statusLabel = statusLabel;
        this.tunnelService = new TunnelService(this.currentShellService, this.workList, prepareCallBack());
        this.consoleService = new ConsoleService(this.currentShellService, this.shellEntity, this.workList);
        try {
            initParaView();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 处理 prepareCallBack 业务逻辑。
     *
     * @return 处理后的结果数据
     */
    private ITunnelCallBack prepareCallBack() {
        ITunnelCallBack callBack = new ITunnelCallBack() {
            /**
             * 处理 onInfo 业务逻辑。
             *
             * @param message message 参数
             */
            @Override // com.feishu.client.service.callback.ITunnelCallBack
            public void onInfo(String message) {
                Platform.runLater(() -> {
                    ParallelViewController.this.statusLabel.setText(message);
                });
            }

            /**
             * 处理 onError 业务逻辑。
             *
             * @param message message 参数
             */
            @Override // com.feishu.client.service.callback.ITunnelCallBack
            public void onError(String message) {
                Platform.runLater(() -> {
                    ParallelViewController.this.statusLabel.setText(message);
                });
            }
        };
        return callBack;
    }

    /**
     * 处理 switchAssetPane 业务逻辑。
     *
     * @param show show 参数
     */
    private void switchAssetPane(String show) {
        if (show.equals(AppConstants.ACTION_LIST)) {
            this.hostListGridPane.setOpacity(1.0d);
            this.hostDetailGridPane.setOpacity(0.0d);
            this.hostListGridPane.toFront();
        } else if (show.equals("detail")) {
            this.hostListGridPane.setOpacity(0.0d);
            this.hostDetailGridPane.setOpacity(1.0d);
            this.hostDetailGridPane.toFront();
        }
    }

    /**
     * 处理 switchHostPane 业务逻辑。
     *
     * @param show show 参数
     */
    private void switchHostPane(String show) {
        if (show.equals("host")) {
            this.hostFlowScrollPane.setOpacity(1.0d);
            this.serviceListGridPane.setOpacity(0.0d);
            this.hostFlowScrollPane.toFront();
        } else if (show.equals(AppConstants.FIELD_SERVICE)) {
            this.hostFlowScrollPane.setOpacity(0.0d);
            this.serviceListGridPane.setOpacity(1.0d);
            this.serviceListGridPane.toFront();
        }
    }

    /**
     * 处理 switchBShellPane 业务逻辑。
     *
     * @param show show 参数
     */
    private void switchBShellPane(String show) {
        if (show.equals("console")) {
            this.childMainWindow.setOpacity(0.0d);
            this.bShellConsoleGridPane.setOpacity(1.0d);
            this.bShellConsoleGridPane.toFront();
        } else if (show.equals("gui")) {
            this.bShellConsoleGridPane.setOpacity(0.0d);
            this.childMainWindow.setOpacity(1.0d);
            this.childMainWindow.toFront();
        }
    }

    /**
     * 处理 refreshScanResult 业务逻辑。
     *
     */
    private void refreshScanResult() {
    }

    /**
     * 新增 addHosts 相关数据或状态。
     *
     * @param ips ips 参数
     */
    private void addHosts(String[] ips) {
    }

    /**
     * 初始化 initProbeFilePath 相关数据或状态。
     *
     */
    private void initProbeFilePath() {
        String osInfo = this.basicInfoMap.get("osInfo");
        if (Utils.getOSType(osInfo) == com.feishu.client.core.Constants.OS_TYPE_WINDOWS) {
            this.probeFilePath = "c:/windows/temp/" + Utils.getRandomString(5);
        } else {
            this.probeFilePath = "/tmp/" + Utils.getRandomString(5);
        }
    }

    /**
     * 处理 clearHosts 业务逻辑。
     *
     */
    private void clearHosts() {
        this.hostFlowPane.getChildren().clear();
        try {
            this.hostDao.deleteHostByShellId(this.shellID);
        } catch (Exception exception) {
            exception.printStackTrace();
        }
    }

    /**
     * 处理 clearServices 业务逻辑。
     *
     */
    private void clearServices() {
        this.serviceFlowPane.getChildren().clear();
        try {
            this.serviceDao.deleteServiceByShellId(this.shellID);
        } catch (Exception exception) {
            exception.printStackTrace();
        }
    }

    /**
     * 删除 deleteTunnelBox 相关数据或状态。
     *
     * @param tunnel tunnel 参数
     */
    private void deleteTunnelBox(Tunnel tunnel) {
        for (Node box : this.tunnelFlowPane.getChildren()) {
            if (box.getUserData() == tunnel) {
                this.tunnelFlowPane.getChildren().remove(box);
                return;
            }
        }
    }

    /**
     * 关闭 closeTunnel 相关数据或状态。
     *
     * @param tunnel tunnel 参数
     */
    private void closeTunnel(Tunnel tunnel) {
        String targetIp = tunnel.getTargetIp();
        String targetPort = tunnel.getTargetPort();
        tunnel.getRemoteIp();
        String remotePort = tunnel.getRemotePort();
        tunnel.setStatus(com.feishu.client.core.Constants.TUNNEL_STATUS_DEAD);
        try {
            this.tunnelDao.updateStatus(this.shellID, tunnel);
            this.tunnelService.stoplocalPortMap(remotePort, targetIp, targetPort);
            this.statusLabel.setText("隧道已关闭。");
            updateTunnelBox(tunnel);
        } catch (Exception exception) {
            exception.printStackTrace();
        }
    }

    /**
     * 打开 openTunnel 相关数据或状态。
     *
     * @param tunnel tunnel 参数
     */
    private void openTunnel(Tunnel tunnel) {
        String targetIp = tunnel.getTargetIp();
        String targetPort = tunnel.getTargetPort();
        String remoteIp = tunnel.getRemoteIp();
        String remotePort = tunnel.getRemotePort();
        try {
            tunnel.setStatus(com.feishu.client.core.Constants.TUNNEL_STATUS_ALIVE);
            this.tunnelDao.updateStatus(this.shellID, tunnel);
            int type = tunnel.getType();
            if (type == com.feishu.client.core.Constants.TUNNEL_TYPE_PORTMAP_LOCAL) {
                this.tunnelService.createLocalPortMap(remoteIp, remotePort, targetIp, targetPort);
            } else if (type == com.feishu.client.core.Constants.TUNNEL_TYPE_PORTMAP_REMOTE) {
                this.tunnelService.createRemotePortMap(remoteIp, remotePort, targetIp, targetPort);
            }
            updateTunnelBox(tunnel);
        } catch (Exception exception) {
            exception.printStackTrace();
        }
    }

    /**
     * 删除 deleteTunnel 相关数据或状态。
     *
     * @param tunnel tunnel 参数
     */
    private void deleteTunnel(Tunnel tunnel) {
        try {
            String targetIp = tunnel.getTargetIp();
            String targetPort = tunnel.getTargetPort();
            String remotePort = tunnel.getRemotePort();
            this.tunnelService.stoplocalPortMap(remotePort, targetIp, targetPort);
            this.tunnelDao.delete(this.shellID, tunnel);
            deleteTunnelBox(tunnel);
            this.statusLabel.setText("隧道已删除。");
        } catch (Exception exception) {
            exception.printStackTrace();
        }
    }

    /**
     * 初始化 initTunnelContextMenu 相关数据或状态。
     *
     */
    private void initTunnelContextMenu() {
        ContextMenu cm = new ContextMenu();
        MenuItem toggleBtn = new MenuItem("关闭隧道");
        toggleBtn.setOnAction(event -> {
            Tunnel tunnel = (Tunnel) cm.getUserData();
            tunnel.getTargetIp();
            tunnel.getTargetPort();
            tunnel.getRemoteIp();
            tunnel.getRemotePort();
            String action = toggleBtn.getUserData().toString();
            if (action.equals("close")) {
                closeTunnel(tunnel);
            } else if (action.equals("open")) {
                openTunnel(tunnel);
            }
        });
        MenuItem delBtn = new MenuItem("删除隧道");
        delBtn.setOnAction(event2 -> {
            Tunnel tunnel = (Tunnel) cm.getUserData();
            deleteTunnel(tunnel);
        });
        MenuItem cloneBtn = new MenuItem("克隆隧道……");
        cloneBtn.setOnAction(event3 -> {
            Tunnel tunnel = (Tunnel) cm.getUserData();
            String remotePort = Utils.showInputBox("输入", "请输入需要映射到的新端口号", "端口：", "");
            if (remotePort == null || remotePort.equals("")) {
                return;
            }
            String targetIp = tunnel.getTargetIp();
            String targetPort = tunnel.getTargetPort();
            String remoteIp = tunnel.getRemoteIp();
            int type = tunnel.getType();
            if (type == com.feishu.client.core.Constants.TUNNEL_TYPE_PORTMAP_LOCAL) {
                this.tunnelService.createLocalPortMap(remoteIp, remotePort, targetIp, targetPort);
            } else if (type == com.feishu.client.core.Constants.TUNNEL_TYPE_PORTMAP_REMOTE) {
                this.tunnelService.createRemotePortMap(remoteIp, remotePort, targetIp, targetPort);
            }
            Tunnel newTunnel = new Tunnel();
            newTunnel.setShellId(this.shellID);
            newTunnel.setStatus(com.feishu.client.core.Constants.TUNNEL_STATUS_ALIVE);
            newTunnel.setTargetIp(targetIp);
            newTunnel.setTargetPort(targetPort);
            newTunnel.setRemoteIp(remoteIp);
            newTunnel.setRemotePort(remotePort);
            newTunnel.setType(tunnel.getType());
            try {
                addTunnel(newTunnel);
                this.statusLabel.setText("隧道克隆成功。");
            } catch (Exception exception) {
                exception.printStackTrace();
            }
        });
        MenuItem reOpenBtn = new MenuItem("换端口重建……");
        reOpenBtn.setOnAction(event4 -> {
            Tunnel tunnel = (Tunnel) cm.getUserData();
            String remotePort = Utils.showInputBox("输入", "请输入需要映射到的新端口号", "端口：", "");
            if (remotePort == null || remotePort.equals("")) {
                return;
            }
            try {
                String targetIp = tunnel.getTargetIp();
                String targetPort = tunnel.getTargetPort();
                String remoteIp = tunnel.getRemoteIp();
                String oldRemotePort = tunnel.getRemotePort();
                this.tunnelService.stoplocalPortMap(oldRemotePort, targetIp, targetPort);
                Tunnel tunnel2 = this.tunnelDao.findTunnelByShellIdAndTunnel(this.shellID, tunnel);
                this.tunnelDao.updateRemotePort(tunnel2.getId(), remotePort);
                tunnel2.setRemotePort(remotePort);
                int type = tunnel2.getType();
                if (type == com.feishu.client.core.Constants.TUNNEL_TYPE_PORTMAP_LOCAL) {
                    this.tunnelService.createLocalPortMap(remoteIp, remotePort, targetIp, targetPort);
                } else if (type == com.feishu.client.core.Constants.TUNNEL_TYPE_PORTMAP_REMOTE) {
                    this.tunnelService.createRemotePortMap(remoteIp, remotePort, targetIp, targetPort);
                }
                updateTunnelBox(tunnel2);
            } catch (Exception exception) {
                exception.printStackTrace();
            }
        });
        cm.getItems().addAll(toggleBtn, delBtn, cloneBtn, reOpenBtn);
        this.tunnelItemContextMenu = cm;
        this.tunnelViewContextMenu = new ContextMenu();
        MenuItem refreshBtn = new MenuItem("刷新");
        refreshBtn.setOnAction(event5 -> {
            this.tunnelFlowPane.getChildren().clear();
            refreshTunnelFlowView();
        });
        MenuItem closeAllBtn = new MenuItem("全部关闭");
        closeAllBtn.setOnAction(event6 -> {
            for (Node tunnelBox : this.tunnelFlowPane.getChildren()) {
                Tunnel tunnel = (Tunnel) tunnelBox.getUserData();
                closeTunnel(tunnel);
            }
        });
        MenuItem openAllBtn = new MenuItem("全部打开");
        openAllBtn.setOnAction(event7 -> {
            for (Node tunnelBox : this.tunnelFlowPane.getChildren()) {
                Tunnel tunnel = (Tunnel) tunnelBox.getUserData();
                openTunnel(tunnel);
            }
        });
        MenuItem clearBtn = new MenuItem("清空隧道");
        clearBtn.setOnAction(event8 -> {
            Optional<ButtonType> buttonType = Utils.showConfirmMessage("提示", "确认清空所有隧道？");
            if (buttonType.get() != ButtonType.OK) {
                return;
            }
            try {
                this.tunnelDao.deleteByShellId(this.shellID);
                this.tunnelFlowPane.getChildren().clear();
                this.statusLabel.setText("隧道已清空。");
            } catch (Exception e) {
                this.statusLabel.setText("隧道清空失败");
            }
        });
        this.tunnelViewContextMenu.getItems().addAll(refreshBtn, closeAllBtn, openAllBtn, clearBtn);
        this.tunnelFlowPane.setOnContextMenuRequested(event9 -> {
            this.tunnelViewContextMenu.show(this.tunnelFlowPane.getScene().getWindow(), event9.getScreenX(), event9.getScreenY());
        });
    }

    /**
     * 处理 refreshAllHosts 业务逻辑。
     *
     * @param ips ips 参数
     */
    private void refreshAllHosts(String ips) {
        scanAliveHosts(ips, true);
    }

    /**
     * 扫描 scanAliveHosts 相关数据或状态。
     *
     * @param ips ips 参数
     * @param needClear needClear 参数
     */
    private void scanAliveHosts(String ips, boolean needClear) {
        if (needClear) {
            clearServices();
            clearHosts();
        }
        JSONObject paramObj = new JSONObject();
        paramObj.put("ipList", ips);
        paramObj.put("threadSize", "20");
        final Task scanAliveHostTask = new PluginTask("主机扫描", paramObj);
        IPluginCallBack callBack = new IPluginCallBack() {
            @Override // com.feishu.client.service.callback.IPluginCallBack
            /*
                Code decompiled incorrectly, please refer to instructions dump.
                To view partially-correct code enable 'Show inconsistent code' option in preferences
            */
            /**
             * 处理 onSuccess 业务逻辑。
             *
             * @param r4 r4 参数
             * @param r5 r5 参数
             */
            public void onSuccess(java.lang.String r4, java.lang.String r5) {
                /*
                    Method dump skipped, instruction units count: 230
                    To view this dump change 'Code comments level' option to 'DEBUG'
                */
                throw new UnsupportedOperationException("Method not decompiled: com.feishu.client.ui.controller.ParallelViewController.AnonymousClass2.onSuccess(java.lang.String, java.lang.String):void");
            }

            /**
             * 处理 onFail 业务逻辑。
             *
             * @param message message 参数
             */
            @Override // com.feishu.client.service.callback.IPluginCallBack
            public void onFail(String message) {
                Platform.runLater(() -> {
                    ParallelViewController.this.statusLabel.setText("fail");
                });
            }
        };
        try {
            this.pluginService.sendTask("CheckAlive", paramObj.toString(), callBack);
            this.statusLabel.setText("正在扫描存活主机……");
            this.taskList.add(scanAliveHostTask);
        } catch (Exception exception) {
            exception.printStackTrace();
        }
    }

    /**
     * 扫描 scanService 相关数据或状态。
     *
     * @param hostList hostList 参数
     * @param portList portList 参数
     * @param threadSize threadSize 参数
     */
    public void scanService(final String hostList, final String portList, final String threadSize) {
        final JSONObject paramObj = new JSONObject();
        paramObj.put("hostList", hostList);
        paramObj.put("portList", portList);
        paramObj.put("probeFilePath", this.probeFilePath);
        paramObj.put("threadSize", threadSize);
        final Task serviceScanTask = new PluginTask("ServiceScan", paramObj);
        final IPluginCallBack callBack = new IPluginCallBack() {
            @Override // com.feishu.client.service.callback.IPluginCallBack
            /*
                Code decompiled incorrectly, please refer to instructions dump.
                To view partially-correct code enable 'Show inconsistent code' option in preferences
            */
            /**
             * 处理 onSuccess 业务逻辑。
             *
             * @param r8 r8 参数
             * @param r9 r9 参数
             */
            public void onSuccess(java.lang.String r8, java.lang.String r9) {
                /*
                    Method dump skipped, instruction units count: 386
                    To view this dump change 'Code comments level' option to 'DEBUG'
                */
                throw new UnsupportedOperationException("Method not decompiled: com.feishu.client.ui.controller.ParallelViewController.AnonymousClass3.onSuccess(java.lang.String, java.lang.String):void");
            }

            /**
             * 处理 onFail 业务逻辑。
             *
             * @param message message 参数
             */
            @Override // com.feishu.client.service.callback.IPluginCallBack
            public void onFail(String message) {
                Platform.runLater(() -> {
                    ParallelViewController.this.statusLabel.setText(message);
                });
            }
        };
        this.statusLabel.setText("正在准备服务识别指纹……");
        Runnable runner = new Runnable() {
            /**
             * 运行 run 相关数据或状态。
             *
             */
            @Override // java.lang.Runnable
            public void run() {
                try {
                    JSONObject checkExistObj = ParallelViewController.this.currentShellService.checkFileExist(ParallelViewController.this.probeFilePath);
                    if (!checkExistObj.getString("status").equals("success")) {
                        if (ParallelViewController.this.shellEntity.getString("type").equals("jsp")) {
                            ParallelViewController.this.currentShellService.uploadFile(ParallelViewController.this.probeFilePath, Utils.getResourceData("com/feishu/client/resource/probes.ser"), true);
                        } else {
                            ParallelViewController.this.currentShellService.uploadFile(ParallelViewController.this.probeFilePath, Utils.getResourceData("com/feishu/client/resource/probes.json"), true);
                        }
                    }
                    if (ParallelViewController.this.shellEntity.getString("type").equals("aspx") && !ParallelViewController.this.currentShellService.checkClassExist("Newtonsoft.Json")) {
                        String targetDllPath = "c:/windows/temp/" + Utils.getRandomString(5);
                        ParallelViewController.this.currentShellService.uploadFile(targetDllPath, Utils.getResourceData("com/feishu/client/resource/driver/Newtonsoft.Json.dll"), false);
                        Thread.sleep(2000L);
                        ParallelViewController.this.currentShellService.loadJar(targetDllPath);
                    }
                    ParallelViewController.this.pluginService.sendTask("ServiceScan", paramObj.toString(), callBack);
                    ParallelViewController.this.taskList.add(serviceScanTask);
                } catch (Exception exception) {
                    exception.printStackTrace();
                }
            }
        };
        new Thread(runner).start();
    }

    /**
     * 处理 expandHost 业务逻辑。
     *
     * @param ip ip 参数
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    private void expandHost(String ip) throws Exception {
        Host host = this.hostDao.findHostByShellIdAndIp(this.shellID, ip);
        fillHostDetail(host);
        loadServices(host);
    }

    /**
     * 填充 fillServiceGroup 相关数据或状态。
     *
     * @param serviceList serviceList 参数
     */
    private void fillServiceGroup(List<Service> serviceList) {
        Map<String, Integer> servicePortGroup = new HashMap<>();
        Map<String, Integer> serviceNameGroup = new HashMap<>();
        for (Service service : serviceList) {
            String port = service.getPort() + "";
            String name = service.getName();
            if (servicePortGroup.containsKey(port)) {
                int oldNum = servicePortGroup.get(port).intValue();
                servicePortGroup.put(port, Integer.valueOf(oldNum + 1));
            } else {
                servicePortGroup.put(port, 1);
            }
            if (serviceNameGroup.containsKey(name)) {
                int oldNum2 = serviceNameGroup.get(name).intValue();
                serviceNameGroup.put(name, Integer.valueOf(oldNum2 + 1));
            } else {
                serviceNameGroup.put(name, 1);
            }
        }
        fillServiceGroup(servicePortGroup, serviceNameGroup);
    }

    /**
     * 加载 loadServices 相关数据或状态。
     *
     * @param host host 参数
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    private void loadServices(Host host) throws Exception {
        List<Service> serviceList = this.serviceDao.findServiceByHostId(host.getId());
        clearServiceDetailBox();
        for (Service service : serviceList) {
            fillServiceBriefList(service);
            addServiceDetailBox(service, this.serviceDetailFlowPane, false);
        }
    }

    /**
     * 填充 fillServiceBriefList 相关数据或状态。
     *
     * @param service service 参数
     */
    private void fillServiceBriefList(Service service) {
        VBox serviceBriefBox = (VBox) ((ScrollPane) this.hostDetailGridPane.getChildren().get(3)).getContent();
        serviceBriefBox.setAlignment(Pos.TOP_LEFT);
        serviceBriefBox.setPadding(new Insets(10.0d));
        Label portItem = new Label();
        portItem.setStyle("-fx-text-fill:#00ff00");
        portItem.setPrefHeight(20.0d);
        portItem.setText(service.getPort() + "       " + service.getName());
        portItem.hoverProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue.booleanValue()) {
                setLabelBackground(portItem);
            } else {
                removeLabelBackground(portItem);
            }
        });
        portItem.setOnMouseClicked(event -> {
            scrollToService(service);
        });
        serviceBriefBox.getChildren().add(portItem);
    }

    /**
     * 填充 fillServiceGroup 相关数据或状态。
     *
     * @param servicePortGroup servicePortGroup 参数
     * @param serviceNameGroup serviceNameGroup 参数
     */
    private void fillServiceGroup(Map<String, Integer> servicePortGroup, Map<String, Integer> serviceNameGroup) {
        VBox servicePortGroupBox = (VBox) ((ScrollPane) this.serviceListGridPane.getChildren().get(2)).getContent();
        servicePortGroupBox.getChildren().clear();
        servicePortGroupBox.setAlignment(Pos.TOP_LEFT);
        servicePortGroupBox.setPadding(new Insets(10.0d));
        for (String key : servicePortGroup.keySet()) {
            Label portItem = new Label();
            portItem.setStyle("-fx-text-fill:#00ff00");
            portItem.setPrefHeight(20.0d);
            portItem.setText(key + "       " + servicePortGroup.get(key));
            portItem.hoverProperty().addListener((observable, oldValue, newValue) -> {
                if (newValue.booleanValue()) {
                    setLabelBackground(portItem);
                } else {
                    removeLabelBackground(portItem);
                }
            });
            servicePortGroupBox.getChildren().add(portItem);
        }
        VBox serviceNameGroupBox = (VBox) ((ScrollPane) this.serviceListGridPane.getChildren().get(1)).getContent();
        serviceNameGroupBox.getChildren().clear();
        serviceNameGroupBox.setAlignment(Pos.TOP_LEFT);
        serviceNameGroupBox.setPadding(new Insets(10.0d));
        for (String key2 : serviceNameGroup.keySet()) {
            Label portItem2 = new Label();
            portItem2.setStyle("-fx-text-fill:#00ff00");
            portItem2.setPrefHeight(20.0d);
            portItem2.setText(key2 + "       " + serviceNameGroup.get(key2));
            portItem2.hoverProperty().addListener((observable2, oldValue2, newValue2) -> {
                if (newValue2.booleanValue()) {
                    setLabelBackground(portItem2);
                } else {
                    removeLabelBackground(portItem2);
                }
            });
            serviceNameGroupBox.getChildren().add(portItem2);
        }
    }

    /**
     * 处理 clearServiceDetailBox 业务逻辑。
     *
     */
    private void clearServiceDetailBox() {
        this.serviceDetailFlowPane.getChildren().clear();
        VBox serviceBriefBox = (VBox) ((ScrollPane) this.hostDetailGridPane.getChildren().get(3)).getContent();
        serviceBriefBox.getChildren().clear();
    }

    /**
     * 处理 scrollToService 业务逻辑。
     *
     * @param service service 参数
     */
    private void scrollToService(Service service) {
        List<Node> serviceBoxList = this.serviceDetailFlowPane.getChildren();
        for (Node node : serviceBoxList) {
            VBox serviceBox = (VBox) node;
            if (((Integer) serviceBox.getUserData()).intValue() == service.getId()) {
                ensureVisible(this.serviceDetailScrollPane, node);
            }
        }
    }

    /**
     * 处理 ensureVisible 业务逻辑。
     *
     * @param pane pane 参数
     * @param node node 参数
     */
    private static void ensureVisible(ScrollPane pane, Node node) {
        double height = pane.getContent().getBoundsInLocal().getHeight();
        double y = node.getBoundsInParent().getMaxY();
        if (node.getBoundsInParent().getMinY() == 0.0d) {
            y = 0.0d;
        }
        pane.setVvalue(y / height);
        node.requestFocus();
    }

    /**
     * 加载 loadHosts 相关数据或状态。
     *
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    private void loadHosts() throws Exception {
        this.hostFlowPane.getChildren().clear();
        loadLocalHost();
        List<Host> hostList = this.hostDao.findHostByShellId(this.shellID);
        for (Host host : hostList) {
            addHostBox(host.getIp());
        }
    }

    /**
     * 加载 loadHosts 相关数据或状态。
     *
     * @param hostList hostList 参数
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    private void loadHosts(List<Host> hostList) throws Exception {
        this.hostFlowPane.getChildren().clear();
        for (Host host : hostList) {
            addHostBox(host.getIp());
        }
    }

    /**
     * 加载 loadServices 相关数据或状态。
     *
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    private void loadServices() throws Exception {
        this.serviceFlowPane.getChildren().clear();
        List<Service> serviceList = this.serviceDao.findServiceByShellId(this.shellID);
        for (Service service : serviceList) {
            addServiceDetailBox(service, this.serviceFlowPane, true);
        }
        fillServiceGroup(serviceList);
    }

    /**
     * 加载 loadServices 相关数据或状态。
     *
     * @param serviceList serviceList 参数
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    private void loadServices(List<Service> serviceList) throws Exception {
        this.serviceFlowPane.getChildren().clear();
        for (Service service : serviceList) {
            addServiceDetailBox(service, this.serviceFlowPane, true);
        }
        fillServiceGroup(serviceList);
    }

    /**
     * 加载 loadLocalHost 相关数据或状态。
     *
     */
    private void loadLocalHost() {
        String[] localIpArr = getLocalIpArr();
        for (String ip : localIpArr) {
            try {
                addHost(ip);
            } catch (Exception e) {
            }
        }
    }

    /**
     * 加载 loadPluginList 相关数据或状态。
     *
     * @return 处理后的结果数据
     */
    private JSONArray loadPluginList() {
        JSONArray pluginArr = new JSONArray();
        JSONObject pluginScan = new JSONObject();
        pluginScan.put("name", "扫描类");
        pluginScan.put("leaf", "false");
        JSONArray pluginScanArr = new JSONArray();
        pluginScan.put("children", pluginScanArr);
        JSONObject pluginExploit = new JSONObject();
        pluginExploit.put("name", "利用类");
        pluginExploit.put("leaf", "false");
        JSONArray pluginExploitArr = new JSONArray();
        pluginExploit.put("children", pluginExploitArr);
        JSONObject pluginTool = new JSONObject();
        pluginTool.put("name", "工具类");
        pluginTool.put("leaf", "false");
        JSONArray pluginToolArr = new JSONArray();
        pluginTool.put("children", pluginToolArr);
        JSONObject pluginOther = new JSONObject();
        pluginOther.put("name", "其他类");
        pluginOther.put("leaf", "false");
        JSONArray pluginOtherArr = new JSONArray();
        pluginOther.put("children", pluginOtherArr);
        pluginArr.put(com.feishu.client.core.Constants.PLUGIN_TYPE_SCAN, pluginScan);
        pluginArr.put(com.feishu.client.core.Constants.PLUGIN_TYPE_EXPLOIT, pluginExploit);
        pluginArr.put(com.feishu.client.core.Constants.PLUGIN_TYPE_TOOL, pluginTool);
        pluginArr.put(com.feishu.client.core.Constants.PLUGIN_TYPE_OTHER, pluginOther);
        try {
            List<Plugin> pluginList = this.pluginDao.findAllPlugins();
            for (Plugin plugin : pluginList) {
                int type = plugin.getType();
                JSONArray children = pluginArr.getJSONObject(type).getJSONArray("children");
                children.put(plugin);
            }
        } catch (Exception exception) {
            exception.printStackTrace();
            this.statusLabel.setText("插件列表初始化失败。");
        }
        return pluginArr;
    }

    /**
     * 初始化 initParaView 相关数据或状态。
     *
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    private void initParaView() throws Exception {
        loadHosts();
        loadServices();
        switchHostPane("host");
        initHostDetail();
        initMainContextMenu();
        initTunnelContextMenu();
        initServiceDetailContextMenu();
        initProbeFilePath();
        initTunnelFlowView();
        initBShellView();
        ToggleGroup group = new ToggleGroup();
        this.hostViewRadio.setToggleGroup(group);
        this.serviceViewRadio.setToggleGroup(group);
        group.selectedToggleProperty().addListener((observable, oldValue, newValue) -> {
            RadioButton radioButton = (RadioButton) newValue;
            if (radioButton.getId().equals("hostViewRadio")) {
                try {
                    loadHosts();
                } catch (Exception e) {
                    e.printStackTrace();
                }
                switchHostPane("host");
                return;
            }
            try {
                loadServices();
            } catch (Exception e2) {
                e2.printStackTrace();
            }
            switchHostPane(AppConstants.FIELD_SERVICE);
        });
        ContextMenu cm = new ContextMenu();
        MenuItem openBtn = new MenuItem("详情");
        openBtn.setOnAction(event -> {
            String IPAddress = (String) cm.getUserData();
            try {
                expandHost(IPAddress);
                switchAssetPane("detail");
            } catch (Exception e) {
                e.printStackTrace();
                this.statusLabel.setText("主机详情初始化失败。");
            }
        });
        MenuItem scanServiceBtn = new MenuItem("服务扫描");
        scanServiceBtn.setOnAction(event2 -> {
            String ip = cm.getUserData().toString();
            scanService(ip, "1-65535", this.defautThreadSize);
        });
        Menu bShellMenu = new Menu("BShell");
        MenuItem manualAddBtn = new MenuItem("手动添加...");
        manualAddBtn.setOnAction(event3 -> {
            String IPAddress = (String) cm.getUserData();
            showAddBShellPane(IPAddress);
        });
        new Menu("GetShell");
        bShellMenu.getItems().addAll(manualAddBtn);
        cm.getItems().addAll(openBtn, scanServiceBtn, bShellMenu);
        Menu pluginMenu = new Menu("插件");
        initPluginMenu(pluginMenu);
        cm.getItems().add(pluginMenu);
        MenuItem delBtn = new MenuItem("删除");
        delBtn.setOnAction(event4 -> {
            String ip = cm.getUserData().toString();
            try {
                delHost(ip);
                this.statusLabel.setText(String.format("主机%s删除成功：", ip));
            } catch (Exception e) {
                this.statusLabel.setText(String.format("主机%s删除失败", ip));
            }
        });
        cm.getItems().add(delBtn);
        MenuItem commentBtn = new MenuItem("备注");
        commentBtn.setOnAction(event5 -> {
            String ip = (String) cm.getUserData();
            Alert alert = Utils.getAlert(Alert.AlertType.INFORMATION);
            alert.setTitle("请输入主机备注信息");
            alert.setHeaderText("请输入备注信息");
            TextArea commentText = new TextArea();
            GridPane vpsInfoPane = new GridPane();
            vpsInfoPane.setMaxWidth(Double.MAX_VALUE);
            vpsInfoPane.add(commentText, 0, 0);
            alert.getDialogPane().setContent(vpsInfoPane);
            Optional<ButtonType> result = alert.showAndWait();
            if (result.isPresent()) {
                String comment = commentText.getText().trim();
                if (result.get() == ButtonType.OK) {
                    try {
                        this.hostDao.updateComment(ip, comment);
                        this.statusLabel.setText(String.format("主机%s备注已更新。", ip));
                    } catch (Exception e) {
                        this.statusLabel.setText(String.format("主机备注更新失败：%s", e.getMessage()));
                        e.printStackTrace();
                    }
                }
            }
        });
        cm.getItems().add(commentBtn);
        this.hostContextMenu = cm;
        this.addHostBtn.setOnAction(event6 -> {
            String IPAddress = Utils.showInputBox("输入", "请输入主机信息", "IP地址：", "");
            if (IPAddress == null) {
                return;
            }
            if (Utils.checkIP(IPAddress)) {
                try {
                    addHost(IPAddress);
                    return;
                } catch (Exception e) {
                    Utils.showErrorMessage("提示", "添加失败" + e.getMessage());
                    e.printStackTrace();
                    return;
                }
            }
            Utils.showErrorMessage("提示", "IP格式错误。");
        });
        this.doScanBtn.setOnAction(event7 -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("主动扫描");
            alert.setHeaderText("请输入扫描IP范围：");
            Label label = new Label("IP地址：");
            TextArea ipaddrText = new TextArea();
            String range = "";
            for (String ip : getLocalIpArr()) {
                String start = ip.substring(0, ip.lastIndexOf(AppConstants.PACKAGE_SEPARATOR)) + ".1";
                String stop = ip.substring(0, ip.lastIndexOf(AppConstants.PACKAGE_SEPARATOR)) + ".254";
                range = range + start + AppConstants.HYPHEN + stop + ",\n";
            }
            ipaddrText.setText(range.endsWith(",") ? range.substring(0, range.length() - 1) : range);
            GridPane hostInfoPane = new GridPane();
            hostInfoPane.setMaxWidth(Double.MAX_VALUE);
            hostInfoPane.add(label, 0, 0);
            hostInfoPane.add(ipaddrText, 1, 0);
            alert.getDialogPane().setContent(hostInfoPane);
            Optional<ButtonType> result = alert.showAndWait();
            if (result.isPresent() && result.get() == ButtonType.OK) {
                try {
                    String ips = ipaddrText.getText();
                    scanAliveHosts(ips.replace(StaticUtils.EOL_LF, ",").replace(",,", ","), false);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
        this.returnListBtn.setOnAction(event8 -> {
            switchAssetPane(AppConstants.ACTION_LIST);
        });
        this.fastServiceScanBtn.setOnAction(event9 -> {
            String ipRange = getLocalIpRange(false);
            Optional<ButtonType> result = Utils.showConfirmMessage("提示", "即将对下列IP列表进行全端口扫描：\n" + getLocalIpRange(true));
            if (result.isPresent() && result.get() == ButtonType.OK) {
                scanService(ipRange, "1-65535", this.defautThreadSize);
            }
        });
        this.custServiceScanBtn.setOnAction(event10 -> {
            showCustomServiceScan();
        });
        this.filterTxt.setOnKeyPressed(keyEvent -> {
            if (keyEvent.getCode() == KeyCode.ENTER) {
                String keyword = this.filterTxt.getText();
                String type = AppConstants.FIELD_SERVICE;
                if (this.hostViewRadio.isSelected()) {
                    type = "host";
                }
                try {
                    filter(type, keyword);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
    }

    /**
     * 初始化 initServiceDetailContextMenu 相关数据或状态。
     *
     */
    private void initServiceDetailContextMenu() {
        ContextMenu cm = new ContextMenu();
        MenuItem reScanBtn = new MenuItem("重扫该端口");
        reScanBtn.setOnAction(event -> {
            System.out.println(event.getSource());
            System.out.println(event.getTarget());
            Service service = (Service) cm.getUserData();
            Host host = null;
            try {
                host = this.hostDao.findHostById(service.getHostId());
            } catch (Exception e) {
                e.printStackTrace();
            }
            String ip = host.getIp();
            scanService(ip, service.getPort() + "", "1");
        });
        cm.getItems().add(reScanBtn);
        MenuItem localPortMapBtn = new MenuItem("本地");
        MenuItem remoteortMapBtn = new MenuItem("VPS...");
        localPortMapBtn.setOnAction(event2 -> {
            Service service = (Service) cm.getUserData();
            Host host = null;
            try {
                host = this.hostDao.findHostById(service.getHostId());
            } catch (Exception e) {
                e.printStackTrace();
            }
            String ip = host.getIp();
            String targetProt = service.getPort() + "";
            String remotePort = Utils.showInputBox("输入", "请指定需要映射到本地的端口号", "端口：", targetProt);
            if (remotePort != null) {
                this.tunnelService.createLocalPortMap("0.0.0.0", remotePort, ip, targetProt);
                Tunnel tunnel = new Tunnel();
                tunnel.setTargetIp(ip);
                tunnel.setTargetPort(targetProt);
                tunnel.setRemoteIp("0.0.0.0");
                tunnel.setRemotePort(targetProt);
                tunnel.setShellId(this.shellID);
                tunnel.setStatus(com.feishu.client.core.Constants.TUNNEL_STATUS_ALIVE);
                try {
                    addTunnel(tunnel);
                } catch (Exception e2) {
                    this.statusLabel.setText("隧道建立成功，入库失败。");
                }
            }
        });
        Menu portMapMenu = new Menu("映射至");
        portMapMenu.getItems().addAll(localPortMapBtn, remoteortMapBtn);
        cm.getItems().add(portMapMenu);
        remoteortMapBtn.setOnAction(event3 -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("请输入VPS信息");
            alert.setHeaderText("请输入主机信息");
            TextField vpsIPText = new TextField();
            TextField vpsPortText = new TextField();
            GridPane vpsInfoPane = new GridPane();
            vpsInfoPane.setMaxWidth(Double.MAX_VALUE);
            vpsInfoPane.add(new Label("IP地址："), 0, 0);
            vpsInfoPane.add(vpsIPText, 1, 0);
            vpsInfoPane.add(new Label("端口："), 0, 1);
            vpsInfoPane.add(vpsPortText, 1, 1);
            alert.getDialogPane().setContent(vpsInfoPane);
            Optional<ButtonType> result = alert.showAndWait();
            if (result.isPresent()) {
                String vpsIp = vpsIPText.getText().trim();
                String vpsPort = vpsPortText.getText().trim();
                if (!Utils.checkIP(vpsIp) || !Utils.checkPort(vpsPort)) {
                    return;
                }
                Service service = (Service) cm.getUserData();
                Host host = null;
                try {
                    host = this.hostDao.findHostById(service.getHostId());
                } catch (Exception e) {
                    e.printStackTrace();
                }
                String ip = host.getIp();
                if (result.get() == ButtonType.OK) {
                    try {
                        JSONObject resultObj = this.currentShellService.createRemotePortMap(ip, service.getPort() + "", vpsIp, vpsPort);
                        String status = resultObj.getString("status");
                        if (status.equals("success")) {
                            this.statusLabel.setText("服务端口:" + service.getPort() + "映射成功，请连接VPS:" + vpsIp + ":" + vpsPort);
                        } else {
                            this.statusLabel.setText("服务端口:" + service.getPort() + "映射失败。");
                        }
                    } catch (Exception e2) {
                        this.statusLabel.setText("服务端口:" + service.getPort() + "映射失败：" + e2.getMessage());
                        e2.printStackTrace();
                    }
                }
            }
        });
        new MenuItem("远程桌面");
        MenuItem delBtn = new MenuItem("删除");
        delBtn.setOnAction(event4 -> {
        });
        cm.getItems().add(delBtn);
        this.serviceContextMenu = cm;
    }

    /**
     * 初始化 initMainContextMenu 相关数据或状态。
     *
     */
    private void initMainContextMenu() {
        ContextMenu cm = new ContextMenu();
        MenuItem scanHostBtn = new MenuItem("主机发现（C段）");
        scanHostBtn.setOnAction(event -> {
            if (this.hostFlowPane.getChildren().size() > 1) {
                Optional<ButtonType> result = Utils.showConfirmMessage("确认", "该操作会清空现有主机列表并重新扫描，是否继续？");
                if (!result.isPresent() || result.get() == ButtonType.CANCEL) {
                    return;
                }
            }
            String range = "";
            for (String ip : getLocalIpArr()) {
                String start = ip.substring(0, ip.lastIndexOf(AppConstants.PACKAGE_SEPARATOR)) + ".1";
                String stop = ip.substring(0, ip.lastIndexOf(AppConstants.PACKAGE_SEPARATOR)) + ".254";
                range = range + start + AppConstants.HYPHEN + stop + ",";
            }
            scanAliveHosts(range.endsWith(",") ? range.substring(0, range.length() - 1) : range, true);
        });
        MenuItem scanServiceBtn = new MenuItem("服务识别");
        scanServiceBtn.setOnAction(event2 -> {
            StringBuilder sb = new StringBuilder();
            try {
                List<Host> hostList = this.hostDao.findHostByShellId(this.shellID);
                for (Host host : hostList) {
                    sb.append(host.getIp() + ",");
                }
            } catch (Exception exception) {
                exception.printStackTrace();
            }
            String ipList = sb.toString();
            scanService(ipList, "1-65535", this.defautThreadSize);
        });
        MenuItem refreshBtn = new MenuItem("刷新");
        refreshBtn.setOnAction(event3 -> {
            try {
                loadHosts();
            } catch (Exception exception) {
                exception.printStackTrace();
            }
        });
        cm.getItems().addAll(scanHostBtn, scanServiceBtn, refreshBtn);
        this.mainContextMenu = cm;
        this.hostFlowPane.setOnContextMenuRequested(event4 -> {
            this.mainContextMenu.show(this.hostFlowPane.getScene().getWindow(), event4.getScreenX() + 5.0d, event4.getScreenY() + 5.0d);
        });
    }

    /**
     * 初始化 initBShellBoxContextMenu 相关数据或状态。
     *
     */
    private void initBShellBoxContextMenu() {
        ContextMenu cm = new ContextMenu();
        MenuItem openConsoleBtn = new MenuItem("打开BShell（命令行）");
        openConsoleBtn.setStyle("-fx-font-weight:bold");
        openConsoleBtn.setOnAction(event -> {
            try {
                BShell bShell = (BShell) this.bShellContextMenu.getUserData();
                if (bShell == null) {
                    return;
                }
                switchBShellPane("console");
                openBShellConsole(bShell);
            } catch (Exception exception) {
                exception.printStackTrace();
            }
        });
        MenuItem openGUIBtn = new MenuItem("打开BShell（GUI）");
        openGUIBtn.setOnAction(event2 -> {
            try {
                BShell bShell = (BShell) this.bShellContextMenu.getUserData();
                if (bShell == null) {
                    return;
                }
                switchBShellPane("gui");
                openBShellGui(bShell);
            } catch (Exception exception) {
                exception.printStackTrace();
            }
        });
        MenuItem delBShellBtn = new MenuItem("删除BShell");
        delBShellBtn.setOnAction(event3 -> {
            BShell bShell = (BShell) this.bShellContextMenu.getUserData();
            if (bShell == null) {
                return;
            }
            try {
                this.bShellDao.deleteById(bShell.getId());
                loadBShellList();
                this.statusLabel.setText("BShell删除成功。");
                Runnable runner = () -> {
                    String target = new JSONObject(bShell.getBody()).getString("target");
                    try {
                        this.currentShellService.closeBShell(target, bShell.getType() + "");
                    } catch (Exception exception) {
                        exception.printStackTrace();
                    }
                };
                Thread worker = new Thread(runner);
                worker.start();
                this.workList.add(worker);
            } catch (Exception exception) {
                this.statusLabel.setText("BShell删除失败。");
                exception.printStackTrace();
            }
        });
        cm.getItems().addAll(openConsoleBtn, openGUIBtn, delBShellBtn);
        cm.getItems().add(new SeparatorMenuItem());
        MenuItem addBtn = new MenuItem("新增BShell...");
        addBtn.setOnAction(event4 -> {
            showAddBShellPane("");
        });
        MenuItem startReverseBtn = new MenuItem("开启反向监听");
        startReverseBtn.setOnAction(event5 -> {
            if (this.waitReverse) {
                Utils.showInfoMessage("提示", "当前已经开启反向监听，无需重复开启。");
                return;
            }
            Runnable runner = () -> {
                try {
                    JSONObject responseObj = this.currentShellService.listenBShell("");
                    String status = responseObj.getString("status");
                    String msg = responseObj.getString("msg");
                    if (status.equals("success")) {
                        this.listenPort = msg;
                        Platform.runLater(() -> {
                            addBShellReverseTemplate(this.listenPort);
                        });
                        System.out.println(responseObj);
                        this.waitReverse = true;
                        while (this.waitReverse) {
                            JSONObject responseObj2 = this.currentShellService.listReverseBShell();
                            System.out.println(responseObj2);
                            String status2 = responseObj2.getString("status");
                            String msg2 = responseObj2.getString("msg");
                            if (status2.equals("success")) {
                                JSONArray reversBShellArr = new JSONArray(msg2);
                                for (int i = 0; i < reversBShellArr.length(); i++) {
                                    Platform.runLater(() -> {
                                        clearReverseBShellBox();
                                    });
                                    JSONObject bShellObj = Utils.DecodeJsonObj(reversBShellArr.getJSONObject(i));
                                    String target = bShellObj.getString("target");
                                    String ip = target.split(":")[0];
                                    Host host = this.hostDao.findHostByShellIdAndIp(this.shellID, ip);
                                    if (host == null) {
                                        Host host2 = new Host();
                                        host2.setShellId(this.shellID);
                                        host2.setIp(ip);
                                        host2.setAddTime(Utils.getCurrentDate());
                                        this.hostDao.addEntity(host2);
                                        host = this.hostDao.findHostByShellIdAndIp(this.shellID, ip);
                                    }
                                    System.out.println(bShellObj);
                                    BShell bShell = new BShell();
                                    bShellObj.put("type", "native");
                                    bShellObj.put("listenPort", this.listenPort);
                                    bShell.setName(target);
                                    bShell.setBody(bShellObj.toString());
                                    bShell.setType(com.feishu.client.core.Constants.BSHELL_TYPE_TCP_REVERSE);
                                    bShell.setHostId(host.getId());
                                    Platform.runLater(() -> {
                                        try {
                                            addBShellBox(bShell);
                                        } catch (Exception exception) {
                                            exception.printStackTrace();
                                        }
                                    });
                                    try {
                                        this.bShellDao.addEntity(bShell);
                                    } catch (AlreadyExistException e) {
                                    }
                                }
                            }
                            Thread.sleep(10000L);
                        }
                    } else {
                        Platform.runLater(() -> {
                            this.statusLabel.setText("反向监听开启失败：" + msg);
                        });
                    }
                } catch (Exception e2) {
                    e2.printStackTrace();
                }
            };
            Thread worker = new Thread(runner);
            worker.start();
            this.workList.add(worker);
        });
        MenuItem refreshBtn = new MenuItem("刷新列表");
        refreshBtn.setOnAction(event6 -> {
            loadBShellList();
            try {
                JSONObject responseObj = this.currentShellService.listBShell();
                System.out.println(responseObj.get("msg"));
                JSONArray bShellArr = new JSONArray(responseObj.getString("msg"));
                for (int i = 0; i < bShellArr.length(); i++) {
                    JSONObject bShellObj = bShellArr.getJSONObject(i);
                    JSONObject bShellObj2 = Utils.DecodeJsonObj(bShellObj);
                    BShell bShell = new BShell();
                    bShell.setType(com.feishu.client.core.Constants.BSHELL_TYPE_TCP_REVERSE);
                    bShell.setStatus(com.feishu.client.core.Constants.SHELL_STATUS_ALIVE);
                    JSONObject bodyObj = new JSONObject();
                    String target = bShellObj2.getString("target");
                    String targetIp = target.split(":")[0];
                    bodyObj.put("type", "native");
                    bodyObj.put("target", target);
                    bShell.setBody(bodyObj.toString());
                    try {
                        Host childHost = this.hostDao.findHostByShellIdAndIp(this.shellID, targetIp);
                        if (childHost == null) {
                            Host childHost2 = new Host();
                            childHost2.setIp(targetIp);
                            childHost2.setShellId(this.shellID);
                            childHost2.setAddTime(Utils.getCurrentDate());
                            childHost2.setComment("来源：反弹BShell");
                            this.hostDao.addEntity(childHost2);
                            addHostBox(targetIp);
                            childHost = this.hostDao.findHostByShellIdAndIp(this.shellID, targetIp);
                        }
                        bShell.setHostId(childHost.getId());
                    } catch (Exception e) {
                    }
                    addBShellBox(bShell);
                }
            } catch (Exception exception) {
                exception.printStackTrace();
            }
        });
        MenuItem checkAliveBtn = new MenuItem("监测存活状态");
        checkAliveBtn.setOnAction(event7 -> {
            loadBShellList();
            try {
                JSONObject responseObj = this.currentShellService.listBShell();
                JSONArray bShellArr = new JSONArray(responseObj.getString("msg"));
                for (int i = 0; i < bShellArr.length(); i++) {
                    JSONObject bShellObj = bShellArr.getJSONObject(i);
                    Utils.DecodeJsonObj(bShellObj);
                }
            } catch (Exception exception) {
                exception.printStackTrace();
            }
        });
        new MenuItem("清理失效BShell");
        cm.getItems().addAll(addBtn, startReverseBtn, refreshBtn);
        this.bShellContextMenu = cm;
        this.bShellFlowPane.setOnContextMenuRequested(event8 -> {
            this.bShellContextMenu.show(this.bShellFlowPane.getScene().getWindow(), event8.getScreenX() + 5.0d, event8.getScreenY() + 5.0d);
            event8.consume();
        });
        new ContextMenu();
        this.bShellScrollPane.setOnContextMenuRequested(event9 -> {
            this.bShellContextMenu.show(this.bShellFlowPane.getScene().getWindow(), event9.getScreenX() + 5.0d, event9.getScreenY() + 5.0d);
            event9.consume();
        });
    }

    /**
     * 处理 clearReverseBShellBox 业务逻辑。
     *
     */
    private void clearReverseBShellBox() {
        Set<Node> nodeSet = new HashSet<>();
        for (Node box : this.bShellFlowPane.getChildren()) {
            BShell bShell = (BShell) box.getUserData();
            if (bShell != null && (bShell.getType() == com.feishu.client.core.Constants.BSHELL_TYPE_TCP_REVERSE || bShell.getType() == com.feishu.client.core.Constants.BSHELL_TYPE_HTTP_REVERSE)) {
                nodeSet.add(box);
            }
        }
        this.bShellFlowPane.getChildren().removeAll(nodeSet);
    }

    /**
     * 新增 addTunnel 相关数据或状态。
     *
     * @param tunnel tunnel 参数
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    private void addTunnel(Tunnel tunnel) throws Exception {
        try {
            this.tunnelDao.addEntity(tunnel);
        } catch (AlreadyExistException e) {
        }
        addTunnelBox(tunnel);
    }

    /**
     * 新增 addTunnelBox 相关数据或状态。
     *
     * @param tunnel tunnel 参数
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    private void addTunnelBox(Tunnel tunnel) throws Exception {
        switch (tunnel.getType()) {
        }
        String targetIp = tunnel.getTargetIp();
        String targetPort = tunnel.getTargetPort();
        String remoteIp = tunnel.getRemoteIp();
        String remotePort = tunnel.getRemotePort();
        VBox box = new VBox();
        Label targetIpLabel = new Label("【目标IP】：" + targetIp);
        targetIpLabel.setStyle("-fx-text-fill:#00ff00");
        Label targetPortLabel = new Label("【目标端口】：" + targetPort);
        targetPortLabel.setStyle("-fx-text-fill:#00ff00");
        Label remoteIpLabel = new Label("【本地IP】：" + remoteIp);
        remoteIpLabel.setStyle("-fx-text-fill:#00ff00");
        Label remotePortLabel = new Label("【本地端口】：" + remotePort);
        remotePortLabel.setStyle("-fx-text-fill:#00ff00");
        Label statusLabel = new Label("【状态】：" + (tunnel.getStatus() == com.feishu.client.core.Constants.TUNNEL_STATUS_ALIVE ? "已打开" : "已关闭"));
        statusLabel.setStyle("-fx-text-fill:#00ff00");
        box.getChildren().addAll(targetIpLabel, targetPortLabel, remoteIpLabel, remotePortLabel, statusLabel);
        box.setStyle("-fx-border-width: 1; -fx-border-insets: 5; -fx-border-style: dashed; -fx-border-color: green;");
        box.setPadding(new Insets(5.0d));
        box.setPrefWidth(300.0d);
        box.setUserData(tunnel);
        box.setSpacing(10.0d);
        VBox.setMargin(box, new Insets(10.0d, 0.0d, 0.0d, 0.0d));
        box.hoverProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue.booleanValue()) {
                setBoxBackground(box);
            } else {
                removeBoxBackground(box);
            }
        });
        box.setOnContextMenuRequested(event -> {
            this.tunnelItemContextMenu.setUserData(tunnel);
            MenuItem toggleItem = this.tunnelItemContextMenu.getItems().get(0);
            if (tunnel.getStatus() == com.feishu.client.core.Constants.TUNNEL_STATUS_ALIVE) {
                toggleItem.setText("关闭隧道");
                toggleItem.setUserData("close");
            } else {
                toggleItem.setText("打开隧道");
                toggleItem.setUserData("open");
            }
            this.tunnelItemContextMenu.show(this.tunnelFlowPane.getScene().getWindow(), event.getScreenX() + 5.0d, event.getScreenY() + 5.0d);
            event.consume();
        });
        this.tunnelFlowPane.getChildren().add(box);
    }

    /**
     * 更新 updateTunnelBox 相关数据或状态。
     *
     * @param tunnel tunnel 参数
     */
    private void updateTunnelBox(Tunnel tunnel) {
        for (Node box : this.tunnelFlowPane.getChildren()) {
            if (box.getUserData() == tunnel) {
                Label targetIpLabel = (Label) ((VBox) box).getChildren().get(0);
                targetIpLabel.setText("【目标IP】：" + tunnel.getTargetIp());
                Label targetPortLabel = (Label) ((VBox) box).getChildren().get(1);
                targetPortLabel.setText("【目标端口】：" + tunnel.getTargetPort());
                Label remoteIpLabel = (Label) ((VBox) box).getChildren().get(2);
                remoteIpLabel.setText("【本地IP】：" + tunnel.getRemoteIp());
                Label remotePortLabel = (Label) ((VBox) box).getChildren().get(3);
                remotePortLabel.setText("【本地端口】：" + tunnel.getRemotePort());
                remotePortLabel.setStyle("-fx-text-fill:#00ff00");
                Label statusLabel = (Label) ((VBox) box).getChildren().get(4);
                statusLabel.setText("【状态】：" + (tunnel.getStatus() == com.feishu.client.core.Constants.BSHELL_STATUS_ALIVE ? "已打开" : "已关闭"));
                return;
            }
        }
    }

    /**
     * 新增 addBShellBox 相关数据或状态。
     *
     * @param bShell bShell 参数
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    private void addBShellBox(BShell bShell) throws Exception {
        Host host = this.hostDao.findHostById(bShell.getHostId());
        String type = "";
        switch (bShell.getType()) {
            case 0:
                type = "正向（TCP）";
                break;
            case 1:
                type = "正向（HTTP）";
                break;
            case 2:
                type = "反向（TCP）";
                break;
            case 3:
                type = "反向（HTTP）";
                break;
        }
        VBox box = new VBox();
        Label portLabel = new Label("【类型】：" + type);
        portLabel.setStyle("-fx-text-fill:#00ff00");
        Label serviceLabel = new Label("【主机】：" + host.getIp());
        serviceLabel.setStyle("-fx-text-fill:#00ff00");
        Label versionLabel = new Label("【详情】：" + bShell.getBody());
        versionLabel.setStyle("-fx-text-fill:#00ff00");
        versionLabel.setWrapText(true);
        Label bannerLabel = new Label("【状态】：" + (bShell.getStatus() == com.feishu.client.core.Constants.BSHELL_STATUS_ALIVE ? "可用" : "失效"));
        bannerLabel.setStyle("-fx-text-fill:#00ff00");
        box.getChildren().addAll(portLabel, serviceLabel, versionLabel);
        box.setStyle("-fx-border-width: 1; -fx-border-insets: 5; -fx-border-style: dashed; -fx-border-color: green;");
        box.setPadding(new Insets(5.0d));
        box.setPrefWidth(300.0d);
        box.setUserData(bShell);
        box.setSpacing(10.0d);
        VBox.setMargin(box, new Insets(10.0d, 0.0d, 0.0d, 0.0d));
        box.hoverProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue.booleanValue()) {
                setBoxBackground(box);
            } else {
                removeBoxBackground(box);
            }
        });
        box.setOnContextMenuRequested(event -> {
            this.bShellContextMenu.setUserData(bShell);
            this.bShellContextMenu.show(this.bShellFlowPane.getScene().getWindow(), event.getScreenX() + 5.0d, event.getScreenY() + 5.0d);
        });
        this.bShellFlowPane.getChildren().add(box);
    }

    /**
     * 处理 delBShellReverseTemplate 业务逻辑。
     *
     */
    private void delBShellReverseTemplate() {
        for (Node box : this.bShellFlowPane.getChildren()) {
            if (box.getUserData() == null) {
                this.bShellFlowPane.getChildren().remove(box);
                return;
            }
        }
    }

    /**
     * 新增 addBShellReverseTemplate 相关数据或状态。
     *
     * @param listenPort listenPort 参数
     */
    private void addBShellReverseTemplate(String listenPort) {
        delBShellReverseTemplate();
        VBox box = new VBox();
        Label portLabel = new Label("【类型】：反向");
        portLabel.setStyle("-fx-text-fill:#00ff00");
        Label serviceLabel = new Label("【主机】：等待连接……");
        serviceLabel.setStyle("-fx-text-fill:#00ff00");
        Label versionLabel = new Label("【详情】：正在监听服务器端口：" + listenPort + "……");
        versionLabel.setStyle("-fx-text-fill:#00ff00");
        versionLabel.setWrapText(true);
        Label bannerLabel = new Label("【状态】：等待连接……");
        bannerLabel.setStyle("-fx-text-fill:#00ff00");
        box.getChildren().addAll(portLabel, serviceLabel, versionLabel, bannerLabel);
        box.setStyle("-fx-border-width: 1; -fx-border-insets: 5; -fx-border-style: dashed; -fx-border-color: green;");
        box.setPadding(new Insets(5.0d));
        box.setPrefWidth(300.0d);
        box.setSpacing(10.0d);
        VBox.setMargin(box, new Insets(10.0d, 0.0d, 0.0d, 0.0d));
        box.hoverProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue.booleanValue()) {
                setBoxBackground(box);
            } else {
                removeBoxBackground(box);
            }
        });
        ContextMenu contextMenu = new ContextMenu();
        MenuItem stopListen = new MenuItem("停止反向监听");
        stopListen.setOnAction(event -> {
            this.waitReverse = false;
            Runnable runner = () -> {
                try {
                    this.currentShellService.stopReverseBShell();
                    Platform.runLater(() -> {
                        delBShellReverseTemplate();
                        this.statusLabel.setText("服务侧反向BShell监听端口已关闭。");
                    });
                } catch (Exception e) {
                    Platform.runLater(() -> {
                        this.statusLabel.setText("请求失败：" + e.getMessage());
                    });
                }
            };
            Thread worker = new Thread(runner);
            worker.start();
            this.workList.add(worker);
        });
        MenuItem reListen = new MenuItem("换端口监听");
        reListen.setOnAction(event2 -> {
            String newlistenPort = Utils.showInputBox("请输入", "输入需要重新监听的端口号", "端口：", "");
            if (newlistenPort != null) {
                try {
                    this.currentShellService.stopReverseBShell();
                    JSONObject responseObj = this.currentShellService.listenBShell(newlistenPort);
                    String status = responseObj.getString("status");
                    if (status.equals("success")) {
                        addBShellReverseTemplate(newlistenPort);
                    } else {
                        this.statusLabel.setText("换端口监听失败");
                    }
                } catch (Exception exception) {
                    exception.printStackTrace();
                    this.statusLabel.setText("换端口监听失败:" + exception.getMessage());
                }
            }
        });
        contextMenu.getItems().addAll(stopListen, reListen);
        box.setOnContextMenuRequested(event3 -> {
            contextMenu.show(this.bShellFlowPane.getScene().getWindow(), event3.getScreenX() + 5.0d, event3.getScreenY() + 5.0d);
            event3.consume();
        });
        this.bShellFlowPane.getChildren().add(0, box);
    }

    /**
     * 加载 loadBShellList 相关数据或状态。
     *
     */
    private void loadBShellList() {
        this.bShellFlowPane.getChildren().clear();
        try {
            List<BShell> bShellList = this.bShellDao.findBShellByShellId(this.shellID);
            for (BShell bShell : bShellList) {
                addBShellBox(bShell);
            }
        } catch (Exception exception) {
            exception.printStackTrace();
        }
        if (this.waitReverse) {
            addBShellReverseTemplate(this.listenPort);
        }
    }

    /**
     * 初始化 initHostDetail 相关数据或状态。
     *
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    private void initHostDetail() throws Exception {
        VBox box = new VBox();
        Tooltip tooltip = new Tooltip("双击该区域可快速返回列表");
        Tooltip.install(box, tooltip);
        ImageView hostItem = new ImageView();
        Image hostIcon = new Image((InputStream) new ByteArrayInputStream(Utils.getResourceData("com/feishu/client/resource/host.png")));
        hostItem.setImage(hostIcon);
        hostItem.setFitHeight(30.0d);
        hostItem.setPreserveRatio(true);
        Label hostIP = new Label();
        hostIP.setStyle("-fx-text-fill:#00ff00");
        Label hostComment = new Label();
        hostComment.setStyle("-fx-text-fill:#00ff00");
        Label hostOS = new Label("OS：Linux");
        hostOS.setStyle("-fx-text-fill:#00ff00");
        box.getChildren().addAll(hostItem, hostIP, hostComment, hostOS);
        box.setStyle("-fx-border-width: 1; -fx-border-insets: 5; -fx-border-style: dashed; -fx-border-color: green;");
        box.setPadding(new Insets(5.0d));
        box.setAlignment(Pos.CENTER);
        box.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                event.consume();
                try {
                    switchAssetPane(AppConstants.ACTION_LIST);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
        GridPane.setMargin(box, new Insets(10.0d, 0.0d, 0.0d, 0.0d));
        VBox portViewBox = new VBox();
        ScrollPane portViewScrollContainer = new ScrollPane();
        portViewScrollContainer.setContent(portViewBox);
        portViewScrollContainer.setFitToWidth(true);
        portViewScrollContainer.setFitToHeight(true);
        portViewScrollContainer.setStyle("-fx-border-width: 1; -fx-border-insets: 5; -fx-border-style: dashed; -fx-border-color: green;-fx-background-color:black;");
        portViewScrollContainer.setOpacity(100.0d);
        portViewBox.setStyle("-fx-background-color:black;");
        portViewBox.setPadding(new Insets(5.0d));
        portViewBox.setAlignment(Pos.CENTER);
        GridPane.setMargin(portViewBox, new Insets(10.0d, 0.0d, 0.0d, 0.0d));
        VBox nameViewBox = new VBox();
        nameViewBox.setStyle("-fx-border-width: 1; -fx-border-insets: 5; -fx-border-style: dashed; -fx-border-color: green;");
        nameViewBox.setPadding(new Insets(5.0d));
        nameViewBox.setAlignment(Pos.CENTER);
        GridPane.setMargin(nameViewBox, new Insets(10.0d, 0.0d, 0.0d, 0.0d));
        this.hostDetailGridPane.setOpacity(0.0d);
        this.hostDetailGridPane.add(box, 0, 0);
        this.hostDetailGridPane.add(portViewScrollContainer, 0, 1);
    }

    /**
     * 填充 fillHostDetail 相关数据或状态。
     *
     * @param host host 参数
     */
    private void fillHostDetail(Host host) {
        VBox hostDetailBox = (VBox) this.hostDetailGridPane.getChildren().get(2);
        Label hostIP = (Label) hostDetailBox.getChildren().get(1);
        hostIP.setText("IP地址：" + host.getIp());
        Label hostComment = (Label) hostDetailBox.getChildren().get(2);
        hostComment.setText("备注：" + host.getComment());
        Label hostOS = (Label) hostDetailBox.getChildren().get(3);
        hostOS.setText(host.getOs());
    }

    /**
     * 初始化 initPluginMenu 相关数据或状态。
     *
     * @param menu menu 参数
     */
    private void initPluginMenu(Menu menu) {
        JSONArray pluginList = loadPluginList();
        for (int i = 0; i < pluginList.length(); i++) {
            JSONObject pluginGroupObj = pluginList.getJSONObject(i);
            JSONArray pluginGroupArr = pluginGroupObj.getJSONArray("children");
            Menu groupMenu = new Menu(pluginGroupObj.getString("name"));
            menu.getItems().add(groupMenu);
            for (int j = 0; j < pluginGroupArr.length(); j++) {
                Plugin plugin = (Plugin) pluginGroupArr.get(j);
                MenuItem menuItem = new MenuItem(plugin.getName());
                menuItem.setOnAction(event -> {
                    TabPane tabPane = (TabPane) ((GridPane) this.statusLabel.getParent().getParent()).getChildren().get(2);
                    tabPane.getSelectionModel().selectNext();
                    String IPAddress = (String) menu.getParentPopup().getUserData();
                    Host host = new Host();
                    host.setIp(IPAddress);
                    this.pluginViewController.loadPluginFromHost(plugin, host);
                });
                groupMenu.getItems().add(menuItem);
            }
        }
    }

    /**
     * 处理 hostBoxExists 业务逻辑。
     *
     * @param ip ip 参数
     * @return 处理后的结果数据
     */
    private boolean hostBoxExists(String ip) {
        for (Node box : this.hostFlowPane.getChildren()) {
            Label ipLabel = (Label) ((VBox) box).getChildren().get(1);
            if (ipLabel.getText().trim().equals(ip.trim())) {
                return true;
            }
        }
        return false;
    }

    /**
     * 处理 serviceBoxExists 业务逻辑。
     *
     * @param service service 参数
     * @return 处理后的结果数据
     */
    private boolean serviceBoxExists(Service service) {
        for (Node box : this.hostFlowPane.getChildren()) {
            if (box.getUserData() == service) {
                return true;
            }
        }
        return false;
    }

    /**
     * 获取 getHostBoxByIp 相关数据或状态。
     *
     * @param ip ip 参数
     * @return 处理后的结果数据
     */
    private Node getHostBoxByIp(String ip) {
        for (Node box : this.hostFlowPane.getChildren()) {
            Label ipLabel = (Label) ((VBox) box).getChildren().get(1);
            if (ipLabel.getText().trim().equals(ip.trim())) {
                return box;
            }
        }
        return null;
    }

    /**
     * 新增 addService 相关数据或状态。
     *
     * @param ip ip 参数
     * @param port port 参数
     * @param name name 参数
     * @param version version 参数
     * @param banner banner 参数
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public void addService(String ip, String port, String name, String version, String banner) throws Exception {
        Service service = new Service();
        service.setName(name);
        service.setPort(Integer.parseInt(port));
        service.setVersion(version);
        service.setBanner(banner);
        service.setAddTime(Utils.getCurrentDate());
        service.setComment(ip);
        Host host = this.hostDao.findHostByShellIdAndIp(this.shellID, ip);
        if (host == null) {
            Host host2 = new Host();
            host2.setIp(ip);
            host2.setShellId(this.shellID);
            this.hostDao.addEntity(host2);
            host = this.hostDao.findHostByShellIdAndIp(this.shellID, ip);
        }
        int hostId = host.getId();
        service.setHostId(hostId);
        try {
            addServiceDB(service);
        } catch (Exception e) {
        }
        addServiceDetailBox(service, this.serviceFlowPane, false);
    }

    /**
     * 新增 addServiceDB 相关数据或状态。
     *
     * @param service service 参数
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    private void addServiceDB(Service service) throws Exception {
        this.hostDao.addEntity(service);
    }

    /**
     * 新增 addServiceDetailBox 相关数据或状态。
     *
     * @param service service 参数
     * @param flowPane flowPane 参数
     * @param isShowIp isShowIp 参数
     */
    private void addServiceDetailBox(Service service, FlowPane flowPane, boolean isShowIp) {
        VBox box = new VBox();
        Label portLabel = new Label("【端口】：" + service.getPort());
        portLabel.setStyle("-fx-text-fill:#00ff00");
        Label ipLabel = new Label("【IP】：" + service.getComment());
        ipLabel.setStyle("-fx-text-fill:#00ff00");
        Label serviceLabel = new Label("【服务】：" + service.getName());
        serviceLabel.setStyle("-fx-text-fill:#00ff00");
        Label versionLabel = new Label("【版本】：" + service.getVersion());
        versionLabel.setStyle("-fx-text-fill:#00ff00");
        Label bannerLabel = new Label("【Banner】：" + service.getBanner());
        bannerLabel.setWrapText(false);
        bannerLabel.setStyle("-fx-text-fill:#00ff00");
        bannerLabel.setTextOverrun(OverrunStyle.CENTER_ELLIPSIS);
        if (isShowIp) {
            box.getChildren().addAll(portLabel, ipLabel, serviceLabel, versionLabel, bannerLabel);
        } else {
            box.getChildren().addAll(portLabel, serviceLabel, versionLabel, bannerLabel);
        }
        box.setStyle("-fx-border-width: 1; -fx-border-insets: 5; -fx-border-style: dashed; -fx-border-color: green;");
        box.setPadding(new Insets(5.0d));
        box.setPrefWidth(600.0d);
        box.setSpacing(10.0d);
        box.setUserData(Integer.valueOf(service.getId()));
        VBox.setMargin(box, new Insets(10.0d, 0.0d, 0.0d, 0.0d));
        flowPane.getChildren().add(box);
        box.setOnContextMenuRequested(event -> {
            this.serviceContextMenu.setUserData(service);
            this.serviceContextMenu.show(box.getScene().getWindow(), event.getScreenX() + 5.0d, event.getScreenY() + 5.0d);
        });
        box.hoverProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue.booleanValue()) {
                setBoxBackground(box);
            } else {
                removeBoxBackground(box);
            }
        });
    }

    /**
     * 新增 addServiceBox 相关数据或状态。
     *
     * @param service service 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    private VBox addServiceBox(Service service) throws Exception {
        if (serviceBoxExists(service)) {
            return null;
        }
        VBox box = new VBox();
        ImageView hostItem = new ImageView();
        Image hostIcon = new Image((InputStream) new ByteArrayInputStream(Utils.getResourceData("com/feishu/client/resource/host.png")));
        hostItem.setImage(hostIcon);
        hostItem.setFitHeight(30.0d);
        hostItem.setPreserveRatio(true);
        Label serviceInfo = new Label(service.getPort() + "/" + service.getName());
        serviceInfo.setStyle("-fx-text-fill:#00ff00");
        box.getChildren().add(hostItem);
        box.getChildren().add(serviceInfo);
        box.setPadding(new Insets(10.0d));
        box.setAlignment(Pos.CENTER);
        box.setOnContextMenuRequested(event -> {
            this.serviceContextMenu.setUserData(service);
            this.serviceContextMenu.show(box.getScene().getWindow(), event.getScreenX() + 5.0d, event.getScreenY() + 5.0d);
            event.consume();
        });
        box.setOnMouseEntered(event2 -> {
            VBox v = (VBox) event2.getSource();
            v.setStyle("-fx-background-color:green");
        });
        box.setOnMouseExited(event3 -> {
            VBox v = (VBox) event3.getSource();
            v.setStyle("-fx-background-color:black");
        });
        box.setOnMouseClicked(event4 -> {
            if (event4.getClickCount() == 2) {
                event4.consume();
            }
        });
        this.serviceFlowPane.getChildren().add(box);
        return box;
    }

    /**
     * 设置 setBoxBackground 相关数据或状态。
     *
     * @param box box 参数
     */
    private void setBoxBackground(VBox box) {
        box.setStyle("-fx-background-color:green;-fx-border-width: 1; -fx-border-insets: 5; -fx-border-style: dashed; -fx-border-color: pink;");
    }

    /**
     * 移除 removeBoxBackground 相关数据或状态。
     *
     * @param box box 参数
     */
    private void removeBoxBackground(VBox box) {
        box.setStyle("-fx-background-color:black;-fx-border-width: 1; -fx-border-insets: 5; -fx-border-style: dashed; -fx-border-color: green;");
    }

    /**
     * 设置 setLabelBackground 相关数据或状态。
     *
     * @param label label 参数
     */
    private void setLabelBackground(Label label) {
        label.setStyle("-fx-background-color:green;-fx-text-fill:#00ff00;");
    }

    /**
     * 移除 removeLabelBackground 相关数据或状态。
     *
     * @param label label 参数
     */
    private void removeLabelBackground(Label label) {
        label.setStyle("-fx-background-color:black;-fx-text-fill:#00ff00;");
    }

    /**
     * 新增 addHost 相关数据或状态。
     *
     * @param ip ip 参数
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public void addHost(String ip) throws Exception {
        Host host = new Host();
        host.setIp(ip);
        host.setShellId(this.shellID);
        host.setAddTime(Utils.getCurrentDate());
        try {
            addHostDB(host);
        } catch (AlreadyExistException e) {
        }
        addHostBox(ip);
    }

    /**
     * 新增 addHostDB 相关数据或状态。
     *
     * @param host host 参数
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    private void addHostDB(Host host) throws Exception {
        host.setShellId(this.shellID);
        this.hostDao.addEntity(host);
    }

    /**
     * 新增 addHostBox 相关数据或状态。
     *
     * @param IPAddress IPAddress 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    private VBox addHostBox(String IPAddress) throws Exception {
        if (hostBoxExists(IPAddress)) {
            return null;
        }
        Host host = new Host();
        host.setIp(IPAddress);
        host.setAddTime(Utils.getCurrentDate());
        VBox box = new VBox();
        ImageView hostItem = new ImageView();
        Image hostIcon = new Image((InputStream) new ByteArrayInputStream(Utils.getResourceData("com/feishu/client/resource/host.png")));
        hostItem.setImage(hostIcon);
        hostItem.setFitHeight(30.0d);
        hostItem.setPreserveRatio(true);
        Label hostIP = new Label(IPAddress);
        hostIP.setStyle("-fx-text-fill:#00ff00");
        box.getChildren().add(hostItem);
        box.getChildren().add(hostIP);
        box.setPadding(new Insets(10.0d));
        box.setAlignment(Pos.CENTER);
        box.setOnContextMenuRequested(event -> {
            this.hostContextMenu.setUserData(IPAddress);
            this.hostContextMenu.show(box.getScene().getWindow(), event.getScreenX() + 5.0d, event.getScreenY() + 5.0d);
            event.consume();
        });
        box.setOnMouseEntered(event2 -> {
            VBox v = (VBox) event2.getSource();
            v.setStyle("-fx-background-color:green");
        });
        box.setOnMouseExited(event3 -> {
            VBox v = (VBox) event3.getSource();
            v.setStyle("-fx-background-color:black");
        });
        box.setOnMouseClicked(event4 -> {
            if (event4.getClickCount() == 2) {
                event4.consume();
                try {
                    expandHost(IPAddress);
                    switchAssetPane("detail");
                } catch (Exception e) {
                    e.printStackTrace();
                    this.statusLabel.setText("主机详情初始化失败。");
                }
            }
        });
        this.hostFlowPane.getChildren().add(box);
        return box;
    }

    /**
     * 处理 delHost 业务逻辑。
     *
     * @param ip ip 参数
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    private void delHost(String ip) throws Exception {
        Host host = new Host();
        host.setIp(ip);
        delHostDB(host);
        delHostBox(host);
    }

    /**
     * 处理 delHostDB 业务逻辑。
     *
     * @param host host 参数
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    private void delHostDB(Host host) throws Exception {
        this.hostDao.deleteHostByIp(host.getIp());
    }

    /**
     * 处理 delHostBox 业务逻辑。
     *
     * @param host host 参数
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    private void delHostBox(Host host) throws Exception {
        Node node = getHostBoxByIp(host.getIp());
        this.hostFlowPane.getChildren().remove(node);
    }

    /**
     * 获取 getLocalIpArr 相关数据或状态。
     *
     * @return 处理后的结果数据
     */
    private String[] getLocalIpArr() {
        List<String> ipList = new ArrayList<>();
        String[] localIpArr = this.basicInfoMap.get("localIp").split(" ");
        for (String ip : localIpArr) {
            if (Utils.checkIP(ip)) {
                ipList.add(ip);
            }
        }
        return (String[]) ipList.toArray(new String[0]);
    }

    /**
     * 解码 decodeEntity 相关数据或状态。
     *
     * @param object object 参数
     */
    public void decodeEntity(JSONObject object) {
        for (String key : object.keySet()) {
            String value = object.optString(key, "");
            object.put(key, new String(Base64.getDecoder().decode(value)));
        }
    }

    /**
     * 加载 loadTunnelFlowView 相关数据或状态。
     *
     * @param initDead initDead 参数
     */
    private void loadTunnelFlowView(boolean initDead) {
        try {
            List<Tunnel> tunnelList = this.tunnelDao.findTunnelByShellId(this.shellID);
            for (Tunnel tunnel : tunnelList) {
                if (initDead) {
                    tunnel.setStatus(com.feishu.client.core.Constants.TUNNEL_STATUS_DEAD);
                    this.tunnelDao.updateStatus(this.shellID, tunnel);
                }
                addTunnelBox(tunnel);
            }
        } catch (Exception exception) {
            exception.printStackTrace();
        }
    }

    /**
     * 初始化 initTunnelFlowView 相关数据或状态。
     *
     */
    private void initTunnelFlowView() {
        loadTunnelFlowView(true);
    }

    /**
     * 处理 refreshTunnelFlowView 业务逻辑。
     *
     */
    private void refreshTunnelFlowView() {
        loadTunnelFlowView(false);
    }

    /**
     * 初始化 initBShellView 相关数据或状态。
     *
     */
    private void initBShellView() {
        loadBShellList();
        initBShellBoxContextMenu();
        initBShellConsole();
    }

    /**
     * 初始化 initBShellConsole 相关数据或状态。
     *
     */
    private void initBShellConsole() {
        this.bShellConsoleTextArea.setText(" __      __       .__                                  __           __________  _________.__           .__  .__   \n/  \\    /  \\ ____ |  |   ____  ____   _____   ____   _/  |_  ____   \\______   \\/   _____/|  |__   ____ |  | |  |  \n\\   \\/\\/   // __ \\|  | _/ ___\\/  _ \\ /     \\_/ __ \\  \\   __\\/  _ \\   |    |  _/\\_____  \\ |  |  \\_/ __ \\|  | |  |  \n \\        /\\  ___/|  |_\\  \\__(  <_> )  Y Y  \\  ___/   |  | (  <_> )  |    |   \\/        \\|   Y  \\  ___/|  |_|  |__\n  \\__/\\  /  \\___  >____/\\___  >____/|__|_|  /\\___  >  |__|  \\____/   |______  /_______  /|___|  /\\___  >____/____/\n       \\/       \\/          \\/            \\/     \\/                         \\/        \\/      \\/     \\/           \n\nBShell >");
        initConsoleTextArea();
    }

    /**
     * 打开 openBShellConsole 相关数据或状态。
     *
     * @param bShell bShell 参数
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    private void openBShellConsole(BShell bShell) throws Exception {
        this.currentConsoleShellService = getChildShellService(bShell);
        boolean result = this.currentConsoleShellService.doConnect();
        if (result) {
            JSONObject responseObj = this.currentConsoleShellService.getBasicInfo(Utils.getRandomString(new Random().nextInt(20)));
            if (responseObj.get("status").equals("success")) {
                this.statusLabel.setText("BShell连接成功。");
            }
        }
    }

    /**
     * 获取 getCurrentCmd 相关数据或状态。
     *
     * @return 处理后的结果数据
     */
    private String getCurrentCmd() {
        int lineCount = this.bShellConsoleTextArea.getParagraphs().size();
        String lastLine = this.bShellConsoleTextArea.getParagraphs().get(lineCount - 1).toString();
        if (lastLine.trim().length() == 0) {
            lastLine = this.bShellConsoleTextArea.getParagraphs().get(lineCount - 2).toString();
        }
        int cmdStart = lastLine.indexOf(">") + 1;
        String cmd = lastLine.substring(cmdStart).trim();
        return cmd;
    }

    /**
     * 移除 removeCurrentCmd 相关数据或状态。
     *
     */
    private void removeCurrentCmd() {
        int lineCount = this.bShellConsoleTextArea.getParagraphs().size();
        String lastLine = this.bShellConsoleTextArea.getParagraphs().get(lineCount - 1).toString();
        if (lastLine.trim().length() == 0) {
            lastLine = this.bShellConsoleTextArea.getParagraphs().get(lineCount - 2).toString();
        }
        int cmdStart = lastLine.indexOf(">") + 1;
        String cmd = lastLine.substring(cmdStart).trim();
        int totalLength = this.bShellConsoleTextArea.getText().length();
        this.bShellConsoleTextArea.deleteText(totalLength - cmd.length(), totalLength);
    }

    /**
     * 初始化 initConsoleTextArea 相关数据或状态。
     *
     */
    private void initConsoleTextArea() {
        this.bShellConsoleTextArea.setOnKeyPressed(keyEvent -> {
            String shellResult;
            KeyCode keyCode = keyEvent.getCode();
            if (keyCode == KeyCode.BACK_SPACE && getCurrentCmd().equals("")) {
                keyEvent.consume();
            }
            if (keyCode == KeyCode.ENTER) {
                String command = getCurrentCmd();
                keyEvent.consume();
                this.statusLabel.setText("[!]正在执行操作，请稍后……");
                this.bShellConsoleTextArea.appendText("\n请稍后……\n");
                try {
                    this.consoleService.addHistory(command);
                    shellResult = this.consoleService.parseCommand(command);
                } catch (Exception e) {
                    e.printStackTrace();
                    shellResult = "命令不正确\nBShell >";
                }
                this.statusLabel.setText("操作已完成。");
                this.bShellConsoleTextArea.appendText(shellResult);
                return;
            }
            if (keyCode == KeyCode.KP_UP || keyCode == KeyCode.UP) {
                removeCurrentCmd();
                String historyCmd = this.consoleService.loadHistoryCmd(com.feishu.client.core.Constants.HISTORY_DIRECTION_UP);
                this.bShellConsoleTextArea.appendText(historyCmd);
                keyEvent.consume();
                return;
            }
            if (keyCode == KeyCode.KP_DOWN || keyCode == KeyCode.DOWN) {
                removeCurrentCmd();
                String historyCmd2 = this.consoleService.loadHistoryCmd(com.feishu.client.core.Constants.HISTORY_DIRECTION_DOWN);
                this.bShellConsoleTextArea.appendText(historyCmd2);
                keyEvent.consume();
            }
        });
    }

    /**
     * 获取 getChildList 相关数据或状态。
     *
     * @param childShellEntity childShellEntity 参数
     * @param bShell bShell 参数
     * @return 处理后的结果数据
     */
    private List getChildList(JSONObject childShellEntity, BShell bShell) {
        Map<String, Object> map = new HashMap<>();
        map.put("childShellEntity", childShellEntity);
        map.put("bShell", bShell);
        List<Map<String, Object>> childList = new ArrayList<>();
        if (this.currentShellService.getChildList() != null) {
            childList.addAll(this.currentShellService.getChildList());
        }
        childList.add(map);
        return childList;
    }

    /**
     * 获取 getChildShellEntity 相关数据或状态。
     *
     * @param bShell bShell 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    private JSONObject getChildShellEntity(BShell bShell) throws Exception {
        JSONObject shellObj = new JSONObject(bShell.getBody().trim());
        String url = shellObj.getString("target");
        String scriptType = shellObj.getString("type");
        JSONObject childShellEntity = new JSONObject(this.shellEntity);
        childShellEntity.put("url", url);
        childShellEntity.put("type", scriptType);
        childShellEntity.put("password", this.shellEntity.get("password"));
        childShellEntity.put("bShell", bShell);
        return childShellEntity;
    }

    /**
     * 获取 getChildShellService 相关数据或状态。
     *
     * @param bShell bShell 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    private ShellService getChildShellService(BShell bShell) throws Exception {
        JSONObject childShellEntity = getChildShellEntity(bShell);
        Map<String, Object> childObj = new HashMap<>();
        childObj.put("childShellEntity", childShellEntity);
        childObj.put("bShell", bShell);
        List<Map<String, Object>> childList = getChildList(childShellEntity, bShell);
        ShellService childShellService = new ShellService(this.shellEntity, childList);
        return childShellService;
    }

    /**
     * 打开 openBShellGui 相关数据或状态。
     *
     * @param bShell bShell 参数
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    private void openBShellGui(BShell bShell) throws Exception {
        JSONObject childShellEntity = getChildShellEntity(bShell);
        List<Map<String, Object>> childList = getChildList(childShellEntity, bShell);
        this.childMainWindowController.init(this.shellEntity, bShell, this.shellManager, null, childList);
    }

    /**
     * 处理 showAddBShellPane 业务逻辑。
     *
     * @param IPAddress IPAddress 参数
     */
    private void showAddBShellPane(String IPAddress) {
        Alert inputDialog = Utils.getAlert(Alert.AlertType.NONE);
        inputDialog.setTitle("添加BShell");
        inputDialog.setWidth(800.0d);
        inputDialog.setResizable(true);
        Window window = inputDialog.getDialogPane().getScene().getWindow();
        window.setOnCloseRequest(e -> {
            window.hide();
        });
        GridPane proxyGridPane = new GridPane();
        proxyGridPane.setPrefWidth(600.0d);
        proxyGridPane.setVgap(15.0d);
        ColumnConstraints firstColConfig = new ColumnConstraints();
        firstColConfig.setPercentWidth(20.0d);
        firstColConfig.setFillWidth(true);
        ColumnConstraints secondColConfig = new ColumnConstraints();
        secondColConfig.setPercentWidth(80.0d);
        secondColConfig.setFillWidth(true);
        proxyGridPane.getColumnConstraints().addAll(firstColConfig, secondColConfig);
        proxyGridPane.setPadding(new Insets(20.0d, 20.0d, 0.0d, 10.0d));
        Label typeLabel = new Label("类型：");
        ComboBox typeCombo = new ComboBox();
        typeCombo.setItems(FXCollections.observableArrayList("TCP", "HTTP"));
        typeCombo.getSelectionModel().select(0);
        ComboBox scriptTypeCombo = new ComboBox();
        scriptTypeCombo.setItems(FXCollections.observableArrayList("jsp", "php", "aspx", "asp"));
        scriptTypeCombo.getSelectionModel().select(0);
        new Label("名称：");
        TextField nameText = new TextField();
        nameText.setText(IPAddress.replace(AppConstants.PACKAGE_SEPARATOR, "_"));
        Label targetLabel = new Label("目标地址：");
        TextField targetText = new TextField();
        targetText.setText(IPAddress);
        targetText.textProperty().addListener((observable, oldValue, newValue) -> {
            if (typeCombo.getSelectionModel().getSelectedIndex() == com.feishu.client.core.Constants.BSHELL_TYPE_HTTP) {
                try {
                    URL url = new URL(targetText.getText().trim());
                    String extension = url.getPath().substring(url.getPath().lastIndexOf(AppConstants.PACKAGE_SEPARATOR) + 1).toLowerCase();
                    for (int i = 0; i < scriptTypeCombo.getItems().size(); i++) {
                        if (extension.toLowerCase().equals(scriptTypeCombo.getItems().get(i))) {
                            scriptTypeCombo.getSelectionModel().select(i);
                        }
                    }
                } catch (Exception e2) {
                }
            }
        });
        Label portLabel = new Label("端口：");
        TextField portText = new TextField();
        Label targetKeyLabel = new Label("密码：");
        TextField targetKeyText = new TextField();
        targetKeyText.setText(this.shellEntity.getString("password") + "(与主Shell密码一致)");
        targetKeyText.setDisable(true);
        typeCombo.setOnAction(e2 -> {
            if (typeCombo.getSelectionModel().getSelectedIndex() == 0) {
                targetText.setText(IPAddress);
                targetText.setPromptText("请输入目标IP地址……");
                portLabel.setText("端口：");
                proxyGridPane.getChildren().remove(scriptTypeCombo);
                proxyGridPane.add(portText, 1, 3);
                return;
            }
            targetText.setText("");
            targetText.setPromptText("请输入BShell Url……");
            portLabel.setText("脚本类型：");
            proxyGridPane.getChildren().remove(portText);
            proxyGridPane.add(scriptTypeCombo, 1, 3);
        });
        Button cancelBtn = new Button("取消");
        Button saveBtn = new Button("保存");
        saveBtn.setDefaultButton(true);
        saveBtn.setOnAction(saveEvent -> {
            int bShellType = typeCombo.getSelectionModel().getSelectedIndex();
            String target = targetText.getText();
            String targetIp = target;
            if (bShellType == com.feishu.client.core.Constants.BSHELL_TYPE_HTTP) {
                try {
                    targetIp = new URL(target).getHost();
                } catch (MalformedURLException malformedUrlException) {
                    Utils.showErrorMessage("错误", "URL格式不正确");
                    return;
                }
            }
            if (!Utils.checkIP(targetIp)) {
                Utils.showErrorMessage("错误", "IP格式不正确");
                return;
            }
            BShell bShell = new BShell();
            bShell.setType(bShellType);
            bShell.setName(nameText.getText().trim());
            try {
                Host childHost = this.hostDao.findHostByShellIdAndIp(this.shellID, targetIp);
                if (childHost == null) {
                    Host childHost2 = new Host();
                    childHost2.setIp(targetIp);
                    childHost2.setShellId(this.shellID);
                    childHost2.setAddTime(Utils.getCurrentDate());
                    childHost2.setComment("来源：手动添加BShell");
                    this.hostDao.addEntity(childHost2);
                    addHostBox(targetIp);
                    childHost = this.hostDao.findHostByShellIdAndIp(this.shellID, targetIp);
                }
                bShell.setHostId(childHost.getId());
                JSONObject bShellBody = new JSONObject();
                if (bShellType == com.feishu.client.core.Constants.BSHELL_TYPE_TCP) {
                    bShellBody.put("target", target + ":" + portText.getText());
                    bShellBody.put("type", "native");
                } else if (bShellType == com.feishu.client.core.Constants.BSHELL_TYPE_HTTP) {
                    bShellBody.put("target", target);
                    bShellBody.put("type", scriptTypeCombo.getValue());
                }
                bShell.setBody(bShellBody.toString());
                bShell.setStatus(com.feishu.client.core.Constants.BSHELL_STATUS_DEAD);
                try {
                    this.bShellDao.addEntity(bShell);
                    addBShellBox(bShell);
                    this.statusLabel.setText("BShell 添加成功。");
                } catch (AlreadyExistException e4) {
                    this.statusLabel.setText("该BShell已存在。");
                } catch (Exception exception) {
                    this.statusLabel.setText("BShell 添加失败：" + exception.getMessage());
                    exception.printStackTrace();
                }
                inputDialog.getDialogPane().getScene().getWindow().hide();
            } catch (Exception e5) {
                Utils.showErrorMessage("错误", "BShell添加失败。");
            }
        });
        cancelBtn.setOnAction(e4 -> {
            inputDialog.getDialogPane().getScene().getWindow().hide();
        });
        proxyGridPane.add(typeLabel, 0, 1);
        proxyGridPane.add(typeCombo, 1, 1);
        proxyGridPane.add(targetLabel, 0, 2);
        proxyGridPane.add(targetText, 1, 2);
        proxyGridPane.add(portLabel, 0, 3);
        proxyGridPane.add(portText, 1, 3);
        proxyGridPane.add(targetKeyLabel, 0, 4);
        proxyGridPane.add(targetKeyText, 1, 4);
        HBox buttonBox = new HBox();
        buttonBox.setSpacing(20.0d);
        buttonBox.setAlignment(Pos.CENTER);
        buttonBox.getChildren().add(cancelBtn);
        buttonBox.getChildren().add(saveBtn);
        GridPane.setColumnSpan(buttonBox, 2);
        proxyGridPane.add(buttonBox, 0, 5);
        inputDialog.getDialogPane().setContent(proxyGridPane);
        inputDialog.showAndWait();
    }

    /**
     * 处理 showCustomServiceScan 业务逻辑。
     *
     */
    private void showCustomServiceScan() {
        Alert inputDialog = Utils.getAlert(Alert.AlertType.NONE);
        inputDialog.setTitle("自定义扫描");
        inputDialog.setWidth(800.0d);
        inputDialog.setResizable(true);
        Window window = inputDialog.getDialogPane().getScene().getWindow();
        window.setOnCloseRequest(e -> {
            window.hide();
        });
        GridPane customServiceGridPane = new GridPane();
        customServiceGridPane.setPrefWidth(600.0d);
        customServiceGridPane.setVgap(15.0d);
        ColumnConstraints firstColConfig = new ColumnConstraints();
        firstColConfig.setPercentWidth(20.0d);
        firstColConfig.setFillWidth(true);
        ColumnConstraints secondColConfig = new ColumnConstraints();
        secondColConfig.setPercentWidth(80.0d);
        secondColConfig.setFillWidth(true);
        customServiceGridPane.getColumnConstraints().addAll(firstColConfig, secondColConfig);
        customServiceGridPane.setPadding(new Insets(20.0d, 20.0d, 0.0d, 10.0d));
        Label targetIp = new Label("目标IP列表");
        targetIp.setAlignment(Pos.CENTER_RIGHT);
        TextArea targetIpTxt = new TextArea();
        targetIpTxt.setPrefHeight(50.0d);
        Label targetPort = new Label("目标端口列表");
        targetPort.setAlignment(Pos.CENTER_RIGHT);
        TextArea targetPortTxt = new TextArea();
        targetPortTxt.setPrefHeight(50.0d);
        Label threadNumLabel = new Label("线程数量");
        TextField threadNumTxt = new TextField();
        threadNumTxt.setTextFormatter(new TextFormatter<>(new NumberStringConverter()));
        Button confirmBtn = new Button("确认");
        Button cancelBtn = new Button("取消");
        confirmBtn.setOnAction(event -> {
            String ipList = targetIpTxt.getText();
            String portList = targetPortTxt.getText();
            String threadNum = threadNumTxt.getText();
            scanService(ipList, portList, threadNum);
            inputDialog.getDialogPane().getScene().getWindow().hide();
        });
        cancelBtn.setOnAction(e2 -> {
            inputDialog.getDialogPane().getScene().getWindow().hide();
        });
        customServiceGridPane.add(targetIp, 0, 0);
        customServiceGridPane.add(targetIpTxt, 1, 0);
        customServiceGridPane.add(targetPort, 0, 1);
        customServiceGridPane.add(targetPortTxt, 1, 1);
        customServiceGridPane.add(threadNumLabel, 0, 2);
        customServiceGridPane.add(threadNumTxt, 1, 2);
        HBox buttonBox = new HBox();
        buttonBox.setSpacing(20.0d);
        buttonBox.setAlignment(Pos.CENTER);
        buttonBox.getChildren().add(cancelBtn);
        buttonBox.getChildren().add(confirmBtn);
        GridPane.setColumnSpan(buttonBox, 2);
        customServiceGridPane.add(buttonBox, 0, 3);
        inputDialog.getDialogPane().setContent(customServiceGridPane);
        inputDialog.showAndWait();
    }

    /**
     * 获取 getLocalIpRange 相关数据或状态。
     *
     * @param multiline multiline 参数
     * @return 处理后的结果数据
     */
    private String getLocalIpRange(boolean multiline) {
        String range = "";
        for (String ip : getLocalIpArr()) {
            String start = ip.substring(0, ip.lastIndexOf(AppConstants.PACKAGE_SEPARATOR)) + ".1";
            String stop = ip.substring(0, ip.lastIndexOf(AppConstants.PACKAGE_SEPARATOR)) + ".254";
            range = range + start + AppConstants.HYPHEN + stop + ",";
            if (multiline) {
                range = range + StaticUtils.EOL_LF;
            }
        }
        return range.endsWith(",") ? range.substring(0, range.length() - 1) : range;
    }

    /**
     * 处理 filter 业务逻辑。
     *
     * @param type type 参数
     * @param keyword keyword 参数
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    private void filter(String type, String keyword) throws Exception {
        if (type.equals("host")) {
            List<Host> hostList = this.hostDao.searchHostByShellIdAndIpOrComment(this.shellID, keyword);
            loadHosts(hostList);
        } else if (type.equals(AppConstants.FIELD_SERVICE)) {
            List<Service> serviceList = this.serviceDao.searchServiceByShellIdAndNameOrPort(this.shellID, keyword);
            loadServices(serviceList);
        }
    }
}
