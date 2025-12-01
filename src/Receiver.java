import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.TextArea;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import java.sql.*;

public class Receiver extends Application {
    private TextArea receivedArea;

    @Override
    public void start(Stage stage) {
        receivedArea = new TextArea();
        receivedArea.setEditable(false);

        VBox root = new VBox(10, receivedArea);
        root.setStyle("-fx-padding: 20;");
        stage.setScene(new Scene(root, 400, 300));
        stage.setTitle("LiFi Receiver");
        stage.show();

        new Thread(this::displayReceivedMessages).start();
    }

    private void displayReceivedMessages() {
        try (Connection conn = Database.getConnection()) {
            int lastId = 0;
            while (true) {
                String sql = "SELECT * FROM transmission_log WHERE log_id > ? ORDER BY log_id ASC";
                try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                    pstmt.setInt(1, lastId);
                    ResultSet rs = pstmt.executeQuery();
                    while (rs.next()) {
                        lastId = rs.getInt("log_id");
                        String msg = rs.getString("message");
                        Platform.runLater(() -> receivedArea.appendText("New Emergency:\n" + msg + "\n\n"));
                    }
                }
                Thread.sleep(1000); // check every 1 second
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        launch();
    }
}
