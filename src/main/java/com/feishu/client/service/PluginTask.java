package com.feishu.client.service;

import org.json.JSONObject;

/**
 * 表示插件任务。
 */
public class PluginTask extends Task {
    private PluginService pluginService;

    public PluginTask(String name, JSONObject paramObj) {
        super(name, paramObj);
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
        String pluginName = this.paramObj.getString("pluginName");
        JSONObject result = this.pluginService.stopTask(pluginName);
        if (!result.getString("status").equals("success")) {
            String errorMsg = result.getString("msg");
            throw new Exception(errorMsg);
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
