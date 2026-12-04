package eg.edu.benha.ele331.data;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import eg.edu.benha.ele331.model.Course;


public class CoursesLoader {
    public static Course[] load(String path) throws JsonError {
        String text = DataLoader.readFile(path);
        JSONArray array = DataLoader.readArray(text, path);

        Course[] result = new Course[array.length()];
        for (int i = 0; i < array.length(); i++) {
            JSONObject obj;
            try {
                obj = array.getJSONObject(i);
            } catch (JSONException e) {
                throw new JsonError("Entry at index " + i + " must be a JSON object", path, 0, 0);
            }

            String courseId = DataLoader.requireString(obj, "courseId", path, i);
            String code = DataLoader.requireString(obj, "code", path, i);
            String name = DataLoader.requireString(obj, "name", path, i);
            String[] prerequisiteCourseIds = DataLoader.requireStringArray(obj, "prerequisiteCourseIds", path, i);

            result[i] = new Course(courseId, code, name, prerequisiteCourseIds);
        }

        return result;
    }
}
