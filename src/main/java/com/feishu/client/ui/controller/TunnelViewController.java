package com.feishu.client.ui.controller;

import com.unboundid.util.StaticUtils;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.nio.channels.ServerSocketChannel;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import javafx.application.Platform;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.Toggle;
import javafx.scene.control.ToggleGroup;
import com.feishu.client.core.AppConstants;
import com.feishu.client.core.IShellService;
import com.feishu.client.service.TunnelService;
import com.feishu.client.service.callback.ITunnelCallBack;
import com.feishu.client.utils.CipherUtils;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * 处理隧道视图界面的交互逻辑。
 */
public class TunnelViewController {

    @FXML
    private Button createPortMapBtn;

    @FXML
    private Button createSocksBtn;

    @FXML
    private Button createReversePortMapBtn;

    @FXML
    private Label portMapListenIPLabel;

    @FXML
    private Label portMapListenPortLabel;

    @FXML
    private Label portMapDescLabel;

    @FXML
    private Label socksListenIPLabel;

    @FXML
    private Label socksListenPortLabel;

    @FXML
    private Label socksDescLabel;

    @FXML
    private TextArea tunnelLogTextarea;

    @FXML
    private RadioButton portmapVPSRadio;

    @FXML
    private RadioButton portmapHTTPRadio;

    @FXML
    private RadioButton socksVPSRadio;

    @FXML
    private RadioButton socksHTTPRadio;

    @FXML
    private TextField portMapTargetIPText;

    @FXML
    private TextField portMapTargetPortText;

    @FXML
    private TextField portMapIPText;

    @FXML
    private TextField portMapPortText;

    @FXML
    private TextField socksIPText;

    @FXML
    private TextField socksPortText;

    @FXML
    private TextField reversePortMapIPText;

    @FXML
    private TextField reversePortMapPortText;
    private IShellService currentShellService;
    private JSONObject shellEntity;
    private JSONObject effectShellEntity;
    private Map<String, String> basicInfoMap;
    private List<Thread> workList;
    private Label statusLabel;
    private ProxyTunnelWorker proxyTunnelWorker;
    private ITunnelCallBack callBack;
    private TunnelService tunnelService;
    private ServerSocketChannel localPortMapSocket;
    private List<Thread> reversePortMapThreadList = new ArrayList();
    private List<ReversePortMapWorker> reversePortMapWorkers = new ArrayList();
    private BlockingQueue logRecordQueue = new LinkedBlockingQueue(30);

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
        this.effectShellEntity = shellService.getEffectShellEntity();
        this.basicInfoMap = basicInfoMap;
        this.workList = workList;
        this.statusLabel = statusLabel;
        this.tunnelService = new TunnelService(this.currentShellService, this.workList, prepareCallBack());
        initTunnelView();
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
                TunnelViewController.this.logRecordQueue.add("[INFO]" + message + StaticUtils.EOL_LF);
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < TunnelViewController.this.logRecordQueue.size(); i++) {
                    sb.append(TunnelViewController.this.logRecordQueue.poll());
                }
                Platform.runLater(() -> {
                    TunnelViewController.this.appendLogRecord("[INFO]" + message + StaticUtils.EOL_LF);
                });
            }

            /**
             * 处理 onError 业务逻辑。
             *
             * @param message message 参数
             */
            @Override // com.feishu.client.service.callback.ITunnelCallBack
            public void onError(String message) {
                TunnelViewController.this.logRecordQueue.add("[ERROR]" + message + StaticUtils.EOL_LF);
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < TunnelViewController.this.logRecordQueue.size(); i++) {
                    sb.append(TunnelViewController.this.logRecordQueue.poll());
                }
                Platform.runLater(() -> {
                    TunnelViewController.this.appendLogRecord("[ERROR]" + message + StaticUtils.EOL_LF);
                });
            }
        };
        return callBack;
    }

    /**
     * 初始化 initTunnelView 相关数据或状态。
     *
     */
    private void initTunnelView() {
        final ToggleGroup portmapTypeGroup = new ToggleGroup();
        this.portmapVPSRadio.setToggleGroup(portmapTypeGroup);
        this.portmapHTTPRadio.setToggleGroup(portmapTypeGroup);
        this.portmapVPSRadio.setUserData("remote");
        this.portmapHTTPRadio.setUserData("local");
        ToggleGroup socksTypeGroup = new ToggleGroup();
        this.socksVPSRadio.setToggleGroup(socksTypeGroup);
        this.socksHTTPRadio.setToggleGroup(socksTypeGroup);
        this.socksVPSRadio.setUserData("remote");
        this.socksHTTPRadio.setUserData("local");
        portmapTypeGroup.selectedToggleProperty().addListener(new ChangeListener<Toggle>() {
            /**
             * 处理 changed 业务逻辑。
             *
             * @param ov ov 参数
             * @param oldToggle oldToggle 参数
             * @param newToggle newToggle 参数
             */
            @Override // javafx.beans.value.ChangeListener
            public void changed(ObservableValue<? extends Toggle> ov, Toggle oldToggle, Toggle newToggle) {
                if (portmapTypeGroup.getSelectedToggle() != null) {
                    String portMapType = newToggle.getUserData().toString();
                    if (portMapType.equals("local")) {
                        TunnelViewController.this.portMapDescLabel.setText("*提供基于HTTP隧道的单端口映射，将远程目标内网端口映射到本地，适用于目标不能出网的情况。");
                        TunnelViewController.this.portMapListenIPLabel.setText("本地监听IP地址：");
                        TunnelViewController.this.portMapListenPortLabel.setText("本地监听端口：");
                        TunnelViewController.this.portMapIPText.setText("0.0.0.0");
                        return;
                    }
                    if (portMapType.equals("remote")) {
                        TunnelViewController.this.portMapDescLabel.setText("*提供基于VPS中转的单端口映射，将远程目标内网端口映射到VPS，目标机器需要能出网。");
                        TunnelViewController.this.portMapListenIPLabel.setText("VPS监听IP地址：");
                        TunnelViewController.this.portMapListenPortLabel.setText("VPS监听端口：");
                        TunnelViewController.this.portMapIPText.setText("124.70.138.134");
                    }
                }
            }
        });
        this.portMapListenIPLabel.setText("VPS监听IP地址：");
        this.portMapListenPortLabel.setText("VPS监听端口：");
        socksTypeGroup.selectedToggleProperty().addListener(new ChangeListener<Toggle>() {
            /**
             * 处理 changed 业务逻辑。
             *
             * @param ov ov 参数
             * @param oldToggle oldToggle 参数
             * @param newToggle newToggle 参数
             */
            @Override // javafx.beans.value.ChangeListener
            public void changed(ObservableValue<? extends Toggle> ov, Toggle oldToggle, Toggle newToggle) {
                if (portmapTypeGroup.getSelectedToggle() != null) {
                    String portMapType = newToggle.getUserData().toString();
                    if (portMapType.equals("local")) {
                        TunnelViewController.this.socksDescLabel.setText("*提供基于HTTP隧道的全局socks代理，将远程目标内网的socks代理服务开到本地，适用于目标不能出网的情况。");
                        TunnelViewController.this.socksListenIPLabel.setText("本地监听IP地址：");
                        TunnelViewController.this.socksListenPortLabel.setText("本地监听端口：");
                        TunnelViewController.this.socksIPText.setText("0.0.0.0");
                        return;
                    }
                    if (portMapType.equals("remote")) {
                        TunnelViewController.this.socksDescLabel.setText("*提供基于VPS中转的全局socks代理，将远程目标内网的socks代理服务开到外网VPS，目标机器需要能出网。");
                        TunnelViewController.this.socksListenIPLabel.setText("VPS监听IP地址：");
                        TunnelViewController.this.socksListenPortLabel.setText("VPS监听端口：");
                        TunnelViewController.this.socksIPText.setText("124.70.138.134");
                    }
                }
            }
        });
        this.createPortMapBtn.setOnAction(event -> {
            if (this.createPortMapBtn.getText().equals("开启")) {
                RadioButton currentTypeRadio = (RadioButton) portmapTypeGroup.getSelectedToggle();
                if (currentTypeRadio.getUserData().toString().equals("local")) {
                    createLocalPortMap();
                    return;
                } else {
                    if (currentTypeRadio.getUserData().toString().equals("remote")) {
                        createRemotePortMap();
                        return;
                    }
                    return;
                }
            }
            RadioButton currentTypeRadio2 = (RadioButton) portmapTypeGroup.getSelectedToggle();
            if (currentTypeRadio2.getUserData().toString().equals("local")) {
                stoplocalPortMap();
            } else if (currentTypeRadio2.getUserData().toString().equals("remote")) {
                stopRemotePortMap();
            }
        });
        this.createReversePortMapBtn.setOnAction(event2 -> {
            String listenIP = this.reversePortMapIPText.getText().trim();
            String listenPort = this.reversePortMapPortText.getText().trim();
            if (this.createReversePortMapBtn.getText().equals("开启")) {
                this.createReversePortMapBtn.setText("关闭");
                startReversePortMap(listenIP, listenPort);
            } else {
                this.createReversePortMapBtn.setText("开启");
                stopReversePortMap(listenIP, listenPort);
            }
        });
        this.createSocksBtn.setOnAction(event3 -> {
            if (this.createSocksBtn.getText().equals("开启")) {
                RadioButton currentTypeRadio = (RadioButton) socksTypeGroup.getSelectedToggle();
                if (currentTypeRadio.getUserData().toString().equals("local")) {
                    createLocalSocks();
                    return;
                } else {
                    if (currentTypeRadio.getUserData().toString().equals("remote")) {
                        createRemoteSocks();
                        return;
                    }
                    return;
                }
            }
            RadioButton currentTypeRadio2 = (RadioButton) socksTypeGroup.getSelectedToggle();
            if (currentTypeRadio2.getUserData().toString().equals("local")) {
                stopLocalSocks();
            } else if (currentTypeRadio2.getUserData().toString().equals("remote")) {
                stopRemoteSocks();
            }
        });
    }

    /**
     * 处理 miniLogView 业务逻辑。
     *
     */
    private void miniLogView() {
        int lines = this.tunnelLogTextarea.getText().split(StaticUtils.EOL_LF).length;
        if (lines > 30) {
            this.tunnelLogTextarea.deleteText(0, this.tunnelLogTextarea.getText().indexOf(StaticUtils.EOL_LF));
        }
    }

    /**
     * 处理 appendLogRecord 业务逻辑。
     *
     * @param message message 参数
     */
    public void appendLogRecord(String message) {
        synchronized (this.tunnelLogTextarea) {
            int lines = this.tunnelLogTextarea.getText().split(StaticUtils.EOL_LF).length;
            if (lines > 30) {
                this.tunnelLogTextarea.deleteText(0, this.tunnelLogTextarea.getText().indexOf(StaticUtils.EOL_LF));
                this.tunnelLogTextarea.appendText(message);
            } else {
                this.tunnelLogTextarea.appendText(message);
            }
        }
    }

    /**
     * 创建 createLocalPortMap 相关数据或状态。
     *
     */
    private void createLocalPortMap() {
        this.createPortMapBtn.setText("关闭");
        String targetIp = this.portMapTargetIPText.getText();
        String targetPort = this.portMapTargetPortText.getText();
        String localIp = this.portMapIPText.getText();
        String localPort = this.portMapPortText.getText();
        this.tunnelService.createLocalPortMap(localIp, localPort, targetIp, targetPort);
    }

    /**
     * 停止 stoplocalPortMap 相关数据或状态。
     *
     */
    private void stoplocalPortMap() {
        this.createPortMapBtn.setText("开启");
        String targetIp = this.portMapTargetIPText.getText();
        String targetPort = this.portMapTargetPortText.getText();
        String localPort = this.portMapPortText.getText();
        this.tunnelService.stoplocalPortMap(localPort, targetIp, targetPort);
    }

    /**
     * 停止 stopRemotePortMap 相关数据或状态。
     *
     */
    private void stopRemotePortMap() {
        this.createPortMapBtn.setText("开启");
        this.tunnelService.stopRemotePortMap();
    }

    /**
     * 创建 createRemotePortMap 相关数据或状态。
     *
     */
    private void createRemotePortMap() {
        this.createPortMapBtn.setText("关闭");
        String targetIp = this.portMapTargetIPText.getText();
        String targetPort = this.portMapTargetPortText.getText();
        String remoteIp = this.portMapIPText.getText();
        String remotePort = this.portMapPortText.getText();
        this.tunnelService.createRemotePortMap(remoteIp, remotePort, targetIp, targetPort);
    }

    /**
     * 创建 createLocalSocks 相关数据或状态。
     *
     */
    private void createLocalSocks() {
        this.createSocksBtn.setText("关闭");
        new HashMap();
        String socksIP = this.socksIPText.getText();
        String socksPort = this.socksPortText.getText();
        this.tunnelService.createLocalSocksProxy(socksIP, socksPort);
    }

    /**
     * 停止 stopLocalSocks 相关数据或状态。
     *
     */
    private void stopLocalSocks() {
        String socksPort = this.socksPortText.getText();
        this.tunnelService.stopLocalSocksProxy(socksPort);
        this.createSocksBtn.setText("开启");
    }

    /**
     * 创建 createRemoteSocks 相关数据或状态。
     *
     */
    private void createRemoteSocks() {
        this.createSocksBtn.setText("关闭");
        String remoteIp = this.socksIPText.getText();
        String remotePort = this.socksPortText.getText();
        this.tunnelService.createRemoteSocks(remoteIp, remotePort);
    }

    /**
     * 停止 stopRemoteSocks 相关数据或状态。
     *
     */
    private void stopRemoteSocks() {
        this.createSocksBtn.setText("开启");
        this.tunnelService.stopRemoteSocks();
    }

    /**
     * 启动 startReversePortMap 相关数据或状态。
     *
     * @param listenIP listenIP 参数
     * @param listenPort listenPort 参数
     */
    private void startReversePortMap(String listenIP, String listenPort) {
        Runnable worker = () -> {
            try {
                Runnable runner = () -> {
                    try {
                        this.currentShellService.createReversePortMap(listenPort);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                };
                Thread createWorker = new Thread(runner);
                createWorker.start();
                Thread.sleep(1000L);
                this.currentShellService.listReversePortMap();
                Map<String, Object> paramMap = new HashMap<>();
                paramMap.put("listenIP", listenIP);
                paramMap.put("listenPort", listenPort);
                ReversePortMapWorker reversePortMapWorkerDaemon = new ReversePortMapWorker("daemon", paramMap);
                Thread reversePortMapWorker = new Thread(reversePortMapWorkerDaemon);
                reversePortMapWorker.start();
                this.reversePortMapWorkers.add(reversePortMapWorkerDaemon);
                this.reversePortMapThreadList.add(reversePortMapWorker);
                this.workList.add(reversePortMapWorker);
                Platform.runLater(() -> {
                    this.tunnelLogTextarea.appendText("[INFO]通信隧道创建成功。\n");
                });
            } catch (Exception e) {
                Platform.runLater(() -> {
                    this.tunnelLogTextarea.appendText("[ERROR]通信隧道创建失败：" + e.getMessage());
                });
            }
        };
        Thread workerThread = new Thread(worker);
        workerThread.start();
        this.workList.add(workerThread);
    }

    /**
     * 停止 stopReversePortMap 相关数据或状态。
     *
     * @param listenIP listenIP 参数
     * @param listenPort listenPort 参数
     */
    private void stopReversePortMap(String listenIP, String listenPort) {
        this.tunnelLogTextarea.appendText("[INFO]正在关闭通信隧道……\n");
        Runnable worker = () -> {
            try {
                for (ReversePortMapWorker reversePortMapWorker : this.reversePortMapWorkers) {
                    reversePortMapWorker.stop();
                }
                for (Thread thread : this.reversePortMapThreadList) {
                    thread.stop();
                }
                this.reversePortMapWorkers.clear();
                JSONObject result = this.currentShellService.stopReversePortMap(listenPort);
                if (result.get("status").equals("success")) {
                    Platform.runLater(() -> {
                        this.tunnelLogTextarea.appendText("[INFO]通信隧道关闭成功。\n");
                    });
                } else {
                    String msg = result.getString("msg");
                    Platform.runLater(() -> {
                        this.tunnelLogTextarea.appendText("[ERROR]通信隧道关闭失败：" + msg + StaticUtils.EOL_LF);
                    });
                }
            } catch (Exception e) {
                Platform.runLater(() -> {
                    this.tunnelLogTextarea.appendText("[ERROR]通信隧道关闭失败：" + e.getMessage() + StaticUtils.EOL_LF);
                });
            }
        };
        Thread workerThread = new Thread(worker);
        workerThread.start();
        this.workList.add(workerThread);
    }

    /**
     * 封装反向端口映射Worker相关逻辑。
     */
    class ReversePortMapWorker implements Runnable {
        private String threadType;
        private Map<String, Object> paramMap;
        private Map<String, Map<String, Object>> socketMetaList = new HashMap();

        public ReversePortMapWorker(String threadType, Map<String, Object> paramMap) {
            this.threadType = threadType;
            this.paramMap = paramMap;
        }

        /**
         * 停止 stop 相关数据或状态。
         *
         */
        public void stop() {
            for (String key : this.socketMetaList.keySet()) {
                Socket socket = (Socket) this.socketMetaList.get(key).get("socket");
                try {
                    socket.close();
                } catch (Exception e) {
                }
            }
            this.socketMetaList = null;
        }

        /**
         * 运行 run 相关数据或状态。
         *
         */
        @Override // java.lang.Runnable
        public void run() {
            if (this.threadType.equals("daemon")) {
                String listenIP = this.paramMap.get("listenIP").toString();
                int listenPort = Integer.parseInt(this.paramMap.get("listenPort").toString());
                while (true) {
                    try {
                        JSONObject result = TunnelViewController.this.currentShellService.listReversePortMap();
                        JSONArray socketArr = new JSONArray(result.getString("msg"));
                        for (int i = 0; i < socketArr.length(); i++) {
                            JSONObject socketObj = socketArr.getJSONObject(i);
                            String socketHash = socketObj.getString("socketHash");
                            if (socketHash.startsWith("reverseportmap_socket") && !this.socketMetaList.containsKey(socketHash)) {
                                HashMap map = new HashMap();
                                map.put("status", "ready");
                                Socket socket = new Socket();
                                socket.connect(new InetSocketAddress(listenIP, listenPort), 5000);
                                socket.setSoTimeout(5000);
                                map.put("status", "connected");
                                map.put("socket", socket);
                                map.put("socketHash", socketHash);
                                this.socketMetaList.put(socketHash, map);
                                Map<String, Object> paramMap = new HashMap<>();
                                paramMap.put("socketMeta", map);
                                ReversePortMapWorker reversePortMapWorkerReader = TunnelViewController.this.new ReversePortMapWorker("read", paramMap);
                                ReversePortMapWorker reversePortMapWorkerWriter = TunnelViewController.this.new ReversePortMapWorker("write", paramMap);
                                TunnelViewController.this.reversePortMapWorkers.add(reversePortMapWorkerReader);
                                TunnelViewController.this.reversePortMapWorkers.add(reversePortMapWorkerWriter);
                                Thread reader = new Thread(reversePortMapWorkerReader);
                                Thread writer = new Thread(reversePortMapWorkerWriter);
                                TunnelViewController.this.reversePortMapThreadList.add(reader);
                                TunnelViewController.this.reversePortMapThreadList.add(writer);
                                TunnelViewController.this.workList.add(reader);
                                TunnelViewController.this.workList.add(writer);
                                reader.start();
                                writer.start();
                            }
                        }
                        Thread.sleep(3000L);
                    } catch (Exception e) {
                        return;
                    }
                }
            } else {
                if (this.threadType.equals("read")) {
                    Map<String, Object> socketMeta = (Map) this.paramMap.get("socketMeta");
                    String socketHash2 = socketMeta.get("socketHash").toString();
                    Socket socket2 = (Socket) socketMeta.get("socket");
                    while (true) {
                        try {
                            Thread.sleep(100L);
                            JSONObject responseObj = TunnelViewController.this.currentShellService.readReversePortMapData(socketHash2);
                            if (responseObj.getString("status").equals("success")) {
                                String msg = responseObj.getString("msg");
                                byte[] data = Base64.getDecoder().decode(msg);
                                socket2.getOutputStream().write(data);
                                socket2.getOutputStream().flush();
                            } else {
                                try {
                                    break;
                                } catch (Exception e2) {
                                }
                            }
                        } catch (Exception e3) {
                            e3.printStackTrace();
                            try {
                                TunnelViewController.this.currentShellService.closeReversePortMap(socketHash2);
                                return;
                            } catch (Exception e4) {
                                return;
                            }
                        }
                    }
                    try {
                        TunnelViewController.this.currentShellService.closeReversePortMap(socketHash2);
                    } catch (Exception closeException) {
                    }
                    return;
                }
                if (this.threadType.equals("write")) {
                    Map<String, Object> socketMeta2 = (Map) this.paramMap.get("socketMeta");
                    String socketHash3 = socketMeta2.get("socketHash").toString();
                    Socket socket3 = (Socket) socketMeta2.get("socket");
                    while (true) {
                        try {
                            byte[] buf = new byte[20480];
                            for (int bytesRead = socket3.getInputStream().read(buf); bytesRead > 0; bytesRead = socket3.getInputStream().read(buf)) {
                                TunnelViewController.this.currentShellService.writeReversePortMapData(Arrays.copyOfRange(buf, 0, bytesRead), socketHash3);
                            }
                        } catch (SocketTimeoutException e5) {
                        } catch (Exception e6) {
                            e6.printStackTrace();
                            try {
                                TunnelViewController.this.currentShellService.closeReversePortMap(socketHash3);
                                return;
                            } catch (Exception e7) {
                                return;
                            }
                        }
                    }
                }
            }
        }

        /**
         * 关闭 close 相关数据或状态。
         *
         * @param listenIP listenIP 参数
         * @param listenPort listenPort 参数
         */
        public void close(String listenIP, String listenPort) {
        }
    }

    /**
     * 封装代理隧道Worker相关逻辑。
     */
    class ProxyTunnelWorker implements Runnable {
        private String threadType;
        private Map<String, Object> paramMap;
        private ServerSocket serverSocket;
        private Map<String, List<Thread>> proxyTunnelWorkerListMap = new HashMap();

        public ProxyTunnelWorker(String threadType, Map<String, Object> paramMap) {
            this.threadType = threadType;
            this.paramMap = paramMap;
        }

        /**
         * 处理 log 业务逻辑。
         *
         * @param type type 参数
         * @param log log 参数
         */
        private void log(String type, String log) {
            String logLine = AppConstants.LEFT_BRACKET + type + "]" + log + StaticUtils.EOL_LF;
            Platform.runLater(() -> {
                TunnelViewController.this.tunnelLogTextarea.appendText(logLine);
            });
        }

        /**
         * 处理 shutDown 业务逻辑。
         *
         */
        private void shutDown() {
            log("INFO", "正在关闭代理服务");
            for (String socketHash : this.proxyTunnelWorkerListMap.keySet()) {
                List<Thread> workerList = this.proxyTunnelWorkerListMap.get(socketHash);
                for (Thread thread : workerList) {
                    thread.stop();
                }
            }
            if (this.serverSocket != null && !this.serverSocket.isClosed()) {
                try {
                    this.serverSocket.close();
                    log("INFO", "代理服务已停止");
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }

        /**
         * 执行当前任务。
         * 该方法可能更新界面组件状态。
         */
        @Override // java.lang.Runnable
        /*
            Code decompiled incorrectly, please refer to instructions dump.
            To view partially-correct code enable 'Show inconsistent code' option in preferences
        */
        /**
         * 运行 run 相关数据或状态。
         *
         */
        public void run() {
            /*
                Method dump skipped, instruction units count: 1238
                To view this dump change 'Code comments level' option to 'DEBUG'
            */
            throw new UnsupportedOperationException("Method not decompiled: com.feishu.client.ui.controller.TunnelViewController.ProxyTunnelWorker.run():void");
        }

        /**
         * 停止 stopSession 相关数据或状态。
         *
         * @param proxyTunnelWorkList proxyTunnelWorkList 参数
         */
        private void stopSession(List<Thread> proxyTunnelWorkList) {
            Runnable runner = () -> {
                Iterator it = proxyTunnelWorkList.iterator();
                while (it.hasNext()) {
                    Thread thread = (Thread) it.next();
                    thread.stop();
                }
            };
            new Thread(runner).start();
            log("INFO", "会话关闭成功。");
        }

        /**
         * 处理 handleSocks 相关数据或状态。
         *
         * @param socket socket 参数
         * @param socketHash socketHash 参数
         * @return 处理后的结果数据
         * @throws Exception 调用过程中发生业务处理异常时抛出
         */
        private boolean handleSocks(Socket socket, String socketHash) throws Exception {
            int ver = socket.getInputStream().read();
            if (ver == 5) {
                return parseSocks5(socket, socketHash);
            }
            if (ver == 4) {
                return parseSocks4(socket, socketHash);
            }
            return false;
        }

        /**
         * 解析 parseSocks5 相关数据或状态。
         *
         * @param socket socket 参数
         * @param socketHash socketHash 参数
         * @return 处理后的结果数据
         * @throws Exception 调用过程中发生业务处理异常时抛出
         */
        private boolean parseSocks5(Socket socket, String socketHash) throws Exception {
            int cmd;
            int atyp;
            JSONObject responseObj;
            DataInputStream ins = new DataInputStream(socket.getInputStream());
            DataOutputStream os = new DataOutputStream(socket.getOutputStream());
            int nmethods = ins.read();
            for (int i = 0; i < nmethods; i++) {
                ins.read();
            }
            os.write(new byte[]{5, 0});
            int version = ins.read();
            if (version == 2) {
                ins.read();
                cmd = ins.read();
                ins.read();
                atyp = ins.read();
            } else {
                cmd = ins.read();
                ins.read();
                atyp = ins.read();
            }
            byte[] targetPort = new byte[2];
            String host = "";
            if (atyp == 1) {
                byte[] target = new byte[4];
                ins.readFully(target);
                ins.readFully(targetPort);
                String[] tempArray = new String[4];
                for (int i2 = 0; i2 < target.length; i2++) {
                    int temp = target[i2] & 255;
                    tempArray[i2] = temp + "";
                }
                for (String temp2 : tempArray) {
                    host = host + temp2 + AppConstants.PACKAGE_SEPARATOR;
                }
                host = host.substring(0, host.length() - 1);
            } else if (atyp == 3) {
                int targetLen = ins.read();
                byte[] target2 = new byte[targetLen];
                ins.readFully(target2);
                ins.readFully(targetPort);
                host = new String(target2);
            } else if (atyp == 4) {
                byte[] target3 = new byte[16];
                ins.readFully(target3);
                ins.readFully(targetPort);
                host = new String(target3);
            }
            int port = ((targetPort[0] & 255) * 256) + (targetPort[1] & 255);
            if (cmd == 2 || cmd == 3) {
                throw new Exception("not implemented");
            }
            if (cmd == 1) {
                String host2 = InetAddress.getByName(host).getHostAddress();
                this.paramMap.put("targetIp", host2);
                this.paramMap.put("targetPort", Integer.valueOf(port));
                if (TunnelViewController.this.effectShellEntity.getString("type").equals("php")) {
                    responseObj = TunnelViewController.this.currentShellService.openProxyAsyc(host2, port + "", socketHash);
                    Thread.sleep(2000L);
                } else {
                    responseObj = TunnelViewController.this.currentShellService.openProxy(host2, port + "", socketHash);
                }
                if (responseObj.getString("status").equals("success")) {
                    os.write(CipherUtils.mergeByteArray(new byte[]{5, 0, 0, 1}, InetAddress.getByName(host2).getAddress(), targetPort));
                    log("INFO", "隧道建立成功，请求远程地址" + host2 + ":" + port);
                    return true;
                }
                os.write(CipherUtils.mergeByteArray(new byte[]{5, 5, 0, 1}, InetAddress.getByName(host2).getAddress(), targetPort));
                throw new Exception(String.format("[%s:%d] Remote failed", host2, Integer.valueOf(port)));
            }
            throw new Exception("Socks5 - Unknown CMD");
        }

        /**
         * 解析 parseSocks4 相关数据或状态。
         *
         * @param socket socket 参数
         * @param socketHash socketHash 参数
         * @return 处理后的结果数据
         */
        private boolean parseSocks4(Socket socket, String socketHash) {
            return false;
        }
    }
}
