package eg.edu.benha.ele331.model;

public class Student {

    private final String studentId;
    private final String name;
    private final String[] completedCourseIds;

    public Student(
            String studentId,
            String name,
            String[] completedCourseIds
    ) {
        this.studentId = studentId;
        this.name = name;
        this.completedCourseIds = completedCourseIds.clone();
    }

    public String studentId() {
        return studentId;
    }

    public String name() {
        return name;
    }

    public String[] completedCourseIds() {
        return completedCourseIds.clone();
    }
}