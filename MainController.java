
package taskmanagementsystem;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

public class MainController {

    @FXML private VBox mainContainer;

    @FXML private TextField titleField;
    @FXML private ComboBox<String> statusComboBox;
    @FXML private TextField addedByField;
    @FXML private DatePicker datePicker;

    @FXML private ListView<Task> taskListView;

    @FXML private Label totalTasksLabel;
    @FXML private Label openTasksLabel;
    @FXML private Label closedTasksLabel;

    @FXML private TextArea resultArea;

    private ObservableList<Task> tasks = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        statusComboBox.getItems().addAll("open", "closed");

        loadTasksFromCSV();

        taskListView.setItems(tasks);

        updateStatistics();
    }

    private void loadTasksFromCSV() {
        try {
            List<Task> loadedTasks = CSVUtil.loadTasks("tasks.csv");
            tasks.addAll(loadedTasks);
        } catch (IOException e) {
            showAlert("File Error", "Could not load tasks from CSV file.");
        } catch (Exception e) {
            showAlert("Error", "Invalid data in CSV file.");
        }
    }

    @FXML
    private void handleAddTask() {
        String title = titleField.getText().trim();
        String status = statusComboBox.getValue();
        String addedBy = addedByField.getText().trim();
        LocalDate date = datePicker.getValue();

        if (title.isEmpty()) {
            showAlert("Validation Error", "Title must not be empty.");
            return;
        }

        if (status == null || !(status.equalsIgnoreCase("open") || status.equalsIgnoreCase("closed"))) {
            showAlert("Validation Error", "Status must be open or closed.");
            return;
        }

        if (addedBy.isEmpty()) {
            showAlert("Validation Error", "Added By must not be empty.");
            return;
        }

        if (date == null) {
            showAlert("Validation Error", "Please select a valid date.");
            return;
        }

        int newId = tasks.stream()
                .mapToInt(Task::getId)
                .max()
                .orElse(0) + 1;

        Task newTask = new Task(newId, title, status, addedBy, date);
        tasks.add(newTask);

        try {
            CSVUtil.saveTasks("tasks.csv", new ArrayList<>(tasks));
        } catch (IOException e) {
            showAlert("File Error", "Task added, but could not save it to CSV file.");
        }

        updateStatistics();
        clearFields();

        resultArea.setText("Task added successfully.");
    }

    @FXML
    public void handleShowUserTasks() {
        String user = addedByField.getText().trim();

        if (user.isEmpty()) {
            showAlert("Input Error", "Please write a user name in Added By field.");
            return;
        }

        List<Task> userTasks = tasks.stream()
                .filter(task -> task.getAddedBy().equalsIgnoreCase(user))
                .sorted(Comparator.comparingInt(Task::getId))
                .collect(Collectors.toList());

        if (userTasks.isEmpty()) {
            resultArea.setText("No tasks found for user: " + user);
            return;
        }

        StringBuilder result = new StringBuilder();
        result.append("Tasks added by ").append(user).append(" sorted by ID:\n");

        for (Task task : userTasks) {
            result.append(task.getId())
                  .append(" - ")
                  .append(task.getTitle())
                  .append("\n");
        }

        resultArea.setText(result.toString());
    }

    @FXML
    public  void handleShowEarliestTasks() {
        List<Task> earliestTasks = tasks.stream()
                .sorted(Comparator.comparing(Task::getCreationDate))
                .limit(4)
                .collect(Collectors.toList());

        StringBuilder result = new StringBuilder();
        result.append("Earliest four tasks:\n");

        for (Task task : earliestTasks) {
            result.append(task.getTitle())
                  .append(" - ")
                  .append(task.getCreationDate())
                  .append("\n");
        }

        resultArea.setText(result.toString());
    }

    @FXML
    public    void handleShowASevenLetterTasks() {
        List<Task> filteredTasks = tasks.stream()
                .filter(task -> task.getTitle().toLowerCase().startsWith("a"))
                .filter(task -> task.getTitle().length() == 7)
                .collect(Collectors.toList());

        if (filteredTasks.isEmpty()) {
            resultArea.setText("No tasks start with 'a' and have exactly seven letters.");
            return;
        }

        StringBuilder result = new StringBuilder();
        result.append("Tasks that start with 'a' and have exactly 7 letters:\n");

        for (Task task : filteredTasks) {
            result.append(task.getTitle()).append("\n");
        }

        resultArea.setText(result.toString());
    }

    @FXML
    public   void handleShowMostActiveUser() {
        if (tasks.isEmpty()) {
            resultArea.setText("No tasks available.");
            return;
        }

        Map<String, Long> userCount = tasks.stream()
                .collect(Collectors.groupingBy(Task::getAddedBy, Collectors.counting()));

        String mostActiveUser = userCount.entrySet()
                .stream()
                .max(Map.Entry.comparingByValue())
                .get()
                .getKey();

        long count = userCount.get(mostActiveUser);

        resultArea.setText("Most active user: " + mostActiveUser +
                "\nNumber of tasks: " + count);
    }

    @FXML
    public void handleCountOpenClosed() {
        long openCount = tasks.stream()
                .filter(task -> task.getStatus().equalsIgnoreCase("open"))
                .count();

        long closedCount = tasks.stream()
                .filter(task -> task.getStatus().equalsIgnoreCase("closed"))
                .count();

        resultArea.setText("Open tasks: " + openCount +
                "\nClosed tasks: " + closedCount);
    }

    @FXML
    public void handleCountTasksByUser() {
        String user = addedByField.getText().trim();

        if (user.isEmpty()) {
            showAlert("Input Error", "Please write a user name in Added By field.");
            return;
        }

        long count = tasks.stream()
                .filter(task -> task.getAddedBy().equalsIgnoreCase(user))
                .count();

        resultArea.setText("Number of tasks added by " + user + ": " + count);
    }

    @FXML
    private void handleExit() {
        Platform.exit();
    }

    @FXML
    private void handleFontSize14() {
        mainContainer.setStyle("-fx-font-size: 14px;");
    }

    @FXML
    private void handleFontSize18() {
        mainContainer.setStyle("-fx-font-size: 18px;");
    }

    @FXML
    private void handleBold() {
        mainContainer.setStyle("-fx-font-weight: bold;");
    }

    @FXML
    private void handleNormal() {
        mainContainer.setStyle("-fx-font-size: 14px; -fx-font-weight: normal;");
    }

    @FXML
    private void handleAbout() {
        showAlert("About", "Task Management System\nJavaFX desktop application for managing tasks.");
    }

    private void updateStatistics() {
        totalTasksLabel.setText("Total Tasks: " + tasks.size());

        long openCount = tasks.stream()
                .filter(task -> task.getStatus().equalsIgnoreCase("open"))
                .count();

        long closedCount = tasks.stream()
                .filter(task -> task.getStatus().equalsIgnoreCase("closed"))
                .count();

        openTasksLabel.setText("Open: " + openCount);
        closedTasksLabel.setText("Closed: " + closedCount);
    }

    private void clearFields() {
        titleField.clear();
        statusComboBox.setValue(null);
        addedByField.clear();
        datePicker.setValue(null);
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}