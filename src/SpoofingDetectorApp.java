import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class SpoofingDetectorApp extends Application {
    private final DNSChecker checker = new LiveDNSChecker();
    private final TableView<DetectionLog> logTable = new TableView<>();
    private final ObservableList<DetectionLog> logData = FXCollections.observableArrayList();
    private TextField domainField;
    private TextField ipField;
    private Button checkButton;
    private ProgressIndicator progressIndicator;
    private Label statusLabel;

    public static void main(String[] args) {
        DatabaseManager.initializeDatabase();
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("DNS Integrity Checker");
        BorderPane root = new BorderPane();
        root.getStyleClass().add("root");

        // --- 1. Create all UI components first to prevent null errors ---
        VBox topPanel = createTopPanel();
        HBox bottomPanel = createBottomPanel(); // This creates the statusLabel
        setupTable();

        // --- 2. Arrange components in the layout ---
        root.setTop(topPanel);
        root.setCenter(logTable);
        root.setBottom(bottomPanel);
        
        // --- 3. Now, safely load data and update the UI ---
        try {
            logData.setAll(DatabaseManager.loadLogs());
            statusLabel.setText("Loaded " + logData.size() + " previous records from database.");
        } catch (Exception e) {
            statusLabel.setText("Error: Could not load data from the database. Is MySQL running?");
            e.printStackTrace();
        }

        // --- 4. Show the window ---
        Scene scene = new Scene(root, 850, 600);
        scene.getStylesheets().add(getClass().getResource("styles.css").toExternalForm());
        primaryStage.setScene(scene);
        primaryStage.setMinHeight(500);
        primaryStage.setMinWidth(700);
        primaryStage.show();
    }

    private VBox createTopPanel() {
        Label titleLabel = new Label("DNS Integrity Checker");
        titleLabel.getStyleClass().add("title");
        GridPane inputGrid = new GridPane();
        inputGrid.setHgap(10);
        inputGrid.setVgap(10);
        inputGrid.setAlignment(Pos.CENTER);
        domainField = new TextField();
        domainField.setPromptText("e.g., example.com");
        ipField = new TextField();
        ipField.setPromptText("e.g., 93.184.216.34");
        inputGrid.add(new Label("Domain:"), 0, 0);
        inputGrid.add(domainField, 1, 0);
        inputGrid.add(new Label("Expected IP:"), 2, 0);
        inputGrid.add(ipField, 3, 0);
        checkButton = new Button("Verify DNS");
        checkButton.setDefaultButton(true);
        checkButton.setOnAction(e -> handleCheckAction());
        progressIndicator = new ProgressIndicator();
        progressIndicator.setVisible(false);
        HBox actionBox = new HBox(15, checkButton, progressIndicator);
        actionBox.setAlignment(Pos.CENTER);
        VBox topPanel = new VBox(20, titleLabel, inputGrid, actionBox);
        topPanel.setPadding(new Insets(20));
        topPanel.setAlignment(Pos.CENTER);
        return topPanel;
    }

    private HBox createBottomPanel() {
        statusLabel = new Label("Ready.");
        statusLabel.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(statusLabel, Priority.ALWAYS);
        Button clearButton = new Button("Clear History");
        clearButton.setOnAction(e -> handleClearAction());
        HBox bottomPanel = new HBox(10, statusLabel, clearButton);
        bottomPanel.setPadding(new Insets(10));
        bottomPanel.setAlignment(Pos.CENTER_LEFT);
        return bottomPanel;
    }

    private void setupTable() {
        TableColumn<DetectionLog, String> timeCol = new TableColumn<>("Time");
        timeCol.setCellValueFactory(cellData -> cellData.getValue().timestampFormattedProperty());
        TableColumn<DetectionLog, String> domainCol = new TableColumn<>("Domain");
        domainCol.setCellValueFactory(cellData -> cellData.getValue().domainProperty());
        TableColumn<DetectionLog, String> expectedIpCol = new TableColumn<>("Expected IP");
        expectedIpCol.setCellValueFactory(cellData -> cellData.getValue().expectedIpProperty());
        TableColumn<DetectionLog, String> actualIpCol = new TableColumn<>("Actual IP");
        actualIpCol.setCellValueFactory(cellData -> cellData.getValue().actualIpProperty());
        TableColumn<DetectionLog, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(cellData -> cellData.getValue().statusProperty());
        logTable.getColumns().addAll(timeCol, domainCol, expectedIpCol, actualIpCol, statusCol);
        logTable.setItems(logData);
        logTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        logTable.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(DetectionLog item, boolean empty) {
                super.updateItem(item, empty);
                getStyleClass().removeAll("spoofed-row", "clean-row");
                if (item != null && !empty) {
                    if (item.isSpoofed()) {
                        getStyleClass().add("spoofed-row");
                    } else {
                        getStyleClass().add("clean-row");
                    }
                }
            }
        });
    }

    private void handleCheckAction() {
        String domain = domainField.getText().trim();
        String ip = ipField.getText().trim();
        if (domain.isEmpty() || ip.isEmpty()) {
            statusLabel.setText("Error: Domain and IP Address cannot be empty.");
            return;
        }
        toggleUI(true);
        statusLabel.setText("Checking " + domain + "...");
        Task<DetectionLog> checkTask = new Task<>() {
            @Override
            protected DetectionLog call() {
                return checker.check(domain, ip);
            }
        };
        checkTask.setOnSucceeded(event -> {
            DetectionLog log = checkTask.getValue();
            logData.add(0, log);
            DatabaseManager.saveLog(log);
            statusLabel.setText("Successfully checked " + domain + ".");
            domainField.clear();
            ipField.clear();
            domainField.requestFocus();
            toggleUI(false);
        });
        checkTask.setOnFailed(event -> {
            statusLabel.setText("Error: DNS lookup failed. Check console for details.");
            checkTask.getException().printStackTrace();
            toggleUI(false);
        });
        new Thread(checkTask).start();
    }

    private void handleClearAction() {
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION,
            "Are you sure you want to delete all log history? This action cannot be undone.",
            ButtonType.YES, ButtonType.NO);
        confirmation.setTitle("Confirm Deletion");
        confirmation.showAndWait().ifPresent(response -> {
            if (response == ButtonType.YES) {
                DatabaseManager.clearLogs();
                logData.clear();
                statusLabel.setText("Log history cleared.");
            }
        });
    }
    
    private void toggleUI(boolean isChecking) {
        checkButton.setDisable(isChecking);
        progressIndicator.setVisible(isChecking);
    }
}