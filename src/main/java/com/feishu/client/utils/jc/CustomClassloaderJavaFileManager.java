package com.feishu.client.utils.jc;

import java.io.IOException;
import java.util.Collections;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import javax.tools.FileObject;
import javax.tools.JavaFileManager;
import javax.tools.JavaFileObject;
import javax.tools.StandardJavaFileManager;
import javax.tools.StandardLocation;

/**
 * 封装CustomClassloaderJava文件管理器相关逻辑。
 */
public class CustomClassloaderJavaFileManager implements JavaFileManager {
    private final ClassLoader classLoader;
    private final StandardJavaFileManager standardFileManager;
    private final PackageInternalsFinder finder;
    private final Map<String, JavaFileObject> fileObjects = new ConcurrentHashMap();

    public CustomClassloaderJavaFileManager(ClassLoader classLoader, StandardJavaFileManager standardFileManager) {
        this.classLoader = classLoader;
        this.standardFileManager = standardFileManager;
        this.finder = new PackageInternalsFinder(classLoader);
    }

    /**
     * 获取 getClassLoader 相关数据或状态。
     *
     * @param location location 参数
     * @return 处理后的结果数据
     */
    public ClassLoader getClassLoader(JavaFileManager.Location location) {
        return this.standardFileManager.getClassLoader(location);
    }

    /**
     * 处理 inferBinaryName 业务逻辑。
     *
     * @param location location 参数
     * @param file file 参数
     * @return 处理后的结果数据
     */
    public String inferBinaryName(JavaFileManager.Location location, JavaFileObject file) {
        if (file instanceof CustomJavaFileObject) {
            return ((CustomJavaFileObject) file).binaryName();
        }
        return this.standardFileManager.inferBinaryName(location, file);
    }

    /**
     * 判断 isSameFile 相关数据或状态。
     *
     * @param a a 参数
     * @param b b 参数
     * @return 处理后的结果数据
     */
    public boolean isSameFile(FileObject a, FileObject b) {
        return this.standardFileManager.isSameFile(a, b);
    }

    /**
     * 处理 handleOption 相关数据或状态。
     *
     * @param current current 参数
     * @param remaining remaining 参数
     * @return 处理后的结果数据
     */
    public boolean handleOption(String current, Iterator<String> remaining) {
        return this.standardFileManager.handleOption(current, remaining);
    }

    /**
     * 处理 hasLocation 业务逻辑。
     *
     * @param location location 参数
     * @return 处理后的结果数据
     */
    public boolean hasLocation(JavaFileManager.Location location) {
        return location == StandardLocation.CLASS_PATH || location == StandardLocation.PLATFORM_CLASS_PATH;
    }

    /**
     * 获取 getJavaFileForInput 相关数据或状态。
     *
     * @param location location 参数
     * @param className className 参数
     * @param kind kind 参数
     * @return 处理后的结果数据
     * @throws IOException 调用过程中发生业务处理异常时抛出
     */
    public JavaFileObject getJavaFileForInput(JavaFileManager.Location location, String className, JavaFileObject.Kind kind) throws IOException {
        JavaFileObject javaFileObject = fileObjects.get(className);
        if (javaFileObject == null) {
            return this.standardFileManager.getJavaFileForInput(location, className, kind);
        }
        return javaFileObject;
    }

    /**
     * 获取 getJavaFileForOutput 相关数据或状态。
     *
     * @param location location 参数
     * @param className className 参数
     * @param kind kind 参数
     * @param sibling sibling 参数
     * @return 处理后的结果数据
     * @throws IOException 调用过程中发生业务处理异常时抛出
     */
    public JavaFileObject getJavaFileForOutput(JavaFileManager.Location location, String className, JavaFileObject.Kind kind, FileObject sibling) throws IOException {
        JavaFileObject javaFileObject = new MyJavaFileObject(className, kind);
        this.fileObjects.put(className, javaFileObject);
        return javaFileObject;
    }

    /**
     * 获取 getCompiledJavaFileObject 相关数据或状态。
     *
     * @param className className 参数
     * @return 处理后的结果数据
     */
    public JavaFileObject getCompiledJavaFileObject(String className) {
        return this.fileObjects.get(className);
    }

    /**
     * 获取 getFileForInput 相关数据或状态。
     *
     * @param location location 参数
     * @param packageName packageName 参数
     * @param relativeName relativeName 参数
     * @return 处理后的结果数据
     * @throws IOException 调用过程中发生业务处理异常时抛出
     */
    public FileObject getFileForInput(JavaFileManager.Location location, String packageName, String relativeName) throws IOException {
        return this.standardFileManager.getFileForInput(location, packageName, relativeName);
    }

    /**
     * 获取 getFileForOutput 相关数据或状态。
     *
     * @param location location 参数
     * @param packageName packageName 参数
     * @param relativeName relativeName 参数
     * @param sibling sibling 参数
     * @return 处理后的结果数据
     * @throws IOException 调用过程中发生业务处理异常时抛出
     */
    public FileObject getFileForOutput(JavaFileManager.Location location, String packageName, String relativeName, FileObject sibling) throws IOException {
        return this.standardFileManager.getFileForOutput(location, packageName, relativeName, sibling);
    }

    /**
     * 处理 flush 业务逻辑。
     *
     * @throws IOException 调用过程中发生业务处理异常时抛出
     */
    public void flush() throws IOException {
        this.standardFileManager.flush();
    }

    /**
     * 关闭 close 相关数据或状态。
     *
     * @throws IOException 调用过程中发生业务处理异常时抛出
     */
    public void close() throws IOException {
        this.standardFileManager.close();
    }

    /**
     * 列出 list 相关数据或状态。
     *
     * @param location location 参数
     * @param packageName packageName 参数
     * @param kinds kinds 参数
     * @param recurse recurse 参数
     * @return 处理后的结果数据
     * @throws IOException 调用过程中发生业务处理异常时抛出
     */
    public Iterable<JavaFileObject> list(JavaFileManager.Location location, String packageName, Set<JavaFileObject.Kind> kinds, boolean recurse) throws IOException {
        if (location == StandardLocation.PLATFORM_CLASS_PATH) {
            return this.standardFileManager.list(location, packageName, kinds, recurse);
        }
        if (location == StandardLocation.CLASS_PATH && kinds.contains(JavaFileObject.Kind.CLASS)) {
            if (packageName.startsWith("java.")) {
                return this.standardFileManager.list(location, packageName, kinds, recurse);
            }
            return this.finder.find(packageName);
        }
        return Collections.emptyList();
    }

    /**
     * 判断 isSupportedOption 相关数据或状态。
     *
     * @param option option 参数
     * @return 处理后的结果数据
     */
    public int isSupportedOption(String option) {
        return -1;
    }
}
