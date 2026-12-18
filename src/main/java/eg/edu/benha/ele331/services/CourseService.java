package eg.edu.benha.ele331.services;

import eg.edu.benha.ele331.data.DataLoader;
import eg.edu.benha.ele331.model.Course;
import eg.edu.benha.ele331.model.Student;
import eg.edu.benha.ele331.structures.DynamicArray;
import eg.edu.benha.ele331.structures.HashTable;

public class CourseService {

    private final Course[] courses;
    private final HashTable<String, Course> courseMap;
    private final HashTable<String, Student> studentMap;
    private final HashTable<String, DynamicArray<String>> selectedCourses;

    public CourseService() {
        Course[] loadedCourses = DataLoader.courses();
        Student[] loadedStudents = DataLoader.students();

        if (loadedCourses == null || loadedStudents == null) {
            throw new IllegalStateException("Courses and students must be loaded first.");
        }

        this.courses = loadedCourses.clone();
        this.courseMap = new HashTable<>();
        this.studentMap = new HashTable<>();
        this.selectedCourses = new HashTable<>();

        for (Course course : courses) {
            if (course != null && course.courseId() != null) {
                courseMap.put(course.courseId(), course);
            }
        }

        for (Student student : loadedStudents) {
            if (student != null && student.studentId() != null) {
                studentMap.put(student.studentId(), student);
            }
        }
    }

    public Course[] allCourses() {
        return courses.clone();
    }

    public String[] availableCourses(String studentId) {
        Student student = getStudent(studentId);
        HashTable<String, Boolean> completed = completedSet(student);
        DynamicArray<String> available = new DynamicArray<>();

        for (Course course : courses) {
            if (course == null || course.courseId() == null) {
                continue;
            }
            if (completed.contains(course.courseId())) {
                continue;
            }
            if (arePrerequisitesMet(course, completed)) {
                available.add(course.courseId());
            }
        }

        return toStringArray(available);
    }

    public void addCourse(String studentId, String courseId) {
        Student student = getStudent(studentId);
        Course course = getCourse(courseId);

        HashTable<String, Boolean> completed = completedSet(student);
        if (completed.contains(courseId)) {
            throw new IllegalStateException("Course already completed: " + courseId);
        }
        if (!arePrerequisitesMet(course, completed)) {
            throw new IllegalStateException("Prerequisites not satisfied for course: " + courseId);
        }

        DynamicArray<String> list = selectedCourses.get(studentId);
        if (list == null) {
            list = new DynamicArray<>();
            selectedCourses.put(studentId, list);
        }

        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).equals(courseId)) {
                return;
            }
        }

        list.add(courseId);
    }

    public void removeCourse(String studentId, String courseId) {
        getStudent(studentId);
        getCourse(courseId);

        DynamicArray<String> list = selectedCourses.get(studentId);
        if (list == null) {
            return;
        }

        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).equals(courseId)) {
                list.remove(i);
                return;
            }
        }
    }

    public String[] selectedCourses(String studentId) {
        getStudent(studentId);
        DynamicArray<String> list = selectedCourses.get(studentId);
        if (list == null) {
            return new String[0];
        }
        return toStringArray(list);
    }

    private Student getStudent(String studentId) {
        if (studentId == null || studentId.trim().isEmpty()) {
            throw new IllegalArgumentException("Student ID cannot be null or empty.");
        }
        Student student = studentMap.get(studentId);
        if (student == null) {
            throw new IllegalArgumentException("Unknown student ID: " + studentId);
        }
        return student;
    }

    private Course getCourse(String courseId) {
        if (courseId == null || courseId.trim().isEmpty()) {
            throw new IllegalArgumentException("Course ID cannot be null or empty.");
        }
        Course course = courseMap.get(courseId);
        if (course == null) {
            throw new IllegalArgumentException("Unknown course ID: " + courseId);
        }
        return course;
    }

    private HashTable<String, Boolean> completedSet(Student student) {
        HashTable<String, Boolean> completed = new HashTable<>();
        String[] ids = student.completedCourseIds();
        if (ids != null) {
            for (String id : ids) {
                if (id != null) {
                    completed.put(id, true);
                }
            }
        }
        return completed;
    }

    private boolean arePrerequisitesMet(Course course, HashTable<String, Boolean> completed) {
        String[] prereqs = course.prerequisiteCourseIds();
        if (prereqs == null) {
            return true;
        }
        for (String prereqId : prereqs) {
            if (prereqId == null || !completed.contains(prereqId)) {
                return false;
            }
        }
        return true;
    }

    private String[] toStringArray(DynamicArray<String> list) {
        String[] result = new String[list.size()];
        for (int i = 0; i < list.size(); i++) {
            result[i] = list.get(i);
        }
        return result;
    }
}