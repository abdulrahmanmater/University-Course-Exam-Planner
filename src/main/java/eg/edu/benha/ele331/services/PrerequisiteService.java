package eg.edu.benha.ele331.services;

import eg.edu.benha.ele331.algorithms.CycleDetection;
import eg.edu.benha.ele331.algorithms.DirectedDFS;
import eg.edu.benha.ele331.algorithms.TopologicalSort;
import eg.edu.benha.ele331.data.DataLoader;
import eg.edu.benha.ele331.model.Course;
import eg.edu.benha.ele331.structures.DirectedWeightedGraph;
import eg.edu.benha.ele331.structures.DynamicArray;
import eg.edu.benha.ele331.structures.Edge;
import eg.edu.benha.ele331.structures.HashTable;

public class PrerequisiteService {

    private final Course[] courses;
    private final HashTable<String, Integer> courseIndexMap;
    private final DirectedWeightedGraph dependencyGraph;
    private final DirectedWeightedGraph reverseGraph;

    public PrerequisiteService() {
        Course[] loadedCourses = DataLoader.courses();
        if (loadedCourses == null) {
            throw new IllegalStateException("Courses have not been loaded.");
        }

        this.courses = loadedCourses.clone();
        this.courseIndexMap = new HashTable<>();
        this.dependencyGraph = new DirectedWeightedGraph(courses.length);
        this.reverseGraph = new DirectedWeightedGraph(courses.length);

        for (int i = 0; i < courses.length; i++) {
            Course course = courses[i];
            if (course == null || course.courseId() == null) {
                throw new IllegalArgumentException("Invalid course at index " + i);
            }
            courseIndexMap.put(course.courseId(), i);
        }

        for (int i = 0; i < courses.length; i++) {
            String[] prereqs = courses[i].prerequisiteCourseIds();
            if (prereqs == null) {
                continue;
            }
            for (String prereqId : prereqs) {
                Integer prereqIndex = courseIndexMap.get(prereqId);
                if (prereqIndex != null) {
                    dependencyGraph.addEdge(new Edge(prereqIndex, i, 1.0));
                    reverseGraph.addEdge(new Edge(i, prereqIndex, 1.0));
                }
            }
        }
    }

    public String[] directPrerequisites(String courseId) {
        int index = getCourseIndex(courseId);
        String[] prereqs = courses[index].prerequisiteCourseIds();
        if (prereqs == null) {
            return new String[0];
        }
        return prereqs.clone();
    }

    public String[] indirectPrerequisites(String courseId) {
        int index = getCourseIndex(courseId);
        DirectedDFS dfs = new DirectedDFS(reverseGraph, index);

        HashTable<String, Boolean> directSet = new HashTable<>();
        String[] direct = directPrerequisites(courseId);
        for (String id : direct) {
            directSet.put(id, true);
        }

        DynamicArray<String> indirect = new DynamicArray<>();
        for (int v = 0; v < courses.length; v++) {
            if (v == index) {
                continue;
            }
            if (dfs.visited(v)) {
                String id = courses[v].courseId();
                if (!directSet.contains(id)) {
                    indirect.add(id);
                }
            }
        }

        return toStringArray(indirect);
    }

    public String[] dependents(String courseId) {
        int index = getCourseIndex(courseId);
        DirectedDFS dfs = new DirectedDFS(dependencyGraph, index);

        DynamicArray<String> result = new DynamicArray<>();
        for (int v = 0; v < courses.length; v++) {
            if (v != index && dfs.visited(v)) {
                result.add(courses[v].courseId());
            }
        }

        return toStringArray(result);
    }

    public boolean hasCycle() {
        return CycleDetection.hasCycle(dependencyGraph);
    }

    public int[] studyOrder() {
        return TopologicalSort.sort(dependencyGraph);
    }

    public Course getCourseByVertex(int vertex) {
        if (vertex < 0 || vertex >= courses.length) {
            throw new IllegalArgumentException("Invalid vertex: " + vertex);
        }
        return courses[vertex];
    }
    public Edge[] graphEdges() {
        return dependencyGraph.edges();
    }

    private int getCourseIndex(String courseId) {
        if (courseId == null || courseId.trim().isEmpty()) {
            throw new IllegalArgumentException("Course ID cannot be null or empty.");
        }
        Integer index = courseIndexMap.get(courseId);
        if (index == null) {
            throw new IllegalArgumentException("Unknown course ID: " + courseId);
        }
        return index;
    }

    private String[] toStringArray(DynamicArray<String> list) {
        String[] result = new String[list.size()];
        for (int i = 0; i < list.size(); i++) {
            result[i] = list.get(i);
        }
        return result;
    }
}