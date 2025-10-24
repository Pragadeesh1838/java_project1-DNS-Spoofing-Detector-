// package src;
// import javafx.application.Application;
// import javafx.collections.FXCollections;
// import javafx.collections.ObservableList;
// import javafx.concurrent.Task;
// import javafx.geometry.Insets;
// import javafx.geometry.Pos;
// import javafx.scene.Scene;
// import javafx.scene.control.*;
// import javafx.scene.control.cell.PropertyValueFactory;
// import javafx.scene.layout.HBox;
// import javafx.scene.layout.VBox;
// import javafx.stage.Stage;

// import java.net.InetAddress;
// import java.time.LocalDateTime;
// import java.time.format.DateTimeFormatter;

// // 1. DATA MODEL CLASS (DetectionLog)
// // This class now uses JavaFX properties for easy binding to the TableView.
// class DetectionLog {
//     private final String domain;
//     private final String expectedIp;
//     private final String actualIp;
//     private final boolean isSpoofed;
//     private final LocalDateTime timestamp;

//     public DetectionLog(String domain, String expectedIp, String actualIp, boolean isSpoofed) {
//         this.domain = domain;
//         this.expectedIp = expectedIp;
//         this.actualIp = actualIp;
//         this.isSpoofed = isSpoofed;
//         this.timestamp = LocalDateTime.now();
//     }

//     // Getters for TableView's PropertyValueFactory
//     public String getDomain() { return domain; }
//     public String getExpectedIp() { return expectedIp; }
//     public String getActualIp() { return actualIp; }
//     public boolean isSpoofed() { return isSpoofed; }
//     public String getStatus() { return isSpoofed ? "SPOOFED" : "CLEAN"; }
//     public String getTimestampFormatted() {
//         return timestamp.format(DateTimeFormatter.ofPattern("HH:mm:ss"));
//     }
// }

// // 2. ABSTRACTION and INHERITANCE: The base abstract class (DNSChecker)
// // This logic is independent of the UI framework and remains unchanged.
// abstract class DNSChecker {
//     public abstract DetectionLog check(String domain, String expectedIp);
// }

// // 3. INHERITANCE and POLYMORPHISM: Concrete implementation (LiveDNSChecker)
// // This logic also remains unchanged.
// class LiveDNSChecker extends DNSChecker {
//     @Override
//     public DetectionLog check(String domain, String expectedIp) {
//         String actualIp = "Lookup Failed";
//         boolean isSpoofed = true;

//         try {
//             InetAddress address = InetAddress.getByName(domain);
//             actualIp = address.getHostAddress();
//             isSpoofed = !actualIp.equals(expectedIp);
//         } catch (Exception e) {
//             System.err.println("Error during DNS lookup for " + domain + ": " + e.getMessage());
//         }

//         return new DetectionLog(domain, expectedIp, actualIp, isSpoofed);
//     }
// }


// // 4. GUI AND MAIN APPLICATION (SpoofingDetectorFX)
// public class SpoofingDetectorFX extends Application {

//     private final DNSChecker checker = new LiveDNSChecker();
//     private final TableView<DetectionLog> logTable = new TableView<>();
//     private final ObservableList<DetectionLog> logData = FXCollections.observableArrayList();
//     private TextField domainField;
//     private TextField ipField;
//     private Button checkButton;

//     public static void main(String[] args) {
//         launch(args);
//     }

//     @Override
//     public void start(Stage primaryStage) {
//         primaryStage.setTitle("Advanced DNS Spoofing Detector (JavaFX)");

//         // --- Input Panel Setup ---
//         Label domainLabel = new Label("Domain:");
//         domainField = new TextField();
//         domainField.setPromptText("e.g., example.com");

//         Label ipLabel = new Label("Expected IP:");
//         ipField = new TextField();
//         ipField.setPromptText("e.g., 93.184.216.34");

//         checkButton = new Button("Check for Spoofing");
//         checkButton.setOnAction(e -> handleCheckAction());
//         // Set a default action for the button on Enter key press
//         checkButton.setDefaultButton(true);

//         HBox inputPanel = new HBox(10, domainLabel, domainField, ipLabel, ipField, checkButton);
//         inputPanel.setPadding(new Insets(10));
//         inputPanel.setAlignment(Pos.CENTER);
        
//         // --- Table Setup ---
//         setupTable();
//         logTable.setItems(logData);

//         // --- Main Layout ---
//         VBox root = new VBox(10, inputPanel, logTable);
//         root.setPadding(new Insets(10));

//         Scene scene = new Scene(root, 750, 450);
//         primaryStage.setScene(scene);
//         primaryStage.show();
//     }

//     private void setupTable() {
//         // Create columns for the table
//         TableColumn<DetectionLog, String> timeCol = new TableColumn<>("Time");
//         timeCol.setCellValueFactory(new PropertyValueFactory<>("timestampFormatted"));

//         TableColumn<DetectionLog, String> domainCol = new TableColumn<>("Domain");
//         domainCol.setCellValueFactory(new PropertyValueFactory<>("domain"));

//         TableColumn<DetectionLog, String> expectedIpCol = new TableColumn<>("Expected IP");
//         expectedIpCol.setCellValueFactory(new PropertyValueFactory<>("expectedIp"));

//         TableColumn<DetectionLog, String> actualIpCol = new TableColumn<>("Actual IP");
//         actualIpCol.setCellValueFactory(new PropertyValueFactory<>("actualIp"));
        
//         TableColumn<DetectionLog, String> statusCol = new TableColumn<>("Status");
//         statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));

//         logTable.getColumns().addAll(timeCol, domainCol, expectedIpCol, actualIpCol, statusCol);
//         logTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY); // Columns fill the width

//         // --- Custom Row Styling (JavaFX equivalent of the Cell Renderer) ---
//         logTable.setRowFactory(tv -> new TableRow<>() {
//             @Override
//             protected void updateItem(DetectionLog item, boolean empty) {
//                 super.updateItem(item, empty);
//                 // Remove previous styles
//                 getStyleClass().remove("spoofed-row");
//                 setStyle("");

//                 if (item == null || empty) {
//                     // No styling for empty rows
//                 } else if (item.isSpoofed()) {
//                     // Apply a light red background for spoofed entries
//                     setStyle("-fx-background-color: #FFD2D2;");
//                 } else {
//                     // Optional: Style for clean entries
//                     setStyle("-fx-background-color: #D2FFD2;");
//                 }
//             }
//         });
//     }

//     private void handleCheckAction() {
//         String domain = domainField.getText().trim();
//         String ip = ipField.getText().trim();

//         if (domain.isEmpty() || ip.isEmpty()) {
//             showAlert("Input Error", "Please enter both Domain and Expected IP.");
//             return;
//         }

//         // --- Perform Network Operation on a Background Thread ---
//         Task<DetectionLog> checkTask = new Task<>() {
//             @Override
//             protected DetectionLog call() throws Exception {
//                 // This runs on a background thread
//                 return checker.check(domain, ip);
//             }
//         };

//         // --- Update UI after Task is complete ---
//         checkTask.setOnSucceeded(event -> {
//             // This runs on the JavaFX Application Thread
//             DetectionLog log = checkTask.getValue();
//             logData.add(0, log); // Add new result to the top of the list
            
//             domainField.clear();
//             ipField.clear();
//             checkButton.setDisable(false); // Re-enable the button
//             domainField.requestFocus();
//         });
        
//         checkTask.setOnFailed(event -> {
//             checkButton.setDisable(false); // Re-enable on failure too
//             showAlert("Error", "An unexpected error occurred during DNS lookup.");
//             checkTask.getException().printStackTrace();
//         });

//         // Disable button to prevent multiple clicks while task is running
//         checkButton.setDisable(true);
//         new Thread(checkTask).start();
//     }

//     private void showAlert(String title, String message) {
//         Alert alert = new Alert(Alert.AlertType.ERROR);
//         alert.setTitle(title);
//         alert.setHeaderText(null);
//         alert.setContentText(message);
//         alert.showAndWait();
//     }
// }