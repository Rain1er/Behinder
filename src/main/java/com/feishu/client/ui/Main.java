package com.feishu.client.ui;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;
import com.feishu.client.core.Constants;
import com.feishu.client.utils.Utils;

/**
 * 封装主相关逻辑。
 */
public class Main extends Application {
    /**
     * 启动 start 相关数据或状态。
     *
     * @param primaryStage primaryStage 参数
     */
    @Override // javafx.application.Application
    public void start(Stage primaryStage) {
        try {
            detectJDK();
            Parent root = (Parent) FXMLLoader.load(getClass().getResource("Main.fxml"));
            primaryStage.setTitle(String.format("冰蝎%s动态二进制加密Web远程管理客户端", Constants.VERSION));
            primaryStage.getIcons().add(new Image((InputStream) new ByteArrayInputStream(Utils.getResourceData("com/feishu/client/resource/logo.jpg"))));
            Scene scene = new Scene(root, 1200.0d, 600.0d);
            scene.getRoot().setStyle("-fx-font-family: 'Arial'");
            primaryStage.setScene(scene);
            primaryStage.show();
        } catch (Error e) {
            e.printStackTrace();
        } catch (Exception e2) {
            Utils.showErrorMessage("错误", e2.getMessage());
            e2.printStackTrace();
        }
    }

    /**
     * 处理 detectJDK 业务逻辑。
     *
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    private static void detectJDK() throws Exception {
        Utils.getCompiler();
    }

    /**
     * 停止 stop 相关数据或状态。
     *
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    @Override // javafx.application.Application
    public void stop() throws Exception {
        super.stop();
        System.exit(0);
    }

    /**
     * 处理 main 业务逻辑。
     *
     * @param args args 参数
     */
    public static void main(String[] args) {
        try {
            launch(new String[0]);
        } catch (Throwable ex) {
            Utils.showErrorMessage("错误", ex.getMessage());
            ex.printStackTrace();
        }
    }
}
