package eg.edu.benha.ele331.data;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import eg.edu.benha.ele331.model.Building;


public class BuildingsLoader {
    public static Building[] load(String path) throws JsonError {
        String text = DataLoader.readFile(path);
        JSONArray array = DataLoader.readArray(text, path);

        Building[] result = new Building[array.length()];
        for (int i = 0; i < array.length(); i++) {
            JSONObject obj;
            try {
                obj = array.getJSONObject(i);
            } catch (JSONException e) {
                throw new JsonError("Entry at index " + i + " must be a JSON object", path, 0, 0);
            }

            String buildingId = DataLoader.requireString(obj, "buildingId", path, i);
            String name = DataLoader.requireString(obj, "name", path, i);

            result[i] = new Building(buildingId, name);
        }

        return result;
    }
}
