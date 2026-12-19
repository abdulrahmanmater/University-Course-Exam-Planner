package eg.edu.benha.ele331.services;

import eg.edu.benha.ele331.data.DataLoader;
import eg.edu.benha.ele331.model.Course;
import eg.edu.benha.ele331.model.Student;
import eg.edu.benha.ele331.structures.DynamicArray;
import eg.edu.benha.ele331.structures.HashTable;

public class StudyPlannerService {

    private final PrerequisiteService prerequisiteService;
    private final Course[] courses;
    private final HashTable<String, Student> studentMap;

    public StudyPlannerService() {
        this(new PrerequisiteService());
    }

    public StudyPlannerService(PrerequisiteService prerequisiteService) {
        if (prerequisiteService == null) {
            throw new IllegalArgumentException("PrerequisiteService cannot be null.");
        }

        Course[] loadedCourses = DataLoader.courses();
        Student[] loadedStudents = DataLoader.students();

        if (loadedCourses == null || loadedStudents == null) {
            throw new IllegalStateException("Courses and students must be loaded first.");
        }

        this.prerequisiteService = prerequisiteService;
        this.courses = loadedCourses.clone();
        this.studentMap = new HashTable<>();

        for (Student student : loadedStudents) {
            if (student != null && student.studentId() != null) {
                studentMap.put(student.studentId(), student);
            }
        }
    }

    public int[] buildStudyOrder() {
        return prerequisiteService.studyOrder();
    }

    public String[] unavailableReasons(String studentId) {
        if (studentId == null || studentId.trim().isEmpty()) {
            throw new IllegalArgumentException("Student ID cannot be null or empty.");
        }

        Student student = studentMap.get(studentId);
        if (student == null) {
            throw new IllegalArgumentException("Unknown student ID: " + studentId);
        }

        HashTable<String, Boolean> completed = new HashTable<>();
        String[] completedIds = student.completedCourseIds();
        if (completedIds != null) {
            for (String id : completedIds) {
                if (id != null) {
                    completed.put(id, true);
                }
            }
        }

        DynamicArray<String> reasons = new DynamicArray<>();

        for (Course course : courses) {
            if (course == null || course.courseId() == null) {
                continue;
            }

            String[] prereqs = course.prerequisiteCourseIds();
            if (prereqs == null || prereqs.length == 0) {
                continue;
            }

            StringBuilder missing = new StringBuilder();
            for (String prereqId : prereqs) {
                if (prereqId == null || !completed.contains(prereqId)) {
                    if (missing.length() > 0) {
                        missing.append(", ");
                    }
                    missing.append(prereqId == null ? "Unknown" : prereqId);
                }
            }

            if (missing.length() > 0) {
                reasons.add(course.code() + " (" + course.courseId() + "): Missing prerequisites -> " + missing);
            }
        }

        String[] result = new String[reasons.size()];
        for (int i = 0; i < reasons.size(); i++) {
            result[i] = reasons.get(i);
        }
        return result;
    }
        public Course getCourseByVertex(int vertex) {
        return prerequisiteService.getCourseByVertex(vertex);
    }
}