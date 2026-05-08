package com.feishu.client.dao;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.util.ArrayList;
import java.util.List;
import javafx.fxml.FXMLLoader;
import com.feishu.client.entity.Service;

/**
 * 封装服务的数据访问操作。
 */
public class ServiceDao extends BaseDao {
    /**
     * 处理 findServiceByHostId 业务逻辑。
     *
     * @param hostId hostId 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public List<Service> findServiceByHostId(int hostId) throws Exception {
        List<Service> result = new ArrayList<>();
        PreparedStatement statement = this.connection.prepareStatement("select * from Service where hostId = ?");
        statement.setInt(1, hostId);
        ResultSet rs = statement.executeQuery();
        ResultSetMetaData resultSetMetaData = rs.getMetaData();
        while (rs.next()) {
            int numColumns = resultSetMetaData.getColumnCount();
            Service service = new Service();
            for (int i = 1; i <= numColumns; i++) {
                String columnName = resultSetMetaData.getColumnName(i);
                setField(service, columnName, rs.getObject(columnName));
            }
            result.add(service);
        }
        statement.close();
        return result;
    }

    /**
     * 处理 findServiceByShellId 业务逻辑。
     *
     * @param shellId shellId 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public List<Service> findServiceByShellId(int shellId) throws Exception {
        List<Service> result = new ArrayList<>();
        PreparedStatement statement = this.connection.prepareStatement("select a.* from Service as a,Host as b where a.hostId =b.id and b.shellId= ?");
        statement.setInt(1, shellId);
        ResultSet rs = statement.executeQuery();
        ResultSetMetaData resultSetMetaData = rs.getMetaData();
        while (rs.next()) {
            int numColumns = resultSetMetaData.getColumnCount();
            Service service = new Service();
            for (int i = 1; i <= numColumns; i++) {
                String columnName = resultSetMetaData.getColumnName(i);
                setField(service, columnName, rs.getObject(columnName));
            }
            result.add(service);
        }
        statement.close();
        return result;
    }

    /**
     * 删除 deleteServiceByShellId 相关数据或状态。
     *
     * @param shellId shellId 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public int deleteServiceByShellId(int shellId) throws Exception {
        PreparedStatement statement = this.connection.prepareStatement("delete from Service where hostId in (select id from Host where shellId = ?)");
        statement.setInt(1, shellId);
        int num = statement.executeUpdate();
        statement.close();
        return num;
    }

    /**
     * 搜索 searchServiceByShellIdAndNameOrPort 相关数据或状态。
     *
     * @param shellId shellId 参数
     * @param keyword keyword 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public List<Service> searchServiceByShellIdAndNameOrPort(int shellId, String keyword) throws Exception {
        List<Service> result = new ArrayList<>();
        PreparedStatement statement = this.connection.prepareStatement("select a.* from Service as a,Host as b where a.hostId =b.id and b.shellId= ? and (name like ? or port = ? )");
        statement.setInt(1, shellId);
        statement.setString(2, FXMLLoader.RESOURCE_KEY_PREFIX + keyword + FXMLLoader.RESOURCE_KEY_PREFIX);
        int port = 0;
        try {
            port = Integer.parseInt(keyword);
        } catch (Exception e) {
        }
        statement.setInt(3, port);
        ResultSet rs = statement.executeQuery();
        ResultSetMetaData resultSetMetaData = rs.getMetaData();
        while (rs.next()) {
            int numColumns = resultSetMetaData.getColumnCount();
            Service service = new Service();
            for (int i = 1; i <= numColumns; i++) {
                String columnName = resultSetMetaData.getColumnName(i);
                setField(service, columnName, rs.getObject(columnName));
            }
            result.add(service);
        }
        statement.close();
        return result;
    }

    /**
     * 处理 findServiceById 业务逻辑。
     *
     * @param id id 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public Service findServiceById(int id) throws Exception {
        Service service = null;
        PreparedStatement statement = this.connection.prepareStatement("select * from Service where id = ?");
        statement.setInt(1, id);
        ResultSet rs = statement.executeQuery();
        ResultSetMetaData resultSetMetaData = rs.getMetaData();
        if (rs.next()) {
            int numColumns = resultSetMetaData.getColumnCount();
            service = new Service();
            for (int i = 1; i <= numColumns; i++) {
                String columnName = resultSetMetaData.getColumnName(i);
                setField(service, columnName, rs.getObject(columnName));
            }
        }
        statement.close();
        return service;
    }
}
