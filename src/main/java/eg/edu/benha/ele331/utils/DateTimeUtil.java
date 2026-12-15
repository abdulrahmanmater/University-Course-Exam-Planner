package eg.edu.benha.ele331.utils;

public class DateTimeUtil {

    public static boolean overlaps(TimeRange first, TimeRange second) {

        if (first == null || second == null) {
            throw new IllegalArgumentException("TimeRange cannot be null");
        }

        int firstStart = toMinutes(first.start());
        int firstEnd = toMinutes(first.end());

        int secondStart = toMinutes(second.start());
        int secondEnd = toMinutes(second.end());

        return firstStart < secondEnd && secondStart < firstEnd;
    }

    public static int minutesBetween(String start, String end) {
        return toMinutes(end) - toMinutes(start);
    }

    private static int toMinutes(String time) {

        if (time == null || !time.matches("\\d{2}:\\d{2}")) {
            throw new IllegalArgumentException(
                    "Time must follow HH:mm format");
        }

        int hours = Integer.parseInt(time.substring(0, 2));
        int minutes = Integer.parseInt(time.substring(3, 5));

        if (hours < 0 || hours > 23 || minutes < 0 || minutes > 59) {
            throw new IllegalArgumentException("Invalid time: " + time);
        }

        return hours * 60 + minutes;
    }
}
