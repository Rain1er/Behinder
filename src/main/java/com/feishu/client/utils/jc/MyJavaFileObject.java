package com.feishu.client.utils.jc;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.net.URI;
import javax.tools.JavaFileObject;
import javax.tools.SimpleJavaFileObject;

/**
 * 封装MyJava文件对象相关逻辑。
 */
public class MyJavaFileObject extends SimpleJavaFileObject {
    private String source;
    private ByteArrayOutputStream outPutStream;

    public MyJavaFileObject(String name, String source) {
        super(URI.create("String:///" + name + JavaFileObject.Kind.SOURCE.extension), JavaFileObject.Kind.SOURCE);
        this.source = source;
    }

    public MyJavaFileObject(String name, JavaFileObject.Kind kind) {
        super(URI.create("String:///" + name + kind.extension), kind);
        this.source = null;
    }

    /**
     * 获取 getCharContent 相关数据或状态。
     *
     * @param ignoreEncodingErrors ignoreEncodingErrors 参数
     * @return 处理后的结果数据
     */
    public CharSequence getCharContent(boolean ignoreEncodingErrors) {
        if (this.source == null) {
            throw new IllegalArgumentException("source == null");
        }
        return this.source;
    }

    /**
     * 打开 openOutputStream 相关数据或状态。
     *
     * @return 处理后的结果数据
     * @throws IOException 调用过程中发生业务处理异常时抛出
     */
    public OutputStream openOutputStream() throws IOException {
        this.outPutStream = new ByteArrayOutputStream();
        return this.outPutStream;
    }

    /**
     * 获取 getCompiledBytes 相关数据或状态。
     *
     * @return 处理后的结果数据
     */
    public byte[] getCompiledBytes() {
        return this.outPutStream.toByteArray();
    }
}
