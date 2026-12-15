package eg.edu.benha.ele331.utils;

public class TimeRange {

    private final String start;
    private final String end;

    public TimeRange(String start, String end) {
        DateTimeUtil.minutesBetween(start, end);

        int startMinutes = DateTimeUtil.minutesBetween("00:00", start);
        int endMinutes = DateTimeUtil.minutesBetween("00:00", end);

        if (endMinutes <= startMinutes) {
            throw new IllegalArgumentException(
                    "End time must be after start time");
        }

        this.start = start;
        this.end = end;
    }

    public String start() {
        return start;
    }

    public String end() {
        return end;
    }
}
