package gradetrack.logic;

import gradetrack.exception.InvalidInputException;

/** Input validation: turn text typed by the user into numbers, or throw a clear message. */
public class Validator {

    /** A required number. Blank text and non-numeric text give the same message. */
    public static double requireNumber(String text, String message) throws InvalidInputException {
        if (text == null) { throw new InvalidInputException(message); }
        double v;
        try {
            v = Double.parseDouble(text.trim());
        } catch (NumberFormatException e) {
            throw new InvalidInputException(message);
        }
        if (Double.isNaN(v) || Double.isInfinite(v)) { throw new InvalidInputException(message); }
        return v;
    }

    /** Turns a value from JSON (null, a number or text) into text. A whole number such as 3.0 becomes "3". */
    public static String asText(Object value) {
        if (value == null) { return ""; }
        if (value instanceof Number) {
            double d = ((Number) value).doubleValue();
            if (d == Math.rint(d) && Math.abs(d) < 1e15) { return String.valueOf((long) d); }
        }
        return String.valueOf(value);
    }

    /** NaN when the text is not a number, so the model's own setters give the message. */
    public static double numberOrNaN(String text) {
        if (text == null) { return Double.NaN; }
        try {
            double v = Double.parseDouble(text.trim());
            if (Double.isInfinite(v)) { return Double.NaN; }
            return v;
        } catch (NumberFormatException e) {
            return Double.NaN;
        }
    }
}
