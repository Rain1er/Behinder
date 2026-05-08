package com.feishu.client.dao;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 定义Shell动作相关接口。
 */
@Target({ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
public @interface ShellAction {
    public static final String name = "";

    /**
     * 处理 name 业务逻辑。
     *
     * @return 处理后的结果数据
     */
    String name();
}
