package com.feishu.client.core;

/**
 * 定义插件结果CallBack相关接口。
 */
public interface PluginResultCallBack {
    /**
     * 处理 onPluginResult 业务逻辑。
     *
     * @param str str 参数
     * @param str2 str2 参数
     * @param str3 str3 参数
     */
    void onPluginResult(String str, String str2, String str3);
}
