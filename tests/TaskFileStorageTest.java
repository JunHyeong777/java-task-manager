import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;

public class TaskFileStorageTest {
    private static int checks = 0;

    public static void main(String[] args) throws IOException {
        Files.createDirectories(Path.of("out"));
        Path directory = Files.createTempDirectory(Path.of("out"), "storage-test-");
        verifyRoundTrip(directory.resolve("data/tasks.txt"));
        verifyInvalidFiles(directory.resolve("invalid.txt"));
        verifyFileErrors(directory);
        System.out.println("PASS: " + checks + " file storage checks");
        System.out.println("Test files: " + directory);
    }

    private static void verifyRoundTrip(Path path) throws IOException {
        TaskFileStorage storage = new TaskFileStorage(path.toString());
        check(storage.load().isEmpty(), "A missing file must load as an empty list.");
        check(Files.notExists(path.getParent()), "Loading must not create directories or files.");
        ArrayList<Task> tasks = new ArrayList<>();
        tasks.add(new Task(3, "JAVA", "개인 프로젝트", LocalDate.of(2026, 12, 11), true));
        tasks.add(new Task(7, "자료구조", "연습문제", LocalDate.of(2024, 2, 29), false));
        storage.save(tasks);
        ArrayList<Task> loaded = storage.load();
        check(loaded.size() == 2, "Both tasks must be restored.");
        Task first = loaded.get(0);
        check(first.getId() == 3 && first.getSubject().equals("JAVA")
                && first.getTitle().equals("개인 프로젝트") && first.isCompleted()
                && first.getDueDate().equals(LocalDate.of(2026, 12, 11)),
                "All fields and Korean text must survive saving and loading.");
        check(loaded.get(1).getId() == 7 && !loaded.get(1).isCompleted()
                && loaded.get(1).getDueDate().equals(LocalDate.of(2024, 2, 29)),
                "A second task and leap day must survive saving and loading.");
        check(Files.readString(path, StandardCharsets.UTF_8).contains("개인 프로젝트"),
                "The file must contain readable UTF-8 text.");
        tasks.remove(0);
        storage.save(tasks);
        check(storage.load().size() == 1 && storage.load().get(0).getId() == 7,
                "Saving must replace the previous contents instead of appending.");
        tasks.clear();
        storage.save(tasks);
        check(Files.size(path) == 0 && storage.load().isEmpty(),
                "Deleting every task must persist an empty list.");
        try (var files = Files.list(path.getParent())) {
            check(files.count() == 1, "Successful saves must remove temporary files.");
        }
    }

    private static void verifyInvalidFiles(Path path) throws IOException {
        String[] invalidRows = {
                "1\tJAVA\tTask\t2026-12-11",
                "not-a-number\tJAVA\tTask\t2026-12-11\tfalse",
                "0\tJAVA\tTask\t2026-12-11\tfalse",
                "1\t\tTask\t2026-12-11\tfalse",
                "1\tJAVA\t \t2026-12-11\tfalse",
                "1\tJAVA\tTask\t2026-02-30\tfalse",
                "1\tJAVA\tTask\t2026-12-11\tunknown",
                "1\tJAVA\tTask\t2026-12-11\t",
                "1\tJAVA\tTask\t2026-12-11\tfalse\textra",
                "1\tJAVA\tTask\t2026-12-11\tfalse\n1\tMath\tDuplicate\t2026-12-11\ttrue",
                "1\tJAVA\tValid\t2026-12-11\tfalse\nbroken"
        };
        TaskFileStorage storage = new TaskFileStorage(path.toString());
        for (String row : invalidRows) {
            Files.writeString(path, row, StandardCharsets.UTF_8);
            byte[] before = Files.readAllBytes(path);
            boolean rejected = false;
            try {
                storage.load();
            } catch (IOException e) {
                rejected = true;
                String lineNumber = row.contains("\n") ? "2번째 줄" : "1번째 줄";
                check(e.getMessage().contains(lineNumber), "Errors must identify the failing line.");
            }
            check(rejected, "Invalid files must be rejected.");
            check(java.util.Arrays.equals(before, Files.readAllBytes(path)),
                    "Loading an invalid file must preserve the original bytes.");
        }
    }

    private static void verifyFileErrors(Path directory) throws IOException {
        Path blockedParent = directory.resolve("blocked-parent");
        Files.writeString(blockedParent, "keep parent", StandardCharsets.UTF_8);
        TaskFileStorage blockedStorage = new TaskFileStorage(blockedParent.resolve("tasks.txt").toString());
        boolean failed = false;
        try {
            blockedStorage.save(new ArrayList<>());
        } catch (IOException e) {
            failed = true;
        }
        check(failed && Files.readString(blockedParent).equals("keep parent"),
                "A file blocking the data directory must be preserved and reported.");

        Path blockedTarget = directory.resolve("blocked-target");
        Files.createDirectory(blockedTarget);
        Path marker = blockedTarget.resolve("keep.txt");
        Files.writeString(marker, "keep target", StandardCharsets.UTF_8);
        TaskFileStorage directoryStorage = new TaskFileStorage(blockedTarget.toString());
        failed = false;
        try {
            directoryStorage.save(new ArrayList<>());
        } catch (IOException e) {
            failed = true;
        }
        check(failed && Files.readString(marker).equals("keep target"),
                "Saving must not replace a directory or its contents.");
        failed = false;
        try {
            directoryStorage.load();
        } catch (IOException e) {
            failed = true;
        }
        check(failed, "A directory cannot be loaded as a task file.");
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
        checks++;
    }
}
