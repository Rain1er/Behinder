package com.feishu.client.utils;

import java.security.KeyStore;
import java.security.SecureRandom;
import java.security.cert.X509Certificate;
import java.util.Arrays;
import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocketFactory;
import javax.net.ssl.TrustManager;
import javax.net.ssl.TrustManagerFactory;
import javax.net.ssl.X509TrustManager;

/**
 * 封装SSLSocket客户端相关逻辑。
 */
public class SSLSocketClient {
    /**
     * 获取 getSSLSocketFactory 相关数据或状态。
     *
     * @return 处理后的结果数据
     */
    public static SSLSocketFactory getSSLSocketFactory() {
        try {
            SSLContext sslContext = SSLContext.getInstance("SSL");
            sslContext.init(null, getTrustManager(), new SecureRandom());
            return sslContext.getSocketFactory();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 获取 getTrustManager 相关数据或状态。
     *
     * @return 处理后的结果数据
     */
    private static TrustManager[] getTrustManager() {
        return new TrustManager[]{new X509TrustManager() {
            /**
             * 检查 checkClientTrusted 相关数据或状态。
             *
             * @param chain chain 参数
             * @param authType authType 参数
             */
            @Override // javax.net.ssl.X509TrustManager
            public void checkClientTrusted(X509Certificate[] chain, String authType) {
            }

            /**
             * 检查 checkServerTrusted 相关数据或状态。
             *
             * @param chain chain 参数
             * @param authType authType 参数
             */
            @Override // javax.net.ssl.X509TrustManager
            public void checkServerTrusted(X509Certificate[] chain, String authType) {
            }

            /**
             * 获取 getAcceptedIssuers 相关数据或状态。
             *
             * @return 处理后的结果数据
             */
            @Override // javax.net.ssl.X509TrustManager
            public X509Certificate[] getAcceptedIssuers() {
                return new X509Certificate[0];
            }
        }};
    }

    /**
     * 获取 getHostnameVerifier 相关数据或状态。
     *
     * @return 处理后的结果数据
     */
    public static HostnameVerifier getHostnameVerifier() {
        return (s, sslSession) -> {
            return true;
        };
    }

    /**
     * 获取 getX509TrustManager 相关数据或状态。
     *
     * @return 处理后的结果数据
     */
    public static X509TrustManager getX509TrustManager() {
        TrustManager[] trustManagers = new TrustManager[0];
        X509TrustManager trustManager = null;
        try {
            TrustManagerFactory trustManagerFactory = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
            trustManagerFactory.init((KeyStore) null);
            trustManagers = trustManagerFactory.getTrustManagers();
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (trustManagers.length != 1 || !(trustManagers[0] instanceof X509TrustManager)) {
            throw new IllegalStateException("Unexpected default trust managers:" + Arrays.toString(trustManagers));
        }
        trustManager = (X509TrustManager) trustManagers[0];
        return trustManager;
    }
}
