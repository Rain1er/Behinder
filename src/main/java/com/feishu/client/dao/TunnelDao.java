package com.feishu.client.dao;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.util.ArrayList;
import java.util.List;
import com.feishu.client.entity.Tunnel;

/**
 * 封装隧道的数据访问操作。
 */
public class TunnelDao extends BaseDao {
    /**
     * 处理 findTunnelByShellId 业务逻辑。
     *
     * @param shellId shellId 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public List<Tunnel> findTunnelByShellId(int shellId) throws Exception {
        List<Tunnel> result = new ArrayList<>();
        PreparedStatement statement = this.connection.prepareStatement("select * from Tunnel where shellId = ?");
        statement.setInt(1, shellId);
        ResultSet rs = statement.executeQuery();
        ResultSetMetaData resultSetMetaData = rs.getMetaData();
        while (rs.next()) {
            int numColumns = resultSetMetaData.getColumnCount();
            Tunnel tunnel = new Tunnel();
            for (int i = 1; i <= numColumns; i++) {
                String columnName = resultSetMetaData.getColumnName(i);
                setField(tunnel, columnName, rs.getObject(columnName));
            }
            result.add(tunnel);
        }
        statement.close();
        return result;
    }

    /**
     * 处理 findTunnelByShellIdAndTunnel 业务逻辑。
     *
     * @param shellId shellId 参数
     * @param tunnel tunnel 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public Tunnel findTunnelByShellIdAndTunnel(int shellId, Tunnel tunnel) throws Exception {
        PreparedStatement statement = this.connection.prepareStatement("select * from Tunnel where shellId= ? and type = ? and targetIp=? and targetPort =? and remoteIp=? and remotePort = ?");
        statement.setInt(1, shellId);
        statement.setInt(2, tunnel.getType());
        statement.setString(3, tunnel.getTargetIp());
        statement.setString(4, tunnel.getTargetPort());
        statement.setString(5, tunnel.getRemoteIp());
        statement.setString(6, tunnel.getRemotePort());
        ResultSet rs = statement.executeQuery();
        ResultSetMetaData resultSetMetaData = rs.getMetaData();
        if (rs.next()) {
            int numColumns = resultSetMetaData.getColumnCount();
            for (int i = 1; i <= numColumns; i++) {
                String columnName = resultSetMetaData.getColumnName(i);
                setField(tunnel, columnName, rs.getObject(columnName));
            }
        }
        statement.close();
        return tunnel;
    }

    /**
     * 更新 updateStatus 相关数据或状态。
     *
     * @param shellId shellId 参数
     * @param tunnel tunnel 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public int updateStatus(int shellId, Tunnel tunnel) throws Exception {
        PreparedStatement statement = this.connection.prepareStatement("update Tunnel set status =? where shellId= ? and type = ? and targetIp=? and targetPort =? and remoteIp=? and remotePort = ?");
        statement.setInt(1, tunnel.getStatus());
        statement.setInt(2, shellId);
        statement.setInt(3, tunnel.getType());
        statement.setString(4, tunnel.getTargetIp());
        statement.setString(5, tunnel.getTargetPort());
        statement.setString(6, tunnel.getRemoteIp());
        statement.setString(7, tunnel.getRemotePort());
        int num = statement.executeUpdate();
        statement.close();
        return num;
    }

    /**
     * 删除 delete 相关数据或状态。
     *
     * @param shellId shellId 参数
     * @param tunnel tunnel 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public int delete(int shellId, Tunnel tunnel) throws Exception {
        PreparedStatement statement = this.connection.prepareStatement("delete from Tunnel where shellId= ? and type = ? and targetIp=? and targetPort =? and remoteIp=? and remotePort = ?");
        statement.setInt(1, shellId);
        statement.setInt(2, tunnel.getType());
        statement.setString(3, tunnel.getTargetIp());
        statement.setString(4, tunnel.getTargetPort());
        statement.setString(5, tunnel.getRemoteIp());
        statement.setString(6, tunnel.getRemotePort());
        int num = statement.executeUpdate();
        statement.close();
        return num;
    }

    /**
     * 删除 deleteByShellId 相关数据或状态。
     *
     * @param shellId shellId 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public int deleteByShellId(int shellId) throws Exception {
        PreparedStatement statement = this.connection.prepareStatement("delete from Tunnel where shellId= ? ");
        statement.setInt(1, shellId);
        int num = statement.executeUpdate();
        statement.close();
        return num;
    }

    /**
     * 更新 updateRemotePort 相关数据或状态。
     *
     * @param id id 参数
     * @param remotePort remotePort 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public int updateRemotePort(int id, String remotePort) throws Exception {
        PreparedStatement statement = this.connection.prepareStatement("update Tunnel set remotePort = ? where id = ?");
        statement.setString(1, remotePort);
        statement.setInt(2, id);
        int num = statement.executeUpdate();
        statement.close();
        return num;
    }
}
