package com.feishu.client.ui.controller;

import java.util.List;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;
import com.feishu.client.core.IShellService;
import com.feishu.client.dao.ShellManager;
import com.feishu.client.utils.Utils;
import netscape.javascript.JSObject;
import org.json.JSONObject;

/**
 * 处理用户代码视图界面的交互逻辑。
 */
public class UserCodeViewController {
    private ShellManager shellManager;

    @FXML
    private TextArea sourceCodeTextArea;

    @FXML
    private TextArea sourceResultArea;

    @FXML
    private WebView sourceCodeWebview;

    @FXML
    private Button runCodeBtn;
    private IShellService currentShellService;
    private JSONObject shellEntity;
    private JSONObject effectShellEntity;
    private List<Thread> workList;
    private Label statusLabel;
    private JSObject editor;

    /**
     * 封装Native相关逻辑。
     */
    public class Native {
        public Native() {
        }

        /**
         * 获取 getClipboardString 相关数据或状态。
         *
         * @return 处理后的结果数据
         */
        public String getClipboardString() {
            return Utils.getClipboardString();
        }
    }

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
        this.effectShellEntity = shellService.getEffectShellEntity();
        this.workList = workList;
        this.statusLabel = statusLabel;
        try {
            initUserCodeView();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    /**
     * 初始化 initUserCodeView 相关数据或状态。
     *
     */
    private void initUserCodeView() {
        String javaCodeDemo = "import javax.servlet.ServletOutputStream;\nimport javax.servlet.ServletRequest;\nimport javax.servlet.ServletResponse;\nimport javax.servlet.http.HttpSession;\nimport javax.servlet.jsp.PageContext;\nimport java.lang.reflect.Method;\nimport java.util.HashMap;\nimport java.util.Map;\n\npublic class Test {\n\n    private Object Request;\n    private Object Response;\n    private Object Session;\n\n    @Override\n    public boolean equals(Object obj) {\n\n        try {\n            fillContext(obj);\n            ServletOutputStream so = ((ServletResponse) Response).getOutputStream();\n            so.write(\"hello world\".getBytes(\"UTF-8\"));\n            so.flush();\n            so.close();\n        } catch (Exception e) {\n            e.printStackTrace();\n        }\n        return true;\n    }\n\n    private void fillContext(Object obj) throws Exception {\n        if (obj.getClass().getName().indexOf(\"PageContext\") >= 0) {\n            this.Request = obj.getClass().getDeclaredMethod(\"getRequest\", new Class[] {}).invoke(obj);\n            this.Response = obj.getClass().getDeclaredMethod(\"getResponse\", new Class[] {}).invoke(obj);\n            this.Session = obj.getClass().getDeclaredMethod(\"getSession\", new Class[] {}).invoke(obj);\n        } else {\n            Map<String, Object> objMap = (Map<String, Object>) obj;\n            this.Session = objMap.get(\"session\");\n            this.Response = objMap.get(\"response\");\n            this.Request = objMap.get(\"request\");\n        }\n        Response.getClass().getDeclaredMethod(\"setCharacterEncoding\", new Class[] { String.class }).invoke(Response,\n                \"UTF-8\");\n    }\n}";
        String phpCodeDemo = "echo \"hello world\";\n@session_start();\nvar_dump($_SESSION);";
        String aspxCodeDemo = "using System;\nusing System.Web;\nusing System.Web.SessionState;\nusing System.Web.UI;\n\n    public class Eval\n    {\n        public HttpRequest Request;\n        public HttpResponse Response;\n        public HttpSessionState Session;\n\t\n\tpublic void eval(object obj)\n\t{\n\t    init(obj);\n\t    Response.Write(\"hello world!\");\n\t}\n\tprivate void init(object obj)\n    {\n\t\tif (obj is HttpContext)\n\t\t{\n            HttpContext ctx = (HttpContext)obj;\n\t\t\tthis.Response = ctx.Response;\n\t\t}\n\t\telse\n\t\t{\n\t\t    Page ctx = (Page)obj;\n            this.Response = ctx.Response;\n\t\t}\n    }\n  }";
        String aspCodeDemo = "response.write(\"hello world\")";
        String currentType = this.effectShellEntity.getString("type");
        WebEngine webEngine = this.sourceCodeWebview.getEngine();
        webEngine.load(getClass().getResource("/com/feishu/client/resource/codeEditor/editor_" + currentType + ".html").toExternalForm());
        webEngine.documentProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue == null) {
            }
            this.editor = (JSObject) webEngine.executeScript("window.editor");
            switch (currentType) {
                case "jsp":
                    this.editor.call("setValue", new Object[]{javaCodeDemo});
                    break;
                case "php":
                    this.editor.call("setValue", new Object[]{"<?php\n" + phpCodeDemo + "\n?>"});
                    break;
                case "aspx":
                    this.editor.call("setValue", new Object[]{aspxCodeDemo});
                    break;
                case "asp":
                    this.editor.call("setValue", new Object[]{aspCodeDemo});
                    break;
            }
        });
        this.runCodeBtn.setOnAction(event -> {
            try {
                runSourceCode();
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    /**
     * 运行 runSourceCode 相关数据或状态。
     *
     */
    private void runSourceCode() {
        this.statusLabel.setText("正在执行……");
        String sourceCode = this.editor.call("getValue", new Object[0]).toString();
        Runnable runner = () -> {
            try {
                String finalSourceCode = sourceCode.trim();
                if (this.effectShellEntity.getString("type").equals("php")) {
                    finalSourceCode = sourceCode.trim();
                    if (finalSourceCode.startsWith("<?php")) {
                        finalSourceCode = finalSourceCode.substring(5);
                    } else if (finalSourceCode.startsWith("<?")) {
                        finalSourceCode = finalSourceCode.substring(2);
                    }
                    if (finalSourceCode.endsWith("?>")) {
                        finalSourceCode = finalSourceCode.substring(0, finalSourceCode.length() - 2);
                    }
                }
                String result = this.currentShellService.eval(finalSourceCode);
                Platform.runLater(() -> {
                    this.sourceResultArea.setText(result);
                    this.statusLabel.setText("完成。");
                });
            } catch (Exception e) {
                e.printStackTrace();
                Platform.runLater(() -> {
                    this.statusLabel.setText("运行失败:" + e.getMessage());
                    this.sourceResultArea.setText(e.getMessage());
                });
            }
        };
        Thread workerThread = new Thread(runner);
        this.workList.add(workerThread);
        workerThread.start();
    }
}
