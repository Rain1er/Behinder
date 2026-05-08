package com.feishu.client.service;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.SocketException;
import java.net.SocketTimeoutException;
import java.nio.ByteBuffer;
import java.nio.channels.AsynchronousCloseException;
import java.nio.channels.ClosedChannelException;
import java.nio.channels.ServerSocketChannel;
import java.nio.channels.SocketChannel;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.feishu.client.core.AppConstants;
import com.feishu.client.core.IShellService;
import com.feishu.client.service.callback.ITunnelCallBack;
import com.feishu.client.utils.CipherUtils;
import com.feishu.client.utils.Utils;
import org.json.JSONObject;

/* JADX INFO: loaded from: Feishu.jar:com/feishu/client/service/TunnelService.class */
/**
 * 提供隧道相关服务能力。
 */
public class TunnelService {
    private IShellService currentShellService;
    private JSONObject shellEntity;
    private JSONObject effectShellEntity;
    private Map<String, String> basicInfoMap;
    private List<Thread> workList;
    private ITunnelCallBack callBack;
    private Map<String, ServerSocketChannel> localPortMapServerSocket = new HashMap();
    private Map<String, ServerSocketChannel> localSocksProxyServerSocket = new HashMap();
    private Map<String, List<Thread>> localPortMapThreadMap = new HashMap();
    private Map<String, List<Thread>> localSocksProxyThreadMap = new HashMap();
    private Map<String, List<SocketChannel>> localPortMapSocketList = new HashMap();
    private Map<String, List<SocketChannel>> localSocksProxySocketList = new HashMap();

    public TunnelService(IShellService shellService, List<Thread> workList, ITunnelCallBack callBack) {
        this.currentShellService = shellService;
        this.effectShellEntity = this.currentShellService.getEffectShellEntity();
        this.workList = workList;
        this.callBack = callBack;
    }

    /**
     * 创建 createLocalSocksProxy 相关数据或状态。
     *
     * @param localIp localIp 参数
     * @param localPort localPort 参数
     */
    public void createLocalSocksProxy(String localIp, String localPort) {
        List<Thread> serviceThreadList = this.localSocksProxyThreadMap.get(localPort);
        if (serviceThreadList == null) {
            serviceThreadList = new ArrayList();
            this.localSocksProxyThreadMap.put(localPort, serviceThreadList);
        }
        List<Thread> finalServiceThreadList = serviceThreadList;
        Runnable runner = () -> {
            try {
                ServerSocketChannel serverSocketChannel = ServerSocketChannel.open();
                serverSocketChannel.bind(new InetSocketAddress(InetAddress.getByName(localIp), Integer.parseInt(localPort)), 50);
                serverSocketChannel.socket().setReuseAddress(true);
                this.localSocksProxyServerSocket.put(localPort, serverSocketChannel);
                this.callBack.onInfo("正在监听本地端口:" + localPort);
                while (true) {
                    SocketChannel socketChannel = serverSocketChannel.accept();
                    List<Thread> singleTaskList = new ArrayList<>();
                    this.callBack.onInfo("收到客户端连接请求.");
                    List<SocketChannel> socketChannelList = this.localSocksProxySocketList.get(localPort);
                    if (socketChannelList == null) {
                        socketChannelList = new ArrayList();
                        this.localSocksProxySocketList.put(localPort, socketChannelList);
                    }
                    socketChannelList.add(socketChannel);
                    String socketHash = Utils.getMD5(socketChannel.socket().getInetAddress().getHostAddress() + socketChannel.socket().getPort());
                    Runnable singeTunnelRunner = () -> {
                        try {
                            if (handleSocks(socketChannel.socket(), socketHash)) {
                                this.callBack.onInfo("正在通信...");
                                Runnable reader = () -> {
                                    while (true) {
                                        try {
                                            JSONObject responseObj = this.currentShellService.readProxyData(socketHash);
                                            if (responseObj.getString("status").equals("success")) {
                                                byte[] data = Base64.getDecoder().decode(responseObj.getString("msg"));
                                                if (data == null) {
                                                    break;
                                                } else if (data.length == 0) {
                                                    Thread.sleep(100L);
                                                } else {
                                                    socketChannel.write(ByteBuffer.wrap(data));
                                                }
                                            } else {
                                                this.callBack.onInfo("?? TCP ???????????");
                                                break;
                                            }
                                        } catch (AsynchronousCloseException closeException) {
                                            break;
                                        } catch (InterruptedException interruptedException) {
                                            Thread.currentThread().interrupt();
                                            break;
                                        } catch (Exception readException) {
                                            if (!(readException instanceof SocketException)) {
                                                readException.printStackTrace();
                                                this.callBack.onError("????????:" + readException.getMessage());
                                            }
                                            break;
                                        }
                                    }
                                    try {
                                        socketChannel.close();
                                        this.currentShellService.closeProxy(socketHash);
                                        stopWorkers(singleTaskList);
                                    } catch (Exception closeException) {
                                        closeException.printStackTrace();
                                    }
                                };
                                Runnable writer = () -> {
                                    while (true) {
                                        ByteBuffer buf = ByteBuffer.allocate(65535);
                                        int length;
                                        try {
                                            length = socketChannel.read(buf);
                                        } catch (SocketTimeoutException timeoutException) {
                                            continue;
                                        } catch (AsynchronousCloseException closeException) {
                                            break;
                                        } catch (ClosedChannelException closedChannelException) {
                                            break;
                                        } catch (Exception writeException) {
                                            writeException.printStackTrace();
                                            this.callBack.onError("????????:" + writeException.getMessage());
                                            break;
                                        }
                                        if (length < 0) {
                                            break;
                                        }
                                        if (length != 0) {
                                            byte[] data = Arrays.copyOfRange(buf.array(), 0, length);
                                            try {
                                                this.currentShellService.writeProxyData(data, socketHash);
                                            } catch (Exception proxyWriteException) {
                                                this.callBack.onError("????????:" + proxyWriteException.getMessage());
                                                break;
                                            }
                                        }
                                    }
                                    try {
                                        this.currentShellService.closeProxy(socketHash);
                                        socketChannel.close();
                                        stopWorkers(singleTaskList);
                                        this.callBack.onInfo("???????");
                                    } catch (Exception closeException) {
                                        this.callBack.onError("??????:" + closeException.getMessage());
                                        closeException.printStackTrace();
                                    }
                                };
                                Thread readWorker = new Thread(reader);
                                readWorker.setName("localSocksProxyWorker");
                                this.workList.add(readWorker);
                                readWorker.start();
                                Thread writeWorker = new Thread(writer);
                                writeWorker.setName("localSocksProxyWorker");
                                this.workList.add(writeWorker);
                                writeWorker.start();
                                singleTaskList.add(readWorker);
                                singleTaskList.add(writeWorker);
                                finalServiceThreadList.add(readWorker);
                                finalServiceThreadList.add(writeWorker);
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    };
                    Thread worker = new Thread(singeTunnelRunner);
                    worker.setName("localSocksProxyServer");
                    this.workList.add(worker);
                    worker.start();
                    finalServiceThreadList.add(worker);
                }
            } catch (AsynchronousCloseException e) {
            } catch (Exception e2) {
                this.callBack.onError("隧道创建失败:" + e2.getMessage());
                e2.printStackTrace();
            }
        };
        Thread worker = new Thread(runner);
        worker.setName("localSocksProxyServer");
        this.workList.add(worker);
        worker.start();
    }

    /**
     * 停止 stopLocalSocksProxy 相关数据或状态。
     *
     * @param localPort localPort 参数
     */
    public void stopLocalSocksProxy(String localPort) {
        Runnable runner = () -> {
            try {
                stopLocalSocksProxyAllWorkers(localPort);
                this.currentShellService.clearProxy();
                this.callBack.onInfo("本地监听端口已关闭。");
            } catch (Exception e) {
                e.printStackTrace();
                this.callBack.onError("隧道关闭失败:" + e.getMessage());
            }
        };
        Thread worker = new Thread(runner);
        this.workList.add(worker);
        worker.start();
    }

    /**
     * 创建 createLocalPortMap 相关数据或状态。
     *
     * @param localIp localIp 参数
     * @param localPort localPort 参数
     * @param targetIp targetIp 参数
     * @param targetPort targetPort 参数
     */
    public void createLocalPortMap(String localIp, String localPort, String targetIp, String targetPort) {
        List<Thread> threadList = new ArrayList<>();
        this.localPortMapThreadMap.put(localPort, threadList);
        Runnable runner = () -> {
            try {
                ServerSocketChannel serverSocketChannel = ServerSocketChannel.open();
                serverSocketChannel.bind(new InetSocketAddress(InetAddress.getByName(localIp), Integer.parseInt(localPort)), 50);
                serverSocketChannel.socket().setReuseAddress(true);
                this.localPortMapServerSocket.put(localPort, serverSocketChannel);
                this.callBack.onInfo("正在监听本地端口:" + localPort);
                while (true) {
                    SocketChannel socketChannel = serverSocketChannel.accept();
                    List<SocketChannel> socketChannelList = this.localPortMapSocketList.get(localPort);
                    if (socketChannelList == null) {
                        socketChannelList = new ArrayList();
                        this.localPortMapSocketList.put(localPort, socketChannelList);
                    }
                    socketChannelList.add(socketChannel);
                    List<Thread> singleTaskList = new ArrayList<>();
                    socketChannel.configureBlocking(true);
                    String socketHash = Utils.getMD5(socketChannel.socket().getInetAddress().getHostAddress() + socketChannel.socket().getPort());
                    Runnable reader = () -> {
                        int retry = 10;
                        String responseMessage = "";
                        while (true) {
                            try {
                                JSONObject responseObj = this.currentShellService.readPortMapData(targetIp, targetPort, socketHash);
                                responseMessage = responseObj.getString("msg");
                                if (responseObj.getString("status").equals("success")) {
                                    byte[] data = Base64.getDecoder().decode(responseObj.getString("msg"));
                                    if (data == null) {
                                        break;
                                    } else if (data.length == 0) {
                                        Thread.sleep(100L);
                                    } else {
                                        socketChannel.write(ByteBuffer.wrap(data));
                                    }
                                } else if (!responseMessage.equals("tunnel is not running in server") || retry <= 0) {
                                    break;
                                } else {
                                    Thread.sleep(200L);
                                    retry--;
                                }
                            } catch (InterruptedException interruptedException) {
                                Thread.currentThread().interrupt();
                                break;
                            } catch (Exception readException) {
                                readException.printStackTrace();
                                responseMessage = readException.getMessage();
                                break;
                            }
                        }
                        this.callBack.onError("??????:" + responseMessage);
                        try {
                            this.currentShellService.closeLocalPortMapWorker(socketHash);
                            try {
                                socketChannel.close();
                            } catch (Exception closeException) {
                            }
                            stopWorkers(singleTaskList);
                        } catch (Exception closeWorkerException) {
                            closeWorkerException.printStackTrace();
                        }
                    };
                    Runnable writer = () -> {
                        while (socketChannel.isOpen() && socketChannel.isConnected()) {
                            ByteBuffer buf = ByteBuffer.allocate(65535);
                            int length;
                            try {
                                length = socketChannel.read(buf);
                            } catch (SocketTimeoutException timeoutException) {
                                continue;
                            } catch (Exception writeException) {
                                writeException.printStackTrace();
                                this.callBack.onError("????????:" + writeException.getMessage());
                                break;
                            }
                            if (length >= 0) {
                                if (length != 0) {
                                    byte[] data = Arrays.copyOfRange(buf.array(), 0, length);
                                    try {
                                        this.currentShellService.writePortMapData(data, targetIp, targetPort, socketHash);
                                    } catch (Exception portMapWriteException) {
                                        this.callBack.onError("????????:" + portMapWriteException.getMessage());
                                        break;
                                    }
                                }
                            } else {
                                try {
                                    this.currentShellService.closeLocalPortMapWorker(socketHash);
                                    this.callBack.onInfo("???????");
                                    try {
                                        socketChannel.close();
                                    } catch (Exception closeException) {
                                    }
                                    stopWorkers(singleTaskList);
                                    return;
                                } catch (Exception closeWorkerException) {
                                    this.callBack.onError("??????:" + closeWorkerException.getMessage());
                                    return;
                                }
                            }
                        }
                    };
                    Runnable backgroundRunner = () -> {
                        try {
                            new Thread() { // from class: com.feishu.client.service.TunnelService.1
                                /**
                                 * 运行 run 相关数据或状态。
                                 *
                                 */
                                @Override // java.lang.Thread, java.lang.Runnable
                                public void run() {
                                    try {
                                        TunnelService.this.currentShellService.createPortMap(targetIp, targetPort, socketHash);
                                    } catch (Exception e) {
                                    }
                                }
                            }.start();
                            Thread.sleep(200L);
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                        this.callBack.onInfo("隧道创建成功。");
                        Thread readWorker = new Thread(reader);
                        readWorker.setName("localPortMapWorker");
                        singleTaskList.add(readWorker);
                        threadList.add(readWorker);
                        this.workList.add(readWorker);
                        readWorker.start();
                        Thread writeWorker = new Thread(writer);
                        writeWorker.setName("localPortMapWorker");
                        singleTaskList.add(writeWorker);
                        threadList.add(writeWorker);
                        this.workList.add(writeWorker);
                        writeWorker.start();
                    };
                    new Thread(backgroundRunner).start();
                }
            } catch (AsynchronousCloseException e) {
            } catch (Exception e2) {
                e2.printStackTrace();
            }
        };
        Thread worker = new Thread(runner);
        worker.setName("localPortMapServer");
        threadList.add(worker);
        this.workList.add(worker);
        worker.start();
    }

    /**
     * 停止 stoplocalPortMap 相关数据或状态。
     *
     * @param localPort localPort 参数
     * @param targetIp targetIp 参数
     * @param targetProt targetProt 参数
     */
    public void stoplocalPortMap(String localPort, String targetIp, String targetProt) {
        Runnable runner = () -> {
            try {
                stopLocalPortMapAllWorkers(localPort);
                this.currentShellService.closeLocalPortMap(targetIp, targetProt);
                this.callBack.onInfo("本地监听端口已关闭。");
            } catch (Exception e) {
                this.callBack.onError("隧道关闭失败:" + e.getMessage());
            }
        };
        Thread worker = new Thread(runner);
        this.workList.add(worker);
        worker.start();
    }

    /**
     * 停止 stopWorkers 相关数据或状态。
     *
     * @param workList workList 参数
     */
    private void stopWorkers(List<Thread> workList) {
        for (Thread worker : workList) {
            worker.stop();
        }
    }

    /**
     * 停止 stopLocalSocksProxyAllSockets 相关数据或状态。
     *
     * @param localPort localPort 参数
     */
    private void stopLocalSocksProxyAllSockets(String localPort) {
        try {
            try {
                for (SocketChannel socketChannel : this.localSocksProxySocketList.get(localPort)) {
                    try {
                        socketChannel.close();
                    } catch (Exception e) {
                    }
                }
                this.localSocksProxyServerSocket.get(localPort).close();
                this.localSocksProxySocketList.remove(localPort);
                this.localSocksProxyServerSocket.remove(localPort);
            } catch (Exception e2) {
                e2.printStackTrace();
                this.localSocksProxySocketList.remove(localPort);
                this.localSocksProxyServerSocket.remove(localPort);
            }
        } catch (Throwable th) {
            this.localSocksProxySocketList.remove(localPort);
            this.localSocksProxyServerSocket.remove(localPort);
            throw th;
        }
    }

    /**
     * 停止 stopLocalSocksProxyAllWorkers 相关数据或状态。
     *
     * @param localPort localPort 参数
     */
    private void stopLocalSocksProxyAllWorkers(String localPort) {
        stopLocalSocksProxyAllSockets(localPort);
        List<Thread> threadList = this.localSocksProxyThreadMap.get(localPort);
        for (Thread worker : threadList) {
            worker.stop();
        }
    }

    /**
     * 停止 stopLocalPortMapAllWorkers 相关数据或状态。
     *
     * @param localPort localPort 参数
     */
    private void stopLocalPortMapAllWorkers(String localPort) {
        stopLocalPortMapAllSockets(localPort);
        List<Thread> threadList = this.localPortMapThreadMap.get(localPort);
        for (Thread worker : threadList) {
            worker.stop();
        }
    }

    /**
     * 停止 stopLocalPortMapAllSockets 相关数据或状态。
     *
     * @param localPort localPort 参数
     */
    private void stopLocalPortMapAllSockets(String localPort) {
        if (this.localPortMapSocketList == null || this.localPortMapSocketList.size() == 0) {
            return;
        }
        try {
            for (SocketChannel socketChannel : this.localPortMapSocketList.get(localPort)) {
                socketChannel.close();
            }
            this.localPortMapServerSocket.get(localPort).close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 创建 createRemotePortMap 相关数据或状态。
     *
     * @param remoteIp remoteIp 参数
     * @param remotePort remotePort 参数
     * @param targetIp targetIp 参数
     * @param targetPort targetPort 参数
     */
    public void createRemotePortMap(String remoteIp, String remotePort, String targetIp, String targetPort) {
        Runnable runner = () -> {
            try {
                this.currentShellService.createRemotePortMap(targetIp, targetPort, remoteIp, remotePort);
                this.callBack.onInfo("隧道建立成功，请连接VPS。");
            } catch (Exception e) {
                e.printStackTrace();
                this.callBack.onError("隧道建立失败:" + e.getMessage());
            }
        };
        Thread worker = new Thread(runner);
        this.workList.add(worker);
        worker.start();
    }

    /**
     * 停止 stopRemotePortMap 相关数据或状态。
     *
     */
    public void stopRemotePortMap() {
        Runnable runner = () -> {
            try {
                this.currentShellService.closeRemotePortMap();
                this.callBack.onInfo("隧道已关闭，远端相关资源已释放。");
            } catch (Exception e) {
                e.printStackTrace();
                this.callBack.onError("隧道关闭失败:" + e.getMessage());
            }
        };
        Thread worker = new Thread(runner);
        this.workList.add(worker);
        worker.start();
    }

    /**
     * 创建 createRemoteSocks 相关数据或状态。
     *
     * @param remoteIp remoteIp 参数
     * @param remotePort remotePort 参数
     */
    public void createRemoteSocks(String remoteIp, String remotePort) {
        Runnable runner = () -> {
            try {
                this.currentShellService.createVPSSocks(remoteIp, remotePort);
                this.callBack.onInfo("隧道建立成功，请使用SOCKS5客户端连接VPS。");
            } catch (Exception e) {
                e.printStackTrace();
                this.callBack.onError("隧道建立失败:" + e.getMessage());
            }
        };
        Thread worker = new Thread(runner);
        this.workList.add(worker);
        worker.start();
    }

    /**
     * 停止 stopRemoteSocks 相关数据或状态。
     *
     */
    public void stopRemoteSocks() {
        Runnable runner = () -> {
            try {
                JSONObject result = this.currentShellService.stopVPSSocks();
                if (result.getString("status").equals("success")) {
                    this.callBack.onInfo("隧道关闭成功，服务侧资源已释放。");
                } else {
                    this.callBack.onError("隧道关闭失败：" + result.getString("msg"));
                }
            } catch (Exception e) {
                this.callBack.onError("隧道关闭失败:" + e.getMessage());
            }
        };
        Thread worker = new Thread(runner);
        this.workList.add(worker);
        worker.start();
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
        }
        return false;
    }

    /* JADX WARN: Type inference failed for: r1v32, types: [byte[], byte[][]] */
    /* JADX WARN: Type inference failed for: r1v36, types: [byte[], byte[][]] */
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
            if (this.effectShellEntity.getString("type").equals("php")) {
                responseObj = this.currentShellService.openProxyAsyc(host2, port + "", socketHash);
                Thread.sleep(2000L);
            } else {
                responseObj = this.currentShellService.openProxy(host2, port + "", socketHash);
            }
            if (responseObj.getString("status").equals("success")) {
                os.write(CipherUtils.mergeByteArray(new byte[]{5, 0, 0, 1}, InetAddress.getByName(host2).getAddress(), targetPort));
                this.callBack.onInfo("隧道建立成功，请求远程地址" + host2 + ":" + port);
                return true;
            }
            os.write(CipherUtils.mergeByteArray(new byte[]{5, 5, 0, 1}, InetAddress.getByName(host2).getAddress(), targetPort));
            throw new Exception(String.format("[%s:%d] Remote failed", host2, Integer.valueOf(port)));
        }
        throw new Exception("Socks5 - Unknown CMD");
    }
}
