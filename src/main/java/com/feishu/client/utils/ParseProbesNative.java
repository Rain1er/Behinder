package com.feishu.client.utils;

import com.unboundid.util.StaticUtils;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.Socket;
import java.nio.channels.SocketChannel;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javafx.fxml.FXMLLoader;
import com.feishu.client.core.AppConstants;

/**
 * 封装ParseProbesNative相关逻辑。
 */
public class ParseProbesNative {
    private SocketChannel socketChannel;
    private Socket socket;
    private String action;
    private static Set props = new HashSet();

    /**
     * 发送 sendQuitTo 相关数据或状态。
     *
     * @param i i 参数
     * @throws IOException 调用过程中发生业务处理异常时抛出
     */
    static native void sendQuitTo(int i) throws IOException;

    /**
     * 获取 getFileType 相关数据或状态。
     *
     * @param fileName fileName 参数
     * @return 处理后的结果数据
     */
    public static String getFileType(String fileName) {
        int extIndex = fileName.lastIndexOf(AppConstants.PACKAGE_SEPARATOR);
        return extIndex >= 0 ? fileName.substring(extIndex + 1).toLowerCase() : "";
    }

    /**
     * 处理 main 业务逻辑。
     *
     * @param args args 参数
     * @throws Throwable 调用过程中发生业务处理异常时抛出
     */
    public static void main(String[] args) throws Throwable {
        props.addAll(Arrays.asList("totalwaitms", "tcpwrappedms", "ports", "sslports", "rarity"));
        String lines = new String(Utils.getFileData("d:/tmp/nmap-service-probes"));
        List probeArr = new ArrayList();
        HashMap map = null;
        ArrayList arrayList = null;
        for (String line : lines.split(StaticUtils.EOL_LF)) {
            Map<String, String> actionMap = getAction(line);
            String action = actionMap.get("action");
            if (action.equals("Probe")) {
                map = new HashMap();
                arrayList = new ArrayList();
                Pattern pattern = Pattern.compile("Probe (TCP|UDP) ([^\\s]*) q([^\\s])([\\s\\S]*?)(\\3)");
                Matcher m = pattern.matcher(line);
                if (m.matches()) {
                    String type = m.group(1);
                    String name = m.group(2);
                    String challenge = m.group(4);
                    map.put("type", type);
                    map.put("name", name);
                    map.put("challenge", challenge);
                }
                map.put("matches", arrayList);
                probeArr.add(map);
            } else if (action.equals("match") || action.equals("softmatch")) {
                HashMap map2 = new HashMap();
                Pattern pattern2 = Pattern.compile(action + " ([\\S]*?) m([^\\s])([\\s\\S]*?)(\\2)([is]{0,2})([\\s\\S]*)");
                Matcher m2 = pattern2.matcher(line);
                if (m2.matches()) {
                    String service = m2.group(1);
                    String regex = m2.group(3);
                    String option = m2.group(5);
                    String version = m2.group(6);
                    map2.put(AppConstants.FIELD_SERVICE, service);
                    map2.put("regex", regex);
                    map2.put("option", option);
                    map2.put("version", version);
                    map2.put("version", parseVersion(version));
                    arrayList.add(map2);
                }
            } else if (props.contains(action)) {
                String value = actionMap.get("value");
                map.put(action, value);
            } else if (!action.equals(FXMLLoader.CONTROLLER_METHOD_PREFIX)) {
            }
        }
        List filterProbeList = new ArrayList();
        for (Object probe : probeArr) {
            filterProbeList.add(probe);
        }
        FileOutputStream fileOutputStream = new FileOutputStream("d:/tmp/probes.json");
        fileOutputStream.write(filterProbeList.toString().getBytes());
        fileOutputStream.flush();
        fileOutputStream.close();
        try {
            FileOutputStream fos = new FileOutputStream("d:/tmp/probes.ser");
            ObjectOutputStream oos = new ObjectOutputStream(fos);
            oos.writeObject(filterProbeList);
            oos.close();
            fos.close();
            System.out.printf("Serialized HashMap data is saved in hashmap.ser", new Object[0]);
        } catch (IOException ioe) {
            ioe.printStackTrace();
        }
    }

    /**
     * 解析 parseVersion 相关数据或状态。
     *
     * @param version version 参数
     * @return 处理后的结果数据
     */
    private static Map<String, String> parseVersion(String version) {
        Map<String, String> result = new HashMap<>();
        Pattern pattern = Pattern.compile("([pvihod])/([^/]*)/");
        Matcher matcher = pattern.matcher(version);
        while (matcher.find()) {
            String key = matcher.group(1);
            String value = matcher.group(2);
            result.put(key, value);
        }
        return result;
    }

    /**
     * 获取 getAction 相关数据或状态。
     *
     * @param line line 参数
     * @return 处理后的结果数据
     */
    private static Map<String, String> getAction(String line) {
        Map<String, String> result = new HashMap<>();
        Pattern pattern = Pattern.compile("^([^\\s]*)[ ]?([\\S\\s]*)");
        Matcher m = pattern.matcher(line);
        if (m.matches()) {
            result.put("action", m.group(1));
            result.put("value", m.group(2));
        } else {
            System.out.println("get action error:" + line);
        }
        return result;
    }

    /**
     * 获取 getInnerIp 相关数据或状态。
     *
     * @return 处理后的结果数据
     */
    public String getInnerIp() {
        String ips = "";
        try {
            Enumeration<NetworkInterface> netInterfaces = NetworkInterface.getNetworkInterfaces();
            while (netInterfaces.hasMoreElements()) {
                NetworkInterface netInterface = netInterfaces.nextElement();
                Enumeration<InetAddress> addresses = netInterface.getInetAddresses();
                while (addresses.hasMoreElements()) {
                    InetAddress ip = addresses.nextElement();
                    if (ip != null && (ip instanceof Inet4Address)) {
                        ips = ips + ip.getHostAddress() + " ";
                    }
                }
            }
        } catch (Exception e) {
        }
        return ips.replace("127.0.0.1", "").trim();
    }

    /**
     * 获取 getParentPath 相关数据或状态。
     *
     * @param currentPath currentPath 参数
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    private void getParentPath(String currentPath) throws Exception {
        Field f = getClass().getDeclaredField("normalizedURI");
        f.setAccessible(true);
        Base64.getDecoder();
        ClassLoader loader = getClass().getClassLoader();
        Method m = loader.loadClass("java.util.Base64").getDeclaredMethod("getDecoder", new Class[0]);
        m.invoke(null, new Object[0]);
    }
}
