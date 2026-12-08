import java.time.LocalDate;
import java.util.ArrayList;

public class TaskManagerTest {
    private static final LocalDate DUE_DATE = LocalDate.of(2026, 12, 11);
    private static int checks = 0;

    public static void main(String[] args) {
        verifyTaskLifecycle();
        verifyValidationDoesNotChangeData();
        verifyListCopy();
        verifyRestoredTasks();
        System.out.println("PASS: " + checks + " checks");
    }

    private static void verifyTaskLifecycle() {
        TaskManager manager = new TaskManager();
        check(manager.getTasks().isEmpty(), "A new manager must be empty.");
        Task first = manager.addTask(" JAVA ", " Project ", DUE_DATE);
        Task second = manager.addTask("Data structures", "Homework", DUE_DATE);
        check(first.getId() == 1 && second.getId() == 2, "IDs must be assigned in order.");
        check(first.getSubject().equals("JAVA") && first.getTitle().equals("Project"),
                "Surrounding whitespace must be removed.");
        check(!first.isCompleted(), "New tasks must be incomplete.");
        check(manager.getTasks().size() == 2, "Both tasks must be listed.");
        check(manager.updateTask(1, "JAVA", "Final project", DUE_DATE.minusDays(1), true),
                "An existing task must be editable.");
        check(first.getTitle().equals("Final project") && first.isCompleted()
                && first.getDueDate().equals(DUE_DATE.minusDays(1)), "Changes must be reflected.");
        check(manager.deleteTask(1), "An existing task must be removable.");
        check(manager.findTaskById(1) == null, "A deleted task must not be found.");
        check(manager.findTaskById(2) == second, "Other task IDs must remain unchanged.");
        check(manager.deleteTask(2), "The task with the largest ID must be removable.");
        check(manager.addTask("JAVA", "Another task", DUE_DATE).getId() == 3,
                "Deleted IDs must not be reused during this run.");
        check(!manager.deleteTask(999), "Deleting an unknown ID must return false.");
        check(!manager.updateTask(999, "JAVA", "Missing", DUE_DATE, false),
                "Updating an unknown ID must return false.");
    }

    private static void verifyValidationDoesNotChangeData() {
        TaskManager manager = new TaskManager();
        expectInvalid(() -> manager.addTask(" ", "Project", DUE_DATE));
        expectInvalid(() -> manager.addTask("JAVA", "\t", DUE_DATE));
        expectInvalid(() -> manager.addTask("JAVA", "A\tB", DUE_DATE));
        expectInvalid(() -> manager.addTask("JAVA", "A\nB", DUE_DATE));
        expectInvalid(() -> manager.addTask(null, "Project", DUE_DATE));
        expectInvalid(() -> manager.addTask("JAVA", "Project", null));
        check(manager.getTasks().isEmpty(), "Invalid registrations must not add tasks.");
        Task task = manager.addTask("JAVA", "Project", DUE_DATE);
        check(task.getId() == 1, "Invalid registrations must not consume IDs.");
        expectInvalid(() -> manager.updateTask(1, "Changed", " ", DUE_DATE, true));
        expectInvalid(() -> manager.updateTask(1, "Changed", "Changed", null, true));
        check(task.getSubject().equals("JAVA") && task.getTitle().equals("Project")
                && task.getDueDate().equals(DUE_DATE) && !task.isCompleted(),
                "A failed update must preserve all previous values.");
        expectInvalid(() -> new Task(0, "JAVA", "Project", DUE_DATE, false));
    }

    private static void verifyListCopy() {
        TaskManager manager = new TaskManager();
        manager.addTask("JAVA", "Project", DUE_DATE);
        ArrayList<Task> copy = manager.getTasks();
        copy.clear();
        check(manager.getTasks().size() == 1, "Changing a returned list must not delete tasks.");
    }

    private static void verifyRestoredTasks() {
        TaskManager manager = new TaskManager();
        manager.addTask("Old subject", "Old task", DUE_DATE);
        ArrayList<Task> saved = new ArrayList<>();
        saved.add(new Task(7, "JAVA", "Restored task", DUE_DATE, true));
        saved.add(new Task(3, "Math", "Another task", DUE_DATE, false));
        manager.restoreTasks(saved);
        saved.clear();
        check(manager.getTasks().size() == 2 && manager.findTaskById(1) == null,
                "Restoration must replace the previous list and own its list structure.");
        check(manager.findTaskById(7).isCompleted(), "Restored completion must be preserved.");
        check(manager.addTask("JAVA", "Next task", DUE_DATE).getId() == 8,
                "Next ID must follow the largest restored ID, not the list size or last row.");

        ArrayList<Task> exhausted = new ArrayList<>();
        exhausted.add(new Task(Integer.MAX_VALUE, "JAVA", "Last ID", DUE_DATE, false));
        manager.restoreTasks(exhausted);
        expectInvalid(() -> manager.addTask("JAVA", "Overflow", DUE_DATE));
        check(manager.getTasks().size() == 1, "ID overflow must not change the task list.");
    }

    private static void expectInvalid(Runnable action) {
        try {
            action.run();
        } catch (IllegalArgumentException e) {
            checks++;
            return;
        }
        throw new AssertionError("Invalid input was accepted.");
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
        checks++;
    }
}
