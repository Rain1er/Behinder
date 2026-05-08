package com.feishu.client.utils.custom;

import java.io.IOException;
import java.net.URL;
import java.net.URLConnection;
import java.net.URLStreamHandler;

/**
 * 封装Restrict文件Handler相关逻辑。
 */
public class RestrictFileHandler extends URLStreamHandler {
    /**
     * 打开 openConnection 相关数据或状态。
     *
     * @param url url 参数
     * @return 处理后的结果数据
     * @throws IOException 调用过程中发生业务处理异常时抛出
     */
    @Override
    protected URLConnection openConnection(URL url) throws IOException {
        throw new IOException("File protocol is disabled.");
    }
}
