package com.feishu.client.ui.controller;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.InputStream;
import java.io.UnsupportedEncodingException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Label;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuItem;
import javafx.scene.control.SeparatorMenuItem;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.TreeItem;
import javafx.scene.control.TreeView;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;
import javafx.stage.FileChooser;
import javafx.stage.Window;
import com.feishu.client.core.AppConstants;
import com.feishu.client.core.IShellService;
import com.feishu.client.dao.ShellManager;
import com.feishu.client.service.FileService;
import com.feishu.client.service.callback.ICallBack;
import com.feishu.client.utils.Utils;
import netscape.javascript.JSObject;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * 处理文件管理器视图界面的交互逻辑。
 */
public class FileManagerViewController {
    private static final String TREE_NODE_BASE = "base";
    private ShellManager shellManager;

    @FXML
    private TreeView dirTree;

    @FXML
    private ComboBox currentPathCombo;

    @FXML
    private TableView fileListTableView;

    @FXML
    private TableColumn fileNameCol;

    @FXML
    private TableColumn filePermCol;

    @FXML
    private StackPane fileManagerStackPane;

    @FXML
    private StackPane fileContentStackPane;

    @FXML
    private GridPane fileListGridPane;

    @FXML
    private GridPane fileContentGridPane;

    @FXML
    private GridPane fileContentCodeGridPane;

    @FXML
    private GridPane fileContentImageGridPane;

    @FXML
    private TextField filePathText;

    @FXML
    private Button openPathBtn;

    @FXML
    private ComboBox charsetCombo;

    @FXML
    private TextArea fileContentTextArea;

    @FXML
    private HBox fileContentImageViewContainer;

    @FXML
    private WebView fileContentWebview;

    @FXML
    private ImageView fileContentImageView;

    @FXML
    private Button saveFileContentBtn;

    @FXML
    private Button cancelFileContentBtn;

    @FXML
    private Button saveFileImageContentBtn;

    @FXML
    private Button cancelFileImageContentBtn;
    private IShellService currentShellService;
    private FileService fileService;
    private JSONObject shellEntity;
    private JSONObject effectShellEntity;
    private List<Thread> workList;
    Map<String, String> basicInfoMap;
    private Label statusLabel;
    private JSObject editor;
    private int listStage;

    /**
     * 初始化 init 相关数据或状态。
     *
     * @param shellService shellService 参数
     * @param workList workList 参数
     * @param statusLabel statusLabel 参数
     * @param basicInfoMap basicInfoMap 参数
     */
    public void init(IShellService shellService, List<Thread> workList, Label statusLabel, Map<String, String> basicInfoMap) {
        this.currentShellService = shellService;
        this.shellEntity = shellService.getShellEntity();
        this.effectShellEntity = shellService.getEffectShellEntity();
        this.workList = workList;
        this.statusLabel = statusLabel;
        this.basicInfoMap = basicInfoMap;
        try {
            initFileManagerView();
        } catch (Exception e) {
        }
        this.fileService = new FileService(this.currentShellService, this.shellEntity, workList);
    }

    /**
     * 初始化 initFileManagerView 相关数据或状态。
     *
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    private void initFileManagerView() throws Exception {
        initFileListTableColumns();
        initDirTree();
        initCurrentPathCombo();
        initCharsetCombo();
        loadContextMenu();
        initFileContentWebview();
        this.cancelFileContentBtn.setOnAction(event -> {
            switchPane(AppConstants.ACTION_LIST);
        });
        this.cancelFileImageContentBtn.setOnAction(event2 -> {
            switchPane(AppConstants.ACTION_LIST);
        });
        this.saveFileContentBtn.setOnAction(event3 -> {
            String filePath = this.filePathText.getText();
            try {
                saveFileContent(filePath);
            } catch (UnsupportedEncodingException e) {
            }
        });
        this.openPathBtn.setOnAction(event4 -> {
            expandByPath(this.currentPathCombo.getValue().toString());
        });
        switchPane(AppConstants.ACTION_LIST);
    }

    /**
     * 初始化 initDirTree 相关数据或状态。
     *
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    private void initDirTree() throws Exception {
        String driveList = this.basicInfoMap.get("driveList");
        TreeItem<String> rootItem = new TreeItem<>("文件系统", new ImageView());
        rootItem.getGraphic().setUserData(TREE_NODE_BASE);
        Image icon = new Image((InputStream) new ByteArrayInputStream(Utils.getResourceData("com/feishu/client/resource/drive.png")));
        for (String drive : driveList.split(AppConstants.SEMICOLON)) {
            TreeItem<String> driveItem = new TreeItem<>(drive, new ImageView(icon));
            driveItem.getGraphic().setUserData(FXMLLoader.ROOT_TAG);
            driveItem.setValue(drive);
            rootItem.getChildren().add(driveItem);
            this.dirTree.setRoot(rootItem);
        }
        this.dirTree.getSelectionModel().selectedItemProperty().addListener(new ChangeListener() {
            /**
             * 处理 changed 业务逻辑。
             *
             * @param observable observable 参数
             * @param oldValue oldValue 参数
             * @param newValue newValue 参数
             */
            @Override // javafx.beans.value.ChangeListener
            public void changed(ObservableValue observable, Object oldValue, Object newValue) {
                TreeItem<String> currentTreeItem = (TreeItem) newValue;
                if (currentTreeItem != null) {
                    String pathString = FileManagerViewController.this.getFullPath(currentTreeItem);
                    FileManagerViewController.this.expandByPath(pathString);
                }
            }
        });
    }

    /**
     * 初始化 initCharsetCombo 相关数据或状态。
     *
     */
    private void initCharsetCombo() {
        this.charsetCombo.setItems(FXCollections.observableArrayList("自动", "GBK", "UTF-8"));
        this.charsetCombo.getSelectionModel().select(0);
        this.charsetCombo.getSelectionModel().selectedItemProperty().addListener((options, oldValue, newValue) -> {
            String filePath = this.filePathText.getText();
            String charset = newValue.toString().equals("自动") ? null : this.charsetCombo.getValue().toString();
            showFile(filePath, charset);
        });
    }

    /**
     * 初始化 initCurrentPathCombo 相关数据或状态。
     *
     */
    private void initCurrentPathCombo() {
        this.currentPathCombo.getSelectionModel().selectedItemProperty().addListener((options, oldValue, newValue) -> {
            if (this.currentPathCombo.isFocused()) {
                String newPath = newValue.toString();
                if (!newPath.endsWith("/")) {
                    newPath = newPath + "/";
                }
                this.currentPathCombo.setValue(newPath);
                if (newPath.indexOf(":") == 1) {
                    String driveName = newPath.substring(0, 1);
                    newPath = newPath.replaceFirst(driveName, driveName.toUpperCase());
                }
                expandByPath(newPath);
            }
        });
        String currentPath = this.basicInfoMap.get("currentPath");
        ObservableList<String> pathList = FXCollections.observableArrayList(currentPath);
        this.currentPathCombo.setItems(pathList);
        this.currentPathCombo.getSelectionModel().select(0);
    }

    /**
     * 上传 uploadFile 相关数据或状态。
     *
     * @throws Exception 调用过程中发生业务处理异常时抛出
     */
    private void uploadFile() throws Exception {
        String currentPath = this.currentPathCombo.getValue().toString();
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("请选择需要上传的文件");
        File selectdFile = fileChooser.showOpenDialog(this.fileListGridPane.getScene().getWindow());
        if (selectdFile == null) {
            return;
        }
        String fileName = selectdFile.getName();
        Runnable runner = () -> {
            try {
                final String remotePath = currentPath + fileName;
                Platform.runLater(() -> {
                    this.statusLabel.setText("正在上传" + remotePath + "……");
                });
                ICallBack uploadCallBack = new ICallBack() {
                    /**
                     * 处理 onSuccess 业务逻辑。
                     *
                     * @param status status 参数
                     * @param message message 参数
                     */
                    @Override // com.feishu.client.service.callback.ICallBack
                    public void onSuccess(String status, String message) {
                        String str = remotePath;
                        Platform.runLater(() -> {
                            FileManagerViewController.this.statusLabel.setText(String.format("(%s)正在上传%s……", message, str));
                        });
                    }

                    /**
                     * 处理 onFail 业务逻辑。
                     *
                     * @param message message 参数
                     */
                    @Override // com.feishu.client.service.callback.ICallBack
                    public void onFail(String message) {
                    }
                };
                this.fileService.uploadFile(selectdFile.getAbsolutePath(), remotePath, uploadCallBack);
                Platform.runLater(() -> {
                    expandByPath(currentPath);
                    boolean isAsp = this.effectShellEntity.getString("type").equals("asp");
                    this.statusLabel.setText(remotePath + (isAsp ? "上传完成" : "上传完成，哈希校验通过"));
                });
            } catch (Exception e) {
                Platform.runLater(() -> {
                    this.statusLabel.setText("上传失败:" + e.getMessage());
                });
                e.printStackTrace();
            }
        };
        Thread workerThread = new Thread(runner);
        this.workList.add(workerThread);
        workerThread.start();
    }

    /**
     * 处理 rename 业务逻辑。
     *
     * @param oldFileName oldFileName 参数
     * @param newFileName newFileName 参数
     */
    private void rename(String oldFileName, String newFileName) {
        String currentDir = this.currentPathCombo.getValue().toString();
        String oldFullName = currentDir + oldFileName;
        String newFullName = currentDir + newFileName;
        Runnable runner = () -> {
            try {
                JSONObject resultObj = this.currentShellService.renameFile(oldFullName, newFullName);
                String status = resultObj.getString("status");
                String msg = resultObj.getString("msg");
                Platform.runLater(() -> {
                    if (status.equals("fail")) {
                        this.statusLabel.setText(msg);
                    } else {
                        this.statusLabel.setText(msg);
                        expandByPath(this.currentPathCombo.getValue().toString());
                    }
                });
            } catch (Exception e) {
                this.statusLabel.setText("操作失败:" + e.getMessage());
            }
        };
        Thread workerThread = new Thread(runner);
        this.workList.add(workerThread);
        workerThread.start();
    }

    /**
     * 保存 saveFileContent 相关数据或状态。
     *
     * @param pathString pathString 参数
     * @throws UnsupportedEncodingException 调用过程中发生业务处理异常时抛出
     */
    private void saveFileContent(String pathString) throws UnsupportedEncodingException {
        String charset = null;
        if (this.charsetCombo.getSelectionModel().getSelectedIndex() > 0) {
            charset = this.charsetCombo.getValue().toString();
        }
        String fileContentText = this.editor.call("getValue", new Object[0]).toString();
        byte[] fileContent = charset == null ? fileContentText.getBytes() : fileContentText.getBytes(charset);
        this.statusLabel.setText("正在保存……");
        Runnable runner = () -> {
            try {
                JSONObject resultObj = this.currentShellService.uploadFile(pathString, fileContent, false);
                String status = resultObj.getString("status");
                String msg = resultObj.getString("msg");
                Platform.runLater(() -> {
                    if (status.equals("success")) {
                        switchPane(AppConstants.ACTION_LIST);
                        expandByPathSilent(this.currentPathCombo.getValue().toString());
                        this.statusLabel.setText("保存成功。");
                        return;
                    }
                    this.statusLabel.setText("保存失败:" + msg);
                });
            } catch (Exception e) {
                Platform.runLater(() -> {
                    this.statusLabel.setText("操作失败:" + e.getMessage());
                });
            }
        };
        Thread workerThread = new Thread(runner);
        this.workList.add(workerThread);
        workerThread.start();
    }

    /**
     * 处理 switchPane 业务逻辑。
     *
     * @param show show 参数
     */
    private void switchPane(String show) {
        if (show.equals(AppConstants.ACTION_LIST)) {
            this.fileListGridPane.setOpacity(1.0d);
            this.fileContentGridPane.setOpacity(0.0d);
            this.fileListGridPane.toFront();
        } else if (show.equals("content")) {
            this.fileListGridPane.toBack();
            this.fileListGridPane.setOpacity(0.0d);
            this.fileContentGridPane.setOpacity(1.0d);
            this.fileContentGridPane.toFront();
        }
    }

    /**
     * 处理 switchContentPane 业务逻辑。
     *
     * @param show show 参数
     */
    private void switchContentPane(String show) {
        if (show.equals("code")) {
            this.fileContentImageGridPane.setOpacity(0.0d);
            this.fileContentCodeGridPane.setOpacity(1.0d);
            this.fileContentImageGridPane.toBack();
            this.fileContentCodeGridPane.toFront();
            return;
        }
        if (show.equals(AppConstants.FIELD_IMAGE)) {
            this.fileContentCodeGridPane.setOpacity(0.0d);
            this.fileContentImageGridPane.setOpacity(1.0d);
            this.fileContentCodeGridPane.toBack();
            this.fileContentImageGridPane.toFront();
        }
    }

    /**
     * 获取 getFullPath 相关数据或状态。
     *
     * @param currentTreeItem currentTreeItem 参数
     * @return 处理后的结果数据
     */
    public String getFullPath(TreeItem currentTreeItem) {
        String currentPath = currentTreeItem.getValue().toString();
        TreeItem parent = currentTreeItem;
        while (true) {
            TreeItem parent2 = parent.getParent();
            parent = parent2;
            if (parent2.getGraphic().getUserData().equals(TREE_NODE_BASE)) {
                break;
            }
            String parentText = parent.getValue().toString();
            if (!parent.getGraphic().getUserData().equals(FXMLLoader.ROOT_TAG)) {
                currentPath = parentText + "/" + currentPath;
            } else {
                currentPath = parentText + currentPath;
            }
        }
        if (!parent.getGraphic().getUserData().equals("directory") && !currentPath.endsWith("/")) {
            currentPath = currentPath + "/";
        }
        return currentPath;
    }

    /**
     * 初始化 initFileListTableColumns 相关数据或状态。
     *
     */
    private void initFileListTableColumns() {
        ObservableList<TableColumn<List<StringProperty>, ?>> tcs = this.fileListTableView.getColumns();
        TableColumn<List<StringProperty>, String> fileNameColumn = (TableColumn<List<StringProperty>, String>) tcs.get(0);
        TableColumn<List<StringProperty>, String> fileSizeColumn = (TableColumn<List<StringProperty>, String>) tcs.get(1);
        TableColumn<List<StringProperty>, String> filePermColumn = (TableColumn<List<StringProperty>, String>) tcs.get(2);
        TableColumn<List<StringProperty>, String> fileTimeColumn = (TableColumn<List<StringProperty>, String>) tcs.get(3);
        fileNameColumn.setCellValueFactory(data -> {
            return (ObservableValue) ((List) data.getValue()).get(0);
        });
        fileSizeColumn.setCellValueFactory(data2 -> {
            return (ObservableValue) ((List) data2.getValue()).get(1);
        });
        fileSizeColumn.setComparator((leftSize, rightSize) -> {
            return Long.compare(Long.parseLong(leftSize), Long.parseLong(rightSize));
        });
        filePermColumn.setCellValueFactory(data3 -> {
            return (ObservableValue) ((List) data3.getValue()).get(2);
        });
        fileTimeColumn.setCellValueFactory(data4 -> {
            return (ObservableValue) ((List) data4.getValue()).get(4);
        });
        this.fileListTableView.setRowFactory(tv -> {
            TableRow<List<StringProperty>> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && !row.isEmpty()) {
                    event.consume();
                    String path = this.currentPathCombo.getValue().toString();
                    String name = ((StringProperty) ((List) row.getItem()).get(0)).getValue().toString();
                    String size = ((StringProperty) ((List) row.getItem()).get(1)).getValue().toString();
                    String type = ((StringProperty) ((List) row.getItem()).get(3)).getValue().toString();
                    if (!path.endsWith("/")) {
                        path = path + "/";
                    }
                    if (type.equals("file")) {
                        if (Long.parseLong(size) > 2097152) {
                            Optional<ButtonType> result = Utils.showConfirmMessage("确认", "该文件大于2M，确认打开？");
                            if (result.get() != ButtonType.OK) {
                                return;
                            }
                        }
                        String fileName = path + name;
                        this.filePathText.setText(fileName);
                        showFile(fileName, null);
                        return;
                    }
                    if (type.equals("directory")) {
                        expandByPath(path + name);
                    }
                }
            });
            return row;
        });
        this.fileNameCol.setCellFactory(column -> {
            return new TableCell<StringProperty, String>() {
                /**
                 * 更新 updateItem 相关数据或状态。
                 *
                 * @param item item 参数
                 * @param empty empty 参数
                 */
                @Override // javafx.scene.control.Cell
                public void updateItem(String item, boolean empty) {
                    super.updateItem(item, empty);
                    if ((item == null) | empty) {
                        setGraphic(null);
                        setText(null);
                        return;
                    }
                    try {
                        String type = ((StringProperty) ((List) getTableRow().getItem()).get(3)).get();
                        if (type.equals("directory")) {
                            try {
                                Image icon = new Image((InputStream) new ByteArrayInputStream(Utils.getResourceData("com/feishu/client/resource/folder.png")));
                                setGraphic(new ImageView(icon));
                            } catch (Exception e) {
                            }
                        } else if (type.equals("file")) {
                            try {
                                String name = ((StringProperty) ((List) getTableRow().getItem()).get(0)).get();
                                String fileType = Utils.getFileType(name);
                                Image icon2 = new Image((InputStream) new ByteArrayInputStream(Utils.getResourceData("com/feishu/client/resource/filetype/" + fileType + ".png")));
                                ImageView iconView = new ImageView(icon2);
                                iconView.setFitHeight(16.0d);
                                iconView.setFitWidth(16.0d);
                                setGraphic(iconView);
                            } catch (Exception e2) {
                                try {
                                    Image icon3 = new Image((InputStream) new ByteArrayInputStream(Utils.getResourceData("com/feishu/client/resource/filetype/unknown.png")));
                                    ImageView iconView2 = new ImageView(icon3);
                                    iconView2.setFitHeight(16.0d);
                                    iconView2.setFitWidth(16.0d);
                                    setGraphic(iconView2);
                                } catch (Exception e3) {
                                }
                            }
                        }
                        setText(item);
                    } catch (Exception e4) {
                    }
                }
            };
        });
        this.filePermCol.setCellFactory(column2 -> {
            return new TableCell<StringProperty, String>() {
                /**
                 * 更新 updateItem 相关数据或状态。
                 *
                 * @param item item 参数
                 * @param empty empty 参数
                 */
                @Override // javafx.scene.control.Cell
                public void updateItem(String item, boolean empty) {
                    super.updateItem(item, empty);
                    setText(item);
                    setAlignment(Pos.CENTER);
                }
            };
        });
    }

    /**
     * 处理 findTreeItemByPath 业务逻辑。
     *
     * @param path path 参数
     * @return 处理后的结果数据
     */
    private TreeItem findTreeItemByPath(Path path) {
        TreeItem childItem;
        String osInfo = this.basicInfoMap.get("osInfo");
        TreeItem currentItem = null;
        List<String> pathParts = new ArrayList<>();
        String pathString = path.toString().replace(FXMLLoader.ESCAPE_PREFIX, "/");
        if (pathString.equals("/")) {
            pathParts.add("/");
        } else {
            pathParts.addAll(Arrays.asList(pathString.split("/|\\\\")));
            if (osInfo.indexOf("linux") >= 0) {
                pathParts.set(0, "/");
            } else {
                pathParts.set(0, pathParts.get(0) + "/");
            }
        }
        Image icon = null;
        try {
            icon = new Image((InputStream) new ByteArrayInputStream(Utils.getResourceData("com/feishu/client/resource/folder.png")));
        } catch (Exception e) {
        }
        for (String childPath : pathParts) {
            if (currentItem == null) {
                childItem = findTreeItem(this.dirTree.getRoot(), childPath);
            } else {
                childItem = findTreeItem(currentItem, childPath);
                if (childItem == null) {
                    childItem = new TreeItem(childPath, new ImageView(icon));
                    childItem.getGraphic().setUserData("directory");
                    currentItem.getChildren().add(childItem);
                }
            }
            currentItem = childItem;
            currentItem.setExpanded(true);
        }
        this.dirTree.getSelectionModel().select(currentItem);
        return currentItem;
    }

    /**
     * 处理 insertTreeItems 业务逻辑。
     *
     * @param rows rows 参数
     * @param currentTreeItem currentTreeItem 参数
     */
    private void insertTreeItems(JSONArray rows, TreeItem currentTreeItem) {
        currentTreeItem.getChildren().clear();
        for (int i = 0; i < rows.length(); i++) {
            try {
                JSONObject fileObj = rows.getJSONObject(i);
                String type = new String(Base64.getDecoder().decode(fileObj.getString("type")), "UTF-8");
                String name = new String(Base64.getDecoder().decode(fileObj.getString("name")), "UTF-8");
                if (!name.equals(AppConstants.PACKAGE_SEPARATOR) && !name.equals("..")) {
                    if (type.equals("directory")) {
                        Image icon = new Image((InputStream) new ByteArrayInputStream(Utils.getResourceData("com/feishu/client/resource/folder.png")));
                        TreeItem<String> treeItem = new TreeItem<>(name, new ImageView(icon));
                        treeItem.getGraphic().setUserData("directory");
                        currentTreeItem.getChildren().add(treeItem);
                    }
                }
            } catch (Exception e) {
            }
        }
        currentTreeItem.setExpanded(true);
    }

    /**
     * 处理 findTreeItem 业务逻辑。
     *
     * @param treeItem treeItem 参数
     * @param text text 参数
     * @return 处理后的结果数据
     */
    private TreeItem findTreeItem(TreeItem treeItem, String text) {
        ObservableList childItemList = treeItem.getChildren();
        for (Object childItem : childItemList) {
            if (((TreeItem) childItem).getValue().toString().equals(text)) {
                return (TreeItem) childItem;
            }
        }
        if (treeItem.getParent() == null) {
            Image icon = null;
            try {
                icon = new Image((InputStream) new ByteArrayInputStream(Utils.getResourceData("com/feishu/client/resource/drive.png")));
            } catch (Exception e) {
                e.printStackTrace();
            }
            TreeItem<String> childItem2 = new TreeItem<>(text, new ImageView(icon));
            childItem2.getGraphic().setUserData("directory");
            treeItem.getChildren().add(childItem2);
            return childItem2;
        }
        return null;
    }

    /**
     * 处理 insertFileRows 业务逻辑。
     *
     * @param jsonArray jsonArray 参数
     */
    private void insertFileRows(JSONArray jsonArray) {
        this.fileListTableView.getItems().clear();
        ObservableList<List<StringProperty>> data = FXCollections.observableArrayList();
        for (int i = 0; i < jsonArray.length(); i++) {
            JSONObject rowObj = jsonArray.getJSONObject(i);
            try {
                String type = new String(Base64.getDecoder().decode(rowObj.getString("type")), "UTF-8");
                String name = new String(Base64.getDecoder().decode(rowObj.getString("name")), "UTF-8");
                String size = new String(Base64.getDecoder().decode(rowObj.getString("size")), "UTF-8");
                String perm = "";
                if (rowObj.has("perm")) {
                    perm = new String(Base64.getDecoder().decode(rowObj.getString("perm")), "UTF-8");
                }
                String lastModified = new String(Base64.getDecoder().decode(rowObj.getString("lastModified")));
                List<StringProperty> row = new ArrayList<>();
                row.add(0, new SimpleStringProperty(name));
                row.add(1, new SimpleStringProperty(size));
                row.add(2, new SimpleStringProperty(lastModified));
                row.add(3, new SimpleStringProperty(type));
                row.add(4, new SimpleStringProperty(perm));
                data.add(row);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        this.fileListTableView.setItems(data);
    }

    /**
     * 处理 expandByPath 业务逻辑。
     *
     * @param pathStr pathStr 参数
     */
    public void expandByPath(String pathStr) {
        expandByPathInner(pathStr, false);
    }

    /**
     * 处理 expandByPathSilent 业务逻辑。
     *
     * @param pathStr pathStr 参数
     */
    private void expandByPathSilent(String pathStr) {
        expandByPathInner(pathStr, true);
    }

    /**
     * 处理 expandByPathInner 业务逻辑。
     *
     * @param pathStr pathStr 参数
     * @param silent silent 参数
     */
    private void expandByPathInner(String pathStr, boolean silent) {
        Path path = Paths.get(pathStr, new String[0]).normalize();
        String pathStr2 = path.toString().replace(FXMLLoader.ESCAPE_PREFIX, "/");
        String pathString = pathStr2.endsWith("/") ? pathStr2 : pathStr2 + "/";
        TreeItem currentTreeItem = findTreeItemByPath(path);
        if (!silent) {
            this.statusLabel.setText("正在加载目录……");
        }
        this.listStage = com.feishu.client.core.Constants.LIST_STAGE_STARTED;
        Runnable runner = () -> {
            try {
                JSONObject resultObj = this.currentShellService.listFiles(pathString);
                Platform.runLater(() -> {
                    String status;
                    String msg;
                    try {
                        status = resultObj.getString("status");
                        msg = resultObj.getString("msg");
                    } catch (Exception e) {
                        this.listStage = com.feishu.client.core.Constants.LIST_STAGE_FAIL;
                        this.statusLabel.setText("操作失败：" + e.getMessage());
                        return;
                    }
                    if (status.equals("fail")) {
                        this.listStage = com.feishu.client.core.Constants.LIST_STAGE_FAIL;
                        this.statusLabel.setText("目录读取失败:" + msg.trim());
                        return;
                    }
                    this.listStage = com.feishu.client.core.Constants.LIST_STAGE_DONE;
                    if (!silent) {
                        this.statusLabel.setText("目录加载成功");
                    }
                    if (!this.currentPathCombo.isFocused()) {
                        this.currentPathCombo.setValue(pathString);
                    }
                    JSONArray objArr = new JSONArray(msg.replace("},]", "}]").trim());
                    insertFileRows(objArr);
                    insertTreeItems(objArr, currentTreeItem);
                    switchPane(AppConstants.ACTION_LIST);
                });
            } catch (Exception e) {
                e.printStackTrace();
            }
        };
        Thread workerThread = new Thread(runner);
        this.workList.add(workerThread);
        workerThread.start();
    }

    /**
     * 判断 isImage 相关数据或状态。
     *
     * @param fileType fileType 参数
     * @return 处理后的结果数据
     */
    private boolean isImage(String fileType) {
        for (String type : com.feishu.client.core.Constants.IMAGE_EXT_ARRAY) {
            if (fileType.equals(type)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 填充 fillFileContent 相关数据或状态。
     *
     * @param fileType fileType 参数
     * @param content content 参数
     * @param charset charset 参数
     */
    private void fillFileContent(String fileType, byte[] content, String charset) {
        if (isImage(fileType)) {
            switchContentPane(AppConstants.FIELD_IMAGE);
            Image image = new Image((InputStream) new ByteArrayInputStream(content));
            this.fileContentImageView.setImage(image);
            this.fileContentImageView.setPreserveRatio(true);
            this.fileContentImageView.fitWidthProperty().bind(this.fileContentImageViewContainer.widthProperty());
            this.fileContentImageView.fitHeightProperty().bind(this.fileContentImageViewContainer.heightProperty());
            return;
        }
        fillFileContentWebview("");
        switchContentPane("code");
        try {
            fillFileContentWebview(new String(content, charset == null ? "UTF-8" : charset));
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }
    }

    /**
     * 处理 showFile 业务逻辑。
     *
     * @param filePath filePath 参数
     * @param charset charset 参数
     */
    private void showFile(String filePath, String charset) {
        this.statusLabel.setText("正在加载文件内容……");
        switchPane("content");
        this.fileContentWebview.toFront();
        switchContentPane("code");
        Runnable runner = () -> {
            try {
                JSONObject resultObj = this.currentShellService.showFile(filePath, charset);
                String status = resultObj.getString("status");
                String msg = resultObj.getString("msg");
                if (status.equals("fail")) {
                    Platform.runLater(() -> {
                        this.statusLabel.setText("文件打开失败:" + msg);
                    });
                } else {
                    byte[] fileContentBytes = Base64.getDecoder().decode(msg);
                    Platform.runLater(() -> {
                        String fileType = Utils.getFileType(filePath);
                        fillFileContent(fileType, fileContentBytes, charset);
                        this.statusLabel.setText("文件内容加载成功。");
                    });
                }
            } catch (Exception e) {
                Platform.runLater(() -> {
                    this.statusLabel.setText("操作失败:" + e.getMessage());
                });
                e.printStackTrace();
            }
        };
        Thread workerThread = new Thread(runner);
        this.workList.add(workerThread);
        workerThread.start();
    }

    /**
     * 加载 loadContextMenu 相关数据或状态。
     *
     */
    private void loadContextMenu() {
        ContextMenu cm = new ContextMenu();
        MenuItem refreshBtn = new MenuItem("刷新");
        refreshBtn.setGraphic(createMenuIcon("?"));
        cm.getItems().add(refreshBtn);
        MenuItem openBtn = new MenuItem("打开");
        openBtn.setGraphic(createMenuIcon("??"));
        cm.getItems().add(openBtn);
        MenuItem renameBtn = new MenuItem("重命名");
        renameBtn.setGraphic(createMenuIcon("?"));
        if (!this.effectShellEntity.getString("type").equals("asp")) {
            cm.getItems().add(renameBtn);
        }
        MenuItem compressBtn = new MenuItem("打包压缩");
        compressBtn.setGraphic(createMenuIcon("??"));
        if (!this.effectShellEntity.getString("type").equals("asp")) {
            cm.getItems().add(compressBtn);
        }
        MenuItem delBtn = new MenuItem("删除");
        delBtn.setGraphic(createMenuIcon("?"));
        cm.getItems().add(delBtn);
        cm.getItems().add(new SeparatorMenuItem());
        MenuItem downloadBtn = new MenuItem("下载");
        downloadBtn.setGraphic(createMenuIcon("?"));
        cm.getItems().add(downloadBtn);
        MenuItem uploadBtn = new MenuItem("上传");
        uploadBtn.setGraphic(createMenuIcon("?"));
        cm.getItems().add(uploadBtn);
        Menu createMenu = new Menu("新建");
        createMenu.setGraphic(createMenuIcon("?"));
        MenuItem createFileBtn = new MenuItem("文件...");
        createFileBtn.setGraphic(createMenuIcon("??"));
        createFileBtn.setOnAction(event -> {
            this.filePathText.setText(this.currentPathCombo.getValue() + "new.txt");
            this.editor.call("setValue", new Object[]{""});
            switchPane("content");
            switchContentPane("code");
        });
        MenuItem createDirectoryBtn = new MenuItem("文件夹");
        createDirectoryBtn.setGraphic(createMenuIcon("??"));
        createDirectoryBtn.setOnAction(event2 -> {
            createDirectory();
        });
        createMenu.getItems().add(createFileBtn);
        createMenu.getItems().add(createDirectoryBtn);
        cm.getItems().add(createMenu);
        MenuItem changeTimeStampBtn = new MenuItem("修改时间戳");
        changeTimeStampBtn.setGraphic(createMenuIcon("??"));
        if (!this.effectShellEntity.getString("type").equals("asp")) {
            cm.getItems().add(new SeparatorMenuItem());
            cm.getItems().add(changeTimeStampBtn);
        }
        changeTimeStampBtn.setOnAction(event3 -> {
            showChangeTimeStamp();
        });
        MenuItem cloneTimeStampBtn = new MenuItem("克隆时间戳");
        cloneTimeStampBtn.setGraphic(createMenuIcon("?"));
        this.fileListTableView.setContextMenu(cm);
        openBtn.setOnAction(event4 -> {
            List selectedRow = getSelectedRow();
            if (selectedRow == null) {
                return;
            }
            String type = ((StringProperty) selectedRow.get(3)).getValue();
            String name = ((StringProperty) selectedRow.get(0)).getValue();
            String size = ((StringProperty) selectedRow.get(1)).getValue();
            if (Long.parseLong(size) > 2097152) {
                Optional<ButtonType> result = Utils.showConfirmMessage("确认", "该文件大于2M，确认打开？");
                if (result.get() != ButtonType.OK) {
                    return;
                }
            }
            String pathString = this.currentPathCombo.getValue().toString();
            if (!pathString.endsWith("/")) {
                pathString = pathString + "/";
            }
            String pathString2 = pathString + name;
            if (type.equals("directory")) {
                expandByPath(pathString2);
            } else {
                this.filePathText.setText(pathString2);
                showFile(pathString2, null);
            }
        });
        refreshBtn.setOnAction(event5 -> {
            this.statusLabel.setText("正在刷新……");
            expandByPath(this.currentPathCombo.getValue().toString());
            this.statusLabel.setText("刷新完成。");
        });
        renameBtn.setOnAction(event6 -> {
            List selectedRow = getSelectedRow();
            if (selectedRow == null) {
                return;
            }
            String oldFileName = ((StringProperty) selectedRow.get(0)).getValue();
            Alert confirmDialog = new Alert(Alert.AlertType.NONE);
            confirmDialog.setResizable(true);
            confirmDialog.setHeaderText("");
            confirmDialog.setTitle("重命名");
            Window window = confirmDialog.getDialogPane().getScene().getWindow();
            window.setOnCloseRequest(e -> {
                window.hide();
            });
            HBox panel = new HBox();
            Label renameLabel = new Label("重命名：");
            renameLabel.setAlignment(Pos.BASELINE_CENTER);
            TextField renameTxt = new TextField(oldFileName);
            renameTxt.setPrefWidth(300.0d);
            panel.getChildren().addAll(renameLabel, renameTxt);
            confirmDialog.getDialogPane().setContent(panel);
            renameTxt.selectAll();
            renameTxt.setOnKeyPressed(keyEvent -> {
                if (keyEvent.getCode() == KeyCode.ENTER) {
                    String newFileName = renameTxt.getText();
                    rename(oldFileName, newFileName);
                    confirmDialog.getDialogPane().getScene().getWindow().hide();
                }
            });
            confirmDialog.showAndWait();
        });
        delBtn.setOnAction(event7 -> {
            String name = ((StringProperty) ((List) this.fileListTableView.getSelectionModel().getSelectedItem()).get(0)).getValue();
            String fileFullPath = this.currentPathCombo.getValue().toString() + name;
            Alert confirmDialog = new Alert(Alert.AlertType.CONFIRMATION);
            confirmDialog.setResizable(true);
            confirmDialog.setHeaderText("");
            confirmDialog.setTitle("删除文件");
            confirmDialog.setContentText("确认删除\"" + fileFullPath + "\" ?");
            Window window = confirmDialog.getDialogPane().getScene().getWindow();
            window.setOnCloseRequest(e -> {
                window.hide();
            });
            Optional<ButtonType> result = confirmDialog.showAndWait();
            if (result.get() == ButtonType.OK) {
                Runnable runner = () -> {
                    try {
                        JSONObject resultObj = this.currentShellService.deleteFile(fileFullPath);
                        String status = resultObj.getString("status");
                        String msg = resultObj.getString("msg");
                        Platform.runLater(() -> {
                            if (status.equals("success")) {
                                expandByPath(this.currentPathCombo.getValue().toString());
                            }
                            this.statusLabel.setText(msg);
                        });
                    } catch (Exception e2) {
                        Platform.runLater(() -> {
                            this.statusLabel.setText("操作失败:" + e2.getMessage());
                        });
                    }
                };
                Thread workerThread = new Thread(runner);
                this.workList.add(workerThread);
                workerThread.start();
            }
        });
        compressBtn.setOnAction(event8 -> {
            List selectedRow = getSelectedRow();
            if (selectedRow == null) {
                return;
            }
            String name = ((StringProperty) selectedRow.get(0)).getValue();
            String fileFullPath = this.currentPathCombo.getValue().toString() + name;
            Runnable runner = () -> {
                try {
                    JSONObject resultObj = this.currentShellService.compress(fileFullPath);
                    String status = resultObj.getString("status");
                    String msg = resultObj.getString("msg");
                    Platform.runLater(() -> {
                        if (status.equals("success")) {
                            expandByPath(this.currentPathCombo.getValue().toString());
                            this.statusLabel.setText("压缩完成");
                        } else {
                            this.statusLabel.setText(msg);
                        }
                    });
                } catch (Exception e) {
                    Platform.runLater(() -> {
                        this.statusLabel.setText("操作失败:" + e.getMessage());
                    });
                }
            };
            Thread workerThread = new Thread(runner);
            this.workList.add(workerThread);
            workerThread.start();
        });
        uploadBtn.setOnAction(event9 -> {
            try {
                uploadFile();
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
        downloadBtn.setOnAction(event10 -> {
            downloadFile();
        });
    }

    /**
     * 创建 createDirectory 相关数据或状态。
     *
     */
    private void createDirectory() {
        Alert inputDialog = new Alert(Alert.AlertType.NONE);
        inputDialog.setResizable(true);
        inputDialog.setHeaderText("");
        inputDialog.setTitle("新建目录");
        Window window = inputDialog.getDialogPane().getScene().getWindow();
        window.setOnCloseRequest(e -> {
            window.hide();
        });
        HBox hBox = new HBox();
        Label newDirectoryLabel = new Label("新建目录名称：");
        TextField newDirectoryTxt = new TextField("新建文件夹");
        newDirectoryTxt.setPrefWidth(300.0d);
        newDirectoryTxt.setOnKeyPressed(keyEvent -> {
            if (keyEvent.getCode() == KeyCode.ENTER) {
                inputDialog.getDialogPane().getScene().getWindow().hide();
                String directoryName = newDirectoryTxt.getText();
                doCreateDirectory(directoryName);
            }
        });
        hBox.getChildren().addAll(newDirectoryLabel, newDirectoryTxt);
        inputDialog.getDialogPane().setContent(hBox);
        newDirectoryTxt.requestFocus();
        newDirectoryTxt.selectAll();
        inputDialog.showAndWait();
    }

    /**
     * 处理 doCreateDirectory 业务逻辑。
     *
     * @param directoryName directoryName 参数
     */
    private void doCreateDirectory(String directoryName) {
        String currentPath = this.currentPathCombo.getValue().toString();
        String directoryPath = currentPath + directoryName;
        Runnable runner = () -> {
            try {
                JSONObject resultObj = this.currentShellService.createDirectory(directoryPath);
                String status = resultObj.getString("status");
                String msg = resultObj.getString("msg");
                Platform.runLater(() -> {
                    if (status.equals("fail")) {
                        this.statusLabel.setText(msg);
                    } else {
                        this.statusLabel.setText(msg);
                        expandByPath(this.currentPathCombo.getValue().toString());
                    }
                });
            } catch (Exception e) {
                Platform.runLater(() -> {
                    this.statusLabel.setText("操作失败:" + e.getMessage());
                });
            }
        };
        Thread workerThread = new Thread(runner);
        this.workList.add(workerThread);
        workerThread.start();
    }

    /**
     * 处理 doChangeTimeStamp 业务逻辑。
     *
     * @param filePath filePath 参数
     * @param createTimeStamp createTimeStamp 参数
     * @param modifyTimeStamp modifyTimeStamp 参数
     * @param accessTimeStamp accessTimeStamp 参数
     */
    private void doChangeTimeStamp(String filePath, String createTimeStamp, String modifyTimeStamp, String accessTimeStamp) {
        Runnable runner = () -> {
            try {
                JSONObject resultObj = this.currentShellService.updateTimeStamp(filePath, createTimeStamp, accessTimeStamp, modifyTimeStamp);
                String status = resultObj.getString("status");
                String msg = resultObj.getString("msg");
                Platform.runLater(() -> {
                    if (status.equals("fail")) {
                        this.statusLabel.setText(msg);
                    } else {
                        this.statusLabel.setText(msg);
                        expandByPath(this.currentPathCombo.getValue().toString());
                    }
                });
            } catch (Exception e) {
                e.printStackTrace();
                Platform.runLater(() -> {
                    this.statusLabel.setText("操作失败:" + e.getMessage());
                });
            }
        };
        Thread workerThread = new Thread(runner);
        this.workList.add(workerThread);
        workerThread.start();
    }

    /**
     * 处理 showChangeTimeStamp 业务逻辑。
     *
     */
    private void showChangeTimeStamp() {
        List selectedRow = getSelectedRow();
        if (selectedRow == null) {
            return;
        }
        Alert inputDialog = Utils.getAlert(Alert.AlertType.NONE);
        String currentPath = this.currentPathCombo.getValue().toString();
        String name = ((StringProperty) selectedRow.get(0)).getValue();
        String filePath = currentPath + name;
        GridPane panel = new GridPane();
        panel.setPadding(new Insets(20.0d, 10.0d, 0.0d, 10.0d));
        panel.setHgap(20.0d);
        panel.setVgap(10.0d);
        Label fileNameLabel = new Label("文件：");
        fileNameLabel.setAlignment(Pos.CENTER_RIGHT);
        Label fileNameTxtLabel = new Label(name);
        Label createTimeLabel = new Label("创建时间：");
        TextField createTimeTxt = new TextField();
        Label accessTimeLabel = new Label("访问时间：");
        TextField accessTimeTxt = new TextField();
        Label modifyTimeLabel = new Label("修改时间：");
        TextField modifyTimeTxt = new TextField();
        HBox buttonBox = new HBox();
        Button saveBtn = new Button("保存");
        saveBtn.setOnAction(event -> {
            doChangeTimeStamp(filePath, createTimeTxt.getText(), accessTimeTxt.getText(), modifyTimeTxt.getText());
            inputDialog.getDialogPane().getScene().getWindow().hide();
        });
        Button cancelBtn = new Button("取消");
        cancelBtn.setOnAction(event2 -> {
            inputDialog.getDialogPane().getScene().getWindow().hide();
        });
        buttonBox.setSpacing(20.0d);
        buttonBox.setAlignment(Pos.CENTER);
        buttonBox.getChildren().addAll(saveBtn, cancelBtn);
        panel.add(fileNameLabel, 0, 0);
        panel.add(fileNameTxtLabel, 1, 0);
        panel.add(createTimeLabel, 0, 1);
        panel.add(createTimeTxt, 1, 1);
        panel.add(modifyTimeLabel, 0, 2);
        panel.add(modifyTimeTxt, 1, 2);
        panel.add(accessTimeLabel, 0, 3);
        panel.add(accessTimeTxt, 1, 3);
        panel.add(buttonBox, 0, 4, 2, 1);
        inputDialog.getDialogPane().setContent(panel);
        inputDialog.show();
        Runnable runner = () -> {
            try {
                JSONObject resultObj = this.currentShellService.getTimeStamp(filePath);
                String status = resultObj.getString("status");
                String msg = resultObj.getString("msg");
                Platform.runLater(() -> {
                    if (status.equals("fail")) {
                        this.statusLabel.setText(msg);
                        return;
                    }
                    JSONObject timeStampObj = new JSONObject(msg);
                    String createTimeStamp = new String(Base64.getDecoder().decode(timeStampObj.getString("createTime")));
                    String accessTimeStamp = new String(Base64.getDecoder().decode(timeStampObj.getString("lastAccessTime")));
                    String modifyTimeStamp = new String(Base64.getDecoder().decode(timeStampObj.getString("lastModifiedTime")));
                    createTimeTxt.setText(createTimeStamp);
                    accessTimeTxt.setText(accessTimeStamp);
                    modifyTimeTxt.setText(modifyTimeStamp);
                });
            } catch (Exception e) {
                Platform.runLater(() -> {
                    this.statusLabel.setText("操作失败:" + e.getMessage());
                });
            }
        };
        Thread workerThread = new Thread(runner);
        this.workList.add(workerThread);
        workerThread.start();
    }

    /**
     * 创建 createMenuIcon 相关数据或状态。
     *
     * @param iconText iconText 参数
     * @return 处理后的结果数据
     */
    private Label createMenuIcon(String iconText) {
        Label iconLabel = new Label(iconText);
        iconLabel.setMinWidth(Label.USE_PREF_SIZE);
        return iconLabel;
    }

    /**
     * 填充 fillFileContentWebview 相关数据或状态。
     *
     * @param content content 参数
     */
    private void fillFileContentWebview(String content) {
        this.editor.call("setValue", new Object[]{content});
    }

    /**
     * 初始化 initFileContentWebview 相关数据或状态。
     *
     */
    private void initFileContentWebview() {
        WebEngine webEngine = this.fileContentWebview.getEngine();
        webEngine.load(getClass().getResource("/com/feishu/client/resource/codeEditor/editor_aspx.html").toExternalForm());
        webEngine.setOnAlert(event -> {
            Utils.setClipboardString((String) event.getData());
        });
        webEngine.documentProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue == null) {
                return;
            }
            this.editor = (JSObject) webEngine.executeScript("window.editor");
        });
    }

    /**
     * 获取 getSelectedRow 相关数据或状态。
     *
     * @return 处理后的结果数据
     */
    private List getSelectedRow() {
        List selectedRow = (List) this.fileListTableView.getSelectionModel().getSelectedItem();
        return selectedRow;
    }

    /**
     * 下载 downloadFile 相关数据或状态。
     *
     */
    private void downloadFile() {
        List selectedRow = getSelectedRow();
        if (selectedRow == null) {
            return;
        }
        String fileName = ((StringProperty) selectedRow.get(0)).getValue();
        long fileSize = Long.parseLong(((StringProperty) selectedRow.get(1)).getValue());
        final String fileFullPath = this.currentPathCombo.getValue().toString() + fileName;
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("请选择保存路径");
        fileChooser.setInitialFileName(fileName);
        File selectedFile = fileChooser.showSaveDialog(this.fileListGridPane.getScene().getWindow());
        if (selectedFile == null) {
            return;
        }
        String localFilePath = selectedFile.getAbsolutePath();
        this.statusLabel.setText("正在下载" + fileFullPath + "……");
        ICallBack downloadCallBack = new ICallBack() {
            /**
             * 处理 onSuccess 业务逻辑。
             *
             * @param status status 参数
             * @param message message 参数
             */
            @Override // com.feishu.client.service.callback.ICallBack
            public void onSuccess(String status, String message) {
                String str = fileFullPath;
                Platform.runLater(() -> {
                    FileManagerViewController.this.statusLabel.setText(String.format("(%s)正在下载%s……", message, str));
                });
            }

            /**
             * 处理 onFail 业务逻辑。
             *
             * @param message message 参数
             */
            @Override // com.feishu.client.service.callback.ICallBack
            public void onFail(String message) {
            }
        };
        Runnable runner = () -> {
            try {
                this.fileService.downloadFile(localFilePath, fileFullPath, fileSize, downloadCallBack);
                boolean isAsp = this.effectShellEntity.getString("type").equals("asp");
                String result = selectedFile.getName() + (isAsp ? "下载完成，文件大小:" : "下载完成，哈希校验通过，文件大小:") + selectedFile.length();
                Platform.runLater(() -> {
                    this.statusLabel.setText(result);
                });
            } catch (Exception e) {
                Platform.runLater(() -> {
                    this.statusLabel.setText("操作失败:" + e.getMessage());
                });
                e.printStackTrace();
            }
        };
        Thread workerThread = new Thread(runner);
        this.workList.add(workerThread);
        workerThread.start();
    }
}
