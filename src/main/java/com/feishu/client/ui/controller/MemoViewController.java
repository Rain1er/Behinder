package com.feishu.client.ui.controller;

import java.util.List;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import com.feishu.client.core.IShellService;
import com.feishu.client.dao.ShellManager;
import org.json.JSONObject;

/**
 * 处理备注视图界面的交互逻辑。
 */
public class MemoViewController {
    private ShellManager shellManager;

    @FXML
    private TextArea memoTextArea;
    private IShellService currentShellService;
    private JSONObject shellEntity;
    private List<Thread> workList;
    private Label statusLabel;

    /**
     * 初始化 init 相关数据或状态。
     *
     * @param shellService shellService 参数
     * @param workList workList 参数
     * @param statusLabel statusLabel 参数
     * @param shellManager shellManager 参数
     */
    public void init(IShellService shellService, List<Thread> workList, Label statusLabel, ShellManager shellManager) {
        this.currentShellService = shellService;
        this.shellEntity = shellService.getShellEntity();
        this.workList = workList;
        this.statusLabel = statusLabel;
        this.shellManager = shellManager;
        initMemoView();
    }

    /**
     * 初始化 initMemoView 相关数据或状态。
     *
     */
    private void initMemoView() {
        loadMemoContent();
        this.memoTextArea.textProperty().addListener(new ChangeListener<String>() {
            /**
             * 处理 changed 业务逻辑。
             *
             * @param observableValue observableValue 参数
             * @param s s 参数
             * @param memoContent memoContent 参数
             */
            @Override // javafx.beans.value.ChangeListener
            public void changed(ObservableValue<? extends String> observableValue, String s, String memoContent) {
                try {
                    MemoViewController.this.statusLabel.setText("正在保存备忘录……");
                    MemoViewController.this.shellManager.updateMemo(MemoViewController.this.shellEntity.getInt("id"), memoContent);
                    MemoViewController.this.statusLabel.setText("备忘录已自动保存");
                } catch (Exception e) {
                    MemoViewController.this.statusLabel.setText("备忘录自动保存失败：" + e.getMessage());
                }
            }
        });
    }

    /**
     * 加载 loadMemoContent 相关数据或状态。
     *
     */
    private void loadMemoContent() {
        String memoContent = this.shellEntity.getString("memo");
        this.memoTextArea.setText(memoContent);
    }
}
