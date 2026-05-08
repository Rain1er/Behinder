package com.feishu.client.service;

import java.util.ArrayList;
import java.util.List;
import org.json.JSONObject;

/**
 * 表示线程任务。
 */
public class ThreadTask extends Task {
    private List<Thread> threadList;

    public ThreadTask(String name, JSONObject paramObj) {
        super(name, paramObj);
        this.threadList = new ArrayList();
    }

    /**
     * 更新 update 相关数据或状态。
     *
     * @param progress progress 参数
     */
    @Override // com.feishu.client.service.Task
    public void update(int progress) {
    }

    /**
     * 停止 stop 相关数据或状态。
     *
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    @Override // com.feishu.client.service.Task
    public void stop() throws Exception {
        for (Thread thread : this.threadList) {
            thread.stop();
        }
    }

    /**
     * 处理 pause 业务逻辑。
     *
     */
    @Override // com.feishu.client.service.Task
    public void pause() {
    }

    /**
     * 处理 resume 业务逻辑。
     *
     */
    @Override // com.feishu.client.service.Task
    public void resume() {
    }
}
