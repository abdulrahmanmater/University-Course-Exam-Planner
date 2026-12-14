package eg.edu.benha.ele331.data;

import org.json.JSONArray;
import org.json.JSONObject;

import eg.edu.benha.ele331.model.Building;

public final class BuildingsLoader {

    private BuildingsLoader() {
    }

    public static Building[] load(String path) throws JsonError {
        JSONArray array = DataLoader.readArray(
                DataLoader.readFile(path), path);

        Building[] result = new Building[array.length()];

        for (int i = 0; i < array.length(); i++) {
            JSONObject obj = DataLoader.requireObject(array, i, path);

            String buildingId = DataLoader.requireString(
                    obj, "buildingId", path, i);

            String name = DataLoader.requireString(
                    obj, "name", path, i);

            result[i] = new Building(buildingId, name);
        }

        return result;
    }
}