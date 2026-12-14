package eg.edu.benha.ele331.utils;

/**
 * Date / time helpers for exam slots and interval handling.
 */
public class DateTimeUtil {
    public static boolean overlaps(TimeRange first, TimeRange second) {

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

        String[] parts = time.split(":");

        int hours = Integer.parseInt(parts[0]);
        int minutes = Integer.parseInt(parts[1]);

        return hours * 60 + minutes;
    }
}
