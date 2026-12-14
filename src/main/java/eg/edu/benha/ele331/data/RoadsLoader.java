package eg.edu.benha.ele331.data;

import org.json.JSONArray;
import org.json.JSONObject;

import eg.edu.benha.ele331.model.Road;

public final class RoadsLoader {

    private RoadsLoader() {
    }

    public static Road[] load(String path) throws JsonError {
        JSONArray array = DataLoader.readArray(
                DataLoader.readFile(path), path);

        Road[] result = new Road[array.length()];

        for (int i = 0; i < array.length(); i++) {
            JSONObject obj = DataLoader.requireObject(array, i, path);

            String fromBuildingId = DataLoader.requireString(
                    obj, "fromBuildingId", path, i);

            String toBuildingId = DataLoader.requireString(
                    obj, "toBuildingId", path, i);

            int distance = DataLoader.requireInt(
                    obj, "distance", path, i);

            if (distance <= 0) {
                throw new JsonError(
                        "distance must be greater than zero"
                                + " at index " + i,
                        path,
                        0,
                        0
                );
            }

            result[i] = new Road(
                    fromBuildingId,
                    toBuildingId,
                    distance
            );
        }

        return result;
    }
}