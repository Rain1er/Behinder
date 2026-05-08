package com.feishu.client.payload.java.plugin;

import java.io.IOException;
import java.math.BigInteger;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Map;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import com.feishu.client.core.AppConstants;

public class CheckAlive implements Runnable {
    public static String ipList;
    public static String threadSize;
    private ExecutorService executorService;
    private Map<String, String> taskResult;
    private BlockingQueue<Integer> targetQueue;

    /**
     * 运行 run 相关数据或状态。
     *
     */
    @Override // java.lang.Runnable
    public void run() {
        while (!"false".equals(this.taskResult.get("running"))) {
            Integer taskLine;
            try {
                taskLine = this.targetQueue.poll(1500L, TimeUnit.MILLISECONDS);
            } catch (InterruptedException interruptedException) {
                Thread.currentThread().interrupt();
                return;
            }
            if (taskLine == null) {
                synchronized (this) {
                    if (this.targetQueue.size() == 0) {
                        this.taskResult.put("running", "false");
                    }
                }
                continue;
            }
            try {
                InetAddress address = InetAddress.getByName(int2ip(taskLine.intValue()));
                if (address.isReachable(3000)) {
                    synchronized (this) {
                        this.taskResult.put("result", this.taskResult.get("result") + address.getHostAddress() + ",");
                    }
                }
            } catch (IOException ioException) {
                ioException.printStackTrace();
            }
            synchronized (this) {
                if (this.targetQueue.size() == 0) {
                    this.taskResult.put("running", "false");
                }
            }
        }
    }

    public CheckAlive(Map<String, String> taskResult, BlockingQueue<Integer> targetQueue) {
        this.taskResult = taskResult;
        this.targetQueue = targetQueue;
    }

    public CheckAlive() {
    }

    /**
     * 执行 execute 相关数据或状态。
     *
     * @param taskResult taskResult 参数
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public void execute(Map<String, String> taskResult) throws Exception {
        taskResult.put("running", "true");
        String[] range = ipList.split(",");
        this.targetQueue = new LinkedBlockingQueue<>();
        for (String str : range) {
            String singleRange = str.trim();
            if (singleRange.indexOf(AppConstants.HYPHEN) > 0) {
                int stop = ip2int(singleRange.split(AppConstants.HYPHEN)[1]);
                for (int start = ip2int(singleRange.split(AppConstants.HYPHEN)[0]); start <= stop; start++) {
                    this.targetQueue.add(Integer.valueOf(start));
                }
            } else {
                this.targetQueue.add(Integer.valueOf(ip2int(singleRange)));
            }
        }
        int effectThreadSize = Integer.parseInt(threadSize);
        if (effectThreadSize > this.targetQueue.size()) {
            effectThreadSize = this.targetQueue.size();
        }
        this.executorService = Executors.newFixedThreadPool(effectThreadSize);
        CheckAlive checkAlive = new CheckAlive(taskResult, this.targetQueue);
        for (int i = 0; i < effectThreadSize; i++) {
            this.executorService.submit(checkAlive);
        }
        this.executorService.shutdown();
        this.executorService.awaitTermination(24L, TimeUnit.HOURS);
        taskResult.put("running", "false");
    }

    /**
     * 处理 ip2int 业务逻辑。
     *
     * @param ip ip 参数
     * @return 处理后的结果数据
     * @throws UnknownHostException 调用过程中发生业务处理异常时抛出
     */
    private static int ip2int(String ip) throws UnknownHostException {
        int result = 0;
        InetAddress addr = InetAddress.getByName(ip);
        for (byte b : addr.getAddress()) {
            result = (result << 8) | (b & 255);
        }
        return result;
    }

    /**
     * 处理 int2ip 业务逻辑。
     *
     * @param value value 参数
     * @return 处理后的结果数据
     * @throws UnknownHostException 调用过程中发生业务处理异常时抛出
     */
    private static String int2ip(int value) throws UnknownHostException {
        byte[] bytes = {(byte) ((value >> 24) & 255), (byte) ((value >> 16) & 255), (byte) ((value >> 8) & 255), (byte) (value & 255)};
        InetAddress address = InetAddress.getByAddress(bytes);
        return address.getHostAddress();
    }
}
