
package freshmart.util;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class CsvUtil {

    private CsvUtil() {
        // Prevent utility class instantiation.
    }

    // Convert a field into a valid CSV value.
    public static String escape(String value) {

        if (value == null) {
            return "";
        }

        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

    // Convert multiple fields into one CSV row.
    public static String toCsvRow(List<String> fields) {

        List<String> escapedFields = new ArrayList<>();

        for (String field : fields) {
            escapedFields.add(escape(field));
        }

        return String.join(",", escapedFields);
    }

    // Parse a CSV row while respecting quoted commas.
    public static List<String> parseLine(String line) {

        List<String> fields = new ArrayList<>();
        StringBuilder field = new StringBuilder();

        boolean insideQuotes = false;

        for (int i = 0; i < line.length(); i++) {

            char current = line.charAt(i);

            if (current == '"') {

                if (insideQuotes
                        && i + 1 < line.length()
                        && line.charAt(i + 1) == '"') {

                    field.append('"');
                    i++;

                } else {
                    insideQuotes = !insideQuotes;
                }

            } else if (current == ',' && !insideQuotes) {

                fields.add(field.toString());
                field.setLength(0);

            } else {
                field.append(current);
            }
        }

        if (insideQuotes) {
            throw new IllegalArgumentException(
                    "Invalid CSV row: unmatched quotation mark.");
        }

        fields.add(field.toString());

        return fields;
    }

    // Read all records from a CSV file.
    public static List<List<String>> read(Path path)
            throws IOException {

        List<List<String>> records = new ArrayList<>();

        if (!Files.exists(path)) {
            return records;
        }

        try (BufferedReader reader = Files.newBufferedReader(
                path, StandardCharsets.UTF_8)) {

            String line;

            while ((line = reader.readLine()) != null) {

                if (!line.isBlank()) {
                    records.add(parseLine(line));
                }
            }
        }

        return records;
    }

    // Replace a CSV file with the supplied records.
    public static void write(
            Path path,
            List<String> records) throws IOException {

        Path parent = path.getParent();

        if (parent != null) {
            Files.createDirectories(parent);
        }

        try (BufferedWriter writer = Files.newBufferedWriter(
                path, StandardCharsets.UTF_8)) {

            for (String record : records) {
                writer.write(record);
                writer.newLine();
            }
        }
    }
}
