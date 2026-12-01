package gradetrack.server;

import gradetrack.exception.InvalidInputException;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A very small JSON reader and writer, so the server needs no outside library.
 * Reading gives: Map (object), List (array), String, Double, Boolean or null.
 */
public class Json {

    // ---------------------------------------------------------------- writing

    /** Turns a Map, List, String, Number, Boolean or null into JSON text. */
    public static String stringify(Object value) {
        StringBuilder sb = new StringBuilder();
        write(sb, value);
        return sb.toString();
    }

    private static void write(StringBuilder sb, Object value) {
        if (value == null) {
            sb.append("null");
        } else if (value instanceof String) {
            writeText(sb, (String) value);
        } else if (value instanceof Boolean) {
            sb.append(value);
        } else if (value instanceof Number) {
            double d = ((Number) value).doubleValue();
            if (Double.isNaN(d) || Double.isInfinite(d)) {
                sb.append("null");
            } else if (d == Math.rint(d) && Math.abs(d) < 1e15) {
                sb.append((long) d);        // 3.0 is written as 3
            } else {
                sb.append(d);
            }
        } else if (value instanceof Map) {
            Map<?, ?> map = (Map<?, ?>) value;
            sb.append('{');
            boolean first = true;
            for (Object key : map.keySet()) {
                if (!first) { sb.append(','); }
                first = false;
                writeText(sb, String.valueOf(key));
                sb.append(':');
                write(sb, map.get(key));
            }
            sb.append('}');
        } else if (value instanceof List) {
            List<?> list = (List<?>) value;
            sb.append('[');
            for (int i = 0; i < list.size(); i++) {
                if (i > 0) { sb.append(','); }
                write(sb, list.get(i));
            }
            sb.append(']');
        } else {
            writeText(sb, value.toString());
        }
    }

    /** Writes a text between quotes. Quotes, backslashes and line breaks get a backslash. */
    private static void writeText(StringBuilder sb, String text) {
        sb.append('"');
        for (char c : text.toCharArray()) {
            if (c == '"') { sb.append("\\\""); }
            else if (c == '\\') { sb.append("\\\\"); }
            else if (c == '\n') { sb.append("\\n"); }
            else if (c == '\r') { sb.append("\\r"); }
            else if (c == '\t') { sb.append("\\t"); }
            else if (c < 0x20) { sb.append(String.format("\\u%04x", (int) c)); }
            else { sb.append(c); }
        }
        sb.append('"');
    }

    // ---------------------------------------------------------------- reading

    private String text;   // the JSON text that is being read
    private int pos;       // the position of the next character

    private Json(String text) { this.text = text; }

    /** Reads a JSON text. An empty text gives an empty object. */
    public static Object parse(String text) throws InvalidInputException {
        if (text == null || text.trim().isEmpty()) { return new LinkedHashMap<String, Object>(); }
        Json reader = new Json(text);
        Object value = reader.readValue();
        reader.skipSpaces();
        if (reader.pos != text.length()) { throw reader.fail(); }
        return value;
    }

    /** Reads a JSON text that must be an object. */
    @SuppressWarnings("unchecked")
    public static Map<String, Object> parseObject(String text) throws InvalidInputException {
        Object value = parse(text);
        if (!(value instanceof Map)) { throw new InvalidInputException("The request must be a JSON object."); }
        return (Map<String, Object>) value;
    }

    private InvalidInputException fail() { return new InvalidInputException("The request is not valid JSON."); }

    private void skipSpaces() {
        while (pos < text.length() && Character.isWhitespace(text.charAt(pos))) { pos++; }
    }

    /** True when the next character (after spaces) is the given one. */
    private boolean next(char expected) {
        skipSpaces();
        return pos < text.length() && text.charAt(pos) == expected;
    }

    private Object readValue() throws InvalidInputException {
        skipSpaces();
        if (pos >= text.length()) { throw fail(); }
        char c = text.charAt(pos);
        if (c == '{') { return readObject(); }
        if (c == '[') { return readArray(); }
        if (c == '"') { return readText(); }
        if (text.startsWith("true", pos)) { pos += 4; return Boolean.TRUE; }
        if (text.startsWith("false", pos)) { pos += 5; return Boolean.FALSE; }
        if (text.startsWith("null", pos)) { pos += 4; return null; }
        return readNumber();
    }

    private Map<String, Object> readObject() throws InvalidInputException {
        Map<String, Object> map = new LinkedHashMap<>();
        pos++;                          // skip {
        if (next('}')) { pos++; return map; }
        while (true) {
            if (!next('"')) { throw fail(); }
            String key = readText();
            if (!next(':')) { throw fail(); }
            pos++;
            map.put(key, readValue());
            if (next(',')) {
                pos++;
            } else if (next('}')) {
                pos++;
                return map;
            } else {
                throw fail();
            }
        }
    }

    private List<Object> readArray() throws InvalidInputException {
        List<Object> list = new ArrayList<>();
        pos++;                          // skip [
        if (next(']')) { pos++; return list; }
        while (true) {
            list.add(readValue());
            if (next(',')) {
                pos++;
            } else if (next(']')) {
                pos++;
                return list;
            } else {
                throw fail();
            }
        }
    }

    private String readText() throws InvalidInputException {
        StringBuilder sb = new StringBuilder();
        pos++;                          // skip the opening quote
        while (pos < text.length()) {
            char c = text.charAt(pos);
            pos++;
            if (c == '"') { return sb.toString(); }
            if (c != '\\') { sb.append(c); continue; }
            if (pos >= text.length()) { throw fail(); }
            char e = text.charAt(pos);
            pos++;
            if (e == 'n') { sb.append('\n'); }
            else if (e == 't') { sb.append('\t'); }
            else if (e == 'r') { sb.append('\r'); }
            else if (e == 'b') { sb.append('\b'); }
            else if (e == 'f') { sb.append('\f'); }
            else if (e == 'u') {
                if (pos + 4 > text.length()) { throw fail(); }
                try {
                    sb.append((char) Integer.parseInt(text.substring(pos, pos + 4), 16));
                } catch (NumberFormatException ex) {
                    throw fail();
                }
                pos += 4;
            } else { sb.append(e); }    // \" \\ and \/
        }
        throw fail();                   // the text ended inside a string
    }

    private Double readNumber() throws InvalidInputException {
        int start = pos;
        while (pos < text.length() && "+-0123456789.eE".indexOf(text.charAt(pos)) >= 0) { pos++; }
        try {
            return Double.valueOf(text.substring(start, pos));
        } catch (NumberFormatException e) {
            throw fail();               // also when no number was found
        }
    }
}
