package eg.edu.benha.ele331.data;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import eg.edu.benha.ele331.model.Exam;

public class ExamsLoader {
    public static Exam[] load(String path) throws JsonError {
        String text = DataLoader.readFile(path);
        JSONArray array = DataLoader.readArray(text, path);

        Exam[] result = new Exam[array.length()];
        for (int i = 0; i < array.length(); i++) {
            JSONObject obj;
            try {
                obj = array.getJSONObject(i);
            } catch (JSONException e) {
                throw new JsonError("Entry at index " + i + " must be a JSON object", path, 0, 0);
            }

            String examId = DataLoader.requireString(obj, "examId", path, i);
            String courseId = DataLoader.requireString(obj, "courseId", path, i);
            int durationMinutes = DataLoader.requireInt(obj, "durationMinutes", path, i);

            if (durationMinutes <= 0) {
                throw new JsonError("Field 'durationMinutes' must be > 0 at index " + i, path, 0, 0);
            }

            result[i] = new Exam(examId, courseId, durationMinutes);
        }

        return result;
    }
}
