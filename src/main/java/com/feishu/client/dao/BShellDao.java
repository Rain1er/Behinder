package com.feishu.client.dao;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.util.ArrayList;
import java.util.List;
import com.feishu.client.entity.BShell;

/**
 * 封装BShell的数据访问操作。
 */
public class BShellDao extends BaseDao {
    /**
     * 处理 findBShellByShellId 业务逻辑。
     *
     * @param shellId shellId 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public List<BShell> findBShellByShellId(int shellId) throws Exception {
        List<BShell> result = new ArrayList<>();
        PreparedStatement statement = this.connection.prepareStatement("select * from BShell where hostId in (select id from Host where shellId=?)");
        statement.setInt(1, shellId);
        ResultSet rs = statement.executeQuery();
        ResultSetMetaData resultSetMetaData = rs.getMetaData();
        while (rs.next()) {
            int numColumns = resultSetMetaData.getColumnCount();
            BShell bShell = new BShell();
            for (int i = 1; i <= numColumns; i++) {
                String columnName = resultSetMetaData.getColumnName(i);
                setField(bShell, columnName, rs.getObject(columnName));
            }
            result.add(bShell);
        }
        statement.close();
        return result;
    }

    /**
     * 删除 deleteById 相关数据或状态。
     *
     * @param bShellId bShellId 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public int deleteById(int bShellId) throws Exception {
        PreparedStatement statement = this.connection.prepareStatement("delete from BShell where id= ?");
        statement.setInt(1, bShellId);
        int num = statement.executeUpdate();
        statement.close();
        return num;
    }
}
