package com.feishu.client.dao;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.util.ArrayList;
import java.util.List;
import javafx.fxml.FXMLLoader;
import com.feishu.client.entity.Host;

/**
 * 封装主机的数据访问操作。
 */
public class HostDao extends BaseDao {
    /**
     * 处理 findHostByShellId 业务逻辑。
     *
     * @param shellId shellId 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public List<Host> findHostByShellId(int shellId) throws Exception {
        List<Host> result = new ArrayList<>();
        PreparedStatement statement = this.connection.prepareStatement("select * from Host where shellId = ?");
        statement.setInt(1, shellId);
        ResultSet rs = statement.executeQuery();
        ResultSetMetaData resultSetMetaData = rs.getMetaData();
        while (rs.next()) {
            int numColumns = resultSetMetaData.getColumnCount();
            Host host = new Host();
            for (int i = 1; i <= numColumns; i++) {
                String columnName = resultSetMetaData.getColumnName(i);
                setField(host, columnName, rs.getObject(columnName));
            }
            result.add(host);
        }
        statement.close();
        return result;
    }

    /**
     * 搜索 searchHostByShellIdAndIpOrComment 相关数据或状态。
     *
     * @param shellId shellId 参数
     * @param keyword keyword 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public List<Host> searchHostByShellIdAndIpOrComment(int shellId, String keyword) throws Exception {
        List<Host> result = new ArrayList<>();
        PreparedStatement statement = this.connection.prepareStatement("select * from Host where shellId = ? and ( ip like ? or comment like ?)");
        statement.setInt(1, shellId);
        statement.setString(2, FXMLLoader.RESOURCE_KEY_PREFIX + keyword + FXMLLoader.RESOURCE_KEY_PREFIX);
        statement.setString(3, FXMLLoader.RESOURCE_KEY_PREFIX + keyword + FXMLLoader.RESOURCE_KEY_PREFIX);
        ResultSet rs = statement.executeQuery();
        ResultSetMetaData resultSetMetaData = rs.getMetaData();
        while (rs.next()) {
            int numColumns = resultSetMetaData.getColumnCount();
            Host host = new Host();
            for (int i = 1; i <= numColumns; i++) {
                String columnName = resultSetMetaData.getColumnName(i);
                setField(host, columnName, rs.getObject(columnName));
            }
            result.add(host);
        }
        statement.close();
        return result;
    }

    /**
     * 处理 findHostByShellIdAndIp 业务逻辑。
     *
     * @param shellId shellId 参数
     * @param ip ip 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public Host findHostByShellIdAndIp(int shellId, String ip) throws Exception {
        Host host = null;
        PreparedStatement statement = this.connection.prepareStatement("select * from Host where shellId = ? and ip = ?");
        statement.setInt(1, shellId);
        statement.setString(2, ip);
        ResultSet rs = statement.executeQuery();
        ResultSetMetaData resultSetMetaData = rs.getMetaData();
        if (rs.next()) {
            int numColumns = resultSetMetaData.getColumnCount();
            host = new Host();
            for (int i = 1; i <= numColumns; i++) {
                String columnName = resultSetMetaData.getColumnName(i);
                setField(host, columnName, rs.getObject(columnName));
            }
        }
        statement.close();
        return host;
    }

    /**
     * 处理 findHostById 业务逻辑。
     *
     * @param id id 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public Host findHostById(int id) throws Exception {
        Host host = null;
        PreparedStatement statement = this.connection.prepareStatement("select * from Host where id = ?");
        statement.setInt(1, id);
        ResultSet rs = statement.executeQuery();
        ResultSetMetaData resultSetMetaData = rs.getMetaData();
        if (rs.next()) {
            int numColumns = resultSetMetaData.getColumnCount();
            host = new Host();
            for (int i = 1; i <= numColumns; i++) {
                String columnName = resultSetMetaData.getColumnName(i);
                setField(host, columnName, rs.getObject(columnName));
            }
        }
        statement.close();
        return host;
    }

    /**
     * 处理 findHostByIp 业务逻辑。
     *
     * @param ip ip 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public Host findHostByIp(String ip) throws Exception {
        Host host = null;
        PreparedStatement statement = this.connection.prepareStatement("select * from Host where ip = ?");
        statement.setString(1, ip);
        ResultSet rs = statement.executeQuery();
        ResultSetMetaData resultSetMetaData = rs.getMetaData();
        if (rs.next()) {
            int numColumns = resultSetMetaData.getColumnCount();
            host = new Host();
            for (int i = 1; i <= numColumns; i++) {
                String columnName = resultSetMetaData.getColumnName(i);
                setField(host, columnName, rs.getObject(columnName));
            }
        }
        statement.close();
        return host;
    }

    /**
     * 删除 deleteHostByIp 相关数据或状态。
     *
     * @param ip ip 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public int deleteHostByIp(String ip) throws Exception {
        PreparedStatement statement = this.connection.prepareStatement("delete from Host where ip= ?");
        statement.setString(1, ip);
        int num = statement.executeUpdate();
        statement.close();
        return num;
    }

    /**
     * 删除 deleteHostByShellId 相关数据或状态。
     *
     * @param shellId shellId 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public int deleteHostByShellId(int shellId) throws Exception {
        PreparedStatement statement = this.connection.prepareStatement("delete from Host where shellId= ?");
        statement.setInt(1, shellId);
        int num = statement.executeUpdate();
        statement.close();
        return num;
    }

    /**
     * 更新 updateComment 相关数据或状态。
     *
     * @param ip ip 参数
     * @param comment comment 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public int updateComment(String ip, String comment) throws Exception {
        PreparedStatement statement = this.connection.prepareStatement("update Host set comment=? where ip= ?");
        statement.setString(1, comment);
        statement.setString(2, ip);
        int num = statement.executeUpdate();
        statement.close();
        return num;
    }
}
