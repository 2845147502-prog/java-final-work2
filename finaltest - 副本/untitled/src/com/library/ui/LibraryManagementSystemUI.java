package com.library.ui;

import com.library.model.Book;
import com.library.model.BorrowRecord;
import com.library.model.Reader;
import com.library.service.LibraryService;
import com.library.dao.BookDAO;
import com.library.dao.ReaderDAO;
import com.library.dao.BorrowRecordDAO;
import com.library.util.DBUtil;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import javafx.util.Callback;
import javafx.event.ActionEvent;
import javafx.scene.Node;

import java.sql.SQLException;
import java.util.List;

/**
 * 图书借阅管理系统 JavaFX界面（优化美化版）- 完善备注功能
 * 优化点：添加查看完整备注按钮和弹窗功能
 */
public class LibraryManagementSystemUI extends Application {
    private final LibraryService libraryService = new LibraryService();
    private final ObservableList<Book> bookData = FXCollections.observableArrayList();
    private final ObservableList<Reader> readerData = FXCollections.observableArrayList();
    private final ObservableList<BorrowRecord> recordData = FXCollections.observableArrayList();
    private final ObservableList<String> hotBookData = FXCollections.observableArrayList();
    // 背景图对象（全局共享）
    private Background backgroundWithImage;
    // 兜底背景（纯色）
    private final Background defaultBackground = new Background(
            new BackgroundFill(Color.rgb(245, 248, 250), CornerRadii.EMPTY, Insets.EMPTY)
    );

    public static void main(String[] args) {
        // 验证数据库连接
        try {
            DBUtil.getConnection().close();
            System.out.println("数据库连接成功！");
        } catch (SQLException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("初始化失败");
            alert.setContentText("数据库连接失败，请检查DBUtil配置！\n错误：" + e.getMessage());
            alert.showAndWait();
            System.exit(1);
        }
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        // 窗口标题设置
        primaryStage.setTitle("图书借阅管理系统 - 202408764120李贤超");

        // 主面板
        BorderPane mainPane = new BorderPane();

        // 预加载背景图（透明处理）
        try {
            Image bgImage = new Image(getClass().getResource("../image/tushuguanli.jpg").toExternalForm());
            BackgroundImage backgroundImage = new BackgroundImage(
                    bgImage,
                    BackgroundRepeat.NO_REPEAT,
                    BackgroundRepeat.NO_REPEAT,
                    BackgroundPosition.CENTER,
                    new BackgroundSize(BackgroundSize.AUTO, BackgroundSize.AUTO, false, false, true, true)
            );
            backgroundWithImage = new Background(backgroundImage);
        } catch (Exception e) {
            System.out.println("背景图加载失败，使用默认背景");
            backgroundWithImage = defaultBackground;
        }

        // 顶部标题栏
        Label titleLabel = new Label("202408764120 李贤超 的图书借阅管理系统");
        titleLabel.setFont(Font.font("微软雅黑", FontWeight.BOLD, 28));
        titleLabel.setTextFill(Color.rgb(25, 118, 210));
        titleLabel.setPadding(new Insets(15, 0, 15, 0));
        titleLabel.setAlignment(Pos.CENTER);

        HBox titleBox = new HBox(titleLabel);
        titleBox.setAlignment(Pos.CENTER);
        titleBox.setBackground(new Background(
                new BackgroundFill(Color.rgb(255, 255, 255, 0.8), CornerRadii.EMPTY, Insets.EMPTY)
        ));
        mainPane.setTop(titleBox);

        // 标签页容器
        TabPane tabPane = new TabPane();
        tabPane.setStyle(
                "-fx-background-color: transparent; " +
                        "-fx-tab-min-width: 120px; " +
                        "-fx-tab-max-width: 120px; " +
                        "-fx-tab-min-height: 40px; " +
                        "-fx-font-size: 14px; " +
                        "-fx-tab-header-background: #f5f5f5; " +
                        "-fx-selected-tab-fill: #2196F3;"
        );
        mainPane.setCenter(tabPane);

        // 图书管理标签页（带背景）
        Tab bookTab = new Tab("图书管理");
        bookTab.setContent(createBookManagePane());
        tabPane.getTabs().add(bookTab);

        // 借还书管理标签页（带背景）
        Tab borrowReturnTab = new Tab("借还书管理");
        borrowReturnTab.setContent(createBorrowReturnPane());
        tabPane.getTabs().add(borrowReturnTab);

        // 十大热门书籍标签页（带背景）
        Tab hotBookTab = new Tab("十大热门书籍");
        hotBookTab.setContent(createHotBookPane());
        tabPane.getTabs().add(hotBookTab);

        // 读者管理标签页（带背景）
        Tab readerTab = new Tab("读者管理");
        tabPane.getTabs().add(readerTab);
        readerTab.setContent(createReaderManagePane());

        Scene scene = new Scene(mainPane, 1200, 700);
        primaryStage.setScene(scene);
        primaryStage.setResizable(true);
        primaryStage.show();

        // 初始化列表数据
        refreshBookTable();
        refreshReaderTable();
    }

    // ---------------------- 图书管理面板（带透明背景图） ----------------------
    private VBox createBookManagePane() {
        VBox vBox = new VBox(10);
        vBox.setPadding(new Insets(10));
        // 设置带透明背景的容器
        StackPane container = new StackPane();
        container.setBackground(backgroundWithImage); // 应用背景图

        // 内容面板（半透明白色，确保内容可见）
        VBox contentPane = new VBox(10);
        contentPane.setPadding(new Insets(15));
        contentPane.setStyle(
                "-fx-background-color: rgba(255, 255, 255, 0.85); " +
                        "-fx-border-radius: 8px; " +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, 0, 2);"
        );

        // ISBN查询区域
        HBox queryBox = new HBox(10);
        queryBox.setPadding(new Insets(0, 0, 10, 0));
        TextField txtQueryIsbn = new TextField();
        txtQueryIsbn.setPromptText("输入ISBN查询书籍");
        txtQueryIsbn.setPrefWidth(200);
        txtQueryIsbn.setStyle("-fx-padding: 8px; -fx-font-size: 13px;");

        Button btnQueryBook = createStyledButton("按ISBN查询", "#2196F3", Color.WHITE);
        Button btnShowAllBook = createStyledButton("显示全部图书", "#4CAF50", Color.WHITE);

        btnQueryBook.setOnAction(e -> {
            String isbn = txtQueryIsbn.getText().trim();
            if (isbn.isEmpty()) {
                showAlert(Alert.AlertType.WARNING, "提示", "请输入ISBN！");
                return;
            }
            try {
                Book book = new BookDAO().query(isbn);
                bookData.clear();
                if (book != null) {
                    bookData.add(book);
                    showAlert(Alert.AlertType.INFORMATION, "成功", "查询到ISBN为「" + isbn + "」的书籍！");
                } else {
                    showAlert(Alert.AlertType.INFORMATION, "提示", "未查询到ISBN为「" + isbn + "」的书籍！");
                }
            } catch (SQLException ex) {
                showAlert(Alert.AlertType.ERROR, "失败", "查询书籍失败：" + ex.getMessage());
            }
        });

        btnShowAllBook.setOnAction(e -> refreshBookTable());
        queryBox.getChildren().addAll(new Label("ISBN精准查询："), txtQueryIsbn, btnQueryBook, btnShowAllBook);

        // 图书表单
        GridPane bookForm = new GridPane();
        bookForm.setHgap(10);
        bookForm.setVgap(10);
        TextField txtIsbn = new TextField();
        TextField txtBookName = new TextField();
        TextField txtAuthor = new TextField();
        TextField txtPublisher = new TextField();
        TextField txtPrice = new TextField();
        TextField txtTotalNum = new TextField();
        TextField txtAvailableNum = new TextField();
        setTextFieldStyle(txtIsbn, txtBookName, txtAuthor, txtPublisher, txtPrice, txtTotalNum, txtAvailableNum);

        bookForm.add(new Label("ISBN："), 0, 0);
        bookForm.add(txtIsbn, 1, 0);
        bookForm.add(new Label("书名："), 0, 1);
        bookForm.add(txtBookName, 1, 1);
        bookForm.add(new Label("作者："), 0, 2);
        bookForm.add(txtAuthor, 1, 2);
        bookForm.add(new Label("出版社："), 0, 3);
        bookForm.add(txtPublisher, 1, 3);
        bookForm.add(new Label("价格："), 0, 4);
        bookForm.add(txtPrice, 1, 4);
        bookForm.add(new Label("总数量："), 0, 5);
        bookForm.add(txtTotalNum, 1, 5);
        bookForm.add(new Label("可借数量："), 0, 6);
        bookForm.add(txtAvailableNum, 1, 6);

        Button btnAddBook = createStyledButton("新增图书", "#4CAF50", Color.WHITE);
        Button btnUpdateBook = createStyledButton("修改图书", "#FF9800", Color.WHITE);
        Button btnDeleteBook = createStyledButton("删除图书", "#F44336", Color.WHITE);
        Button btnRefreshBook = createStyledButton("刷新列表", "#9C27B0", Color.WHITE);

        btnAddBook.setOnAction(e -> addBook(txtIsbn, txtBookName, txtAuthor, txtPublisher, txtPrice, txtTotalNum, txtAvailableNum));
        btnUpdateBook.setOnAction(e -> updateBook(txtIsbn, txtBookName, txtAuthor, txtPublisher, txtPrice, txtTotalNum, txtAvailableNum));
        btnDeleteBook.setOnAction(e -> deleteBook(txtIsbn));
        btnRefreshBook.setOnAction(e -> refreshBookTable());

        bookForm.add(btnAddBook, 0, 7);
        bookForm.add(btnUpdateBook, 1, 7);
        bookForm.add(btnDeleteBook, 2, 7);
        bookForm.add(btnRefreshBook, 3, 7);

        // 图书表格
        TableView<Book> bookTable = new TableView<>();
        bookTable.setPrefHeight(300);
        bookTable.setStyle(
                "-fx-background-color: rgba(255, 255, 255, 0.9); " +
                        "-fx-table-cell-border-color: #e0e0e0; " +
                        "-fx-table-header-background-color: #2196F3; " +
                        "-fx-table-header-text-fill: white; " +
                        "-fx-font-size: 13px;"
        );
        TableColumn<Book, String> colIsbn = new TableColumn<>("ISBN");
        colIsbn.setCellValueFactory(new PropertyValueFactory<>("isbn"));
        colIsbn.setPrefWidth(120);
        TableColumn<Book, String> colBookName = new TableColumn<>("书名");
        colBookName.setCellValueFactory(new PropertyValueFactory<>("bookName"));
        colBookName.setPrefWidth(150);
        TableColumn<Book, String> colAuthor = new TableColumn<>("作者");
        colAuthor.setCellValueFactory(new PropertyValueFactory<>("author"));
        colAuthor.setPrefWidth(100);
        TableColumn<Book, String> colPublisher = new TableColumn<>("出版社");
        colPublisher.setCellValueFactory(new PropertyValueFactory<>("publisher"));
        colPublisher.setPrefWidth(120);
        TableColumn<Book, Double> colPrice = new TableColumn<>("价格");
        colPrice.setCellValueFactory(new PropertyValueFactory<>("price"));
        colPrice.setPrefWidth(80);
        TableColumn<Book, Integer> colTotalNum = new TableColumn<>("总数量");
        colTotalNum.setCellValueFactory(new PropertyValueFactory<>("totalNum"));
        colTotalNum.setPrefWidth(80);
        TableColumn<Book, Integer> colAvailableNum = new TableColumn<>("可借数量");
        colAvailableNum.setCellValueFactory(new PropertyValueFactory<>("availableNum"));
        colAvailableNum.setPrefWidth(80);
        TableColumn<Book, Boolean> colBorrowable = new TableColumn<>("是否可借");
        colBorrowable.setCellValueFactory(new PropertyValueFactory<>("borrowable"));
        colBorrowable.setPrefWidth(80);

        bookTable.getColumns().addAll(colIsbn, colBookName, colAuthor, colPublisher, colPrice, colTotalNum, colAvailableNum, colBorrowable);
        bookTable.setItems(bookData);

        // 表格选中事件
        bookTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                txtIsbn.setText(newVal.getIsbn());
                txtBookName.setText(newVal.getBookName());
                txtAuthor.setText(newVal.getAuthor());
                txtPublisher.setText(newVal.getPublisher());
                txtPrice.setText(String.valueOf(newVal.getPrice()));
                txtTotalNum.setText(String.valueOf(newVal.getTotalNum()));
                txtAvailableNum.setText(String.valueOf(newVal.getAvailableNum()));
            }
        });

        contentPane.getChildren().addAll(queryBox, bookForm, bookTable);
        container.getChildren().add(contentPane);
        vBox.getChildren().add(container);
        return vBox;
    }

    // ---------------------- 借还书管理面板（带透明背景图） ----------------------
    private VBox createBorrowReturnPane() {
        VBox vBox = new VBox(10);
        vBox.setPadding(new Insets(10));

        // 带背景的容器
        StackPane container = new StackPane();
        container.setBackground(backgroundWithImage);

        // 内容面板（半透明）
        VBox contentPane = new VBox(10);
        contentPane.setPadding(new Insets(15));
        contentPane.setStyle(
                "-fx-background-color: rgba(255, 255, 255, 0.85); " +
                        "-fx-border-radius: 8px; " +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, 0, 2);"
        );

        // 借书区域
        GridPane borrowPane = new GridPane();
        borrowPane.setHgap(10);
        borrowPane.setVgap(10);
        TextField txtBorrowReaderId = new TextField();
        TextField txtBorrowBookIsbn = new TextField();
        setTextFieldStyle(txtBorrowReaderId, txtBorrowBookIsbn);
        Label lblBorrowResult = new Label("借书结果：");
        lblBorrowResult.setTextFill(Color.rgb(25, 118, 210));
        borrowPane.add(new Label("读者ID："), 0, 0);
        borrowPane.add(txtBorrowReaderId, 1, 0);
        borrowPane.add(new Label("图书ISBN："), 0, 1);
        borrowPane.add(txtBorrowBookIsbn, 1, 1);

        Button btnBorrow = createStyledButton("借书", "#4CAF50", Color.WHITE);
        btnBorrow.setOnAction(e -> {
            String result = libraryService.borrowBook(txtBorrowReaderId.getText(), txtBorrowBookIsbn.getText());
            lblBorrowResult.setText("借书结果：" + result);
            refreshBookTable();
            refreshRecordTable();
        });
        borrowPane.add(btnBorrow, 0, 2);
        borrowPane.add(lblBorrowResult, 1, 2);

        // 还书区域
        GridPane returnPane = new GridPane();
        returnPane.setHgap(10);
        returnPane.setVgap(10);
        TextField txtReturnRecordId = new TextField();
        txtReturnRecordId.setEditable(false);
        txtReturnRecordId.setFocusTraversable(true);
        txtReturnRecordId.setStyle("-fx-background-color: #f0f0f0; -fx-padding: 8px; -fx-font-size: 13px;");
        TextField txtReturnRemark = new TextField();
        setTextFieldStyle(txtReturnRemark);
        Label lblReturnResult = new Label("还书结果：");
        lblReturnResult.setTextFill(Color.rgb(25, 118, 210));
        returnPane.add(new Label("借阅记录ID："), 0, 0);
        returnPane.add(txtReturnRecordId, 1, 0);
        returnPane.add(new Label("还书备注："), 0, 1);
        returnPane.add(txtReturnRemark, 1, 1);

        Button btnReturn = createStyledButton("还书", "#FF9800", Color.WHITE);
        btnReturn.setOnAction(e -> {
            String result = libraryService.returnBook(txtReturnRecordId.getText(), txtReturnRemark.getText());
            lblReturnResult.setText("还书结果：" + result);
            refreshBookTable();
            refreshRecordTable();
        });
        returnPane.add(btnReturn, 0, 2);
        returnPane.add(lblReturnResult, 1, 2);

        // 借阅记录表格
        TableView<BorrowRecord> recordTable = new TableView<>();
        recordTable.setPrefHeight(300);
        recordTable.setStyle(
                "-fx-background-color: rgba(255, 255, 255, 0.9); " +
                        "-fx-table-cell-border-color: #e0e0e0; " +
                        "-fx-table-header-background-color: #2196F3; " +
                        "-fx-table-header-text-fill: white; " +
                        "-fx-font-size: 13px;"
        );

        // 记录ID列
        TableColumn<BorrowRecord, String> colRecordId = new TableColumn<>("记录ID");
        colRecordId.setCellValueFactory(new PropertyValueFactory<>("recordId"));
        colRecordId.setPrefWidth(100);

        // 读者ID列
        TableColumn<BorrowRecord, String> colReaderId = new TableColumn<>("读者ID");
        colReaderId.setCellValueFactory(cellData ->
                cellData.getValue().getReader() != null ?
                        javafx.beans.binding.Bindings.createStringBinding(() -> cellData.getValue().getReader().getReaderId()) :
                        javafx.beans.binding.Bindings.createStringBinding(() -> "")
        );
        colReaderId.setPrefWidth(80);

        // 图书ISBN列
        TableColumn<BorrowRecord, String> colBookIsbn = new TableColumn<>("图书ISBN");
        colBookIsbn.setCellValueFactory(cellData ->
                cellData.getValue().getBook() != null ?
                        javafx.beans.binding.Bindings.createStringBinding(() -> cellData.getValue().getBook().getIsbn()) :
                        javafx.beans.binding.Bindings.createStringBinding(() -> "")
        );
        colBookIsbn.setPrefWidth(120);

        // 借出日期列
        TableColumn<BorrowRecord, String> colLendDate = new TableColumn<>("借出日期");
        colLendDate.setCellValueFactory(new PropertyValueFactory<>("lendDate"));
        colLendDate.setPrefWidth(100);

        // 状态列
        TableColumn<BorrowRecord, String> colStatus = new TableColumn<>("状态");
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colStatus.setPrefWidth(80);

        // 备注列 - 限制显示长度
        TableColumn<BorrowRecord, String> colRemark = new TableColumn<>("备注");
        colRemark.setCellValueFactory(new PropertyValueFactory<>("remark"));
        colRemark.setPrefWidth(150);

        // 设置备注列的自定义单元格工厂，显示截断的备注
        colRemark.setCellFactory(new Callback<TableColumn<BorrowRecord, String>, TableCell<BorrowRecord, String>>() {
            @Override
            public TableCell<BorrowRecord, String> call(TableColumn<BorrowRecord, String> param) {
                return new TableCell<BorrowRecord, String>() {
                    @Override
                    protected void updateItem(String item, boolean empty) {
                        super.updateItem(item, empty);
                        if (empty || item == null) {
                            setText(null);
                            setGraphic(null);
                        } else {
                            // 如果备注过长，显示前30个字符并加上"..."
                            if (item.length() > 30) {
                                setText(item.substring(0, 30) + "...");
                            } else {
                                setText(item);
                            }
                        }
                    }
                };
            }
        });

        // 操作列 - 查看完整备注按钮
        TableColumn<BorrowRecord, Void> colAction = new TableColumn<>("操作");
        colAction.setPrefWidth(100);
        colAction.setCellFactory(new Callback<TableColumn<BorrowRecord, Void>, TableCell<BorrowRecord, Void>>() {
            @Override
            public TableCell<BorrowRecord, Void> call(TableColumn<BorrowRecord, Void> param) {
                return new TableCell<BorrowRecord, Void>() {
                    private final Button viewRemarkBtn = new Button("查看备注");

                    {
                        viewRemarkBtn.setStyle(
                                "-fx-background-color: #4CAF50; " +
                                        "-fx-text-fill: white; " +
                                        "-fx-padding: 4px 8px; " +
                                        "-fx-font-size: 12px; " +
                                        "-fx-border-radius: 4px; " +
                                        "-fx-background-radius: 4px;"
                        );

                        // 鼠标悬停效果
                        viewRemarkBtn.setOnMouseEntered(e ->
                                viewRemarkBtn.setStyle("-fx-background-color: #45a049; -fx-text-fill: white; -fx-padding: 4px 8px; -fx-font-size: 12px; -fx-border-radius: 4px; -fx-background-radius: 4px;")
                        );
                        viewRemarkBtn.setOnMouseExited(e ->
                                viewRemarkBtn.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-padding: 4px 8px; -fx-font-size: 12px; -fx-border-radius: 4px; -fx-background-radius: 4px;")
                        );

                        viewRemarkBtn.setOnAction((ActionEvent event) -> {
                            BorrowRecord record = getTableView().getItems().get(getIndex());
                            showRemarkDialog(record.getRemark());
                        });
                    }

                    @Override
                    protected void updateItem(Void item, boolean empty) {
                        super.updateItem(item, empty);
                        if (empty) {
                            setGraphic(null);
                        } else {
                            setGraphic(viewRemarkBtn);
                        }
                    }
                };
            }
        });

        recordTable.getColumns().addAll(colRecordId, colReaderId, colBookIsbn, colLendDate, colStatus, colRemark, colAction);
        recordTable.setItems(recordData);

        // 表格选中事件
        recordTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                txtReturnRecordId.setText(newVal.getRecordId());
            }
        });

        Button btnRefreshRecord = createStyledButton("刷新借阅记录", "#9C27B0", Color.WHITE);
        btnRefreshRecord.setOnAction(e -> refreshRecordTable());

        contentPane.getChildren().addAll(
                new Label("=== 借书操作 ==="), borrowPane,
                new Label("=== 还书操作 ==="), returnPane,
                btnRefreshRecord, recordTable
        );
        container.getChildren().add(contentPane);
        vBox.getChildren().add(container);
        return vBox;
    }

    // ---------------------- 热门书籍面板（带透明背景图） ----------------------
    private VBox createHotBookPane() {
        VBox vBox = new VBox(10);
        vBox.setPadding(new Insets(10));

        // 带背景的容器
        StackPane container = new StackPane();
        container.setBackground(backgroundWithImage);

        // 内容面板（半透明）
        VBox contentPane = new VBox(10);
        contentPane.setPadding(new Insets(15));
        contentPane.setStyle(
                "-fx-background-color: rgba(255, 255, 255, 0.85); " +
                        "-fx-border-radius: 8px; " +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, 0, 2);"
        );

        ListView<String> hotBookList = new ListView<>();
        hotBookList.setItems(hotBookData);
        hotBookList.setPrefHeight(400);
        hotBookList.setStyle(
                "-fx-background-color: rgba(255, 255, 255, 0.9); " +
                        "-fx-border-color: #e0e0e0; " +
                        "-fx-font-size: 14px; " +
                        "-fx-text-fill: #333;"
        );

        Button btnRefreshHotBook = createStyledButton("刷新十大热门书籍", "#2196F3", Color.WHITE);
        btnRefreshHotBook.setOnAction(e -> {
            List<Object[]> hotBooks = libraryService.getHotBooksTop10();
            hotBookData.clear();
            if (hotBooks != null && !hotBooks.isEmpty()) {
                hotBookData.add("排名\tISBN\t\t书名\t\t借阅次数");
                hotBookData.add("----------------------------------------");
                int rank = 1;
                for (Object[] book : hotBooks) {
                    hotBookData.add(rank + "\t" + book[0] + "\t" + book[1] + "\t" + book[2]);
                    rank++;
                }
            } else {
                hotBookData.add("暂无热门书籍数据！");
            }
        });

        contentPane.getChildren().addAll(btnRefreshHotBook, hotBookList);
        container.getChildren().add(contentPane);
        vBox.getChildren().add(container);
        return vBox;
    }

    // ---------------------- 读者管理面板（带透明背景图） ----------------------
    private VBox createReaderManagePane() {
        VBox vBox = new VBox(10);
        vBox.setPadding(new Insets(10));

        // 带背景的容器
        StackPane container = new StackPane();
        container.setBackground(backgroundWithImage);

        // 内容面板（半透明）
        VBox contentPane = new VBox(10);
        contentPane.setPadding(new Insets(15));
        contentPane.setStyle(
                "-fx-background-color: rgba(255, 255, 255, 0.85); " +
                        "-fx-border-radius: 8px; " +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, 0, 2);"
        );

        GridPane readerForm = new GridPane();
        readerForm.setHgap(10);
        readerForm.setVgap(10);
        TextField txtReaderId = new TextField();
        TextField txtReaderName = new TextField();
        setTextFieldStyle(txtReaderId, txtReaderName);
        ComboBox<String> cbReaderType = new ComboBox<>();
        cbReaderType.getItems().addAll("本科生", "研究生", "教师");
        cbReaderType.setStyle("-fx-padding: 8px; -fx-font-size: 13px;");

        readerForm.add(new Label("读者ID："), 0, 0);
        readerForm.add(txtReaderId, 1, 0);
        readerForm.add(new Label("姓名："), 0, 1);
        readerForm.add(txtReaderName, 1, 1);
        readerForm.add(new Label("读者类型："), 0, 2);
        readerForm.add(cbReaderType, 1, 2);

        Button btnAddReader = createStyledButton("新增读者", "#4CAF50", Color.WHITE);
        Button btnDeleteReader = createStyledButton("删除读者", "#F44336", Color.WHITE);
        Button btnRefreshReader = createStyledButton("刷新列表", "#9C27B0", Color.WHITE);

        btnAddReader.setOnAction(e -> addReader(txtReaderId, txtReaderName, cbReaderType));
        btnDeleteReader.setOnAction(e -> deleteReader(txtReaderId));
        btnRefreshReader.setOnAction(e -> refreshReaderTable());

        readerForm.add(btnAddReader, 0, 3);
        readerForm.add(btnDeleteReader, 1, 3);
        readerForm.add(btnRefreshReader, 2, 3);

        TableView<Reader> readerTable = new TableView<>();
        readerTable.setPrefHeight(300);
        readerTable.setStyle(
                "-fx-background-color: rgba(255, 255, 255, 0.9); " +
                        "-fx-table-cell-border-color: #e0e0e0; " +
                        "-fx-table-header-background-color: #2196F3; " +
                        "-fx-table-header-text-fill: white; " +
                        "-fx-font-size: 13px;"
        );
        TableColumn<Reader, String> colRId = new TableColumn<>("读者ID");
        colRId.setCellValueFactory(new PropertyValueFactory<>("readerId"));
        colRId.setPrefWidth(100);
        TableColumn<Reader, String> colRName = new TableColumn<>("姓名");
        colRName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colRName.setPrefWidth(100);
        TableColumn<Reader, Integer> colBorrowedNum = new TableColumn<>("已借数量");
        colBorrowedNum.setCellValueFactory(new PropertyValueFactory<>("borrowedNum"));
        colBorrowedNum.setPrefWidth(100);
        TableColumn<Reader, Integer> colMaxBorrow = new TableColumn<>("最大可借数");
        colMaxBorrow.setCellValueFactory(new PropertyValueFactory<>("maxBorrowNum"));
        colMaxBorrow.setPrefWidth(100);

        readerTable.getColumns().addAll(colRId, colRName, colBorrowedNum, colMaxBorrow);
        readerTable.setItems(readerData);

        // 表格选中事件
        readerTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                txtReaderId.setText(newVal.getReaderId());
                txtReaderName.setText(newVal.getName());
                if (newVal instanceof com.library.model.UndergraduateReader) {
                    cbReaderType.setValue("本科生");
                } else if (newVal instanceof com.library.model.GraduateReader) {
                    cbReaderType.setValue("研究生");
                } else if (newVal instanceof com.library.model.TeacherReader) {
                    cbReaderType.setValue("教师");
                }
            }
        });

        contentPane.getChildren().addAll(readerForm, readerTable);
        container.getChildren().add(contentPane);
        vBox.getChildren().add(container);
        return vBox;
    }

    // ---------------------- 新增加的方法：显示备注弹窗 ----------------------
    /**
     * 显示备注详情弹窗
     * @param remark 备注内容
     */
    private void showRemarkDialog(String remark) {
        Stage dialog = new Stage();
        dialog.setTitle("备注详情");

        VBox vbox = new VBox(20);
        vbox.setPadding(new Insets(20));
        vbox.setStyle("-fx-background-color: #f9f9f9;");

        Label titleLabel = new Label("借阅记录备注详情");
        titleLabel.setFont(Font.font("微软雅黑", FontWeight.BOLD, 16));
        titleLabel.setTextFill(Color.rgb(25, 118, 210));

        // 备注显示区域
        TextArea remarkArea = new TextArea();
        remarkArea.setWrapText(true);
        remarkArea.setEditable(false);
        remarkArea.setPrefHeight(200);
        remarkArea.setPrefWidth(400);
        remarkArea.setStyle(
                "-fx-font-size: 14px; " +
                        "-fx-background-color: white; " +
                        "-fx-border-color: #e0e0e0; " +
                        "-fx-border-radius: 5px;"
        );

        if (remark == null || remark.trim().isEmpty()) {
            remarkArea.setText("（无备注）");
            remarkArea.setStyle(remarkArea.getStyle() + " -fx-text-fill: #888888;");
        } else {
            remarkArea.setText(remark);
        }

        // 统计信息
        HBox statsBox = new HBox(10);
        statsBox.setAlignment(Pos.CENTER_LEFT);
        Label statsLabel = new Label();
        if (remark != null && !remark.trim().isEmpty()) {
            int charCount = remark.length();
            int wordCount = remark.trim().isEmpty() ? 0 : remark.trim().split("\\s+").length;
            statsLabel.setText(String.format("字符数: %d  词数: %d", charCount, wordCount));
            statsLabel.setTextFill(Color.rgb(96, 125, 139));
            statsLabel.setFont(Font.font("微软雅黑", FontWeight.NORMAL, 12));
            statsBox.getChildren().add(statsLabel);
        }

        // 按钮区域
        HBox buttonBox = new HBox(10);
        buttonBox.setAlignment(Pos.CENTER_RIGHT);

        Button closeButton = new Button("关闭");
        closeButton.setStyle(
                "-fx-background-color: #607D8B; " +
                        "-fx-text-fill: white; " +
                        "-fx-padding: 8px 16px; " +
                        "-fx-font-size: 13px; " +
                        "-fx-border-radius: 4px; " +
                        "-fx-background-radius: 4px;"
        );
        closeButton.setOnAction(e -> dialog.close());

        // 复制按钮
        if (remark != null && !remark.trim().isEmpty()) {
            Button copyButton = new Button("复制备注");
            copyButton.setStyle(
                    "-fx-background-color: #4CAF50; " +
                            "-fx-text-fill: white; " +
                            "-fx-padding: 8px 16px; " +
                            "-fx-font-size: 13px; " +
                            "-fx-border-radius: 4px; " +
                            "-fx-background-radius: 4px;"
            );
            copyButton.setOnAction(e -> {
                javafx.scene.input.Clipboard clipboard = javafx.scene.input.Clipboard.getSystemClipboard();
                javafx.scene.input.ClipboardContent content = new javafx.scene.input.ClipboardContent();
                content.putString(remark);
                clipboard.setContent(content);
                showAlert(Alert.AlertType.INFORMATION, "成功", "备注已复制到剪贴板！");
            });
            buttonBox.getChildren().addAll(copyButton, closeButton);
        } else {
            buttonBox.getChildren().add(closeButton);
        }

        vbox.getChildren().addAll(titleLabel, remarkArea, statsBox, buttonBox);

        Scene scene = new Scene(vbox);
        dialog.setScene(scene);
        dialog.setResizable(false);
        dialog.showAndWait();
    }

    // ---------------------- 工具方法 ----------------------
    /**
     * 创建带样式的按钮
     */
    private Button createStyledButton(String text, String bgColor, Color textColor) {
        Button button = new Button(text);
        button.setStyle(
                "-fx-background-color: " + bgColor + "; " +
                        "-fx-text-fill: " + toRGBCode(textColor) + "; " +
                        "-fx-padding: 8px 16px; " +
                        "-fx-font-size: 13px; " +
                        "-fx-font-weight: bold; " +
                        "-fx-border-radius: 4px; " +
                        "-fx-background-radius: 4px;"
        );
        // 鼠标悬浮效果
        button.setOnMouseEntered(e -> button.setStyle(
                "-fx-background-color: " + lightenColor(bgColor) + "; " +
                        "-fx-text-fill: " + toRGBCode(textColor) + "; " +
                        "-fx-padding: 8px 16px; " +
                        "-fx-font-size: 13px; " +
                        "-fx-font-weight: bold; " +
                        "-fx-border-radius: 4px; " +
                        "-fx-background-radius: 4px;"
        ));
        button.setOnMouseExited(e -> button.setStyle(
                "-fx-background-color: " + bgColor + "; " +
                        "-fx-text-fill: " + toRGBCode(textColor) + "; " +
                        "-fx-padding: 8px 16px; " +
                        "-fx-font-size: 13px; " +
                        "-fx-font-weight: bold; " +
                        "-fx-border-radius: 4px; " +
                        "-fx-background-radius: 4px;"
        ));
        return button;
    }

    /**
     * 统一设置输入框样式
     */
    private void setTextFieldStyle(TextField... fields) {
        for (TextField field : fields) {
            field.setStyle("-fx-padding: 8px; -fx-font-size: 13px; -fx-border-color: #e0e0e0; -fx-border-radius: 4px;");
        }
    }

    /**
     * Color转RGB字符串
     */
    private String toRGBCode(Color color) {
        return String.format("#%02X%02X%02X",
                (int) (color.getRed() * 255),
                (int) (color.getGreen() * 255),
                (int) (color.getBlue() * 255));
    }

    /**
     * 提亮颜色（按钮悬浮效果）
     */
    private String lightenColor(String hexColor) {
        int r = Integer.parseInt(hexColor.substring(1, 3), 16);
        int g = Integer.parseInt(hexColor.substring(3, 5), 16);
        int b = Integer.parseInt(hexColor.substring(5, 7), 16);

        r = Math.min(r + 20, 255);
        g = Math.min(g + 20, 255);
        b = Math.min(b + 20, 255);

        return String.format("#%02X%02X%02X", r, g, b);
    }

    // ---------------------- 业务方法 ----------------------
    private void addBook(TextField... fields) {
        try {
            Book book = new Book(
                    fields[0].getText(), fields[1].getText(), fields[2].getText(),
                    fields[3].getText(), Double.parseDouble(fields[4].getText()),
                    Integer.parseInt(fields[5].getText()), Integer.parseInt(fields[6].getText())
            );
            new BookDAO().add(book);
            showAlert(Alert.AlertType.INFORMATION, "成功", "新增图书成功！");
            refreshBookTable();
            clearFields(fields);
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "失败", "新增图书失败：" + e.getMessage());
        }
    }

    private void updateBook(TextField... fields) {
        try {
            Book book = new Book(
                    fields[0].getText(), fields[1].getText(), fields[2].getText(),
                    fields[3].getText(), Double.parseDouble(fields[4].getText()),
                    Integer.parseInt(fields[5].getText()), Integer.parseInt(fields[6].getText())
            );
            new BookDAO().update(book);
            showAlert(Alert.AlertType.INFORMATION, "成功", "修改图书成功！");
            refreshBookTable();
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "失败", "修改图书失败：" + e.getMessage());
        }
    }

    private void deleteBook(TextField txtIsbn) {
        try {
            new BookDAO().delete(txtIsbn.getText());
            showAlert(Alert.AlertType.INFORMATION, "成功", "删除图书成功！");
            refreshBookTable();
            txtIsbn.clear();
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "失败", "删除图书失败：" + e.getMessage());
        }
    }

    private void addReader(TextField txtId, TextField txtName, ComboBox<String> cbType) {
        try {
            Reader reader;
            String type = cbType.getValue();
            if (type == null) {
                showAlert(Alert.AlertType.ERROR, "失败", "请选择读者类型！");
                return;
            }
            switch (type) {
                case "本科生":
                    reader = new com.library.model.UndergraduateReader(txtId.getText(), txtName.getText());
                    break;
                case "研究生":
                    reader = new com.library.model.GraduateReader(txtId.getText(), txtName.getText());
                    break;
                case "教师":
                    reader = new com.library.model.TeacherReader(txtId.getText(), txtName.getText());
                    break;
                default:
                    showAlert(Alert.AlertType.ERROR, "失败", "无效的读者类型！");
                    return;
            }
            new ReaderDAO().add(reader);
            showAlert(Alert.AlertType.INFORMATION, "成功", "新增读者成功！");
            refreshReaderTable();
            clearFields(txtId, txtName);
            cbType.setValue(null);
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "失败", "新增读者失败：" + e.getMessage());
        }
    }

    private void deleteReader(TextField txtId) {
        try {
            new ReaderDAO().delete(txtId.getText());
            showAlert(Alert.AlertType.INFORMATION, "成功", "删除读者成功！");
            refreshReaderTable();
            txtId.clear();
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "失败", "删除读者失败：" + e.getMessage());
        }
    }

    private void refreshBookTable() {
        try {
            bookData.clear();
            bookData.addAll(new BookDAO().queryAll());
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "失败", "刷新图书列表失败：" + e.getMessage());
        }
    }

    private void refreshReaderTable() {
        try {
            readerData.clear();
            readerData.addAll(new ReaderDAO().queryAll());
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "失败", "刷新读者列表失败：" + e.getMessage());
        }
    }

    private void refreshRecordTable() {
        try {
            recordData.clear();
            recordData.addAll(new BorrowRecordDAO().queryAll());
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "失败", "刷新借阅记录失败：" + e.getMessage());
        }
    }

    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setContentText(content);
        alert.showAndWait();
    }

    private void clearFields(TextField... fields) {
        for (TextField field : fields) {
            field.clear();
        }
    }
}