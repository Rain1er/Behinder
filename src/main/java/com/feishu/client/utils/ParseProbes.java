package com.feishu.client.utils;

import com.unboundid.util.StaticUtils;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.lang.management.ManagementFactory;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.Socket;
import java.net.URI;
import java.nio.channels.SocketChannel;
import java.nio.file.FileSystem;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Base64;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javafx.fxml.FXMLLoader;
import javassist.CannotCompileException;
import javassist.NotFoundException;
import com.feishu.client.core.AppConstants;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * 封装ParseProbes相关逻辑。
 */
public class ParseProbes {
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
     * 测试 test 相关数据或状态。
     *
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    private void test() throws Exception {
        new JSONObject("{\"x\":\"\\x41\"}");
        String.format("servity:%s", "333");
        DateFormat df = new SimpleDateFormat("yyyy/MM/dd HH:mm:ss");
        new File("/tmp/b.txt");
        Class<?> cls = Class.forName("java.nio.file.Paths");
        Class<?> cls2 = Class.forName("java.nio.file.attribute.BasicFileAttributeView");
        Class<?> cls3 = Class.forName("java.nio.file.attribute.FileTime");
        Method getFileAttributeView = Class.forName("java.nio.file.Files").getMethod("getFileAttributeView", Path.class, Class.class, LinkOption[].class);
        Object attributes = getFileAttributeView.invoke(Class.forName("java.nio.file.Files"), cls.getMethod(AppConstants.GETTER_PREFIX, String.class, String[].class).invoke(cls.getClass(), "/tmp/b.txt", new String[0]), cls2, new LinkOption[0]);
        Object createTime = cls3.getMethod("fromMillis", Long.TYPE).invoke(cls3, Long.valueOf(df.parse("2021/01/12 20:57:51").getTime()));
        Object modifyTime = cls3.getMethod("fromMillis", Long.TYPE).invoke(cls3, Long.valueOf(df.parse("2021/01/12 20:57:54").getTime()));
        Object accessTime = cls3.getMethod("fromMillis", Long.TYPE).invoke(cls3, Long.valueOf(df.parse("2021/01/12 20:57:57").getTime()));
        cls2.getMethod("setTimes", cls3, cls3, cls3).invoke(attributes, modifyTime, accessTime, createTime);
    }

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
     * 获取 getCurrentPID 相关数据或状态。
     *
     * @return 处理后的结果数据
     */
    private static String getCurrentPID() {
        String name = ManagementFactory.getRuntimeMXBean().getName();
        String pid = name.split(FXMLLoader.RELATIVE_PATH_PREFIX)[0];
        return pid;
    }

    /**
     * 处理 modifyJar 业务逻辑。
     *
     * @param pathToJAR pathToJAR 参数
     * @param pathToClassInsideJAR pathToClassInsideJAR 参数
     * @param classBytes classBytes 参数
     * @throws CannotCompileException, NotFoundException, IOException 调用过程中发生业务处理异常时抛出
     */
    private static void modifyJar(String pathToJAR, String pathToClassInsideJAR, byte[] classBytes) throws CannotCompileException, NotFoundException, IOException {
        String classFileName = pathToClassInsideJAR.replace(FXMLLoader.ESCAPE_PREFIX, "/").substring(0, pathToClassInsideJAR.lastIndexOf(47));
        FileOutputStream fos = new FileOutputStream(classFileName, false);
        fos.write(classBytes);
        fos.flush();
        fos.close();
        Map<String, String> launchenv = new HashMap<>();
        URI launchuri = URI.create("jar:" + new File(pathToJAR).toURI());
        launchenv.put(AppConstants.ACTION_CREATE, "true");
        FileSystem zipfs = FileSystems.newFileSystem(launchuri, launchenv);
        try {
            Path externalClassFile = Paths.get(classFileName, new String[0]);
            Path pathInJarfile = zipfs.getPath(pathToClassInsideJAR, new String[0]);
            Files.copy(externalClassFile, pathInJarfile, StandardCopyOption.REPLACE_EXISTING);
            if (zipfs != null) {
                zipfs.close();
            }
        } catch (Throwable th) {
            if (zipfs != null) {
                try {
                    zipfs.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
            }
            throw th;
        }
    }

    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    /**
     * 更新 updateJarFile 相关数据或状态。
     *
     * @param r6 r6 参数
     * @param r7 r7 参数
     * @param r8 r8 参数
     * @param r9 r9 参数
     * @throws java.io.IOException 调用过程中发生业务处理异常时抛出
     */
    public static void updateJarFile(java.io.File r6, java.lang.String r7, boolean r8, byte[] r9) throws java.io.IOException {
        /*
            Method dump skipped, instruction units count: 358
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: com.feishu.client.utils.ParseProbes.updateJarFile(java.io.File, java.lang.String, boolean, byte[]):void");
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
        JSONArray probeArr = new JSONArray();
        JSONObject probeObj = null;
        JSONArray matcheArr = null;
        for (String line : lines.split(StaticUtils.EOL_LF)) {
            Map<String, String> actionMap = getAction(line);
            String action = actionMap.get("action");
            if (action.equals("Probe")) {
                probeObj = new JSONObject();
                matcheArr = new JSONArray();
                Pattern pattern = Pattern.compile("Probe (TCP|UDP) ([^\\s]*) q([^\\s])([\\s\\S]*?)(\\3)");
                Matcher m = pattern.matcher(line);
                if (m.matches()) {
                    String type = m.group(1);
                    String name = m.group(2);
                    String challenge = m.group(4);
                    probeObj.put("type", type);
                    probeObj.put("name", name);
                    probeObj.put("challenge", challenge);
                }
                probeObj.put("matches", matcheArr);
                probeArr.put(probeObj);
            } else if (action.equals("match") || action.equals("softmatch")) {
                JSONObject matchObj = new JSONObject();
                Pattern pattern2 = Pattern.compile(action + " ([\\S]*?) m([^\\s])([\\s\\S]*?)(\\2)([is]{0,2})([\\s\\S]*)");
                Matcher m2 = pattern2.matcher(line);
                if (m2.matches()) {
                    String service = m2.group(1);
                    String regex = m2.group(3);
                    String option = m2.group(5);
                    String version = m2.group(6);
                    matchObj.put(AppConstants.FIELD_SERVICE, service);
                    matchObj.put("regex", regex);
                    matchObj.put("option", option);
                    System.out.println("option：" + option);
                    matchObj.put("version", version);
                    matchObj.put("version", parseVersion(version));
                    matcheArr.put(matchObj);
                }
            } else if (props.contains(action)) {
                String value = actionMap.get("value");
                probeObj.put(action, value);
            } else if (!action.equals(FXMLLoader.CONTROLLER_METHOD_PREFIX)) {
            }
        }
        System.out.println(probeArr.length());
        FileOutputStream fileOutputStream = new FileOutputStream("d:/tmp/probes.json");
        fileOutputStream.write(probeArr.toString().getBytes());
        fileOutputStream.flush();
        fileOutputStream.close();
        try {
            FileOutputStream fos = new FileOutputStream("d:/tmp/probes.ser");
            ObjectOutputStream oos = new ObjectOutputStream(fos);
            oos.writeObject(probeArr);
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
    private static JSONObject parseVersion(String version) {
        JSONObject result = new JSONObject();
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
        Object Decoder = m.invoke(null, new Object[0]);
        System.out.println(Decoder);
    }
}
