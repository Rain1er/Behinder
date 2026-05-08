package com.feishu.client.utils;

import java.io.FilterInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Iterator;
import java.util.LinkedList;

/**
 * 封装ReplacingInputStream相关逻辑。
 */
public class ReplacingInputStream extends FilterInputStream {
    LinkedList<Integer> inQueue;
    LinkedList<Integer> outQueue;
    final byte[] search;
    final byte[] replacement;

    public ReplacingInputStream(InputStream in, byte[] search, byte[] replacement) {
        super(in);
        this.inQueue = new LinkedList<>();
        this.outQueue = new LinkedList<>();
        this.search = search;
        this.replacement = replacement;
    }

    /**
     * 判断 isMatchFound 相关数据或状态。
     *
     * @return 处理后的结果数据
     */
    private boolean isMatchFound() {
        Iterator<Integer> inIter = this.inQueue.iterator();
        for (int i = 0; i < this.search.length; i++) {
            if (!inIter.hasNext() || this.search[i] != inIter.next().intValue()) {
                return false;
            }
        }
        return true;
    }

    /**
     * 读取 readAhead 相关数据或状态。
     *
     * @throws IOException 调用过程中发生业务处理异常时抛出
     */
    private void readAhead() throws IOException {
        while (this.inQueue.size() < this.search.length) {
            int next = super.read();
            this.inQueue.offer(Integer.valueOf(next));
            if (next == -1) {
                return;
            }
        }
    }

    /**
     * 读取 read 相关数据或状态。
     *
     * @return 处理后的结果数据
     * @throws IOException 调用过程中发生业务处理异常时抛出
     */
    @Override // java.io.FilterInputStream, java.io.InputStream
    public int read() throws IOException {
        if (this.outQueue.isEmpty()) {
            readAhead();
            if (isMatchFound()) {
                for (int i = 0; i < this.search.length; i++) {
                    this.inQueue.remove();
                }
                for (byte b : this.replacement) {
                    this.outQueue.offer(Integer.valueOf(b));
                }
            } else {
                this.outQueue.add(this.inQueue.remove());
            }
        }
        return this.outQueue.remove().intValue();
    }
}
