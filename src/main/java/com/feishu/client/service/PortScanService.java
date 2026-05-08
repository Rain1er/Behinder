package com.feishu.client.service;

import com.unboundid.util.StaticUtils;
import java.io.FileInputStream;
import java.io.ObjectInputStream;
import java.io.UnsupportedEncodingException;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import com.feishu.client.core.AppConstants;
import com.feishu.client.core.IShellService;
import org.json.JSONObject;

/**
 * 提供端口Scan相关服务能力。
 */
public class PortScanService implements Runnable {
    private BlockingQueue blockingQueue;
    private Map<String, Object> taskResult;
    private IShellService currentShellService;
    public static List probeArr;
    public static String hostList = "127.0.0.1";
    public static String portList = "79-82";
    public static String probeFilePath = "/Users/rebeyond/probes.ser";
    public static String threadSize = "1";
    private static int SOCKET_READ_TIME_OUT = 5000;
    private static int SOCKET_NULL_PROBE_READ_TIME_OUT = AppConstants.DEFAULT_SOCKET_TIMEOUT_MILLIS;

    public PortScanService(BlockingQueue blockingQueue, Map<String, Object> taskResult, IShellService shellService) {
        this.blockingQueue = new LinkedBlockingQueue();
        this.blockingQueue = blockingQueue;
        this.taskResult = taskResult;
        this.currentShellService = shellService;
    }

    public PortScanService() {
        this.blockingQueue = new LinkedBlockingQueue();
    }

    /**
     * 处理 dispatch 业务逻辑。
     *
     */
    public void dispatch() {
        portList = extendPorts(portList);
        for (String host : hostList.split(",")) {
            for (String port : portList.split(",")) {
                String taskLine = host.trim() + ":" + port.trim();
                try {
                    this.blockingQueue.put(taskLine);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    /**
     * 执行 execute 相关数据或状态。
     *
     * @param shellService shellService 参数
     * @param taskResult taskResult 参数
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public void execute(IShellService shellService, Map<String, Object> taskResult) throws Exception {
        dispatch();
        try {
            initProbes();
            List<Map<String, String>> serviceList = new ArrayList<>();
            taskResult.put("running", "true");
            taskResult.put("result", serviceList);
            int taskQueueSize = this.blockingQueue.size();
            ExecutorService executorService = Executors.newCachedThreadPool();
            int threadSizeInt = Integer.parseInt(threadSize);
            if (threadSizeInt > taskQueueSize) {
                threadSizeInt = taskQueueSize;
            }
            PortScanService serviceScan = new PortScanService(this.blockingQueue, taskResult, shellService);
            for (int i = 0; i < threadSizeInt; i++) {
                executorService.submit(serviceScan);
            }
            executorService.shutdown();
            executorService.awaitTermination(24L, TimeUnit.HOURS);
            taskResult.put("running", "false");
        } catch (Exception e) {
            throw new Exception("服务指纹初始化异常:" + e.getMessage());
        }
    }

    /**
     * 初始化 initProbes 相关数据或状态。
     *
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    private void initProbes() throws Exception {
        FileInputStream fis = new FileInputStream(probeFilePath);
        ObjectInputStream ois = new ObjectInputStream(fis);
        probeArr = (List) ois.readObject();
        ois.close();
        fis.close();
    }

    /**
     * 处理 main 业务逻辑。
     *
     * @param args args 参数
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public static void main(String[] args) throws Exception {
        new PortScanService();
    }

    /**
     * 检查 checkProbe 相关数据或状态。
     *
     * @param type type 参数
     * @param target target 参数
     * @param probe probe 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    private Map<String, String> checkProbe(String type, String target, Map<String, Object> probe) throws Exception {
        Pattern pattern;
        Map<String, String> result = new HashMap<>();
        result.put("status", "fail");
        String challenge = probe.get("challenge").toString();
        List matchArr = (List) probe.get("matches");
        byte[] data = warpChallenge(challenge);
        JSONObject responseObj = this.currentShellService.doProxy(type, target, Base64.getEncoder().encodeToString(data));
        if (responseObj.getString("status").equals("success")) {
            byte[] resData = Base64.getDecoder().decode(responseObj.getString("msg"));
            String content = new String(resData, "ISO-8859-1");
            result.put("banner", content);
            for (int i = 0; i < matchArr.size(); i++) {
                Map<String, Object> matchObj = (Map) matchArr.get(i);
                String regex = matchObj.get("regex").toString();
                String option = matchObj.get("option").toString();
                try {
                    if (option.equals("i")) {
                        pattern = Pattern.compile(regex, 2);
                    } else if (option.equals("s")) {
                        pattern = Pattern.compile(regex, 32);
                    } else if (option.equals("si") || option.equals(AppConstants.BOOLEAN_GETTER_PREFIX)) {
                        pattern = Pattern.compile(regex, 34);
                    } else {
                        pattern = Pattern.compile(regex);
                    }
                    Matcher matcher = pattern.matcher(content);
                    if (matcher.find()) {
                        result.put("status", "success");
                        result.put(AppConstants.FIELD_SERVICE, matchObj.get(AppConstants.FIELD_SERVICE).toString());
                        result.put("version", fillVersion(matcher, (Map) matchObj.get("version")));
                        return result;
                    }
                    continue;
                } catch (Exception e) {
                }
            }
        } else {
            result.put("status", "fail");
            result.put("msg", responseObj.getString("msg"));
        }
        return result;
    }

    /**
     * 处理 warpChallenge 业务逻辑。
     *
     * @param challenge challenge 参数
     * @return 处理后的结果数据
     * @throws UnsupportedEncodingException 调用过程中发生业务处理异常时抛出
     */
    private byte[] warpChallenge(String challenge) throws UnsupportedEncodingException {
        String challenge2 = challenge.replace("\\r", "\r").replace("\\n", StaticUtils.EOL_LF);
        Pattern pattern = Pattern.compile("\\\\x([0-9a-fA-F]{2})");
        Matcher matcher = pattern.matcher(challenge2);
        while (matcher.find()) {
            String hex = matcher.group(1);
            int c = Integer.parseInt(hex, 16);
            try {
                challenge2 = challenge2.replace("\\x" + hex, new String(new byte[]{(byte) c}, "ISO-8859-1"));
            } catch (UnsupportedEncodingException e) {
                e.printStackTrace();
            }
        }
        return challenge2.getBytes("ISO-8859-1");
    }

    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    /**
     * 构建 buildProbeIndexList 相关数据或状态。
     *
     * @param r5 r5 参数
     * @param r6 r6 参数
     * @return 处理后的结果数据
     */
    private java.util.List buildProbeIndexList(java.util.List r5, int r6) {
        /*
            r4 = this;
            java.util.ArrayList r0 = new java.util.ArrayList
            r1 = r0
            r1.<init>()
            r7 = r0
            r0 = 0
            r8 = r0
        Lb:
            r0 = r8
            r1 = r5
            int r1 = r1.size()
            if (r0 >= r1) goto Lb7
            r0 = r5
            r1 = r8
            java.lang.Object r0 = r0.get(r1)
            java.util.Map r0 = (java.util.Map) r0
            r9 = r0
            r0 = r9
            java.lang.String r1 = "ports"
            boolean r0 = r0.containsKey(r1)
            if (r0 != 0) goto L3b
            r0 = r9
            java.lang.String r1 = "sslports"
            boolean r0 = r0.containsKey(r1)
            if (r0 == 0) goto La5
        L3b:
            java.lang.StringBuilder r0 = new java.lang.StringBuilder
            r1 = r0
            r1.<init>()
            java.lang.String r1 = ","
            java.lang.StringBuilder r0 = r0.append(r1)
            r1 = r9
            java.lang.String r2 = "ports"
            java.lang.Object r1 = r1.get(r2)
            java.lang.StringBuilder r0 = r0.append(r1)
            java.lang.String r1 = ","
            java.lang.StringBuilder r0 = r0.append(r1)
            r1 = r9
            java.lang.String r2 = "sslports"
            java.lang.Object r1 = r1.get(r2)
            java.lang.StringBuilder r0 = r0.append(r1)
            java.lang.String r1 = ","
            java.lang.StringBuilder r0 = r0.append(r1)
            java.lang.String r0 = r0.toString()
            r10 = r0
            r0 = r4
            r1 = r10
            java.lang.String r0 = r0.extendPorts(r1)
            r10 = r0
            r0 = r10
            java.lang.StringBuilder r1 = new java.lang.StringBuilder
            r2 = r1
            r2.<init>()
            java.lang.String r2 = ","
            java.lang.StringBuilder r1 = r1.append(r2)
            r2 = r6
            java.lang.StringBuilder r1 = r1.append(r2)
            java.lang.String r2 = ","
            java.lang.StringBuilder r1 = r1.append(r2)
            java.lang.String r1 = r1.toString()
            int r0 = r0.indexOf(r1)
            if (r0 < 0) goto La5
            r0 = r7
            r1 = 0
            r2 = r8
            java.lang.Integer r2 = java.lang.Integer.valueOf(r2)
            r0.add(r1, r2)
            goto Lb1
        La5:
            r0 = r7
            r1 = r8
            java.lang.Integer r1 = java.lang.Integer.valueOf(r1)
            boolean r0 = r0.add(r1)
        Lb1:
            int r8 = r8 + 1
            goto Lb
        Lb7:
            r0 = r7
            return r0
        */
        throw new UnsupportedOperationException("Method not decompiled: com.feishu.client.service.PortScanService.buildProbeIndexList(java.util.List, int):java.util.List");
    }

    /**
     * 处理 extendPorts 业务逻辑。
     *
     * @param portList2 portList2 参数
     * @return 处理后的结果数据
     */
    private String extendPorts(String portList2) {
        if (portList2.indexOf(AppConstants.HYPHEN) > 0) {
            Pattern pattern = Pattern.compile("(\\d*)-(\\d*)");
            Matcher matcher = pattern.matcher(portList2);
            while (matcher.find()) {
                int stop = Integer.parseInt(matcher.group(2));
                StringBuilder sb = new StringBuilder();
                for (int start = Integer.parseInt(matcher.group(1)); start <= stop; start++) {
                    sb.append(start + ",");
                }
                portList2 = portList2.replace(matcher.group(), sb.toString());
            }
        }
        return portList2;
    }

    /**
     * 填充 fillVersion 相关数据或状态。
     *
     * @param matcher matcher 参数
     * @param versionObj versionObj 参数
     * @return 处理后的结果数据
     */
    private String fillVersion(Matcher matcher, Map<String, String> versionObj) {
        for (String key : versionObj.keySet()) {
            String value = versionObj.get(key).toString();
            int index = value.indexOf("$");
            if (index >= 0) {
                Pattern pattern = Pattern.compile("\\$(\\d*)");
                Matcher m = pattern.matcher(value);
                while (m.find()) {
                    int seq = Integer.parseInt(m.group(1));
                    value = value.replace("$" + m.group(1), matcher.group(seq));
                    versionObj.put(key, value);
                }
            }
        }
        return versionObj.toString();
    }

    /**
     * 运行 run 相关数据或状态。
     *
     */
    @Override // java.lang.Runnable
    public void run() {
        while (!this.taskResult.get("running").equals("false")) {
            String taskLine = null;
            try {
                Thread.sleep(1000L);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            try {
                taskLine = (String) this.blockingQueue.poll(1500L, TimeUnit.MILLISECONDS);
            } catch (InterruptedException e2) {
                Thread.currentThread().interrupt();
                return;
            }
            if (taskLine == null) {
                return;
            }
            String host = taskLine.split(":")[0];
            int port = Integer.parseInt(taskLine.split(":")[1]);
            SocketAddress socketAddress = new InetSocketAddress(host, port);
            List<Integer> probeIndexList = buildProbeIndexList(probeArr, port);
            String finalBanner = "";
            boolean skipTCP = false;
            boolean skipUDP = false;
            Iterator<Integer> it = probeIndexList.iterator();
            while (it.hasNext()) {
                int index = it.next().intValue();
                Map<String, Object> probeObj = (Map) probeArr.get(index);
                String type = probeObj.get("type").toString();
                if (!type.equals("TCP") || !skipTCP) {
                    if (!type.equals("UDP") || !skipUDP) {
                        try {
                            Map<String, String> result = checkProbe(type, taskLine, probeObj);
                            result.put("type", type);
                            if (result.get("status").equals("success")) {
                                result.put("host", ((InetSocketAddress) socketAddress).getHostString());
                                result.put(AppConstants.FIELD_PORT, ((InetSocketAddress) socketAddress).getPort() + "");
                                synchronized (this) {
                                    ((List) this.taskResult.get("result")).add(result);
                                    break;
                                }
                            }
                            String msg = result.get("msg").toString();
                            if (msg.equals("closed")) {
                                if (type.equals("TCP")) {
                                    skipTCP = true;
                                }
                                if (type.equals("UDF")) {
                                    skipUDP = true;
                                }
                            } else if (result.containsKey("banner")) {
                                if (!result.get("banner").equals("")) {
                                    finalBanner = result.get("banner");
                                }
                            }
                        } catch (Exception exception) {
                            exception.printStackTrace();
                        }
                    }
                }
            }
            HashMap map = new HashMap();
            map.put("status", "fail");
            map.put("banner", finalBanner);
            map.put("host", ((InetSocketAddress) socketAddress).getHostString());
            map.put(AppConstants.FIELD_PORT, ((InetSocketAddress) socketAddress).getPort() + "");
            synchronized (this) {
                ((List) this.taskResult.get("result")).add(map);
            }
        }
    }
}
