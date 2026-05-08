package com.feishu.client.utils.jc;

import java.io.File;
import java.io.IOException;
import java.net.JarURLConnection;
import java.net.URI;
import java.net.URL;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Enumeration;
import java.util.List;
import java.util.jar.JarEntry;
import javax.tools.JavaFileObject;
import com.feishu.client.core.AppConstants;

/**
 * 封装PackageInternalsFinder相关逻辑。
 */
public class PackageInternalsFinder {
    private ClassLoader classLoader;
    private static final String CLASS_FILE_EXTENSION = ".class";

    public PackageInternalsFinder(ClassLoader classLoader) {
        this.classLoader = classLoader;
    }

    /**
     * 处理 find 业务逻辑。
     *
     * @param packageName packageName 参数
     * @return 处理后的结果数据
     * @throws IOException 调用过程中发生业务处理异常时抛出
     */
    public List<JavaFileObject> find(String packageName) throws IOException {
        String javaPackageName = packageName.replaceAll("\\.", "/");
        List<JavaFileObject> result = new ArrayList<>();
        Enumeration<URL> urlEnumeration = this.classLoader.getResources(javaPackageName);
        while (urlEnumeration.hasMoreElements()) {
            URL packageFolderURL = urlEnumeration.nextElement();
            if (packageFolderURL.toString().startsWith("jar")) {
                result.addAll(listUnder(packageName, packageFolderURL));
            }
        }
        return result;
    }

    /**
     * 列出 listUnder 相关数据或状态。
     *
     * @param packageName packageName 参数
     * @param packageFolderURL packageFolderURL 参数
     * @return 处理后的结果数据
     */
    private Collection<JavaFileObject> listUnder(String packageName, URL packageFolderURL) {
        File directory = new File(packageFolderURL.getFile());
        if (directory.isDirectory()) {
            return processDir(packageName, directory);
        }
        return processJar(packageFolderURL);
    }

    /**
     * 处理 processJar 相关数据或状态。
     *
     * @param packageFolderURL packageFolderURL 参数
     * @return 处理后的结果数据
     */
    private List<JavaFileObject> processJar(URL packageFolderURL) {
        List<JavaFileObject> result = new ArrayList<>();
        try {
            String jarUri = packageFolderURL.toExternalForm().split("!")[0];
            JarURLConnection jarConn = (JarURLConnection) packageFolderURL.openConnection();
            String rootEntryName = jarConn.getEntryName();
            int rootEnd = rootEntryName.length() + 1;
            Enumeration<JarEntry> entryEnum = jarConn.getJarFile().entries();
            while (entryEnum.hasMoreElements()) {
                JarEntry jarEntry = entryEnum.nextElement();
                String name = jarEntry.getName();
                if (name.startsWith(rootEntryName) && name.indexOf(47, rootEnd) == -1 && name.endsWith(CLASS_FILE_EXTENSION)) {
                    URI uri = URI.create(jarUri + "!/" + name);
                    String binaryName = name.replaceAll("/", AppConstants.PACKAGE_SEPARATOR);
                    result.add(new CustomJavaFileObject(binaryName.replaceAll(".class$", ""), uri));
                }
            }
            jarConn.setDefaultUseCaches(false);
            return result;
        } catch (Exception e) {
            throw new RuntimeException("Wasn't able to open " + packageFolderURL + " as a jar file", e);
        }
    }

    /**
     * 处理 processRsrc 相关数据或状态。
     *
     * @param packageFolderURL packageFolderURL 参数
     * @return 处理后的结果数据
     */
    private List<JavaFileObject> processRsrc(URL packageFolderURL) {
        List<JavaFileObject> result = new ArrayList<>();
        try {
            String jarUri = packageFolderURL.toExternalForm().split("!")[0];
            JarURLConnection jarConn = (JarURLConnection) packageFolderURL.openConnection();
            String rootEntryName = jarConn.getEntryName();
            int rootEnd = rootEntryName.length() + 1;
            Enumeration<JarEntry> entryEnum = jarConn.getJarFile().entries();
            while (entryEnum.hasMoreElements()) {
                JarEntry jarEntry = entryEnum.nextElement();
                String name = jarEntry.getName();
                if (name.startsWith(rootEntryName) && name.indexOf(47, rootEnd) == -1 && name.endsWith(CLASS_FILE_EXTENSION)) {
                    URI uri = URI.create(jarUri + "!/" + name);
                    String binaryName = name.replaceAll("/", AppConstants.PACKAGE_SEPARATOR);
                    result.add(new CustomJavaFileObject(binaryName.replaceAll(".class$", ""), uri));
                }
            }
            return result;
        } catch (Exception e) {
            throw new RuntimeException("Wasn't able to open " + packageFolderURL + " as a jar file", e);
        }
    }

    /**
     * 处理 processDir 相关数据或状态。
     *
     * @param packageName packageName 参数
     * @param directory directory 参数
     * @return 处理后的结果数据
     */
    private List<JavaFileObject> processDir(String packageName, File directory) {
        List<JavaFileObject> result = new ArrayList<>();
        File[] childFiles = directory.listFiles();
        for (File childFile : childFiles) {
            if (childFile.isFile() && childFile.getName().endsWith(CLASS_FILE_EXTENSION)) {
                String binaryName = packageName + AppConstants.PACKAGE_SEPARATOR + childFile.getName();
                result.add(new CustomJavaFileObject(binaryName.replaceAll(".class$", ""), childFile.toURI()));
            }
        }
        return result;
    }
}
