package eg.edu.benha.ele331.data;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Locale;

import org.json.JSONArray;
import org.json.JSONObject;

import eg.edu.benha.ele331.model.ExamSlot;

public class ExamSlotsLoader {

    private static final DateTimeFormatter TIME_FORMATTER =
        DateTimeFormatter.ofPattern("HH:mm", Locale.ROOT)
            .withResolverStyle(ResolverStyle.STRICT);

    public static ExamSlot[] load(String path) throws JsonError {

        String text = DataLoader.readFile(path);
        JSONArray array = DataLoader.readArray(text, path);

        ExamSlot[] result = new ExamSlot[array.length()];

        for (int i = 0; i < array.length(); i++) {

            JSONObject obj = DataLoader.requireObject(
                array,
                i,
                path
            );

            String slotId = DataLoader.requireString(
                obj,
                "slotId",
                path,
                i
            );

            String start = DataLoader.requireString(
                obj,
                "start",
                path,
                i
            );

            String end = DataLoader.requireString(
                obj,
                "end",
                path,
                i
            );

            LocalTime startTime = parseTime(
                start,
                "start",
                path,
                i
            );

            LocalTime endTime = parseTime(
                end,
                "end",
                path,
                i
            );

            if (!endTime.isAfter(startTime)) {
                throw new JsonError(
                    "End time must be after start time at index " + i,
                    path,
                    0,
                    0
                );
            }

            result[i] = new ExamSlot(
                slotId,
                start,
                end
            );
        }

        return result;
    }

    private static LocalTime parseTime(
            String value,
            String field,
            String path,
            int index
    ) throws JsonError {

        if (!value.matches("[0-9]{2}:[0-9]{2}")) {
            throw new JsonError(
                "Field '" + field
                    + "' must follow HH:mm format at index " + index,
                path,
                0,
                0
            );
        }

        try {
            return LocalTime.parse(value, TIME_FORMATTER);

        } catch (DateTimeParseException e) {
            throw new JsonError(
                "Field '" + field
                    + "' must represent a valid time at index " + index,
                path,
                0,
                0
            );
        }
    }
}