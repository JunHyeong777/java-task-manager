import java.time.LocalDate;
import java.util.ArrayList;

public class TaskManager {
    private final ArrayList<Task> tasks = new ArrayList<>();
    private int nextId = 1;

    public Task addTask(String subject, String title, LocalDate dueDate) {
        Task task = new Task(nextId, subject, title, dueDate, false);
        tasks.add(task);
        nextId++;
        return task;
    }

    public ArrayList<Task> getTasks() {
        // 호출한 쪽에서 목록을 비워도 관리 중인 목록에는 영향을 주지 않는다.
        return new ArrayList<>(tasks);
    }

    public Task findTaskById(int id) {
        for (Task task : tasks) {
            if (task.getId() == id) {
                return task;
            }
        }
        return null;
    }

    public boolean updateTask(int id, String subject, String title, LocalDate dueDate, boolean completed) {
        Task task = findTaskById(id);
        if (task == null) {
            return false;
        }
        task.updateDetails(subject, title, dueDate, completed);
        return true;
    }

    public boolean deleteTask(int id) {
        for (int i = 0; i < tasks.size(); i++) {
            if (tasks.get(i).getId() == id) {
                tasks.remove(i);
                return true;
            }
        }
        return false;
    }
}
