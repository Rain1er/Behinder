package com.feishu.client.dao;

import java.io.File;
import java.net.InetAddress;
import java.net.URL;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.Statement;
import java.sql.Timestamp;
import javafx.fxml.FXMLLoader;
import com.feishu.client.utils.Utils;
import org.json.JSONArray;
import org.json.JSONObject;
import org.sqlite.JDBC;

/**
 * 封装Shell管理器相关逻辑。
 */
public class ShellManager {
    private static final String driverClassName = "org.sqlite.JDBC";
    private static String databasePath = "data.db";
    private static String databaseUrl = JDBC.PREFIX + databasePath;
    private Connection connection;

    public ShellManager() throws Exception {
        this.connection = null;
        this.connection = DBClient.getConnection();
    }

    public ShellManager(String dbPath) throws Exception {
        this.connection = null;
        databasePath = dbPath;
        databaseUrl = JDBC.PREFIX + databasePath;
        if (!new File(databasePath).exists()) {
            throw new Exception("数据库文件丢失，无法启动。");
        }
        Class.forName(driverClassName);
        this.connection = DriverManager.getConnection(databaseUrl);
        this.connection.setAutoCommit(true);
    }

    /**
     * 关闭 closeConnection 相关数据或状态。
     *
     */
    public void closeConnection() {
        try {
            if (this.connection != null && !this.connection.isClosed()) {
                this.connection.close();
            }
        } catch (Exception e) {
        }
    }

    /**
     * 列出 listShell 相关数据或状态。
     *
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public JSONArray listShell() throws Exception {
        JSONArray result = new JSONArray();
        Statement statement = this.connection.createStatement();
        ResultSet rs = statement.executeQuery("select * from shells");
        ResultSetMetaData resultSetMetaData = rs.getMetaData();
        while (rs.next()) {
            int numColumns = resultSetMetaData.getColumnCount();
            JSONObject obj = new JSONObject();
            for (int i = 1; i <= numColumns; i++) {
                String columnName = resultSetMetaData.getColumnName(i);
                obj.put(columnName, rs.getObject(columnName));
            }
            result.put(obj);
        }
        statement.close();
        return result;
    }

    /**
     * 处理 findShellByCatagory 业务逻辑。
     *
     * @param catagoryName catagoryName 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public JSONArray findShellByCatagory(String catagoryName) throws Exception {
        JSONArray result = new JSONArray();
        PreparedStatement statement = this.connection.prepareStatement("select * from shells where catagory=?");
        statement.setString(1, catagoryName);
        ResultSet rs = statement.executeQuery();
        ResultSetMetaData resultSetMetaData = rs.getMetaData();
        while (rs.next()) {
            int numColumns = resultSetMetaData.getColumnCount();
            JSONObject obj = new JSONObject();
            for (int i = 1; i <= numColumns; i++) {
                String columnName = resultSetMetaData.getColumnName(i);
                obj.put(columnName, rs.getObject(columnName));
            }
            result.put(obj);
        }
        statement.close();
        return result;
    }

    /**
     * 处理 findShellByUrl 业务逻辑。
     *
     * @param url url 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public JSONArray findShellByUrl(String url) throws Exception {
        JSONArray result = new JSONArray();
        PreparedStatement statement = this.connection.prepareStatement("select * from shells where url like ?");
        statement.setString(1, FXMLLoader.RESOURCE_KEY_PREFIX + url + FXMLLoader.RESOURCE_KEY_PREFIX);
        ResultSet rs = statement.executeQuery();
        ResultSetMetaData resultSetMetaData = rs.getMetaData();
        while (rs.next()) {
            int numColumns = resultSetMetaData.getColumnCount();
            JSONObject obj = new JSONObject();
            for (int i = 1; i <= numColumns; i++) {
                String columnName = resultSetMetaData.getColumnName(i);
                obj.put(columnName, rs.getObject(columnName));
            }
            result.put(obj);
        }
        statement.close();
        return result;
    }

    /**
     * 获取 getShellByUrl 相关数据或状态。
     *
     * @param url url 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public JSONArray getShellByUrl(String url) throws Exception {
        JSONArray result = new JSONArray();
        PreparedStatement statement = this.connection.prepareStatement("select * from shells where url = ?");
        statement.setString(1, url);
        ResultSet rs = statement.executeQuery();
        ResultSetMetaData resultSetMetaData = rs.getMetaData();
        while (rs.next()) {
            int numColumns = resultSetMetaData.getColumnCount();
            JSONObject obj = new JSONObject();
            for (int i = 1; i <= numColumns; i++) {
                String columnName = resultSetMetaData.getColumnName(i);
                obj.put(columnName, rs.getObject(columnName));
            }
            result.put(obj);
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
    public JSONArray findShellByTransProtocolNameAndType(String transProtocolName, String type) throws Exception {
        JSONArray result = new JSONArray();
        PreparedStatement statement = this.connection.prepareStatement("select a.* from shells as a,TransProtocol as b  where a.transProtocolId =b.id and b.name=? and a.type=?");
        statement.setString(1, transProtocolName);
        statement.setString(2, type);
        ResultSet rs = statement.executeQuery();
        ResultSetMetaData resultSetMetaData = rs.getMetaData();
        while (rs.next()) {
            int numColumns = resultSetMetaData.getColumnCount();
            JSONObject obj = new JSONObject();
            for (int i = 1; i <= numColumns; i++) {
                String columnName = resultSetMetaData.getColumnName(i);
                obj.put(columnName, rs.getObject(columnName));
            }
            result.put(obj);
        }
        statement.close();
        return result;
    }

    /**
     * 处理 findShellByType 业务逻辑。
     *
     * @param type type 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public JSONArray findShellByType(String type) throws Exception {
        JSONArray result = new JSONArray();
        PreparedStatement statement = this.connection.prepareStatement("select * from shells where type=?");
        statement.setString(1, type);
        ResultSet rs = statement.executeQuery();
        ResultSetMetaData resultSetMetaData = rs.getMetaData();
        while (rs.next()) {
            int numColumns = resultSetMetaData.getColumnCount();
            JSONObject obj = new JSONObject();
            for (int i = 1; i <= numColumns; i++) {
                String columnName = resultSetMetaData.getColumnName(i);
                obj.put(columnName, rs.getObject(columnName));
            }
            result.put(obj);
        }
        statement.close();
        return result;
    }

    /**
     * 列出 listCatagory 相关数据或状态。
     *
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public JSONArray listCatagory() throws Exception {
        JSONArray result = new JSONArray();
        Statement statement = this.connection.createStatement();
        ResultSet rs = statement.executeQuery("select * from catagory");
        ResultSetMetaData resultSetMetaData = rs.getMetaData();
        while (rs.next()) {
            int numColumns = resultSetMetaData.getColumnCount();
            JSONObject obj = new JSONObject();
            for (int i = 1; i <= numColumns; i++) {
                String columnName = resultSetMetaData.getColumnName(i);
                obj.put(columnName, rs.getObject(columnName));
            }
            result.put(obj);
        }
        statement.close();
        return result;
    }

    /**
     * 处理 findShell 业务逻辑。
     *
     * @param shellID shellID 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public JSONObject findShell(int shellID) throws Exception {
        JSONArray result = new JSONArray();
        PreparedStatement statement = this.connection.prepareStatement("select * from shells where id=?");
        statement.setInt(1, shellID);
        ResultSet rs = statement.executeQuery();
        ResultSetMetaData resultSetMetaData = rs.getMetaData();
        while (rs.next()) {
            int numColumns = resultSetMetaData.getColumnCount();
            JSONObject obj = new JSONObject();
            for (int i = 1; i <= numColumns; i++) {
                String columnName = resultSetMetaData.getColumnName(i);
                obj.put(columnName, rs.getObject(columnName));
            }
            result.put(obj);
        }
        statement.close();
        if (result.length() == 0) {
            return null;
        }
        return result.getJSONObject(0);
    }

    /**
     * 处理 findHostByIP 业务逻辑。
     *
     * @param shellID shellID 参数
     * @param ip ip 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public JSONObject findHostByIP(int shellID, String ip) throws Exception {
        JSONArray result = new JSONArray();
        PreparedStatement statement = this.connection.prepareStatement("select * from hosts where shellid=? and ip=?");
        statement.setInt(1, shellID);
        statement.setString(2, ip);
        ResultSet rs = statement.executeQuery();
        ResultSetMetaData resultSetMetaData = rs.getMetaData();
        while (rs.next()) {
            int numColumns = resultSetMetaData.getColumnCount();
            JSONObject obj = new JSONObject();
            for (int i = 1; i <= numColumns; i++) {
                String columnName = resultSetMetaData.getColumnName(i);
                obj.put(columnName, rs.getObject(columnName));
            }
            result.put(obj);
        }
        statement.close();
        if (result.length() == 0) {
            return null;
        }
        return result.getJSONObject(0);
    }

    /**
     * 新增 addShell 相关数据或状态。
     *
     * @param url url 参数
     * @param transProtocolId transProtocolId 参数
     * @param type type 参数
     * @param password password 参数
     * @param catagory catagory 参数
     * @param os os 参数
     * @param comment comment 参数
     * @param headers headers 参数
     * @param status status 参数
     * @param memType memType 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public int addShell(String url, int transProtocolId, String type, String password, String catagory, String os, String comment, String headers, int status, int memType) throws Exception {
        PreparedStatement statement = this.connection.prepareStatement("select count(*) from shells where url=?");
        statement.setString(1, url);
        int num = statement.executeQuery().getInt(1);
        statement.close();
        if (num > 0) {
            throw new Exception("该URL已存在");
        }
        PreparedStatement statement2 = this.connection.prepareStatement("insert into shells(url,ip,transProtocolId,type,catagory,os,comment,headers,addtime,updatetime,accesstime,status,memType,password) values (?,?,?,?,?,?,?,?,?,?,?,?,?,?)");
        statement2.setString(1, url);
        statement2.setString(2, InetAddress.getByName(new URL(url).getHost()).getHostAddress());
        statement2.setInt(3, transProtocolId);
        statement2.setString(4, type);
        statement2.setString(5, catagory);
        statement2.setString(6, os);
        statement2.setString(7, comment);
        statement2.setString(8, headers);
        Timestamp now = new Timestamp(System.currentTimeMillis());
        statement2.setTimestamp(9, now);
        statement2.setTimestamp(10, now);
        statement2.setTimestamp(11, now);
        statement2.setInt(12, status);
        statement2.setInt(13, memType);
        statement2.setString(14, password);
        int num2 = statement2.executeUpdate();
        statement2.close();
        return num2;
    }

    /**
     * 设置 setShellStatus 相关数据或状态。
     *
     * @param shellID shellID 参数
     * @param status status 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public int setShellStatus(int shellID, int status) throws Exception {
        PreparedStatement statement = this.connection.prepareStatement("update shells set status=? where id=?");
        statement.setInt(1, status);
        statement.setInt(2, shellID);
        int num = statement.executeUpdate();
        statement.close();
        return num;
    }

    /**
     * 新增 addCatagory 相关数据或状态。
     *
     * @param name name 参数
     * @param comment comment 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public int addCatagory(String name, String comment) throws Exception {
        PreparedStatement statement = this.connection.prepareStatement("select count(*) from catagory where name=?");
        statement.setString(1, name);
        int num = statement.executeQuery().getInt(1);
        statement.close();
        if (num > 0) {
            throw new Exception("该分类已存在");
        }
        PreparedStatement statement2 = this.connection.prepareStatement("insert into catagory(name,comment) values (?,?)");
        statement2.setString(1, name);
        int num2 = statement2.executeUpdate();
        statement2.close();
        return num2;
    }

    /**
     * 新增 addHost 相关数据或状态。
     *
     * @param shellID shellID 参数
     * @param ip ip 参数
     * @param os os 参数
     * @param comment comment 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public int addHost(int shellID, String ip, String os, String comment) throws Exception {
        PreparedStatement statement = this.connection.prepareStatement("select count(*) from hosts where shellid=? and  ip=?");
        statement.setInt(1, shellID);
        statement.setString(2, ip);
        int num = statement.executeQuery().getInt(1);
        statement.close();
        if (num > 0) {
            throw new Exception("该资产已存在");
        }
        PreparedStatement statement2 = this.connection.prepareStatement("insert into hosts(shellID,ip,os,comment) values (?,?,?,?)");
        statement2.setInt(1, shellID);
        statement2.setString(2, ip);
        statement2.setString(3, os);
        statement2.setString(4, comment);
        int num2 = statement2.executeUpdate();
        statement2.close();
        return num2;
    }

    /**
     * 新增 addService 相关数据或状态。
     *
     * @param hostID hostID 参数
     * @param port port 参数
     * @param name name 参数
     * @param banner banner 参数
     * @param comment comment 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public int addService(int hostID, String port, String name, String banner, String comment) throws Exception {
        PreparedStatement statement = this.connection.prepareStatement("select count(*) from services where hostid=? and  port=?");
        statement.setInt(1, hostID);
        statement.setString(2, port);
        int num = statement.executeQuery().getInt(1);
        statement.close();
        if (num > 0) {
            throw new Exception("该端口已存在");
        }
        PreparedStatement statement2 = this.connection.prepareStatement("insert into services(hostid,name,port,banner,comment) values (?,?,?,?)");
        statement2.setInt(1, hostID);
        statement2.setString(2, name);
        statement2.setString(3, port);
        statement2.setString(4, banner);
        statement2.setString(5, comment);
        int num2 = statement2.executeUpdate();
        statement2.close();
        return num2;
    }

    /**
     * 新增 addPlugin 相关数据或状态。
     *
     * @param name name 参数
     * @param version version 参数
     * @param entryFile entryFile 参数
     * @param scriptType scriptType 参数
     * @param type type 参数
     * @param isGetShell isGetShell 参数
     * @param icon icon 参数
     * @param author author 参数
     * @param link link 参数
     * @param qrcode qrcode 参数
     * @param comment comment 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public int addPlugin(String name, String version, String entryFile, String scriptType, String type, int isGetShell, String icon, String author, String link, String qrcode, String comment) throws Exception {
        PreparedStatement statement = this.connection.prepareStatement("select count(*) from plugins where name=? and scripttype=?");
        statement.setString(1, name);
        statement.setString(2, scriptType);
        int num = statement.executeQuery().getInt(1);
        statement.close();
        if (num > 0) {
            throw new Exception("该插件已存在");
        }
        PreparedStatement statement2 = this.connection.prepareStatement("insert into plugins(name,version,entryFile,scriptType,type,isGetShell,icon,author,link,qrcode,comment) values (?,?,?,?,?,?,?,?,?,?,?)");
        statement2.setString(1, name);
        statement2.setString(2, version);
        statement2.setString(3, entryFile);
        statement2.setString(4, scriptType);
        statement2.setString(5, type);
        statement2.setInt(6, isGetShell);
        statement2.setString(7, icon);
        statement2.setString(8, author);
        statement2.setString(9, link);
        statement2.setString(10, qrcode);
        statement2.setString(11, comment);
        int num2 = statement2.executeUpdate();
        statement2.close();
        return num2;
    }

    /**
     * 更新 updateShell 相关数据或状态。
     *
     * @param shellID shellID 参数
     * @param url url 参数
     * @param transProtocolId transProtocolId 参数
     * @param type type 参数
     * @param password password 参数
     * @param catagory catagory 参数
     * @param comment comment 参数
     * @param headers headers 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public int updateShell(int shellID, String url, int transProtocolId, String type, String password, String catagory, String comment, String headers) throws Exception {
        PreparedStatement statement = this.connection.prepareStatement("update shells set url=?,ip=?,transProtocolId=?,type=?,catagory=?,comment=?,headers=?,updatetime=?,password=? where id=?");
        statement.setString(1, url);
        statement.setString(2, InetAddress.getByName(new URL(url).getHost()).getHostAddress());
        statement.setInt(3, transProtocolId);
        statement.setString(4, type);
        statement.setString(5, catagory);
        statement.setString(6, comment);
        statement.setString(7, headers);
        Timestamp now = new Timestamp(System.currentTimeMillis());
        statement.setTimestamp(8, now);
        statement.setString(9, password);
        statement.setInt(10, shellID);
        int num = statement.executeUpdate();
        statement.close();
        return num;
    }

    /**
     * 删除 deleteShell 相关数据或状态。
     *
     * @param shellId shellId 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public int deleteShell(int shellId) throws Exception {
        PreparedStatement statement = this.connection.prepareStatement("delete from shells where id=?");
        statement.setInt(1, shellId);
        int num = statement.executeUpdate();
        statement.close();
        return num;
    }

    /**
     * 删除 deleteCatagory 相关数据或状态。
     *
     * @param cataGoryName cataGoryName 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public int deleteCatagory(String cataGoryName) throws Exception {
        PreparedStatement statement = this.connection.prepareStatement("delete from catagory where name=?");
        statement.setString(1, cataGoryName);
        int num = statement.executeUpdate();
        statement.close();
        return num;
    }

    /**
     * 新增 addPlugin 相关数据或状态。
     *
     * @param name name 参数
     * @param type type 参数
     * @param code code 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public int addPlugin(String name, String type, String code) throws Exception {
        PreparedStatement statement = this.connection.prepareStatement("insert into plugins(name,type,code) values (?,?,?)");
        statement.setString(0, name);
        statement.setString(1, type);
        statement.setString(2, code);
        int num = statement.executeUpdate();
        statement.close();
        return num;
    }

    /**
     * 新增 addProxy 相关数据或状态。
     *
     * @param name name 参数
     * @param type type 参数
     * @param ip ip 参数
     * @param port port 参数
     * @param username username 参数
     * @param password password 参数
     * @param status status 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public int addProxy(String name, String type, String ip, int port, String username, String password, int status) throws Exception {
        PreparedStatement statement = this.connection.prepareStatement("insert into proxys(name,type,ip,port,username,password,status) values (?,?,?,?,?,?,?)");
        statement.setString(1, name);
        statement.setString(2, type);
        statement.setString(3, ip);
        statement.setInt(4, port);
        statement.setString(5, username);
        statement.setString(6, password);
        statement.setInt(7, status);
        int num = statement.executeUpdate();
        statement.close();
        return num;
    }

    /**
     * 更新 updateProxy 相关数据或状态。
     *
     * @param name name 参数
     * @param type type 参数
     * @param ip ip 参数
     * @param port port 参数
     * @param username username 参数
     * @param password password 参数
     * @param status status 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public int updateProxy(String name, String type, String ip, String port, String username, String password, int status) throws Exception {
        PreparedStatement statement = this.connection.prepareStatement("update proxys set type=?,ip=?,port=?,username=?,password=?,status=? where name=?");
        statement.setString(1, type);
        statement.setString(2, ip);
        statement.setString(3, port);
        statement.setString(4, username);
        statement.setString(5, password);
        statement.setInt(6, status);
        statement.setString(7, name);
        int num = statement.executeUpdate();
        statement.close();
        return num;
    }

    /**
     * 处理 findProxy 业务逻辑。
     *
     * @param name name 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public JSONObject findProxy(String name) throws Exception {
        JSONArray result = new JSONArray();
        PreparedStatement statement = this.connection.prepareStatement("select * from  proxys  where name=?");
        statement.setString(1, name);
        ResultSet rs = statement.executeQuery();
        ResultSetMetaData resultSetMetaData = rs.getMetaData();
        while (rs.next()) {
            int numColumns = resultSetMetaData.getColumnCount();
            JSONObject obj = new JSONObject();
            for (int i = 1; i <= numColumns; i++) {
                String columnName = resultSetMetaData.getColumnName(i);
                obj.put(columnName, rs.getObject(columnName));
            }
            result.put(obj);
        }
        statement.close();
        if (result.length() == 0) {
            return null;
        }
        return result.getJSONObject(0);
    }

    /**
     * 处理 findPluginByName 业务逻辑。
     *
     * @param scriptType scriptType 参数
     * @param name name 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public JSONObject findPluginByName(String scriptType, String name) throws Exception {
        JSONArray result = new JSONArray();
        PreparedStatement statement = this.connection.prepareStatement("select * from  plugins  where scripttype=? and name=?");
        statement.setString(1, scriptType);
        statement.setString(2, name);
        ResultSet rs = statement.executeQuery();
        ResultSetMetaData resultSetMetaData = rs.getMetaData();
        while (rs.next()) {
            int numColumns = resultSetMetaData.getColumnCount();
            JSONObject obj = new JSONObject();
            for (int i = 1; i <= numColumns; i++) {
                String columnName = resultSetMetaData.getColumnName(i);
                obj.put(columnName, rs.getObject(columnName));
            }
            result.put(obj);
        }
        if (result.length() == 0) {
            return null;
        }
        return result.getJSONObject(0);
    }

    /**
     * 更新 updatePlugin 相关数据或状态。
     *
     * @param pluginID pluginID 参数
     * @param name name 参数
     * @param type type 参数
     * @param code code 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public int updatePlugin(int pluginID, String name, String type, String code) throws Exception {
        PreparedStatement statement = this.connection.prepareStatement("update plugins set name=?,type=?,code=? where id=?");
        statement.setString(0, name);
        statement.setString(1, type);
        statement.setString(2, code);
        statement.setInt(3, pluginID);
        int num = statement.executeUpdate();
        statement.close();
        return num;
    }

    /**
     * 处理 delPlugin 业务逻辑。
     *
     * @param pluginID pluginID 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public int delPlugin(int pluginID) throws Exception {
        PreparedStatement statement = this.connection.prepareStatement("delete from plugins where id=?");
        statement.setInt(1, pluginID);
        int num = statement.executeUpdate();
        statement.close();
        return num;
    }

    /**
     * 处理 delHost 业务逻辑。
     *
     * @param hostID hostID 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public int delHost(int hostID) throws Exception {
        PreparedStatement statement = this.connection.prepareStatement("delete from hosts where id=?");
        statement.setInt(1, hostID);
        int num = statement.executeUpdate();
        statement.close();
        return num;
    }

    /**
     * 处理 delService 业务逻辑。
     *
     * @param serviceID serviceID 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public int delService(int serviceID) throws Exception {
        PreparedStatement statement = this.connection.prepareStatement("delete from service where id=?");
        statement.setInt(1, serviceID);
        int num = statement.executeUpdate();
        statement.close();
        return num;
    }

    /**
     * 列出 listPlugin 相关数据或状态。
     *
     * @param scriptType scriptType 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public JSONArray listPlugin(String scriptType) throws Exception {
        JSONArray result = new JSONArray();
        PreparedStatement statement = this.connection.prepareStatement("select * from plugins where scripttype=? or scripttype='all'");
        statement.setString(1, scriptType);
        ResultSet rs = statement.executeQuery();
        ResultSetMetaData resultSetMetaData = rs.getMetaData();
        while (rs.next()) {
            int numColumns = resultSetMetaData.getColumnCount();
            JSONObject obj = new JSONObject();
            for (int i = 1; i <= numColumns; i++) {
                String columnName = resultSetMetaData.getColumnName(i);
                obj.put(columnName, rs.getObject(columnName));
            }
            result.put(obj);
        }
        return result;
    }

    /**
     * 列出 listPlugin 相关数据或状态。
     *
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public JSONArray listPlugin() throws Exception {
        JSONArray result = new JSONArray();
        Statement statement = this.connection.createStatement();
        ResultSet rs = statement.executeQuery("select * from plugins");
        ResultSetMetaData resultSetMetaData = rs.getMetaData();
        while (rs.next()) {
            int numColumns = resultSetMetaData.getColumnCount();
            JSONObject obj = new JSONObject();
            for (int i = 1; i <= numColumns; i++) {
                String columnName = resultSetMetaData.getColumnName(i);
                obj.put(columnName, rs.getObject(columnName));
            }
            result.put(obj);
        }
        return result;
    }

    /**
     * 列出 listHost 相关数据或状态。
     *
     * @param shellID shellID 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public JSONArray listHost(int shellID) throws Exception {
        JSONArray result = new JSONArray();
        PreparedStatement statement = this.connection.prepareStatement("select * from hosts where shellid=?");
        statement.setInt(1, shellID);
        ResultSet rs = statement.executeQuery();
        ResultSetMetaData resultSetMetaData = rs.getMetaData();
        while (rs.next()) {
            int numColumns = resultSetMetaData.getColumnCount();
            JSONObject obj = new JSONObject();
            for (int i = 1; i <= numColumns; i++) {
                String columnName = resultSetMetaData.getColumnName(i);
                obj.put(columnName, rs.getObject(columnName));
            }
            result.put(obj);
        }
        return result;
    }

    /**
     * 列出 listService 相关数据或状态。
     *
     * @param hostID hostID 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public JSONArray listService(int hostID) throws Exception {
        JSONArray result = new JSONArray();
        PreparedStatement statement = this.connection.prepareStatement("select * from service where hostid=?");
        statement.setInt(1, hostID);
        ResultSet rs = statement.executeQuery();
        ResultSetMetaData resultSetMetaData = rs.getMetaData();
        while (rs.next()) {
            int numColumns = resultSetMetaData.getColumnCount();
            JSONObject obj = new JSONObject();
            for (int i = 1; i <= numColumns; i++) {
                String columnName = resultSetMetaData.getColumnName(i);
                obj.put(columnName, rs.getObject(columnName));
            }
            result.put(obj);
        }
        return result;
    }

    /**
     * 更新 updateOsInfo 相关数据或状态。
     *
     * @param shellID shellID 参数
     * @param osInfo osInfo 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public int updateOsInfo(int shellID, String osInfo) throws Exception {
        PreparedStatement statement = this.connection.prepareStatement("update shells set os=? where id=?");
        statement.setString(1, osInfo);
        statement.setInt(2, shellID);
        int num = statement.executeUpdate();
        statement.close();
        return num;
    }

    /**
     * 更新 updateMemo 相关数据或状态。
     *
     * @param shellID shellID 参数
     * @param memo memo 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public int updateMemo(int shellID, String memo) throws Exception {
        PreparedStatement statement = this.connection.prepareStatement("update shells set memo=? where id=?");
        statement.setString(1, memo);
        statement.setInt(2, shellID);
        int num = statement.executeUpdate();
        statement.close();
        return num;
    }

    /**
     * 更新 updateConfig 相关数据或状态。
     *
     * @param shellID shellID 参数
     * @param config config 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public int updateConfig(int shellID, String config) throws Exception {
        PreparedStatement statement = this.connection.prepareStatement("update shells set config=? where id=?");
        statement.setString(1, config);
        statement.setInt(2, shellID);
        int num = statement.executeUpdate();
        statement.close();
        return num;
    }
}
