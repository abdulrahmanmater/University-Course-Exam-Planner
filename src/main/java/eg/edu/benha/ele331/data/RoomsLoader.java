package eg.edu.benha.ele331.data;

import org.json.JSONArray;
import org.json.JSONObject;

import eg.edu.benha.ele331.model.Room;

public final class RoomsLoader {

    private RoomsLoader() {
    }

    public static Room[] load(String path) throws JsonError {
        JSONArray array = DataLoader.readArray(
                DataLoader.readFile(path), path);

        Room[] result = new Room[array.length()];

        for (int i = 0; i < array.length(); i++) {
            JSONObject obj = DataLoader.requireObject(array, i, path);

            String roomId = DataLoader.requireString(
                    obj, "roomId", path, i);

            String name = DataLoader.requireString(
                    obj, "name", path, i);

            int capacity = DataLoader.requireInt(
                    obj, "capacity", path, i);

            String buildingId = DataLoader.requireString(
                    obj, "buildingId", path, i);

            if (capacity <= 0) {
                throw new JsonError(
                        "capacity must be greater than zero"
                                + " at index " + i,
                        path,
                        0,
                        0
                );
            }

            result[i] = new Room(
                    roomId,
                    name,
                    capacity,
                    buildingId
            );
        }

        return result;
    }
}