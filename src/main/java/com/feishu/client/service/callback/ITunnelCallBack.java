package com.feishu.client.service.callback;

/**
 * 定义I隧道CallBack相关接口。
 */
public interface ITunnelCallBack {
    /**
     * 处理 onInfo 业务逻辑。
     *
     * @param str str 参数
     */
    void onInfo(String str);

    /**
     * 处理 onError 业务逻辑。
     *
     * @param str str 参数
     */
    void onError(String str);
}
