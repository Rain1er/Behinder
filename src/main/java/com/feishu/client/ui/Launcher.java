package com.feishu.client.ui;

/**
 * 封装Launcher相关逻辑。
 */
public class Launcher {
    /**
     * 处理 main 业务逻辑。
     *
     * @param args args 参数
     */
    public static void main(String[] args) {
        try {
            Main.main(args);
        } catch (Throwable e) {
            e.printStackTrace();
        }
    }
}
