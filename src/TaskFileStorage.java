import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashSet;

public class TaskFileStorage {
    private final File file;

    public TaskFileStorage(String filePath) {
        this.file = new File(filePath);
    }

    public ArrayList<Task> load() throws IOException {
        ArrayList<Task> tasks = new ArrayList<>();
        // 존재하지 않는 첫 실행과 읽기 권한 등의 오류를 구분한다.
        if (Files.notExists(file.toPath())) {
            return tasks;
        }

        HashSet<Integer> ids = new HashSet<>();
        try (BufferedReader reader = new BufferedReader(
                new FileReader(file, StandardCharsets.UTF_8))) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                String[] fields = line.split("\t", -1);
                if (fields.length != 5) {
                    throw new IOException(lineNumber + "번째 줄: 탭으로 구분된 항목 5개가 필요합니다.");
                }
                try {
                    int id = Integer.parseInt(fields[0]);
                    LocalDate dueDate = LocalDate.parse(fields[3]);
                    if (!fields[4].equals("true") && !fields[4].equals("false")) {
                        throw new IllegalArgumentException("완료 여부는 true 또는 false여야 합니다.");
                    }
                    Task task = new Task(id, fields[1], fields[2], dueDate,
                            Boolean.parseBoolean(fields[4]));
                    if (!ids.add(id)) {
                        throw new IllegalArgumentException("중복된 과제 번호입니다.");
                    }
                    tasks.add(task);
                } catch (IllegalArgumentException | DateTimeParseException e) {
                    throw new IOException(lineNumber + "번째 줄: " + e.getMessage(), e);
                }
            }
        }
        return tasks;
    }

    public void save(ArrayList<Task> tasks) throws IOException {
        Path target = file.toPath().toAbsolutePath();
        if (Files.exists(target) && !Files.isRegularFile(target)) {
            throw new IOException("저장 경로가 일반 파일이 아닙니다: " + file.getPath());
        }
        Files.createDirectories(target.getParent());
        Path temporary = Files.createTempFile(target.getParent(), "tasks-", ".tmp");

        try {
            try (BufferedWriter writer = new BufferedWriter(
                    new FileWriter(temporary.toFile(), StandardCharsets.UTF_8))) {
                for (Task task : tasks) {
                    writer.write(task.getId() + "\t" + task.getSubject() + "\t"
                            + task.getTitle() + "\t" + task.getDueDate() + "\t"
                            + task.isCompleted());
                    writer.newLine();
                }
            }
            // 임시 파일에 쓰기를 마친 뒤 기존 파일을 교체한다.
            Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(temporary);
        }
    }
}
