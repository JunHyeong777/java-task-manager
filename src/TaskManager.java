import java.time.LocalDate;
import java.util.ArrayList;

public class TaskManager {
    private final ArrayList<Task> tasks = new ArrayList<>();
    private long nextId = 1;

    public Task addTask(String subject, String title, LocalDate dueDate) {
        if (nextId > Integer.MAX_VALUE) {
            throw new IllegalArgumentException("과제 번호 범위를 초과해 더 등록할 수 없습니다.");
        }
        Task task = new Task((int) nextId, subject, title, dueDate, false);
        tasks.add(task);
        nextId++;
        return task;
    }

    public ArrayList<Task> getTasks() {
        // 호출한 쪽에서 목록을 비워도 관리 중인 목록에는 영향을 주지 않는다.
        return new ArrayList<>(tasks);
    }

    public void restoreTasks(ArrayList<Task> savedTasks) {
        tasks.clear();
        tasks.addAll(savedTasks);
        nextId = 1;
        for (Task task : tasks) {
            nextId = Math.max(nextId, (long) task.getId() + 1);
        }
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
