import java.time.LocalDate;

public class Task {
    private final int id;
    private String subject;
    private String title;
    private LocalDate dueDate;
    private boolean completed;

    public Task(int id, String subject, String title, LocalDate dueDate, boolean completed) {
        if (id <= 0) {
            throw new IllegalArgumentException("과제 번호는 양수여야 합니다.");
        }
        this.id = id;
        setDetails(subject, title, dueDate, completed);
    }

    public int getId() {
        return id;
    }

    public String getSubject() {
        return subject;
    }

    public String getTitle() {
        return title;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void updateDetails(String subject, String title, LocalDate dueDate, boolean completed) {
        setDetails(subject, title, dueDate, completed);
    }

    private void setDetails(String subject, String title, LocalDate dueDate, boolean completed) {
        String validSubject = validateText(subject, "과목명");
        String validTitle = validateText(title, "제목");
        if (dueDate == null) {
            throw new IllegalArgumentException("마감일을 입력해 주세요.");
        }
        // 검증이 모두 끝난 뒤 변경해 잘못된 입력으로 일부 필드만 바뀌는 것을 막는다.
        this.subject = validSubject;
        this.title = validTitle;
        this.dueDate = dueDate;
        this.completed = completed;
    }

    // 같은 패키지의 메뉴에서도 같은 검증을 사용한다.
    static String validateText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + "을(를) 입력해 주세요.");
        }
        if (value.contains("\t") || value.contains("\n") || value.contains("\r")) {
            throw new IllegalArgumentException(fieldName + "에는 탭이나 줄바꿈을 사용할 수 없습니다.");
        }
        return value.strip();
    }
}
