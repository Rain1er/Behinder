package com.feishu.client.entity;

/**
 * 封装DecryptException相关逻辑。
 */
public class DecryptException extends Exception {
    private String statusCode;
    private String responseBody;

    public DecryptException(String statusCode, String responseBody) {
        this.statusCode = statusCode;
        this.responseBody = responseBody;
    }

    /**
     * 获取 getMessage 相关数据或状态。
     *
     * @return 处理后的结果数据
     */
    @Override // java.lang.Throwable
    public String getMessage() {
        return "解密错误，HTTP响应值为：" + this.statusCode;
    }

    public String getResponseBody() {
        return this.responseBody;
    }
}
