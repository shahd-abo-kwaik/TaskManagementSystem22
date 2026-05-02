package taskmanagementsystem;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class CSVUtil {

    public static List<Task> loadTasks(String filePath) throws IOException {
        List<Task> tasks = new ArrayList<>();

        File file = new File(filePath);

        if (!file.exists()) {
            throw new IOException("CSV file not found: " + filePath);
        }

        BufferedReader reader = new BufferedReader(new FileReader(file));
        String line;

        while ((line = reader.readLine()) != null) {

            if (line.trim().isEmpty() || line.toLowerCase().startsWith("id,")) {
                continue;
            }

            String[] data = line.split(",");

            if (data.length == 5) {
                int id = Integer.parseInt(data[0].trim());
                String title = data[1].trim();
                String status = data[2].trim();
                String addedBy = data[3].trim();
                LocalDate creationDate = LocalDate.parse(data[4].trim());

                Task task = new Task(id, title, status, addedBy, creationDate);
                tasks.add(task);
            }
        }

        reader.close();
        return tasks;
    }

    public static void saveTasks(String filePath, List<Task> tasks) throws IOException {
        FileWriter writer = new FileWriter(filePath);

        writer.write("id,title,status,addedBy,creationDate\n");

        for (Task task : tasks) {
            writer.write(task.getId() + ","
                    + task.getTitle() + ","
                    + task.getStatus() + ","
                    + task.getAddedBy() + ","
                    + task.getCreationDate() + "\n");
        }

        writer.close();
    }
}