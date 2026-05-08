package com.feishu.client.utils.jc;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.Reader;
import java.io.Writer;
import java.net.URI;
import javax.lang.model.element.Modifier;
import javax.lang.model.element.NestingKind;
import javax.tools.JavaFileObject;

/**
 * 封装CustomJava文件对象相关逻辑。
 */
public class CustomJavaFileObject implements JavaFileObject {
    private final String binaryName;
    private final URI uri;
    private final String name;

    public CustomJavaFileObject(String binaryName, URI uri) {
        this.uri = uri;
        this.binaryName = binaryName;
        this.name = uri.getPath() == null ? uri.getSchemeSpecificPart() : uri.getPath();
    }

    /**
     * 处理 toUri 业务逻辑。
     *
     * @return 处理后的结果数据
     */
    public URI toUri() {
        return this.uri;
    }

    /**
     * 打开 openInputStream 相关数据或状态。
     *
     * @return 处理后的结果数据
     * @throws IOException 调用过程中发生业务处理异常时抛出
     */
    public InputStream openInputStream() throws IOException {
        return this.uri.toURL().openStream();
    }

    /**
     * 打开 openOutputStream 相关数据或状态。
     *
     * @return 处理后的结果数据
     * @throws IOException 调用过程中发生业务处理异常时抛出
     */
    public OutputStream openOutputStream() throws IOException {
        throw new UnsupportedOperationException();
    }

    public String getName() {
        return this.name;
    }

    /**
     * 打开 openReader 相关数据或状态。
     *
     * @param ignoreEncodingErrors ignoreEncodingErrors 参数
     * @return 处理后的结果数据
     * @throws IOException 调用过程中发生业务处理异常时抛出
     */
    public Reader openReader(boolean ignoreEncodingErrors) throws IOException {
        throw new UnsupportedOperationException();
    }

    /**
     * 获取 getCharContent 相关数据或状态。
     *
     * @param ignoreEncodingErrors ignoreEncodingErrors 参数
     * @return 处理后的结果数据
     * @throws IOException 调用过程中发生业务处理异常时抛出
     */
    public CharSequence getCharContent(boolean ignoreEncodingErrors) throws IOException {
        throw new UnsupportedOperationException();
    }

    /**
     * 打开 openWriter 相关数据或状态。
     *
     * @return 处理后的结果数据
     * @throws IOException 调用过程中发生业务处理异常时抛出
     */
    public Writer openWriter() throws IOException {
        throw new UnsupportedOperationException();
    }

    /**
     * 获取 getLastModified 相关数据或状态。
     *
     * @return 处理后的结果数据
     */
    public long getLastModified() {
        return 0L;
    }

    /**
     * 删除 delete 相关数据或状态。
     *
     * @return 处理后的结果数据
     */
    public boolean delete() {
        throw new UnsupportedOperationException();
    }

    /**
     * 获取 getKind 相关数据或状态。
     *
     * @return 处理后的结果数据
     */
    public JavaFileObject.Kind getKind() {
        return JavaFileObject.Kind.CLASS;
    }

    /**
     * 判断 isNameCompatible 相关数据或状态。
     *
     * @param simpleName simpleName 参数
     * @param kind kind 参数
     * @return 处理后的结果数据
     */
    public boolean isNameCompatible(String simpleName, JavaFileObject.Kind kind) {
        String baseName = simpleName + kind.extension;
        return kind.equals(getKind()) && (baseName.equals(getName()) || getName().endsWith(new StringBuilder().append("/").append(baseName).toString()));
    }

    /**
     * 获取 getNestingKind 相关数据或状态。
     *
     * @return 处理后的结果数据
     */
    public NestingKind getNestingKind() {
        throw new UnsupportedOperationException();
    }

    /**
     * 获取 getAccessLevel 相关数据或状态。
     *
     * @return 处理后的结果数据
     */
    public Modifier getAccessLevel() {
        throw new UnsupportedOperationException();
    }

    /**
     * 处理 binaryName 业务逻辑。
     *
     * @return 处理后的结果数据
     */
    public String binaryName() {
        return this.binaryName;
    }

    /**
     * 处理 toString 业务逻辑。
     *
     * @return 处理后的结果数据
     */
    public String toString() {
        return "CustomJavaFileObject{uri=" + this.uri + '}';
    }
}
