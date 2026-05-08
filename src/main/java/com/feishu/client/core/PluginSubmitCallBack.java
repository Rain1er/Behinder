package com.feishu.client.core;

/**
 * 定义插件SubmitCallBack相关接口。
 */
public interface PluginSubmitCallBack {
    /**
     * 处理 onPluginSubmit 业务逻辑。
     *
     * @param str str 参数
     * @param str2 str2 参数
     */
    void onPluginSubmit(String str, String str2);

    /**
     * 处理 onResult 业务逻辑。
     *
     * @param str str 参数
     * @param str2 str2 参数
     */
    void onResult(String str, String str2);
}
