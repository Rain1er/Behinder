package com.feishu.client.utils;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.Charset;
import java.util.Enumeration;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;

/**
 * 提供压缩工具方法。
 */
public class ZipUtil {
    private static final int BUFFER_SIZE = 2048;
    private static final boolean KeepDirStructure = true;

    /**
     * 处理 main 业务逻辑。
     *
     * @param args args 参数
     */
    public static void main(String[] args) {
        try {
            unZipFiles("/Users/rebeyond/newScan.zip", "/Users/rebeyond/newScan");
        } catch (Exception e) {
        }
    }

    /**
     * 处理 toZip 业务逻辑。
     *
     * @param srcDir srcDir 参数
     * @param outPathFile outPathFile 参数
     * @param isDelSrcFile isDelSrcFile 参数
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public static void toZip(String srcDir, String outPathFile, boolean isDelSrcFile) throws Exception {
        System.currentTimeMillis();
        FileOutputStream out = null;
        ZipOutputStream zos = null;
        try {
            try {
                out = new FileOutputStream(new File(outPathFile));
                zos = new ZipOutputStream(out);
                File sourceFile = new File(srcDir);
                if (!sourceFile.exists()) {
                    throw new Exception("需压缩文件或者文件夹不存在");
                }
                compress(sourceFile, zos, sourceFile.getName());
                if (isDelSrcFile) {
                    delDir(srcDir);
                }
            } catch (Exception e) {
                throw new Exception("zip error from ZipUtils");
            }
        } finally {
            if (zos != null) {
                try {
                    zos.close();
                } catch (Exception e2) {
                }
            }
            if (out != null) {
                out.close();
            }
        }
    }

    /**
     * 处理 compress 业务逻辑。
     *
     * @param sourceFile sourceFile 参数
     * @param zos zos 参数
     * @param name name 参数
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    private static void compress(File sourceFile, ZipOutputStream zos, String name) throws Exception {
        byte[] buf = new byte[2048];
        if (sourceFile.isFile()) {
            zos.putNextEntry(new ZipEntry(name));
            FileInputStream in = new FileInputStream(sourceFile);
            while (true) {
                int len = in.read(buf);
                if (len != -1) {
                    zos.write(buf, 0, len);
                } else {
                    zos.closeEntry();
                    in.close();
                    return;
                }
            }
        } else {
            File[] listFiles = sourceFile.listFiles();
            if (listFiles == null || listFiles.length == 0) {
                zos.putNextEntry(new ZipEntry(name + "/"));
                zos.closeEntry();
                return;
            }
            for (File file : listFiles) {
                compress(file, zos, name + "/" + file.getName());
            }
        }
    }

    /**
     * 处理 unZipFiles 业务逻辑。
     *
     * @param zipPath zipPath 参数
     * @param descDir descDir 参数
     * @throws IOException 调用过程中发生业务处理异常时抛出
     */
    public static void unZipFiles(String zipPath, String descDir) throws IOException {
        System.currentTimeMillis();
        try {
            File zipFile = new File(zipPath);
            if (!zipFile.exists()) {
                throw new IOException("需解压文件不存在.");
            }
            File pathFile = new File(descDir);
            if (!pathFile.exists()) {
                pathFile.mkdirs();
            }
            ZipFile zip = new ZipFile(zipFile, Charset.forName("GBK"));
            Enumeration<? extends ZipEntry> enumerationEntries = zip.entries();
            while (enumerationEntries.hasMoreElements()) {
                ZipEntry entry = enumerationEntries.nextElement();
                String zipEntryName = entry.getName();
                InputStream in = zip.getInputStream(entry);
                String outPath = (descDir + File.separator + zipEntryName).replaceAll("\\*", "/");
                File file = new File(outPath.substring(0, outPath.lastIndexOf(47)));
                if (!file.exists()) {
                    file.mkdirs();
                }
                if (!new File(outPath).isDirectory()) {
                    OutputStream out = new FileOutputStream(outPath);
                    byte[] buf1 = new byte[1024];
                    while (true) {
                        int len = in.read(buf1);
                        if (len <= 0) {
                            break;
                        } else {
                            out.write(buf1, 0, len);
                        }
                    }
                    in.close();
                    out.close();
                }
            }
        } catch (Exception e) {
            throw new IOException(e);
        }
    }

    /**
     * 处理 delDir 业务逻辑。
     *
     * @param dirPath dirPath 参数
     * @throws IOException 调用过程中发生业务处理异常时抛出
     */
    public static void delDir(String dirPath) throws IOException {
        System.currentTimeMillis();
        try {
            File dirFile = new File(dirPath);
            if (!dirFile.exists()) {
                return;
            }
            if (dirFile.isFile()) {
                dirFile.delete();
                return;
            }
            File[] files = dirFile.listFiles();
            if (files == null) {
                return;
            }
            for (File file : files) {
                delDir(file.toString());
            }
            dirFile.delete();
        } catch (Exception e) {
            throw new IOException("删除文件异常.");
        }
    }
}
