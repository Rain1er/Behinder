package com.feishu.client.service;

import java.util.Random;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import com.feishu.client.core.AppConstants;
import com.feishu.client.core.ShellService;
import com.feishu.client.dao.TunnelDao;
import com.feishu.client.entity.Tunnel;
import com.feishu.client.utils.Utils;
import org.json.JSONObject;

/**
 * 提供BShell相关服务能力。
 */
public class BShellService {
    private ShellService currentShellService;
    private PluginService pluginService;
    private TunnelService tunnelService;
    private TunnelDao tunnelDao = new TunnelDao();

    /**
     * 执行 execCommand 相关数据或状态。
     *
     * @param cmd cmd 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public JSONObject execCommand(String cmd) throws Exception {
        JSONObject result = this.currentShellService.runCmd(cmd, AppConstants.PACKAGE_SEPARATOR);
        return result;
    }

    /**
     * 执行 execPlugin 相关数据或状态。
     *
     * @param pluginName pluginName 参数
     * @param params params 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public JSONObject execPlugin(String pluginName, JSONObject params) throws Exception {
        return null;
    }

    /**
     * 处理 info 业务逻辑。
     *
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public JSONObject info() throws Exception {
        String randStr = Utils.getRandomString(new Random().nextInt(300));
        JSONObject result = new JSONObject(this.currentShellService.getBasicInfo(randStr));
        return result;
    }

    /**
     * 列出 listFiles 相关数据或状态。
     *
     * @param path path 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public JSONObject listFiles(String path) throws Exception {
        JSONObject result = this.currentShellService.listFiles(path);
        return result;
    }

    /**
     * 处理 showFile 业务逻辑。
     *
     * @param path path 参数
     * @param charset charset 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public JSONObject showFile(String path, String charset) throws Exception {
        JSONObject result = this.currentShellService.showFile(path, charset);
        return result;
    }

    /**
     * 下载 download 相关数据或状态。
     *
     * @param remotePath remotePath 参数
     * @param localPath localPath 参数
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public void download(String remotePath, String localPath) throws Exception {
        this.currentShellService.downloadFile(remotePath, localPath);
    }

    /**
     * 上传 upload 相关数据或状态。
     *
     * @param localPath localPath 参数
     * @param remotePath remotePath 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public JSONObject upload(String localPath, String remotePath) throws Exception {
        JSONObject result;
        byte[] fileContent = Utils.getFileData(localPath);
        if (fileContent.length > com.feishu.client.core.Constants.FILE_BLOCK_MAX_SIZE) {
            result = this.currentShellService.uploadFile(remotePath, fileContent, true);
        } else {
            result = this.currentShellService.uploadFile(remotePath, fileContent);
        }
        return result;
    }

    /**
     * 处理 portmap 业务逻辑。
     *
     * @param targetIp targetIp 参数
     * @param targetPort targetPort 参数
     * @param remoteIp remoteIp 参数
     * @param remotePort remotePort 参数
     * @param type type 参数
     * @return 处理后的结果数据
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    public boolean portmap(String targetIp, String targetPort, String remoteIp, String remotePort, String type) throws Exception {
        boolean result = false;
        Tunnel tunnel = new Tunnel();
        tunnel.setRemoteIp(remoteIp);
        tunnel.setRemotePort(remotePort);
        tunnel.setTargetIp(targetIp);
        tunnel.setTargetPort(targetPort);
        tunnel.setAddTime(Utils.getCurrentDate());
        if (type.equals("remote")) {
            JSONObject resObj = this.currentShellService.createRemotePortMap(targetIp, targetPort, remoteIp, remotePort);
            result = resObj.getString("status").equals("success");
            tunnel.setType(com.feishu.client.core.Constants.TUNNEL_TYPE_PORTMAP_REMOTE);
            tunnel.setStatus(com.feishu.client.core.Constants.TUNNEL_STATUS_ALIVE);
        } else if (type.equals("local")) {
            this.tunnelService.createLocalPortMap(remoteIp, remotePort, targetIp, targetPort);
            tunnel.setType(com.feishu.client.core.Constants.TUNNEL_TYPE_PORTMAP_LOCAL);
            tunnel.setStatus(com.feishu.client.core.Constants.TUNNEL_STATUS_ALIVE);
        }
        this.tunnelDao.addEntity(tunnel);
        return result;
    }

    /**
     * 处理 help 业务逻辑。
     *
     * @return 处理后的结果数据
     */
    public String help() {
        return "";
    }

    /**
     * 处理 invoke 业务逻辑。
     *
     * @param line line 参数
     * @return 处理后的结果数据
     */
    public JSONObject invoke(String line) {
        Pattern pattern = Pattern.compile("^([^\\s]*)[\\s]*([^\\s]*[\\s]*)*$");
        Matcher matcher = pattern.matcher(line);
        while (matcher.find()) {
        }
        return null;
    }
}
