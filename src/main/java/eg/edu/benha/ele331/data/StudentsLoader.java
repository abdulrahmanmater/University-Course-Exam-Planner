package eg.edu.benha.ele331.data;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import eg.edu.benha.ele331.model.Student;


public class StudentsLoader {
    public static Student[] load(String path) throws JsonError {
        String text = DataLoader.readFile(path);
        JSONArray array = DataLoader.readArray(text, path);

        Student[] result = new Student[array.length()];
        for (int i = 0; i < array.length(); i++) {
            JSONObject obj;
            try {
                obj = array.getJSONObject(i);
            } catch (JSONException e) {
                throw new JsonError("Entry at index " + i + " must be a JSON object", path, 0, 0);
            }

            String studentId = DataLoader.requireString(obj, "studentId", path, i);
            String name = DataLoader.requireString(obj, "name", path, i);
            String[] completedCourseIds = DataLoader.requireStringArray(obj, "completedCourseIds", path, i);

            result[i] = new Student(studentId, name, completedCourseIds);
        }

        return result;
    }
}
