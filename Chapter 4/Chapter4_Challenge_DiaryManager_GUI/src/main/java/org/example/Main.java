package org.example;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.web.HTMLEditor;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class Main extends Application {

    private DiaryManager diaryManager;
    private ObservableList<DiaryEntry> entriesList;
    private ListView<DiaryEntry> entryListView;
    private TextField titleField;
    private HTMLEditor contentEditor;
    private TextField searchField;
    private DiaryEntry currentEntry;
    private Label statusLabel;

    @Override
    public void start(Stage primaryStage) {
        diaryManager = new DiaryManager();
        entriesList = FXCollections.observableArrayList();

        // --- Main Layout Container ---
        HBox mainLayout = new HBox();
        mainLayout.setStyle("-fx-background-color: #FFFFFF; -fx-font-family: 'Segoe UI', sans-serif;");

        // --- Sidebar ---
        VBox sidebar = new VBox(20);
        sidebar.setPrefWidth(250);
        sidebar.setPadding(new Insets(40, 20, 20, 20));
        // Soft pastel blue gradient
        sidebar.setStyle("-fx-background-color: linear-gradient(to bottom, #A0D8EF, #B0E0FF);");

        // Profile Section
        Label profileName = new Label("Jane Doe");
        profileName.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        Label profileEdit = new Label("Edit Profile");
        profileEdit.setStyle("-fx-font-size: 12px; -fx-text-fill: #546e7a; -fx-underline: true;");
        VBox profileBox = new VBox(5, profileName, profileEdit);

        // Navigation
        Button navToday = createStyledSidebarButton("Today");
        Button navCalendar = createStyledSidebarButton("Calendar");
        Button navSettings = createStyledSidebarButton("Settings");

        sidebar.getChildren().addAll(profileBox, new Separator(), navToday, navCalendar, navSettings);

        // --- Main Content Area ---
        BorderPane contentArea = new BorderPane();
        HBox.setHgrow(contentArea, Priority.ALWAYS);
        contentArea.setPadding(new Insets(20));
        contentArea.setStyle("-fx-background-color: #FFFFFF;");

        // Top Bar
        HBox topBar = new HBox(20);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(0, 0, 20, 0));

        searchField = new TextField();
        searchField.setPromptText("Search entries...");
        searchField.setPrefWidth(300);
        searchField.setStyle("-fx-background-radius: 20; -fx-border-radius: 20; -fx-background-color: #FAFAFA; -fx-border-color: #E0E0E0; -fx-padding: 10;");
        searchField.textProperty().addListener((obs, oldVal, newVal) -> performSearch(newVal));

        Button newEntryButton = new Button("New Entry");
        newEntryButton.setStyle("-fx-background-color: #40E0D0; -fx-text-fill: white; -fx-background-radius: 20; -fx-font-weight: bold; -fx-padding: 10 20;");
        newEntryButton.setOnAction(e -> createNewEntry());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        topBar.getChildren().addAll(searchField, spacer, newEntryButton);
        contentArea.setTop(topBar);

        // Center: Split View (Calendar Left, Timeline Right)
        SplitPane splitPane = new SplitPane();
        splitPane.setStyle("-fx-background-color: transparent; -fx-box-border: transparent;");

        // Left: Calendar Mockup
        VBox calendarContainer = new VBox(15);
        calendarContainer.setMaxWidth(320);
        calendarContainer.setPadding(new Insets(10));
        calendarContainer.setStyle("-fx-background-color: #FAFAFA; -fx-background-radius: 15;");
        
        Label calendarLabel = new Label("Calendar");
        calendarLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #37474f;");
        
        DatePicker datePicker = new DatePicker(java.time.LocalDate.now());
        datePicker.setStyle("-fx-font-size: 14px;");
        
        calendarContainer.getChildren().addAll(calendarLabel, datePicker);

        // Right: Timeline/Entries
        entryListView = new ListView<>(entriesList);
        entryListView.setStyle("-fx-background-color: transparent; -fx-control-inner-background: transparent;");
        entryListView.setCellFactory(param -> new DiaryEntryCardCell());
        entryListView.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> loadEntry(newVal));

        VBox timelineContainer = new VBox(10);
        Label timelineLabel = new Label("Daily Timeline");
        timelineLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        timelineContainer.getChildren().addAll(timelineLabel, entryListView);
        VBox.setVgrow(entryListView, Priority.ALWAYS);

        splitPane.getItems().addAll(calendarContainer, timelineContainer);
        splitPane.setDividerPositions(0.3);
        contentArea.setCenter(splitPane);

        // Initialize hidden fields for logic compatibility
        titleField = new TextField();
        contentEditor = new HTMLEditor();

        statusLabel = new Label("Ready");

        // Floating Action Button
        Button fab = new Button("+");
        fab.setStyle("-fx-background-color: #00BFA5; -fx-text-fill: white; -fx-font-size: 28px; -fx-background-radius: 100; -fx-min-width: 60; -fx-min-height: 60; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.2), 10, 0, 0, 5);");
        fab.setOnAction(e -> createNewEntry());

        // StackPane to overlay FAB
        StackPane rootStack = new StackPane();
        rootStack.getChildren().addAll(mainLayout, fab);
        StackPane.setAlignment(fab, Pos.BOTTOM_RIGHT);
        StackPane.setMargin(fab, new Insets(30));

        mainLayout.getChildren().addAll(sidebar, contentArea);

        // Scene setup
        Scene scene = new Scene(rootStack, 1000, 700);
        
        // Load CSS
        String css = getClass().getResource("/styles.css").toExternalForm();
        scene.getStylesheets().add(css);

        primaryStage.setTitle("My Diary");
        primaryStage.setScene(scene);
        primaryStage.show();

        // Initial Load
        loadMockData();
    }

    private void performSearch(String query) {
        CompletableFuture.supplyAsync(() -> {
            try {
                if (query == null || query.trim().isEmpty()) {
                    return diaryManager.getAllEntries();
                } else {
                    return diaryManager.searchEntries(query);
                }
            } catch (IOException e) {
                Platform.runLater(() -> showError("Search Error", e.getMessage()));
                return List.<DiaryEntry>of();
            }
        })
        .thenAccept(results -> Platform.runLater(() -> {
            entriesList.setAll(results);
        }));
    }

    private void loadMockData() {
        entriesList.clear();
        entriesList.add(new DiaryEntry("Morning Reflections", "Started the day with coffee on the porch feeling calm.", LocalDateTime.now().minusHours(4)));
        entriesList.add(new DiaryEntry("A Productive Afternoon", "Tackled the project and felt accomplished.", LocalDateTime.now().minusHours(1)));
        entriesList.add(new DiaryEntry("Gratitude Journal", "Grateful for: <br>1. Sun<br>2. Friends<br>3. Code", LocalDateTime.now()));
    }

    private void refreshEntries() {
        performSearch("");
    }

    private void createNewEntry() {
        currentEntry = null;
        titleField.clear();
        contentEditor.setHtmlText("");
        entryListView.getSelectionModel().clearSelection();
        statusLabel.setText("New entry created.");
        showError("Mockup Info", "In the full app, this would open the editor dialog.");
    }

    private void loadEntry(DiaryEntry entry) {
        if (entry != null) {
            currentEntry = entry;
            titleField.setText(entry.getTitle());
            contentEditor.setHtmlText(entry.getContent());
            statusLabel.setText("Loaded: " + entry.getTitle());
            showError("Mockup Info", "Loaded: " + entry.getTitle() + "\n(Editor hidden in mockup view)");
        }
    }

    private void saveCurrentEntry() {
        String title = titleField.getText();
        String content = contentEditor.getHtmlText();

        if (title.isEmpty()) {
            showError("Validation Error", "Title cannot be empty.");
            return;
        }

        if (currentEntry == null) {
            currentEntry = new DiaryEntry(title, content, LocalDateTime.now());
        } else {
            currentEntry.setTitle(title);
            currentEntry.setContent(content);
            // Optionally update timestamp on edit, or keep original creation time
        }

        CompletableFuture.runAsync(() -> {
            try {
                diaryManager.saveEntry(currentEntry);
                Platform.runLater(() -> {
                    statusLabel.setText("Saved: " + currentEntry.getTitle());
                    refreshEntries();
                });
            } catch (IOException e) {
                Platform.runLater(() -> showError("Save Error", e.getMessage()));
            }
        });
    }

    private Button createStyledSidebarButton(String text) {
        Button b = new Button(text);
        b.setStyle("-fx-background-color: transparent; -fx-text-fill: #2c3e50; -fx-font-size: 16px; -fx-alignment: CENTER_LEFT; -fx-cursor: hand;");
        b.setMaxWidth(Double.MAX_VALUE);
        return b;
    }

    private class DiaryEntryCardCell extends ListCell<DiaryEntry> {
        @Override
        protected void updateItem(DiaryEntry item, boolean empty) {
            super.updateItem(item, empty);
            if (empty || item == null) {
                setText(null);
                setGraphic(null);
                setStyle("-fx-background-color: transparent;");
            } else {
                VBox card = new VBox(5);
                card.setPadding(new Insets(15));
                card.setStyle("-fx-background-color: #FAFAFA; -fx-background-radius: 10; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 5, 0, 0, 1);");
                
                Label title = new Label(item.getTitle());
                title.setStyle("-fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: #333;");
                
                Label date = new Label(item.getTimestamp().toLocalDate().toString());
                date.setStyle("-fx-text-fill: #40E0D0; -fx-font-size: 12px;");
                
                // Simple text preview
                String previewText = item.getContent().replaceAll("<[^>]*>", ""); 
                if (previewText.length() > 60) previewText = previewText.substring(0, 60) + "...";
                Label content = new Label(previewText);
                content.setWrapText(true);
                content.setStyle("-fx-text-fill: #666;");
                
                card.getChildren().addAll(date, title, content);
                setGraphic(card);
                setStyle("-fx-background-color: transparent; -fx-padding: 5 10 5 10;");
            }
        }
    }

    private void deleteCurrentEntry() {
        DiaryEntry selected = entryListView.getSelectionModel().getSelectedItem();
        if (selected != null) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Delete " + selected.getTitle() + "?", ButtonType.YES, ButtonType.NO);
            alert.showAndWait().ifPresent(response -> {
                if (response == ButtonType.YES) {
                    CompletableFuture.runAsync(() -> {
                        try {
                            diaryManager.deleteEntry(selected);
                            Platform.runLater(() -> {
                                statusLabel.setText("Deleted: " + selected.getTitle());
                                createNewEntry();
                                refreshEntries();
                            });
                        } catch (IOException e) {
                            Platform.runLater(() -> showError("Delete Error", e.getMessage()));
                        }
                    });
                }
            });
        }
    }

    private void toggleTheme(Pane root, boolean darkMode) {
        if (darkMode) {
            root.getStyleClass().add("dark-mode");
        } else {
            root.getStyleClass().remove("dark-mode");
        }
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}