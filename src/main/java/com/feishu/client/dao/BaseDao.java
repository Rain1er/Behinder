package com.feishu.client.dao;

import java.lang.reflect.Field;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import com.feishu.client.core.AppConstants;
import com.feishu.client.entity.AlreadyExistException;
import com.feishu.client.utils.Utils;

/**
 * 封装Base的数据访问操作。
 */
public class BaseDao {
    private ShellManager shellManager;
    protected Connection connection;

    public BaseDao() {
        try {
            this.connection = DBClient.getConnection();
        } catch (Exception exception) {
            exception.printStackTrace();
        }
    }

    /**
     * 处理 main 业务逻辑。
     *
     * @param args args 参数
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public static void main(String[] args) throws Exception {
    }

    /**
     * 获取 getUniqueKey 相关数据或状态。
     *
     * @param clazz clazz 参数
     * @return 处理后的结果数据
     */
    private List<Field> getUniqueKey(Class clazz) {
        List<Field> list = new ArrayList<>();
        for (Field field : clazz.getDeclaredFields()) {
            if (field.getDeclaredAnnotation(PrimaryKey.class) != null) {
                list.add(field);
            }
        }
        return list;
    }

    /**
     * 新增 addEntity 相关数据或状态。
     *
     * @param entity entity 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public int addEntity(Object entity) throws Exception {
        Class<?> cls = entity.getClass();
        String table = cls.getSimpleName();
        List<Field> uniqueKeyList = new ArrayList<>();
        String insertSQL = String.format("insert into %s", table);
        String keySQL = AppConstants.LEFT_PARENTHESIS;
        String valueSQL = " values(";
        List<Object> valueList = new ArrayList<>();
        for (Field field : cls.getDeclaredFields()) {
            field.setAccessible(true);
            if (field.getDeclaredAnnotation(PrimaryKey.class) != null) {
                uniqueKeyList.add(field);
            }
            if (!field.getName().equals("id") && field.get(entity) != null) {
                keySQL = keySQL + field.getName() + ",";
                valueSQL = valueSQL + "?,";
                valueList.add(field.get(entity));
            }
        }
        String insertSQL2 = insertSQL + (keySQL.substring(0, keySQL.length() - 1) + AppConstants.RIGHT_PARENTHESIS) + (valueSQL.substring(0, valueSQL.length() - 1) + AppConstants.RIGHT_PARENTHESIS);
        String findSQL = String.format("select count(*) from %s where ", table);
        String whereSQL = "";
        for (Field uniqueField : uniqueKeyList) {
            whereSQL = whereSQL + uniqueField.getName() + "=? and ";
        }
        PreparedStatement statement = this.connection.prepareStatement(findSQL + (whereSQL + " 1=1"));
        for (int i = 0; i < uniqueKeyList.size(); i++) {
            Field field2 = uniqueKeyList.get(i);
            if (Integer.TYPE.equals(field2.getType())) {
                statement.setInt(i + 1, field2.getInt(entity));
            } else if (String.class.equals(field2.getType())) {
                statement.setString(i + 1, field2.get(entity).toString());
            } else if (Timestamp.class.equals(field2.getType())) {
                statement.setTimestamp(i + 1, (Timestamp) field2.get(entity));
            }
        }
        int num = statement.executeQuery().getInt(1);
        statement.close();
        if (num > 0) {
            throw new AlreadyExistException(String.format("该%s已存在", table));
        }
        PreparedStatement statement2 = this.connection.prepareStatement(insertSQL2);
        for (int i2 = 0; i2 < valueList.size(); i2++) {
            Object value = valueList.get(i2);
            if (Integer.class.equals(value.getClass())) {
                statement2.setInt(i2 + 1, ((Integer) value).intValue());
            } else if (String.class.equals(value.getClass())) {
                statement2.setString(i2 + 1, value.toString());
            } else if (Timestamp.class.equals(value.getClass())) {
                statement2.setTimestamp(i2 + 1, (Timestamp) value);
            }
        }
        int num2 = statement2.executeUpdate();
        statement2.close();
        return num2;
    }

    /**
     * 处理 delEntity 业务逻辑。
     *
     * @param entity entity 参数
     * @param params params 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public int delEntity(Object entity, HashMap[] params) throws Exception {
        String table = entity.getClass().getSimpleName();
        String delSQL = String.format("delete from %s where id= ?", table);
        PreparedStatement statement = this.connection.prepareStatement(delSQL);
        statement.setInt(1, ((Integer) getField(entity, "id")).intValue());
        int num = statement.executeUpdate();
        statement.close();
        return num;
    }

    /**
     * 处理 delEntity 业务逻辑。
     *
     * @param entity entity 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public int delEntity(Object entity) throws Exception {
        String table = entity.getClass().getSimpleName();
        String delSQL = String.format("delete from %s where id= ?", table);
        PreparedStatement statement = this.connection.prepareStatement(delSQL);
        statement.setInt(1, ((Integer) getField(entity, "id")).intValue());
        int num = statement.executeUpdate();
        statement.close();
        return num;
    }

    /**
     * 获取 getField 相关数据或状态。
     *
     * @param object object 参数
     * @param name name 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    private Object getField(Object object, String name) throws Exception {
        Field field = object.getClass().getDeclaredField(name);
        field.setAccessible(true);
        return field.get(object);
    }

    /**
     * 设置 setField 相关数据或状态。
     *
     * @param object object 参数
     * @param name name 参数
     * @param value value 参数
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public void setField(Object object, String name, Object value) throws Exception {
        Field field = object.getClass().getDeclaredField(name);
        field.setAccessible(true);
        if (value == null && (field.getType() == Integer.class || field.getType() == Integer.TYPE)) {
            value = 0;
        }
        if (field.getType() == Timestamp.class) {
            if (value == null) {
                value = Utils.getCurrentDate();
            } else {
                value = Utils.stringToTimestamp(value.toString());
            }
        }
        field.set(object, value);
    }
}
