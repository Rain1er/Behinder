package com.feishu.client.utils;

import com.unboundid.util.StaticUtils;

/**
 * 封装服务端Detector相关逻辑。
 */
public class ServerDetector {
    public static final String GERONIMO_ID = "geronimo";
    public static final String GLASSFISH_ID = "glassfish";
    public static final String JBOSS_ID = "jboss";
    public static final String JETTY_ID = "jetty";
    public static final String JONAS_ID = "jonas";
    public static final String OC4J_ID = "oc4j";
    public static final String RESIN_ID = "resin";
    public static final String TOMCAT_ID = "tomcat";
    public static final String WEBLOGIC_ID = "weblogic";
    public static final String WEBSPHERE_ID = "websphere";
    private static ServerDetector singletonInstance = new ServerDetector();
    private String serverId;
    private Boolean geronimoDetected;
    private Boolean glassfishDetected;
    private Boolean glassfishV2Detected;
    private Boolean glassfishV3Detected;
    private Boolean jbossDetected;
    private Boolean jettyDetected;
    private Boolean jonasDetected;
    private Boolean oc4jDetected;
    private Boolean resinDetected;
    private Boolean tomcatDetected;
    private Boolean weblogicDetected;
    private Boolean websphereDetected;

    /**
     * 获取 getServerId 相关数据或状态。
     *
     * @return 处理后的结果数据
     */
    public static String getServerId() {
        ServerDetector sd = singletonInstance;
        if (sd.serverId == null) {
            if (isGeronimo()) {
                sd.serverId = GERONIMO_ID;
            } else if (isGlassfish()) {
                sd.serverId = GLASSFISH_ID;
            } else if (isJBoss()) {
                sd.serverId = JBOSS_ID;
            } else if (isJOnAS()) {
                sd.serverId = JONAS_ID;
            } else if (isOC4J()) {
                sd.serverId = OC4J_ID;
            } else if (isResin()) {
                sd.serverId = RESIN_ID;
            } else if (isWebLogic()) {
                sd.serverId = WEBLOGIC_ID;
            } else if (isWebSphere()) {
                sd.serverId = WEBSPHERE_ID;
            }
            if (isJetty()) {
                if (sd.serverId == null) {
                    sd.serverId = JETTY_ID;
                } else {
                    sd.serverId += "-jetty";
                }
            } else if (isTomcat()) {
                if (sd.serverId == null) {
                    sd.serverId = TOMCAT_ID;
                } else {
                    sd.serverId += "-tomcat";
                }
            }
            if (sd.serverId == null) {
                throw new RuntimeException("Server is not supported");
            }
        }
        return sd.serverId;
    }

    /**
     * 判断 isGeronimo 相关数据或状态。
     *
     * @return 处理后的结果数据
     */
    public static boolean isGeronimo() {
        ServerDetector sd = singletonInstance;
        if (sd.geronimoDetected == null) {
            sd.geronimoDetected = _detect("/org/apache/geronimo/system/main/Daemon.class");
        }
        return sd.geronimoDetected.booleanValue();
    }

    /**
     * 判断 isGlassfish 相关数据或状态。
     *
     * @return 处理后的结果数据
     */
    public static boolean isGlassfish() {
        ServerDetector sd = singletonInstance;
        if (sd.glassfishDetected == null) {
            String value = System.getProperty("com.sun.aas.instanceRoot");
            if (value != null) {
                sd.glassfishDetected = Boolean.TRUE;
            } else {
                sd.glassfishDetected = Boolean.FALSE;
            }
        }
        return sd.glassfishDetected.booleanValue();
    }

    /**
     * 判断 isGlassfish2 相关数据或状态。
     *
     * @return 处理后的结果数据
     */
    public static boolean isGlassfish2() {
        ServerDetector sd = singletonInstance;
        if (sd.glassfishV2Detected == null) {
            if (isGlassfish() && !isGlassfish3()) {
                sd.glassfishV2Detected = Boolean.TRUE;
            } else {
                sd.glassfishV2Detected = Boolean.FALSE;
            }
        }
        return sd.glassfishV2Detected.booleanValue();
    }

    /**
     * 判断 isGlassfish3 相关数据或状态。
     *
     * @return 处理后的结果数据
     */
    public static boolean isGlassfish3() {
        ServerDetector sd = singletonInstance;
        if (sd.glassfishV3Detected == null) {
            String value = "";
            if (isGlassfish()) {
                value = getString(System.getProperty("product.name"));
            }
            if (value.equals("GlassFish/v3")) {
                sd.glassfishV3Detected = Boolean.TRUE;
            } else {
                sd.glassfishV3Detected = Boolean.FALSE;
            }
        }
        return sd.glassfishV3Detected.booleanValue();
    }

    /**
     * 判断 isJBoss 相关数据或状态。
     *
     * @return 处理后的结果数据
     */
    public static boolean isJBoss() {
        ServerDetector sd = singletonInstance;
        if (sd.jbossDetected == null) {
            sd.jbossDetected = _detect("/org/jboss/Main.class");
        }
        return sd.jbossDetected.booleanValue();
    }

    /**
     * 判断 isJetty 相关数据或状态。
     *
     * @return 处理后的结果数据
     */
    public static boolean isJetty() {
        ServerDetector sd = singletonInstance;
        if (sd.jettyDetected == null) {
            sd.jettyDetected = _detect("/org/mortbay/jetty/Server.class");
        }
        return sd.jettyDetected.booleanValue();
    }

    /**
     * 判断 isJOnAS 相关数据或状态。
     *
     * @return 处理后的结果数据
     */
    public static boolean isJOnAS() {
        ServerDetector sd = singletonInstance;
        if (sd.jonasDetected == null) {
            sd.jonasDetected = _detect("/org/objectweb/jonas/server/Server.class");
        }
        return sd.jonasDetected.booleanValue();
    }

    /**
     * 判断 isOC4J 相关数据或状态。
     *
     * @return 处理后的结果数据
     */
    public static boolean isOC4J() {
        ServerDetector sd = singletonInstance;
        if (sd.oc4jDetected == null) {
            sd.oc4jDetected = _detect("oracle.oc4j.util.ClassUtils");
        }
        return sd.oc4jDetected.booleanValue();
    }

    /**
     * 判断 isResin 相关数据或状态。
     *
     * @return 处理后的结果数据
     */
    public static boolean isResin() {
        ServerDetector sd = singletonInstance;
        if (sd.resinDetected == null) {
            sd.resinDetected = _detect("/com/caucho/server/resin/Resin.class");
        }
        return sd.resinDetected.booleanValue();
    }

    public static boolean isSupportsComet() {
        return false;
    }

    /**
     * 判断 isTomcat 相关数据或状态。
     *
     * @return 处理后的结果数据
     */
    public static boolean isTomcat() {
        ServerDetector sd = singletonInstance;
        if (sd.tomcatDetected == null) {
            sd.tomcatDetected = _detect("/org/apache/catalina/startup/Bootstrap.class");
        }
        if (sd.tomcatDetected == null) {
            sd.tomcatDetected = _detect("/org/apache/catalina/startup/Embedded.class");
        }
        return sd.tomcatDetected.booleanValue();
    }

    /**
     * 判断 isJakarta 相关数据或状态。
     *
     * @return 处理后的结果数据
     */
    public static boolean isJakarta() {
        return _detect("/javax/servlet/http/HttpServlet.class").booleanValue();
    }

    /**
     * 判断 isWebLogic 相关数据或状态。
     *
     * @return 处理后的结果数据
     */
    public static boolean isWebLogic() {
        ServerDetector sd = singletonInstance;
        if (sd.weblogicDetected == null) {
            sd.weblogicDetected = _detect("/weblogic/Server.class");
        }
        return sd.weblogicDetected.booleanValue();
    }

    /**
     * 判断 isWebSphere 相关数据或状态。
     *
     * @return 处理后的结果数据
     */
    public static boolean isWebSphere() {
        ServerDetector sd = singletonInstance;
        if (sd.websphereDetected == null) {
            sd.websphereDetected = _detect("/com/ibm/websphere/product/VersionInfo.class");
        }
        return sd.websphereDetected.booleanValue();
    }

    /**
     * 处理 _detect 业务逻辑。
     *
     * @param className className 参数
     * @return 处理后的结果数据
     */
    private static Boolean _detect(String className) {
        try {
            ClassLoader.getSystemClassLoader().loadClass(className);
            return Boolean.TRUE;
        } catch (ClassNotFoundException e) {
            ServerDetector sd = singletonInstance;
            Class<?> c = sd.getClass();
            if (c.getResource(className) != null) {
                return Boolean.TRUE;
            }
            return Boolean.FALSE;
        }
    }

    /**
     * 获取 getString 相关数据或状态。
     *
     * @param value value 参数
     * @return 处理后的结果数据
     */
    public static String getString(String value) {
        return getString(value, "");
    }

    /**
     * 获取 getString 相关数据或状态。
     *
     * @param value value 参数
     * @param defaultValue defaultValue 参数
     * @return 处理后的结果数据
     */
    public static String getString(String value, String defaultValue) {
        return get(value, defaultValue);
    }

    /**
     * 获取 get 相关数据或状态。
     *
     * @param value value 参数
     * @param defaultValue defaultValue 参数
     * @return 处理后的结果数据
     */
    public static String get(String value, String defaultValue) {
        if (value != null) {
            return replace(value.trim(), "\r\n", StaticUtils.EOL_LF);
        }
        return defaultValue;
    }

    /**
     * 处理 replace 业务逻辑。
     *
     * @param s s 参数
     * @param oldSub oldSub 参数
     * @param newSub newSub 参数
     * @return 处理后的结果数据
     */
    public static String replace(String s, String oldSub, String newSub) {
        if (s == null || oldSub == null || newSub == null) {
            return null;
        }
        int y = s.indexOf(oldSub);
        if (y >= 0) {
            StringBuilder sb = new StringBuilder(s.length() + (5 * newSub.length()));
            int length = oldSub.length();
            int x = 0;
            while (x <= y) {
                sb.append(s.substring(x, y));
                sb.append(newSub);
                x = y + length;
                y = s.indexOf(oldSub, x);
            }
            sb.append(s.substring(x));
            return sb.toString();
        }
        return s;
    }
}
