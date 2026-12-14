package eg.edu.benha.ele331.data;

import org.json.JSONArray;
import org.json.JSONObject;

import eg.edu.benha.ele331.model.Course;

public final class CoursesLoader {

    private CoursesLoader() {
    }

    public static Course[] load(String path) throws JsonError {
        JSONArray array = DataLoader.readArray(
                DataLoader.readFile(path), path);

        Course[] result = new Course[array.length()];

        for (int i = 0; i < array.length(); i++) {
            JSONObject obj = DataLoader.requireObject(array, i, path);

            String courseId = DataLoader.requireString(
                    obj, "courseId", path, i);

            String code = DataLoader.requireString(
                    obj, "code", path, i);

            String name = DataLoader.requireString(
                    obj, "name", path, i);

            String[] prerequisites = DataLoader.requireStringArray(
                    obj, "prerequisiteCourseIds", path, i);

            result[i] = new Course(
                    courseId,
                    code,
                    name,
                    prerequisites
            );
        }

        return result;
    }
}