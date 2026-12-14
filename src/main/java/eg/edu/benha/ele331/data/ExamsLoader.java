package eg.edu.benha.ele331.data;

import org.json.JSONArray;
import org.json.JSONObject;

import eg.edu.benha.ele331.model.Exam;

public final class ExamsLoader {

    private ExamsLoader() {
    }

    public static Exam[] load(String path) throws JsonError {
        JSONArray array = DataLoader.readArray(
                DataLoader.readFile(path), path);

        Exam[] result = new Exam[array.length()];

        for (int i = 0; i < array.length(); i++) {
            JSONObject obj = DataLoader.requireObject(array, i, path);

            String examId = DataLoader.requireString(
                    obj, "examId", path, i);

            String courseId = DataLoader.requireString(
                    obj, "courseId", path, i);

            int durationMinutes = DataLoader.requireInt(
                    obj, "durationMinutes", path, i);

            if (durationMinutes <= 0) {
                throw new JsonError(
                        "durationMinutes must be greater than zero"
                                + " at index " + i,
                        path,
                        0,
                        0
                );
            }

            result[i] = new Exam(
                    examId,
                    courseId,
                    durationMinutes
            );
        }

        return result;
    }
}