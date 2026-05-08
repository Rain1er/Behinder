package com.feishu.client.dao;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.util.ArrayList;
import java.util.List;
import com.feishu.client.entity.TransProtocol;

/**
 * 封装传输协议的数据访问操作。
 */
public class TransProtocolDao extends BaseDao {
    /**
     * 处理 findTransProtocolById 业务逻辑。
     *
     * @param id id 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public TransProtocol findTransProtocolById(int id) throws Exception {
        TransProtocol transProtocol = null;
        PreparedStatement statement = this.connection.prepareStatement("select * from TransProtocol where id = ?");
        statement.setInt(1, id);
        ResultSet rs = statement.executeQuery();
        ResultSetMetaData resultSetMetaData = rs.getMetaData();
        while (rs.next()) {
            int numColumns = resultSetMetaData.getColumnCount();
            transProtocol = new TransProtocol();
            for (int i = 1; i <= numColumns; i++) {
                String columnName = resultSetMetaData.getColumnName(i);
                setField(transProtocol, columnName, rs.getObject(columnName));
            }
        }
        statement.close();
        return transProtocol;
    }

    /**
     * 处理 findLegacyTransProtocolByTypeAndName 业务逻辑。
     *
     * @param scriptType scriptType 参数
     * @param name name 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public TransProtocol findLegacyTransProtocolByTypeAndName(String scriptType, String name) throws Exception {
        TransProtocol transProtocol = null;
        PreparedStatement statement = this.connection.prepareStatement("select * from TransProtocol where id <0 and type=? and name=?");
        statement.setString(1, scriptType);
        statement.setString(2, name);
        ResultSet rs = statement.executeQuery();
        ResultSetMetaData resultSetMetaData = rs.getMetaData();
        while (rs.next()) {
            int numColumns = resultSetMetaData.getColumnCount();
            transProtocol = new TransProtocol();
            for (int i = 1; i <= numColumns; i++) {
                String columnName = resultSetMetaData.getColumnName(i);
                setField(transProtocol, columnName, rs.getObject(columnName));
            }
        }
        statement.close();
        return transProtocol;
    }

    /**
     * 处理 findTransProtocols 业务逻辑。
     *
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public List<TransProtocol> findTransProtocols() throws Exception {
        List<TransProtocol> result = new ArrayList<>();
        PreparedStatement statement = this.connection.prepareStatement("select * from TransProtocol");
        ResultSet rs = statement.executeQuery();
        ResultSetMetaData resultSetMetaData = rs.getMetaData();
        while (rs.next()) {
            int numColumns = resultSetMetaData.getColumnCount();
            TransProtocol transProtocol = new TransProtocol();
            for (int i = 1; i <= numColumns; i++) {
                String columnName = resultSetMetaData.getColumnName(i);
                setField(transProtocol, columnName, rs.getObject(columnName));
            }
            result.add(transProtocol);
        }
        statement.close();
        return result;
    }

    /**
     * 处理 findTransProtocolsByName 业务逻辑。
     *
     * @param name name 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public List<TransProtocol> findTransProtocolsByName(String name) throws Exception {
        List<TransProtocol> result = new ArrayList<>();
        PreparedStatement statement = this.connection.prepareStatement("select * from TransProtocol where name=?");
        statement.setString(1, name);
        ResultSet rs = statement.executeQuery();
        ResultSetMetaData resultSetMetaData = rs.getMetaData();
        while (rs.next()) {
            int numColumns = resultSetMetaData.getColumnCount();
            TransProtocol transProtocol = new TransProtocol();
            for (int i = 1; i <= numColumns; i++) {
                String columnName = resultSetMetaData.getColumnName(i);
                setField(transProtocol, columnName, rs.getObject(columnName));
            }
            result.add(transProtocol);
        }
        statement.close();
        return result;
    }

    /**
     * 处理 findTransProtocolsById 业务逻辑。
     *
     * @param id id 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public List<TransProtocol> findTransProtocolsById(int id) throws Exception {
        List<TransProtocol> result = new ArrayList<>();
        PreparedStatement statement = this.connection.prepareStatement("select * from TransProtocol where name=(select distinct(name) from TransProtocol where id=?)");
        statement.setInt(1, id);
        ResultSet rs = statement.executeQuery();
        ResultSetMetaData resultSetMetaData = rs.getMetaData();
        while (rs.next()) {
            int numColumns = resultSetMetaData.getColumnCount();
            TransProtocol transProtocol = new TransProtocol();
            for (int i = 1; i <= numColumns; i++) {
                String columnName = resultSetMetaData.getColumnName(i);
                setField(transProtocol, columnName, rs.getObject(columnName));
            }
            result.add(transProtocol);
        }
        statement.close();
        return result;
    }

    /**
     * 处理 findTransProtocolByNameAndType 业务逻辑。
     *
     * @param name name 参数
     * @param type type 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public TransProtocol findTransProtocolByNameAndType(String name, String type) throws Exception {
        TransProtocol transProtocol = null;
        PreparedStatement statement = this.connection.prepareStatement("select * from TransProtocol where name = ? and type = ?");
        statement.setString(1, name);
        statement.setString(2, type);
        ResultSet rs = statement.executeQuery();
        ResultSetMetaData resultSetMetaData = rs.getMetaData();
        if (rs.next()) {
            int numColumns = resultSetMetaData.getColumnCount();
            transProtocol = new TransProtocol();
            for (int i = 1; i <= numColumns; i++) {
                String columnName = resultSetMetaData.getColumnName(i);
                setField(transProtocol, columnName, rs.getObject(columnName));
            }
        }
        statement.close();
        return transProtocol;
    }

    /**
     * 处理 findTransProtocolByType 业务逻辑。
     *
     * @param type type 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public List<TransProtocol> findTransProtocolByType(String type) throws Exception {
        List<TransProtocol> result = new ArrayList<>();
        PreparedStatement statement = this.connection.prepareStatement("select * from TransProtocol where type = ? and id>0");
        statement.setString(1, type);
        ResultSet rs = statement.executeQuery();
        ResultSetMetaData resultSetMetaData = rs.getMetaData();
        while (rs.next()) {
            int numColumns = resultSetMetaData.getColumnCount();
            TransProtocol transProtocol = new TransProtocol();
            for (int i = 1; i <= numColumns; i++) {
                String columnName = resultSetMetaData.getColumnName(i);
                setField(transProtocol, columnName, rs.getObject(columnName));
            }
            result.add(transProtocol);
        }
        statement.close();
        return result;
    }

    /**
     * 更新 updateTransProtocol 相关数据或状态。
     *
     * @param name name 参数
     * @param type type 参数
     * @param encode encode 参数
     * @param decode decode 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public int updateTransProtocol(String name, String type, String encode, String decode) throws Exception {
        PreparedStatement statement = this.connection.prepareStatement("update TransProtocol set encode=?,decode=? where name= ? and type = ?");
        statement.setString(1, encode);
        statement.setString(2, decode);
        statement.setString(3, name);
        statement.setString(4, type);
        int num = statement.executeUpdate();
        statement.close();
        return num;
    }

    /**
     * 删除 deleteByName 相关数据或状态。
     *
     * @param name name 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public int deleteByName(String name) throws Exception {
        PreparedStatement statement = this.connection.prepareStatement("delete from TransProtocol where name= ?");
        statement.setString(1, name);
        int num = statement.executeUpdate();
        statement.close();
        return num;
    }
}
