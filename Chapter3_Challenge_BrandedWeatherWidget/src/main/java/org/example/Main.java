package org.example;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;
import javafx.animation.ScaleTransition;
import javafx.util.Duration;

import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Scanner;

public class Main extends Application {

    private static final String API_KEY = "9e1dc5cd71b67bc9790decaf552bf82c";

    @Override
    public void start(Stage primaryStage) {
        // Root Layout
        BorderPane root = new BorderPane();
        root.getStyleClass().add("root-pane");

        // Top Section: City Input and Header
        VBox topContainer = new VBox(10);
        topContainer.setAlignment(Pos.CENTER);
        topContainer.setPadding(new Insets(20));
        topContainer.getStyleClass().add("top-container");

        Label cityLabel = new Label("NEW YORK"); // Default city
        cityLabel.getStyleClass().add("city-heading");

        HBox inputContainer = new HBox(10);
        inputContainer.setAlignment(Pos.CENTER);
        TextField cityInput = new TextField();
        cityInput.setPromptText("Enter city name...");
        cityInput.getStyleClass().add("city-input");

        Button refreshButton = new Button("Update Data");
        refreshButton.getStyleClass().add("refresh-button");

        // Property Binding: Disable button if text field is empty
        refreshButton.disableProperty().bind(cityInput.textProperty().isEmpty());

        inputContainer.getChildren().addAll(cityInput, refreshButton);
        topContainer.getChildren().addAll(cityLabel, inputContainer);
        root.setTop(topContainer);

        // Center Section: Current Weather & Company Theme
        VBox centerContainer = new VBox(15);
        centerContainer.setAlignment(Pos.CENTER);
        centerContainer.setPadding(new Insets(20));
        centerContainer.getStyleClass().add("center-container");

        Label tempLabel = new Label("72°F");
        tempLabel.getStyleClass().add("temp-label");

        Label conditionLabel = new Label("Partly Cloudy");
        conditionLabel.getStyleClass().add("condition-label");

        // Company Shape: Urban Pulse "Node"
        Circle pulseNode = new Circle(30);
        pulseNode.getStyleClass().add("pulse-node");
        
        // Animation: Pulsing effect
        ScaleTransition pulseAnimation = new ScaleTransition(Duration.seconds(1.5), pulseNode);
        pulseAnimation.setFromX(1.0);
        pulseAnimation.setFromY(1.0);
        pulseAnimation.setToX(1.2);
        pulseAnimation.setToY(1.2);
        pulseAnimation.setCycleCount(ScaleTransition.INDEFINITE);
        pulseAnimation.setAutoReverse(true);
        pulseAnimation.play();

        // Urban Pulse Specifics
        Label commuteLabel = new Label("Commute Impact: Low");
        commuteLabel.getStyleClass().add("info-label");
        
        Label uvLabel = new Label("UV Index: 4 (Moderate)");
        uvLabel.getStyleClass().add("info-label");

        Label transportLabel = new Label("Transit: On Time");
        transportLabel.getStyleClass().add("info-label");

        centerContainer.getChildren().addAll(pulseNode, tempLabel, conditionLabel, commuteLabel, uvLabel, transportLabel);
        root.setCenter(centerContainer);

        // Bottom Section: Forecast
        HBox forecastContainer = new HBox(20);
        forecastContainer.setAlignment(Pos.CENTER);
        forecastContainer.setPadding(new Insets(20));
        forecastContainer.getStyleClass().add("bottom-container");

        forecastContainer.getChildren().addAll(
            createForecastCard("Tomorrow", "70°F", "Sunny"),
            createForecastCard("Wed", "68°F", "Rain"),
            createForecastCard("Thu", "75°F", "Cloudy")
        );
        root.setBottom(forecastContainer);

        // Update city label on button click (Real API Call)
        refreshButton.setOnAction(e -> {
            String city = cityInput.getText().trim();
            if (!city.isEmpty()) {
                fetchWeatherData(city, cityLabel, tempLabel, conditionLabel);
            }
        });

        // Scene Setup
        Scene scene = new Scene(root, 400, 700);
        scene.getStylesheets().add(getClass().getResource("/style.css").toExternalForm());
        
        primaryStage.setTitle("Urban Pulse Labs Weather");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void fetchWeatherData(String city, Label cityLabel, Label tempLabel, Label conditionLabel) {
        // Run network operation on a background thread
        new Thread(() -> {
            try {
                String urlString = "https://api.openweathermap.org/data/2.5/weather?q=" + city + "&appid=" + API_KEY + "&units=imperial";
                URL url = new URL(urlString);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");

                if (conn.getResponseCode() == 200) {
                    Scanner scanner = new Scanner(url.openStream());
                    String response = scanner.useDelimiter("\\Z").next();
                    scanner.close();

                    ObjectMapper mapper = new ObjectMapper();
                    JsonNode root = mapper.readTree(response);

                    String temp = String.valueOf(root.path("main").path("temp").asInt()) + "°F";
                    String condition = root.path("weather").get(0).path("main").asText();
                    String cityName = root.path("name").asText();

                    // Update UI on JavaFX Application Thread
                    Platform.runLater(() -> {
                        cityLabel.setText(cityName.toUpperCase());
                        tempLabel.setText(temp);
                        conditionLabel.setText(condition);
                    });
                } else {
                    Platform.runLater(() -> cityLabel.setText("NOT FOUND"));
                }
            } catch (Exception ex) {
                ex.printStackTrace();
                Platform.runLater(() -> cityLabel.setText("ERROR"));
            }
        }).start();
    }

    private VBox createForecastCard(String day, String temp, String condition) {
        VBox card = new VBox(5);
        card.setAlignment(Pos.CENTER);
        card.getStyleClass().add("forecast-card");
        
        Label dayLabel = new Label(day);
        dayLabel.getStyleClass().add("forecast-day");
        
        Label tempLabel = new Label(temp);
        tempLabel.getStyleClass().add("forecast-temp");
        
        Label condLabel = new Label(condition);
        condLabel.getStyleClass().add("forecast-cond");
        
        card.getChildren().addAll(dayLabel, tempLabel, condLabel);
        return card;
    }

    public static void main(String[] args) {
        launch(args);
    }
}