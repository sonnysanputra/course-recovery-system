package com.crs.util;

import java.util.ArrayList;
import java.util.List;

/**
 * RFC-4180-style CSV encoding/decoding.
 *
 * <p>The original project split lines on raw commas, which broke as soon as a
 * student's name or course title contained a comma. This util properly:
 *
 * <ul>
 *   <li>Quotes any field that contains {@code "}, {@code ,}, or a newline.</li>
 *   <li>Escapes embedded {@code "} as {@code ""}.</li>
 *   <li>Parses quoted fields as a single token, preserving embedded commas/newlines.</li>
 * </ul>
 *
 * <p>Pure utility class — no state, all methods static.
 */
public final class CsvUtil {

    private CsvUtil() { /* not instantiable */ }

    /** Join a list of fields into one CSV line, quoting where necessary. */
    public static String encode(List<String> fields) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < fields.size(); i++) {
            if (i > 0) sb.append(',');
            sb.append(escape(fields.get(i)));
        }
        return sb.toString();
    }

    /** Convenience varargs form. */
    public static String encode(String... fields) {
        return encode(List.of(fields));
    }

    /** Split one CSV line back into fields, honouring quoting and escaping. */
    public static List<String> decode(String line) {
        List<String> out = new ArrayList<>();
        if (line == null || line.isEmpty()) {
            out.add("");
            return out;
        }
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;
        int i = 0;
        while (i < line.length()) {
            char c = line.charAt(i);
            if (inQuotes) {
                if (c == '"') {
                    // Doubled quote inside a quoted field → literal "
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') {
                        current.append('"');
                        i += 2;
                        continue;
                    }
                    // End of quoted field
                    inQuotes = false;
                    i++;
                } else {
                    current.append(c);
                    i++;
                }
            } else {
                if (c == ',') {
                    out.add(current.toString());
                    current.setLength(0);
                    i++;
                } else if (c == '"' && current.length() == 0) {
                    // Quoted field starts
                    inQuotes = true;
                    i++;
                } else {
                    current.append(c);
                    i++;
                }
            }
        }
        out.add(current.toString());
        return out;
    }

    private static String escape(String value) {
        String s = value == null ? "" : value;
        boolean mustQuote = s.indexOf(',')  >= 0
                         || s.indexOf('"')  >= 0
                         || s.indexOf('\n') >= 0
                         || s.indexOf('\r') >= 0;
        if (!mustQuote) return s;
        return "\"" + s.replace("\"", "\"\"") + "\"";
    }
}
