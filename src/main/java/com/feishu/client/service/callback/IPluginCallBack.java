package com.feishu.client.service.callback;

/**
 * 定义I插件CallBack相关接口。
 */
public interface IPluginCallBack {
    /**
     * 处理 onSuccess 业务逻辑。
     *
     * @param str str 参数
     * @param str2 str2 参数
     */
    void onSuccess(String str, String str2);

    /**
     * 处理 onFail 业务逻辑。
     *
     * @param str str 参数
     */
    void onFail(String str);
}
