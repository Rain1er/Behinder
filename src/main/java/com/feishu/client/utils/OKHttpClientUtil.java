package com.feishu.client.utils;

import java.io.IOException;
import java.net.Proxy;
import java.net.URL;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import com.feishu.client.ui.controller.MainController;
import okhttp3.ConnectionPool;
import okhttp3.ConnectionSpec;
import okhttp3.Cookie;
import okhttp3.CookieJar;
import okhttp3.Headers;
import okhttp3.HttpUrl;
import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import okhttp3.TlsVersion;
import okhttp3.internal.http.RealResponseBody;
import okio.GzipSource;
import okio.Okio;

/**
 * 提供OKHTTP客户端工具方法。
 */
public class OKHttpClientUtil {
    private static ConcurrentHashMap<String, Set<Cookie>> cookieStore = new ConcurrentHashMap<>();
    private static ConnectionSpec spec = new ConnectionSpec.Builder(ConnectionSpec.MODERN_TLS).tlsVersions(TlsVersion.TLS_1_0, TlsVersion.TLS_1_1, TlsVersion.TLS_1_2, TlsVersion.TLS_1_3).build();
    private static OkHttpClient client = new OkHttpClient().newBuilder().connectTimeout(10, TimeUnit.SECONDS).sslSocketFactory(SSLSocketClient.getSSLSocketFactory(), SSLSocketClient.getX509TrustManager()).hostnameVerifier(SSLSocketClient.getHostnameVerifier()).connectionSpecs(Arrays.asList(ConnectionSpec.MODERN_TLS, ConnectionSpec.COMPATIBLE_TLS, ConnectionSpec.CLEARTEXT, spec)).readTimeout(60, TimeUnit.SECONDS).proxy((Proxy) MainController.currentProxy.get("proxy")).connectionPool(new ConnectionPool(100, 30, TimeUnit.SECONDS)).cookieJar(new CookieJar() {
        /**
         * 保存 saveFromResponse 相关数据或状态。
         *
         * @param url url 参数
         * @param cookies cookies 参数
         */
        @Override // okhttp3.CookieJar
        public void saveFromResponse(HttpUrl url, List<Cookie> cookies) {
            OKHttpClientUtil.cookieStore.put(url.host() + url.port(), new HashSet(cookies));
        }

        /**
         * 加载 loadForRequest 相关数据或状态。
         *
         * @param url url 参数
         * @return 处理后的结果数据
         */
        @Override // okhttp3.CookieJar
        public List<Cookie> loadForRequest(HttpUrl url) {
            Set<Cookie> cookieSet = (Set) OKHttpClientUtil.cookieStore.get(url.host() + url.port());
            return cookieSet != null ? new ArrayList(cookieSet) : new ArrayList();
        }
    }).build();

    /**
     * 处理 post 业务逻辑。
     *
     * @param url url 参数
     * @param headers headers 参数
     * @param requestBody requestBody 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public static Map<String, Object> post(String url, Map<String, String> headers, byte[] requestBody) throws Exception {
        Map<String, Object> result = new HashMap<>();
        URL httpUrl = new URL(url);
        String host = httpUrl.getHost();
        int port = Utils.getUrlPort(httpUrl);
        RequestBody body = RequestBody.create(requestBody);
        Request.Builder builder = new Request.Builder().url(url).post(body);
        headers.put("Content-Length", body.contentLength() + "");
        String[] headerKeys = (String[]) headers.keySet().toArray(new String[0]);
        Arrays.sort(headerKeys);
        for (String key : headerKeys) {
            try {
                String value = headers.get(key);
                builder.addHeader(key, value);
                if (key.toLowerCase().equals("cookie")) {
                    if (value.indexOf("=") < 0) {
                        value = "=" + value;
                    }
                    String cookieKey = value.substring(0, value.indexOf("="));
                    String cookieValue = value.substring(value.indexOf("=") + 1);
                    Cookie cookie = new Cookie.Builder().domain(httpUrl.getHost()).name(cookieKey).value(cookieValue).build();
                    Set<Cookie> cookieSet = cookieStore.get(host + port);
                    if (cookieSet == null) {
                        cookieSet = new HashSet();
                    }
                    cookieSet.add(cookie);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        Request request = builder.build();
        try {
            Response response = client.newCall(request).execute();
            try {
                Map<String, String> responseHeader = new HashMap<>();
                Headers resheaders = response.headers();
                for (String header : resheaders.names()) {
                    responseHeader.put(header, resheaders.get(header));
                }
                result.put("data", response.body().bytes());
                responseHeader.put("status", response.code() + "");
                result.put("header", responseHeader);
                if (response != null) {
                    response.close();
                }
                return result;
            } finally {
            }
        } catch (Exception e2) {
            throw e2;
        }
    }

    /**
     * 设置 setProxy 相关数据或状态。
     *
     * @param proxy proxy 参数
     */
    public static void setProxy(Proxy proxy) {
        client = client.newBuilder().proxy(proxy).build();
    }

    /**
     * 封装UnzippingInterceptor相关逻辑。
     */
    private static class UnzippingInterceptor implements Interceptor {
        private UnzippingInterceptor() {
        }

        /**
         * 处理 intercept 业务逻辑。
         *
         * @param chain chain 参数
         * @return 处理后的结果数据
         * @throws IOException 调用过程中发生业务处理异常时抛出
         */
        @Override // okhttp3.Interceptor
        public Response intercept(Interceptor.Chain chain) throws IOException {
            Response response = chain.proceed(chain.request());
            return unzip(response);
        }

        /**
         * 处理 unzip 业务逻辑。
         *
         * @param response response 参数
         * @return 处理后的结果数据
         * @throws IOException 调用过程中发生业务处理异常时抛出
         */
        private Response unzip(Response response) throws IOException {
            if (response.body() == null) {
                return response;
            }
            String contentEncoding = response.headers().get("Content-Encoding");
            if (contentEncoding != null && contentEncoding.equals("gzip")) {
                Long.valueOf(response.body().contentLength());
                GzipSource responseBody = new GzipSource(response.body().source());
                Headers strippedHeaders = response.headers().newBuilder().removeAll("Content-Encoding").removeAll("Content-Length").build();
                return response.newBuilder().headers(strippedHeaders).body(new RealResponseBody(response.body().contentType().toString(), -1L, Okio.buffer(responseBody))).build();
            }
            return response;
        }
    }

    /**
     * 处理 clearSession 业务逻辑。
     *
     * @param url url 参数
     */
    public static void clearSession(String url) {
        try {
            URL httpUrl = new URL(url);
            String host = httpUrl.getHost();
            int port = Utils.getUrlPort(httpUrl);
            cookieStore.remove(host + port);
        } catch (Exception e) {
        }
    }
}
