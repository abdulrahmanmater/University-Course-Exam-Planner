package eg.edu.benha.ele331.model;

public class Road {
    private final String fromBuildingId;
    private final String toBuildingId;
    private final int distance;

    public Road(String fromBuildingId, String toBuildingId, int distance) {
        this.fromBuildingId = fromBuildingId;
        this.toBuildingId = toBuildingId;
        this.distance = distance;
    }

    public String fromBuildingId() {
        return fromBuildingId;
    }

    public String toBuildingId() {
        return toBuildingId;
    }

    public int distance() {
        return distance;
    }
}
