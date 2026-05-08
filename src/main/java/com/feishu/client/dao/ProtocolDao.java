package com.feishu.client.dao;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import com.feishu.client.entity.Protocol;

/**
 * 封装协议的数据访问操作。
 */
public class ProtocolDao extends BaseDao {
    /**
     * 获取 getProtocolByName 相关数据或状态。
     *
     * @param name name 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public Protocol getProtocolByName(String name) throws Exception {
        Protocol protocol = null;
        PreparedStatement statement = this.connection.prepareStatement("select * from Procotols where name = ?");
        statement.setString(1, name);
        ResultSet rs = statement.executeQuery();
        ResultSetMetaData resultSetMetaData = rs.getMetaData();
        if (rs.next()) {
            int numColumns = resultSetMetaData.getColumnCount();
            protocol = new Protocol();
            for (int i = 1; i <= numColumns; i++) {
                String columnName = resultSetMetaData.getColumnName(i);
                setField(protocol, columnName, rs.getObject(columnName));
            }
        }
        statement.close();
        return protocol;
    }
}
