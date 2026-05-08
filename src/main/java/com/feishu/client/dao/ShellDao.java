package com.feishu.client.dao;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.util.ArrayList;
import java.util.List;
import com.feishu.client.entity.Shell;

/**
 * 封装Shell的数据访问操作。
 */
public class ShellDao extends BaseDao {
    /**
     * 处理 findShellByTransProtocolName 业务逻辑。
     *
     * @param transProtocolName transProtocolName 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public List<Shell> findShellByTransProtocolName(String transProtocolName) throws Exception {
        List<Shell> result = new ArrayList<>();
        PreparedStatement statement = this.connection.prepareStatement("select a.* from Shell as a,TransProtocol as b  where a.transProtocolId =b.id and b.name=?");
        statement.setString(1, transProtocolName);
        ResultSet rs = statement.executeQuery();
        ResultSetMetaData resultSetMetaData = rs.getMetaData();
        while (rs.next()) {
            int numColumns = resultSetMetaData.getColumnCount();
            Shell shell = new Shell();
            for (int i = 1; i <= numColumns; i++) {
                String columnName = resultSetMetaData.getColumnName(i);
                setField(shell, columnName, rs.getObject(columnName));
            }
            result.add(shell);
        }
        statement.close();
        return result;
    }

    /**
     * 处理 findShellByTransProtocolNameAndType 业务逻辑。
     *
     * @param transProtocolName transProtocolName 参数
     * @param type type 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public List<Shell> findShellByTransProtocolNameAndType(String transProtocolName, String type) throws Exception {
        List<Shell> result = new ArrayList<>();
        PreparedStatement statement = this.connection.prepareStatement("select a.* from shells as a,TransProtocol as b  where a.transProtocolId =b.id and b.name=? and a.type=?");
        statement.setString(1, transProtocolName);
        statement.setString(2, type);
        ResultSet rs = statement.executeQuery();
        ResultSetMetaData resultSetMetaData = rs.getMetaData();
        while (rs.next()) {
            int numColumns = resultSetMetaData.getColumnCount();
            Shell shell = new Shell();
            for (int i = 1; i <= numColumns; i++) {
                String columnName = resultSetMetaData.getColumnName(i);
                setField(shell, columnName, rs.getObject(columnName));
            }
            result.add(shell);
        }
        statement.close();
        return result;
    }

    /**
     * 处理 findShellById 业务逻辑。
     *
     * @param id id 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public Shell findShellById(int id) throws Exception {
        Shell shell = null;
        PreparedStatement statement = this.connection.prepareStatement("select * from Shell where id = ?");
        statement.setInt(1, id);
        ResultSet rs = statement.executeQuery();
        ResultSetMetaData resultSetMetaData = rs.getMetaData();
        if (rs.next()) {
            int numColumns = resultSetMetaData.getColumnCount();
            shell = new Shell();
            for (int i = 1; i <= numColumns; i++) {
                String columnName = resultSetMetaData.getColumnName(i);
                setField(shell, columnName, rs.getObject(columnName));
            }
        }
        statement.close();
        return shell;
    }

    /**
     * 处理 findShellByUrl 业务逻辑。
     *
     * @param url url 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public Shell findShellByUrl(String url) throws Exception {
        Shell shell = null;
        PreparedStatement statement = this.connection.prepareStatement("select * from Shell where url = ?");
        statement.setString(1, url);
        ResultSet rs = statement.executeQuery();
        ResultSetMetaData resultSetMetaData = rs.getMetaData();
        if (rs.next()) {
            int numColumns = resultSetMetaData.getColumnCount();
            shell = new Shell();
            for (int i = 1; i <= numColumns; i++) {
                String columnName = resultSetMetaData.getColumnName(i);
                setField(shell, columnName, rs.getObject(columnName));
            }
        }
        statement.close();
        return shell;
    }
}
