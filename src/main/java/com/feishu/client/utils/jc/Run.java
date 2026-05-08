package com.feishu.client.utils.jc;

import java.io.File;
import java.io.Writer;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.tools.Diagnostic;
import javax.tools.DiagnosticCollector;
import javax.tools.DiagnosticListener;
import javax.tools.JavaCompiler;
import javax.tools.JavaFileManager;
import javax.tools.JavaFileObject;
import javax.tools.StandardJavaFileManager;
import com.feishu.client.utils.Utils;

/**
 * 封装Run相关逻辑。
 */
public class Run {
    /**
     * 处理 main 业务逻辑。
     *
     * @param args args 参数
     */
    public static void main(String[] args) {
        new Run().test();
    }

    /**
     * 测试 test 相关数据或状态。
     *
     */
    public void test() {
        while (true) {
            try {
                Thread.sleep(2000L);
            } catch (Exception e) {
                e.printStackTrace();
                return;
            }
        }
    }

    /**
     * 获取 getClassFromSourceCode 相关数据或状态。
     *
     * @param sourceCode sourceCode 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public static byte[] getClassFromSourceCode(String sourceCode) throws Exception {
        byte[] classBytes = null;
        Pattern CLASS_PATTERN = Pattern.compile("class\\s+([$_a-zA-Z][$_a-zA-Z0-9]*)\\s*");
        Matcher matcher = CLASS_PATTERN.matcher(sourceCode);
        if (matcher.find()) {
            String cls = matcher.group(1);
            JavaCompiler jc = Utils.getCompiler();
            if (jc == null) {
                throw new Exception("本地机器上没有找到编译环境，请确认:1.是否安装了JDK环境;2." + System.getProperty("java.home") + File.separator + "lib目录下是否有tools.jar.");
            }
            StandardJavaFileManager standardJavaFileManager = jc.getStandardFileManager((DiagnosticListener) null, (Locale) null, (Charset) null);
            CustomClassloaderJavaFileManager fileManager = new CustomClassloaderJavaFileManager(Run.class.getClassLoader(), standardJavaFileManager);
            try {
                JavaFileObject javaFileObject = new MyJavaFileObject(cls, sourceCode);
                List<String> options = new ArrayList<>();
                options.add("-source");
                options.add("1.8");
                options.add("-target");
                options.add("1.8");
                DiagnosticCollector<JavaFileObject> collector = new DiagnosticCollector<>();
                JavaCompiler.CompilationTask cTask = jc.getTask((Writer) null, fileManager, collector, options, (Iterable) null, Arrays.asList(javaFileObject));
                boolean result = cTask.call().booleanValue();
                if (!result) {
                    List<Diagnostic<? extends JavaFileObject>> diagnostics = collector.getDiagnostics();
                    Iterator<Diagnostic<? extends JavaFileObject>> it = diagnostics.iterator();
                    if (it.hasNext()) {
                        Diagnostic<? extends JavaFileObject> diagnostic = it.next();
                        throw new Exception(diagnostic.getMessage((Locale) null));
                    }
                }
                MyJavaFileObject myJavaFileObject = (MyJavaFileObject) fileManager.getCompiledJavaFileObject(cls);
                if (myJavaFileObject != null) {
                    classBytes = myJavaFileObject.getCompiledBytes();
                }
                return classBytes;
            } finally {
                fileManager.close();
            }
        }
        throw new IllegalArgumentException("No such class name in " + sourceCode);
    }
}
