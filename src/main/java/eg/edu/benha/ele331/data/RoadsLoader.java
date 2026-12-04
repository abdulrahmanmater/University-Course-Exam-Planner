package eg.edu.benha.ele331.data;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import eg.edu.benha.ele331.model.Road;


public class RoadsLoader {
    public static Road[] load(String path) throws JsonError {
        String text = DataLoader.readFile(path);
        JSONArray array = DataLoader.readArray(text, path);

        Road[] result = new Road[array.length()];
        for (int i = 0; i < array.length(); i++) {
            JSONObject obj;
            try {
                obj = array.getJSONObject(i);
            } catch (JSONException e) {
                throw new JsonError("Entry at index " + i + " must be a JSON object", path, 0, 0);
            }

            String fromBuildingId = DataLoader.requireString(obj, "fromBuildingId", path, i);
            String toBuildingId = DataLoader.requireString(obj, "toBuildingId", path, i);
            int distance = DataLoader.requireInt(obj, "distance", path, i);

            if (distance <= 0) {
                throw new JsonError("Field 'distance' must be > 0 at index " + i, path, 0, 0);
            }

            result[i] = new Road(fromBuildingId, toBuildingId, distance);
        }

        return result;
    }
}
