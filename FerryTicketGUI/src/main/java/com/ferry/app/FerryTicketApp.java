package com.ferry.app;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class FerryTicketApp extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {

        Parent root = FXMLLoader.load(
                getClass().getResource("/com/ferry/view/login.fxml")
        );

        Scene scene = new Scene(root, 1120, 760);

        scene.getStylesheets().add(
                getClass().getResource("/com/ferry/css/app.css")
                        .toExternalForm()
        );

        primaryStage.setTitle("FerryGo | Ferry Ticket Reservation");

        primaryStage.setMinWidth(980);
        primaryStage.setMinHeight(700);

        primaryStage.setScene(scene);

        // buka aplikasi langsung fullscreen
        primaryStage.setMaximized(true);

        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
