package eg.edu.benha.ele331.data;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import eg.edu.benha.ele331.model.ExamSlot;


public class ExamSlotsLoader {
    public static ExamSlot[] load(String path) throws JsonError {
        String text = DataLoader.readFile(path);
        JSONArray array = DataLoader.readArray(text, path);

        ExamSlot[] result = new ExamSlot[array.length()];
        for (int i = 0; i < array.length(); i++) {
            JSONObject obj;
            try {
                obj = array.getJSONObject(i);
            } catch (JSONException e) {
                throw new JsonError("Entry at index " + i + " must be a JSON object", path, 0, 0);
            }

            String slotId = DataLoader.requireString(obj, "slotId", path, i);
            String start = DataLoader.requireString(obj, "start", path, i);
            String end = DataLoader.requireString(obj, "end", path, i);

            result[i] = new ExamSlot(slotId, start, end);
        }

        return result;
    }
}
