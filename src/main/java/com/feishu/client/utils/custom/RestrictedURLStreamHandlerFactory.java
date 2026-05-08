package com.feishu.client.utils.custom;

import java.net.URLStreamHandler;
import java.net.URLStreamHandlerFactory;

/**
 * 封装RestrictedURLStreamHandlerFactory相关逻辑。
 */
public class RestrictedURLStreamHandlerFactory implements URLStreamHandlerFactory {
    /**
     * 创建 createURLStreamHandler 相关数据或状态。
     *
     * @param protocol protocol 参数
     * @return 处理后的结果数据
     */
    @Override // java.net.URLStreamHandlerFactory
    public URLStreamHandler createURLStreamHandler(String protocol) {
        if ("file".equals(protocol)) {
            return new RestrictFileHandler();
        }
        return null;
    }
}
