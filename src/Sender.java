import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;
import java.sql.*;

public class Sender extends Application {
    private Circle light;

    @Override
    public void start(Stage stage) {
        Label nameLabel = new Label("Name:");
        TextField nameField = new TextField();
        Label carLabel = new Label("Car Number:");
        TextField carField = new TextField();
        Label msgLabel = new Label("Emergency Message:");
        TextField msgField = new TextField();

        Button sendBtn = new Button("Send via LiFi");

        light = new Circle(30, Color.GRAY);

        sendBtn.setOnAction(e -> {
            String name = nameField.getText();
            String car = carField.getText();
            String msg = msgField.getText();
            if(name.isEmpty() || car.isEmpty() || msg.isEmpty()){
                showAlert("Error", "Please fill all fields!");
                return;
            }
            String fullMsg = "Name: " + name + ", Car: " + car + ", Msg: " + msg;

            simulateTransmission(fullMsg);
            saveTransmissionLog(name, fullMsg);
        });

        VBox root = new VBox(10, nameLabel, nameField, carLabel, carField, msgLabel, msgField, sendBtn, light);
        root.setStyle("-fx-padding: 20;");
        stage.setScene(new Scene(root, 400, 400));
        stage.setTitle("LiFi Sender");
        stage.show();
    }

    private void simulateTransmission(String message) {
        new Thread(() -> {
            String binary = Utils.textToBinary(message);
            try {
                for (char bit : binary.toCharArray()) {
                    if (bit == '1') {
                        Platform.runLater(() -> light.setFill(Color.YELLOW));
                    } else {
                        Platform.runLater(() -> light.setFill(Color.GRAY));
                    }
                    Thread.sleep(100); // 100ms per pulse
                }
                Platform.runLater(() -> light.setFill(Color.GRAY));
            } catch (InterruptedException ex) {
                ex.printStackTrace();
            }
        }).start();
    }

    private void saveTransmissionLog(String name, String message) {
        String sql = "INSERT INTO transmission_log(sender_name, message, status) VALUES(?,?,?)";
        try (PreparedStatement pstmt = Database.getConnection().prepareStatement(sql)) {
            pstmt.setString(1, name);
            pstmt.setString(2, message);
            pstmt.setString(3, "Sent");
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void showAlert(String title, String msg) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle(title);
            alert.setContentText(msg);
            alert.showAndWait();
        });
    }

    public static void main(String[] args) {
        launch();
    }
}
