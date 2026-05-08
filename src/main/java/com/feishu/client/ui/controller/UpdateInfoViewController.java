package com.feishu.client.ui.controller;

import java.net.URI;
import java.net.URLEncoder;
import java.util.List;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.web.WebView;
import com.feishu.client.core.Constants;
import com.feishu.client.core.IShellService;
import com.feishu.client.dao.ShellManager;
import com.feishu.client.utils.Utils;
import org.json.JSONObject;

/**
 * 处理Update信息视图界面的交互逻辑。
 */
public class UpdateInfoViewController {
    private ShellManager shellManager;

    @FXML
    private TextArea realCmdTextArea;

    @FXML
    private TextField shellPathText;

    @FXML
    private Button realCmdBtn;
    private IShellService currentShellService;
    private JSONObject shellEntity;
    private List<Thread> workList;
    private Label statusLabel;

    @FXML
    private WebView updateInfoWebview;

    /**
     * 初始化 init 相关数据或状态。
     *
     * @param shellService shellService 参数
     * @param workList workList 参数
     * @param statusLabel statusLabel 参数
     */
    public void init(IShellService shellService, List<Thread> workList, Label statusLabel) {
        this.currentShellService = shellService;
        this.shellEntity = shellService.getShellEntity();
        this.workList = workList;
        this.statusLabel = statusLabel;
        initUpdateInfoView();
    }

    /**
     * 初始化 initUpdateInfoView 相关数据或状态。
     *
     */
    private void initUpdateInfoView() {
        checkUpdate();
    }

    /**
     * 检查 checkUpdate 相关数据或状态。
     *
     */
    private void checkUpdate() {
        Runnable runner = () -> {
            try {
                String updateInfoText = Utils.sendGetRequest("https://www.rebeyond.net/Feishu/update.htm?ver=" + URLEncoder.encode(Constants.VERSION, "utf-8"), "");
                JSONObject updateInfoObj = new JSONObject(updateInfoText);
                if (updateInfoObj.getString("needUpdate").equals("true")) {
                    String latestVersion = updateInfoObj.getString("latestVersion");
                    Platform.runLater(() -> {
                        this.statusLabel.setText("发现新版本：" + latestVersion + "，点击下载");
                        this.statusLabel.setOnMouseClicked(event -> {
                            if (this.statusLabel.getText().startsWith("发现新版本：")) {
                                try {
                                    Utils.openWebpage(new URI("https://github.com/rebeyond/Feishu/releases"));
                                } catch (Exception e) {
                                    e.printStackTrace();
                                }
                            }
                        });
                        if (updateInfoObj.has("msg")) {
                            String msg = updateInfoObj.getString("msg");
                            Utils.showInfoMessage("提醒", msg);
                        }
                    });
                }
                Platform.runLater(() -> {
                    this.updateInfoWebview.getEngine().loadContent(updateInfoObj.getString("body"));
                });
            } catch (Exception e) {
                Platform.runLater(() -> {
                    this.statusLabel.setText("检查更新出错。");
                });
            }
        };
        Thread workerThread = new Thread(runner);
        this.workList.add(workerThread);
        workerThread.start();
    }
}
