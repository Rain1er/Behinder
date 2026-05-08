package com.feishu.client.dao;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.util.ArrayList;
import java.util.List;
import javafx.fxml.FXMLLoader;
import com.feishu.client.entity.Plugin;

/**
 * 封装插件的数据访问操作。
 */
public class PluginDao extends BaseDao {
    /**
     * 处理 findPluginByType 业务逻辑。
     *
     * @param type type 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public List<Plugin> findPluginByType(int type) throws Exception {
        List<Plugin> result = new ArrayList<>();
        PreparedStatement statement = this.connection.prepareStatement("select * from Plugin where type = ?");
        statement.setInt(1, type);
        ResultSet rs = statement.executeQuery();
        ResultSetMetaData resultSetMetaData = rs.getMetaData();
        while (rs.next()) {
            int numColumns = resultSetMetaData.getColumnCount();
            Plugin plugin = new Plugin();
            for (int i = 1; i <= numColumns; i++) {
                String columnName = resultSetMetaData.getColumnName(i);
                setField(plugin, columnName, rs.getObject(columnName));
            }
            result.add(plugin);
        }
        statement.close();
        return result;
    }

    /**
     * 处理 findPluginByScriptType 业务逻辑。
     *
     * @param scriptType scriptType 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public List<Plugin> findPluginByScriptType(String scriptType) throws Exception {
        List<Plugin> result = new ArrayList<>();
        PreparedStatement statement = this.connection.prepareStatement("select * from Plugin where scriptType like ?");
        statement.setString(1, FXMLLoader.RESOURCE_KEY_PREFIX + scriptType + FXMLLoader.RESOURCE_KEY_PREFIX);
        ResultSet rs = statement.executeQuery();
        ResultSetMetaData resultSetMetaData = rs.getMetaData();
        while (rs.next()) {
            int numColumns = resultSetMetaData.getColumnCount();
            Plugin plugin = new Plugin();
            for (int i = 1; i <= numColumns; i++) {
                String columnName = resultSetMetaData.getColumnName(i);
                setField(plugin, columnName, rs.getObject(columnName));
            }
            result.add(plugin);
        }
        statement.close();
        return result;
    }

    /**
     * 处理 findAllPlugins 业务逻辑。
     *
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public List<Plugin> findAllPlugins() throws Exception {
        List<Plugin> result = new ArrayList<>();
        PreparedStatement statement = this.connection.prepareStatement("select * from Plugin");
        ResultSet rs = statement.executeQuery();
        ResultSetMetaData resultSetMetaData = rs.getMetaData();
        while (rs.next()) {
            int numColumns = resultSetMetaData.getColumnCount();
            Plugin plugin = new Plugin();
            for (int i = 1; i <= numColumns; i++) {
                String columnName = resultSetMetaData.getColumnName(i);
                setField(plugin, columnName, rs.getObject(columnName));
            }
            result.add(plugin);
        }
        statement.close();
        return result;
    }

    /**
     * 处理 findPluginByOs 业务逻辑。
     *
     * @param os os 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public List<Plugin> findPluginByOs(int os) throws Exception {
        List<Plugin> result = new ArrayList<>();
        PreparedStatement statement = this.connection.prepareStatement("select * from Plugin where os = ?");
        statement.setInt(1, os);
        ResultSet rs = statement.executeQuery();
        ResultSetMetaData resultSetMetaData = rs.getMetaData();
        while (rs.next()) {
            int numColumns = resultSetMetaData.getColumnCount();
            Plugin plugin = new Plugin();
            for (int i = 1; i <= numColumns; i++) {
                String columnName = resultSetMetaData.getColumnName(i);
                setField(plugin, columnName, rs.getObject(columnName));
            }
            result.add(plugin);
        }
        statement.close();
        return result;
    }

    /**
     * 处理 findPluginByLanguageAndOs 业务逻辑。
     *
     * @param language language 参数
     * @param os os 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public List<Plugin> findPluginByLanguageAndOs(int language, int os) throws Exception {
        List<Plugin> result = new ArrayList<>();
        PreparedStatement statement = this.connection.prepareStatement("select * from Plugin where language=? and os = ?");
        statement.setInt(1, language);
        statement.setInt(2, os);
        ResultSet rs = statement.executeQuery();
        ResultSetMetaData resultSetMetaData = rs.getMetaData();
        while (rs.next()) {
            int numColumns = resultSetMetaData.getColumnCount();
            Plugin plugin = new Plugin();
            for (int i = 1; i <= numColumns; i++) {
                String columnName = resultSetMetaData.getColumnName(i);
                setField(plugin, columnName, rs.getObject(columnName));
            }
            result.add(plugin);
        }
        statement.close();
        return result;
    }

    /**
     * 处理 findPluginById 业务逻辑。
     *
     * @param id id 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public Plugin findPluginById(int id) throws Exception {
        Plugin plugin = null;
        PreparedStatement statement = this.connection.prepareStatement("select * from Plugin where id = ?");
        statement.setInt(1, id);
        ResultSet rs = statement.executeQuery();
        ResultSetMetaData resultSetMetaData = rs.getMetaData();
        if (rs.next()) {
            int numColumns = resultSetMetaData.getColumnCount();
            plugin = new Plugin();
            for (int i = 1; i <= numColumns; i++) {
                String columnName = resultSetMetaData.getColumnName(i);
                setField(plugin, columnName, rs.getObject(columnName));
            }
        }
        statement.close();
        return plugin;
    }

    /**
     * 处理 main 业务逻辑。
     *
     * @param args args 参数
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public static void main(String[] args) throws Exception {
    }
}
