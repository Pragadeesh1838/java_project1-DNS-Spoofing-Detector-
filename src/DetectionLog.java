import javafx.beans.property.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class DetectionLog {
    private final StringProperty domain;
    private final StringProperty expectedIp;
    private final StringProperty actualIp; // This will now hold one or more IPs
    private final BooleanProperty isSpoofed;
    private final ObjectProperty<LocalDateTime> timestamp;
    private final StringProperty status;
    private final StringProperty timestampFormatted;
    private final int id;

    public DetectionLog(String domain, String expectedIp, String actualIp, boolean isSpoofed) {
        this(0, domain, expectedIp, actualIp, isSpoofed, LocalDateTime.now());
    }

    public DetectionLog(int id, String domain, String expectedIp, String actualIp, boolean isSpoofed, LocalDateTime timestamp) {
        this.id = id;
        this.domain = new SimpleStringProperty(domain);
        this.expectedIp = new SimpleStringProperty(expectedIp);
        this.actualIp = new SimpleStringProperty(actualIp);
        this.isSpoofed = new SimpleBooleanProperty(isSpoofed);
        this.timestamp = new SimpleObjectProperty<>(timestamp);
        this.status = new SimpleStringProperty(isSpoofed ? "SPOOFED" : "CLEAN");
        this.timestampFormatted = new SimpleStringProperty(
            timestamp.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
        );
    }
    

    public int getId() { return id; }
    public String getDomain() { return domain.get(); }
    public String getExpectedIp() { return expectedIp.get(); }
    public String getActualIp() { return actualIp.get(); }
    public boolean isSpoofed() { return isSpoofed.get(); }
    public LocalDateTime getTimestamp() { return timestamp.get(); }

 
    public StringProperty domainProperty() { return domain; }
    public StringProperty expectedIpProperty() { return expectedIp; }
    public StringProperty actualIpProperty() { return actualIp; }
    public BooleanProperty isSpoofedProperty() { return isSpoofed; }
    public StringProperty statusProperty() { return status; }
    public StringProperty timestampFormattedProperty() { return timestampFormatted; }
}