package eg.edu.benha.ele331.data;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import eg.edu.benha.ele331.model.Room;



public class RoomsLoader {
    public static Room[] load(String path) throws JsonError {
        String text = DataLoader.readFile(path);
        JSONArray array = DataLoader.readArray(text, path);

        Room[] result = new Room[array.length()];
        for (int i = 0; i < array.length(); i++) {
            JSONObject obj;
            try {
                obj = array.getJSONObject(i);
            } catch (JSONException e) {
                throw new JsonError("Entry at index " + i + " must be a JSON object", path, 0, 0);
            }

            String roomId = DataLoader.requireString(obj, "roomId", path, i);
            String name = DataLoader.requireString(obj, "name", path, i);
            int capacity = DataLoader.requireInt(obj, "capacity", path, i);
            String buildingId = DataLoader.requireString(obj, "buildingId", path, i);

            if (capacity <= 0) {
                throw new JsonError("Field 'capacity' must be > 0 at index " + i, path, 0, 0);
            }

            result[i] = new Room(roomId, name, capacity, buildingId);
        }

        return result;
    }
}
