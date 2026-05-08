package com.feishu.client.service;

import org.json.JSONObject;

/**
 * 表示相关内容任务。
 */
public abstract class Task {
    protected String name;
    protected double progress = 0.5d;
    protected JSONObject paramObj;

    /**
     * 更新 update 相关数据或状态。
     *
     * @param i i 参数
     */
    public abstract void update(int i);

    /**
     * 停止 stop 相关数据或状态。
     *
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public abstract void stop() throws Exception;

    /**
     * 处理 pause 业务逻辑。
     *
     */
    public abstract void pause();

    /**
     * 处理 resume 业务逻辑。
     *
     */
    public abstract void resume();

    public Task(String name, JSONObject paramObj) {
        this.name = name;
        this.paramObj = paramObj;
    }

    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getProgress() {
        return this.progress;
    }

    public void setProgress(double progress) {
        this.progress = progress;
    }

    public JSONObject getParamObj() {
        return this.paramObj;
    }

    public void setParamObj(JSONObject paramObj) {
        this.paramObj = paramObj;
    }
}
