package com.feishu.client.service;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.net.SocketException;
import java.net.SocketTimeoutException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import com.feishu.client.core.IShellService;
import com.feishu.client.service.callback.ICallBack;
import com.feishu.client.utils.Utils;
import org.json.JSONObject;

/**
 * 提供文件相关服务能力。
 */
public class FileService {
    private IShellService currentShellService;
    private JSONObject shellEntity;
    private List<Thread> workList;
    private static int UPLOAD_BLOCK_SIZE = 30720;
    private static int DOWNLOAD_BLOCK_SIZE = 1048576;
    private static int THREAD_NUM = 10;

    public FileService(IShellService shellService, JSONObject shellEntity, List<Thread> workList) {
        this.currentShellService = shellService;
        this.shellEntity = shellEntity;
        this.workList = workList;
    }

    /**
     * 上传 uploadFile 相关数据或状态。
     *
     * @param localFilePath localFilePath 参数
     * @param remoteFilePath remoteFilePath 参数
     * @param callBack callBack 参数
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public void uploadFile(String localFilePath, String remoteFilePath, ICallBack callBack) throws Exception {
        File file = new File(localFilePath);
        long blockCount = file.length() / ((long) UPLOAD_BLOCK_SIZE);
        long remainSize = file.length() % ((long) UPLOAD_BLOCK_SIZE);
        if (remainSize > 0) {
            blockCount++;
        }
        ExecutorService executorService = Executors.newFixedThreadPool(THREAD_NUM);
        FileInputStream fis = new FileInputStream(localFilePath);
        FileChannel fileChannel = fis.getChannel();
        List<Integer> errList = new ArrayList<>();
        Set<String> errorMsg = new HashSet<>();
        int[] currentCount = {0};
        for (int i = 0; i < blockCount; i++) {
            int finalI = i;
            long finalBlockCount = blockCount;
            Runnable runner = () -> {
                int size;
                try {
                    ByteBuffer byteBuffer = ByteBuffer.allocate(UPLOAD_BLOCK_SIZE);
                    synchronized (fileChannel) {
                        fileChannel.position(finalI * UPLOAD_BLOCK_SIZE);
                        size = fileChannel.read(byteBuffer);
                    }
                    JSONObject responseObj = this.currentShellService.uploadFilePart(remoteFilePath, Arrays.copyOfRange(byteBuffer.array(), 0, size), finalI, UPLOAD_BLOCK_SIZE);
                    String status = responseObj.getString("status");
                    String msg = responseObj.getString("msg");
                    if (!status.equals("success")) {
                        errorMsg.add(msg);
                        executorService.shutdownNow();
                    } else {
                        currentCount[0] = currentCount[0] + 1;
                        String progress = Utils.getPercent(currentCount[0], (int) finalBlockCount);
                        callBack.onSuccess("success", progress);
                    }
                } catch (SocketException e) {
                    errList.add(Integer.valueOf(finalI));
                } catch (SocketTimeoutException e2) {
                    errList.add(Integer.valueOf(finalI));
                } catch (Exception e3) {
                    errList.add(Integer.valueOf(finalI));
                    e3.printStackTrace();
                }
            };
            executorService.submit(runner);
        }
        while (errList.size() > 0) {
            int finalI2 = errList.get(0).intValue();
            long finalBlockCount2 = blockCount;
            Runnable runner2 = () -> {
                int size;
                try {
                    ByteBuffer byteBuffer = ByteBuffer.allocate(UPLOAD_BLOCK_SIZE);
                    synchronized (fileChannel) {
                        fileChannel.position(finalI2 * UPLOAD_BLOCK_SIZE);
                        size = fileChannel.read(byteBuffer);
                    }
                    JSONObject responseObj = this.currentShellService.uploadFilePart(remoteFilePath, Arrays.copyOfRange(byteBuffer.array(), 0, size), finalI2, UPLOAD_BLOCK_SIZE);
                    String status = responseObj.getString("status");
                    String msg = responseObj.getString("msg");
                    if (!status.equals("success")) {
                        errorMsg.add(msg);
                        executorService.shutdownNow();
                    } else {
                        currentCount[0] = currentCount[0] + 1;
                        String progress = Utils.getPercent(currentCount[0], (int) finalBlockCount2);
                        callBack.onSuccess("success", progress);
                    }
                } catch (SocketException e) {
                    e.printStackTrace();
                    errList.add(Integer.valueOf(finalI2));
                } catch (SocketTimeoutException e2) {
                    e2.printStackTrace();
                    errList.add(Integer.valueOf(finalI2));
                } catch (Exception e3) {
                    errList.add(Integer.valueOf(finalI2));
                    e3.printStackTrace();
                }
            };
            executorService.submit(runner2);
        }
        executorService.shutdown();
        executorService.awaitTermination(24L, TimeUnit.HOURS);
        fis.close();
        if (errorMsg.size() > 0) {
            throw new Exception(errorMsg.iterator().next());
        }
        try {
            String localHash = Utils.getFileMD5(localFilePath);
            JSONObject resObj = this.currentShellService.checkFileHash(remoteFilePath, localHash);
            if (!resObj.getString("status").equals("success")) {
                throw new Exception("哈希不匹配");
            }
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    /**
     * 下载 downloadFile 相关数据或状态。
     *
     * @param localFilePath localFilePath 参数
     * @param remoteFilePath remoteFilePath 参数
     * @param remoteFileSize remoteFileSize 参数
     * @param callBack callBack 参数
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public void downloadFile(String localFilePath, String remoteFilePath, long remoteFileSize, ICallBack callBack) throws Exception {
        long blockCount = remoteFileSize / ((long) DOWNLOAD_BLOCK_SIZE);
        long remainSize = remoteFileSize % ((long) DOWNLOAD_BLOCK_SIZE);
        if (remainSize > 0) {
            blockCount++;
        }
        ExecutorService executorService = Executors.newFixedThreadPool(THREAD_NUM);
        FileOutputStream fos = new FileOutputStream(localFilePath);
        FileChannel fileChannel = fos.getChannel();
        Set<String> errorMsg = new HashSet<>();
        List<Integer> errList = new ArrayList<>();
        int[] currentCount = {0};
        for (int i = 0; i < blockCount; i++) {
            int finalI = i;
            long finalBlockCount = blockCount;
            Runnable runner = () -> {
                try {
                    JSONObject responseObj = this.currentShellService.downFilePart(remoteFilePath, finalI, DOWNLOAD_BLOCK_SIZE);
                    String status = responseObj.getString("status");
                    String msg = responseObj.getString("msg");
                    if (status.equals("success")) {
                        byte[] content = Base64.getDecoder().decode(msg);
                        currentCount[0] = currentCount[0] + 1;
                        String progress = Utils.getPercent(currentCount[0], (int) finalBlockCount);
                        callBack.onSuccess("success", progress);
                        synchronized (fileChannel) {
                            fileChannel.position(((long) finalI) * ((long) DOWNLOAD_BLOCK_SIZE));
                            fileChannel.write(ByteBuffer.wrap(content));
                        }
                    } else {
                        executorService.shutdownNow();
                        errorMsg.add(msg);
                    }
                } catch (SocketException e) {
                    errList.add(Integer.valueOf(finalI));
                } catch (SocketTimeoutException e2) {
                    errList.add(Integer.valueOf(finalI));
                } catch (Exception e3) {
                    errList.add(Integer.valueOf(finalI));
                    e3.printStackTrace();
                }
            };
            executorService.submit(runner);
        }
        while (errList.size() > 0) {
            int finalI2 = errList.get(0).intValue();
            long finalBlockCount2 = blockCount;
            Runnable runner2 = () -> {
                try {
                    JSONObject responseObj = this.currentShellService.downFilePart(remoteFilePath, finalI2, DOWNLOAD_BLOCK_SIZE);
                    String status = responseObj.getString("status");
                    String msg = responseObj.getString("msg");
                    if (status.equals("success")) {
                        byte[] content = Base64.getDecoder().decode(msg);
                        currentCount[0] = currentCount[0] + 1;
                        String progress = Utils.getPercent(currentCount[0], (int) finalBlockCount2);
                        callBack.onSuccess("success", progress);
                        synchronized (fileChannel) {
                            fileChannel.position(((long) finalI2) * ((long) DOWNLOAD_BLOCK_SIZE));
                            fileChannel.write(ByteBuffer.wrap(content));
                        }
                        errList.remove(finalI2);
                        return;
                    }
                    executorService.shutdownNow();
                    errorMsg.add(msg);
                } catch (SocketException e) {
                    errList.add(Integer.valueOf(finalI2));
                } catch (SocketTimeoutException e2) {
                } catch (Exception e3) {
                    errList.add(Integer.valueOf(finalI2));
                    e3.printStackTrace();
                }
            };
            executorService.submit(runner2);
        }
        executorService.shutdown();
        executorService.awaitTermination(24L, TimeUnit.HOURS);
        fos.close();
        if (errorMsg.size() > 0) {
            throw new Exception(errorMsg.iterator().next());
        }
        try {
            String localHash = Utils.getFileMD5(localFilePath);
            JSONObject resObj = this.currentShellService.checkFileHash(remoteFilePath, localHash);
            if (!resObj.getString("status").equals("success")) {
                throw new Exception("哈希不匹配");
            }
            return;
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    /**
     * 处理 main 业务逻辑。
     *
     * @param args args 参数
     */
    public static void main(String[] args) {
    }
}
