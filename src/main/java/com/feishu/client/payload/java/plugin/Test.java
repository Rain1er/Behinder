package com.feishu.client.payload.java.plugin;

import java.io.ObjectInputStream;
import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

public class Test implements Serializable {
    /**
     * 读取 readObject 相关数据或状态。
     *
     * @param in in 参数
     */
    private void readObject(ObjectInputStream in) {
    }

    /**
     * 处理 main 业务逻辑。
     *
     * @param args args 参数
     */
    public static void main(String[] args) {
        Map<String, Object> a = new HashMap<>();
        System.out.println(a.getClass());
    }
}
