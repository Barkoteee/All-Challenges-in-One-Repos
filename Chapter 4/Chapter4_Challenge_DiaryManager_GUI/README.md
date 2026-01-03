# Diary Manager GUI

A modern, JavaFX-based desktop application for managing personal diary entries. This application demonstrates advanced File I/O operations, GUI design with JavaFX, and asynchronous task handling.

## Features

### 1. GUI Interface
*   **Main Dashboard**: A clean layout with a navigation pane on the left and an editor on the right.
*   **Entry Editor**: Rich text editing capabilities using `HTMLEditor` allowing for formatted text.
*   **Entry Browser**: A list view displaying diary entries with titles and dates.
*   **Search Panel**: Real-time filtering of entries by title or content.
*   **Theme Support**: A toggle button to switch between Light and Dark modes.

### 2. Core Functionality
*   **Create/Edit**: Write new entries or edit existing ones with auto-generated filenames based on timestamps.
*   **Read**: Select an entry from the list to view and edit its content.
*   **Delete**: Remove unwanted entries with confirmation dialogs.
*   **Search**: Filter the entry list dynamically as you type.

### 3. Technical Highlights
*   **JavaFX**: Utilizes `BorderPane`, `VBox`, `ListView`, `HTMLEditor`, and other controls.
*   **File I/O**: Uses `java.nio.file.Files` and `Path` for robust file handling. Entries are stored as individual text files in a `diary_entries` directory.
*   **Concurrency**: File operations (save, load, delete, search) are performed asynchronously using `CompletableFuture` to keep the UI responsive.
*   **Exception Handling**: User-friendly error dialogs inform the user of any I/O issues.

## How to Run

1.  **Prerequisites**: Java 21 and Maven.
2.  **Build**: Run `mvn clean install` to build the project.
3.  **Run**: Execute the application using `mvn javafx:run`.

## Design Choices

*   **Storage**: Each diary entry is stored as a separate text file. The first line is the title, the second is the timestamp, and the rest is the HTML content. This simple format makes it easy to debug and manage files manually if needed.
*   **Asynchronous Operations**: To prevent the UI from freezing during file I/O, all disk operations are offloaded to background threads using `CompletableFuture`.
*   **Rich Text**: `HTMLEditor` was chosen to provide a "Write Mode" with formatting options without needing complex third-party libraries.

## Project Structure

*   `src/main/java/org/example/Main.java`: The entry point and main GUI controller.
*   `src/main/java/org/example/DiaryManager.java`: Handles all file I/O logic.
*   `src/main/java/org/example/DiaryEntry.java`: Data model for a diary entry.
