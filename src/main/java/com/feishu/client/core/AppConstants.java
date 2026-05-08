package com.feishu.client.core;

/**
 * 封装AppConstants相关逻辑。
 */
public final class AppConstants {
    public static final String GETTER_PREFIX = "get";
    public static final String SETTER_PREFIX = "set";
    public static final String BOOLEAN_GETTER_PREFIX = "is";
    public static final String HYPHEN = "-";
    public static final String BINARY_CONTENT_TYPE = "application/octet-stream";
    public static final String TEXT_CONTENT_TYPE = "text/plain";
    public static final int MILLISECONDS_PER_SECOND = 1000;
    public static final int DEFAULT_SOCKET_TIMEOUT_MILLIS = 6000;
    public static final String DATABASE_TYPE_ORACLE = "oracle";
    public static final int HIGH_BYTE_MASK = 65280;
    public static final String MD5_ALGORITHM = "MD5";
    public static final String SEMICOLON = ";";
    public static final String LEFT_PARENTHESIS = "(";
    public static final String RIGHT_PARENTHESIS = ")";
    public static final String LEFT_BRACKET = "[";
    public static final String ACTION_START = "start";
    public static final String ACTION_CREATE = "create";
    public static final String ACTION_LIST = "list";
    public static final String FIELD_IMAGE = "image";
    public static final String FIELD_COMMENT = "comment";
    public static final String FIELD_PORT = "port";
    public static final String FIELD_SERVICE = "service";
    public static final String FIELD_OUTPUT = "output";
    public static final String PROXY_USERNAME_KEY = "username";
    public static final String AES_ALGORITHM = "AES";
    public static final String PACKAGE_SEPARATOR = ".";
    public static final String LEGACY_TERMINAL_MEMBER = "t";

    private AppConstants() {
    }
}
