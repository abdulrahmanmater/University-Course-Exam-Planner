package eg.edu.benha.ele331.data;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import eg.edu.benha.ele331.model.Enrollment;


public class EnrollmentsLoader {
    public static Enrollment[] load(String path) throws JsonError {
        String text = DataLoader.readFile(path);
        JSONArray array = DataLoader.readArray(text, path);

        Enrollment[] result = new Enrollment[array.length()];
        for (int i = 0; i < array.length(); i++) {
            JSONObject obj;
            try {
                obj = array.getJSONObject(i);
            } catch (JSONException e) {
                throw new JsonError("Entry at index " + i + " must be a JSON object", path, 0, 0);
            }

            String studentId = DataLoader.requireString(obj, "studentId", path, i);
            String courseId = DataLoader.requireString(obj, "courseId", path, i);
            String semester = DataLoader.requireString(obj, "semester", path, i);

            result[i] = new Enrollment(studentId, courseId, semester);
        }

        return result;
    }
}
