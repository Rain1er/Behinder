package com.feishu.client.dao;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import com.feishu.client.utils.Utils;
import org.sqlite.JDBC;

/**
 * 封装数据库客户端相关逻辑。
 */
public class DBClient {
    private static final String driverClassName = "org.sqlite.JDBC";
    private static String databasePath = "data.db";
    private static String databaseUrl = JDBC.PREFIX + databasePath;
    private static Connection connection = null;

    /**
     * 获取 getConnection 相关数据或状态。
     *
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public static Connection getConnection() throws Exception {
        if (connection == null) {
            databasePath = Utils.getSelfPath("UTF-8") + File.separator + "data.db";
            databaseUrl = JDBC.PREFIX + databasePath;
            if (!new File(databasePath).exists()) {
                throw new Exception("数据库文件丢失，无法启动。");
            }
            Class.forName(driverClassName);
            connection = DriverManager.getConnection(databaseUrl);
            connection.setAutoCommit(true);
            return connection;
        }
        return connection;
    }
}
