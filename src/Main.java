import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class Main {
    private final Scanner scanner = new Scanner(System.in);
    private final TaskManager taskManager = new TaskManager();

    public static void main(String[] args) {
        Main application = new Main();
        try {
            application.run();
        } catch (NoSuchElementException e) {
            System.out.println("\n입력이 종료되어 프로그램을 종료합니다.");
        } finally {
            application.scanner.close();
        }
    }

    private void run() {
        System.out.println("입력한 데이터는 프로그램 종료 시 사라집니다.");
        while (true) {
            printMenu();
            int menu = readInt("메뉴 선택: ");
            switch (menu) {
                case 1:
                    registerTask();
                    break;
                case 2:
                    showTasks();
                    break;
                case 3:
                    editTask();
                    break;
                case 4:
                    deleteTask();
                    break;
                case 0:
                    System.out.println("프로그램을 종료합니다.");
                    return;
                default:
                    System.out.println("0부터 4까지의 메뉴를 선택해 주세요.");
            }
        }
    }

    private void printMenu() {
        System.out.println("\n===== 과제 관리 프로그램 =====");
        System.out.println("1. 과제 등록");
        System.out.println("2. 과제 목록 조회");
        System.out.println("3. 과제 수정");
        System.out.println("4. 과제 삭제");
        System.out.println("0. 종료");
    }

    private void registerTask() {
        System.out.println("\n[과제 등록]");
        String subject = readTaskText("과목명", null);
        String title = readTaskText("제목", null);
        LocalDate dueDate = readDate(null);
        Task task = taskManager.addTask(subject, title, dueDate);
        System.out.println(task.getId() + "번 과제가 등록되었습니다.");
    }

    private void showTasks() {
        ArrayList<Task> tasks = taskManager.getTasks();
        if (tasks.isEmpty()) {
            System.out.println("등록된 과제가 없습니다.");
            return;
        }
        System.out.println("\n번호 | 과목명 | 제목 | 마감일 | 상태");
        for (Task task : tasks) {
            System.out.printf("%d | %s | %s | %s | %s%n",
                    task.getId(), task.getSubject(), task.getTitle(),
                    task.getDueDate(), completedLabel(task.isCompleted()));
        }
    }

    private void editTask() {
        System.out.println("\n[과제 수정]");

        Task task = selectTask();

        if (task == null) {
            return;
        }
        System.out.println("Enter만 입력하면 기존 값을 유지합니다.");
        String subject = readTaskText("과목명", task.getSubject());
        String title = readTaskText("제목", task.getTitle());
        LocalDate dueDate = readDate(task.getDueDate());
        boolean completed = readCompleted(task.isCompleted());

        // 입력을 모두 받은 뒤 반영해 수정 도중에는 기존 정보를 유지한다.
        taskManager.updateTask(task.getId(), subject, title, dueDate, completed);

        System.out.println(task.getId() + "번 과제가 수정되었습니다.");
    }

    private void deleteTask() {
        System.out.println("\n[과제 삭제]");
        Task task = selectTask();
        if (task == null) {
            return;
        }
        taskManager.deleteTask(task.getId());
        System.out.println(task.getId() + "번 과제가 삭제되었습니다.");
    }

    private Task selectTask() {
        if (taskManager.getTasks().isEmpty()) {
            System.out.println("등록된 과제가 없습니다.");
            return null;
        }

        showTasks();

        int id = readInt("과제 번호: ");
        Task task = taskManager.findTaskById(id);
        if (task == null) {
            System.out.println("해당 번호의 과제가 없습니다.");
        }
        return task;
    }

    private int readInt(String prompt) {
        while (true) {
            try {
                return Integer.parseInt(readLine(prompt).strip());
            } catch (NumberFormatException e) {
                System.out.println("정수로 입력해 주세요.");
            }
        }
    }

    private String readTaskText(String fieldName, String currentValue) {
        String prompt = fieldName
                + (currentValue == null ? "" : " [" + currentValue + "]") + ": ";
        while (true) {
            String value = readLine(prompt);
            if (currentValue != null && value.isEmpty()) {
                return currentValue;
            }
            try {
                return Task.validateText(value, fieldName);
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    private LocalDate readDate(LocalDate currentValue) {
        String prompt = "마감일 (YYYY-MM-DD)"
                + (currentValue == null ? "" : " [" + currentValue + "]") + ": ";
        while (true) {
            String value = readLine(prompt).strip();
            if (currentValue != null && value.isEmpty()) {
                return currentValue;
            }
            if (value.matches("[0-9]{4}-[0-9]{2}-[0-9]{2}")) {
                try {
                    return LocalDate.parse(value);
                } catch (DateTimeParseException e) {
                    // 형식은 맞더라도 2월 30일처럼 실제로 없는 날짜일 수 있다.
                }
            }
            System.out.println("실제 존재하는 날짜를 YYYY-MM-DD 형식으로 입력해 주세요.");
        }
    }

    private boolean readCompleted(boolean currentValue) {
        String prompt = "완료 여부 [" + completedLabel(currentValue)
                + "] (0: 미완료, 1: 완료): ";
        while (true) {
            String value = readLine(prompt).strip();
            if (value.isEmpty()) {
                return currentValue;
            }
            if (value.equals("0")) {
                return false;
            }
            if (value.equals("1")) {
                return true;
            }
            System.out.println("0 또는 1을 입력해 주세요.");
        }
    }

    private String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine();
    }

    private String completedLabel(boolean completed) {
        return completed ? "완료" : "미완료";
    }
}
