package gradetrack.storage;

import gradetrack.exception.InvalidInputException;
import gradetrack.model.Assessment;
import gradetrack.model.Course;

import java.io.File;
import java.io.IOException;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * FILE HANDLING: saves and loads every course in a plain text file. One line per record,
 * fields separated by "|" and URL-encoded, so names can contain any character.
 *   COURSE|name|credits
 *   WEIGHT|category|percent
 *   ITEM|category|name|score (or -)|max
 */
public class FileManager {

    public static void save(List<Course> courses, File file) throws IOException {
        String nl = System.lineSeparator();
        StringBuilder text = new StringBuilder();
        for (Course c : courses) {
            text.append("COURSE|" + URLEncoder.encode(c.getName(), "UTF-8") + "|" + c.getCredits() + nl);
            for (Map.Entry<String, Double> w : c.getWeights().entrySet()) {
                text.append("WEIGHT|" + URLEncoder.encode(w.getKey(), "UTF-8") + "|" + w.getValue() + nl);
            }
            for (Assessment a : c.getItems()) {
                String score = "-";
                if (a.isGraded()) { score = String.valueOf(a.getScore()); }
                text.append("ITEM|" + URLEncoder.encode(a.getCategory(), "UTF-8") + "|"
                        + URLEncoder.encode(a.getName(), "UTF-8") + "|" + score + "|" + a.getMax() + nl);
            }
        }
        file.getAbsoluteFile().getParentFile().mkdirs();   // create the folder if needed
        Files.write(file.toPath(), text.toString().getBytes("UTF-8"));
    }

    /** Reads the courses back. A damaged line is skipped instead of crashing the program. */
    public static List<Course> load(File file) throws IOException {
        List<Course> courses = new ArrayList<>();
        String text = new String(Files.readAllBytes(file.toPath()), "UTF-8");
        Course current = null;
        for (String line : text.split("\r?\n")) {
            String[] p = line.split("\\|", -1);
            try {
                if (p[0].equals("COURSE") && p.length >= 3) {
                    current = new Course(URLDecoder.decode(p[1], "UTF-8"), Double.parseDouble(p[2]));
                    courses.add(current);
                } else if (p[0].equals("WEIGHT") && p.length >= 3 && current != null) {
                    current.setWeight(URLDecoder.decode(p[1], "UTF-8"), Double.parseDouble(p[2]));
                } else if (p[0].equals("ITEM") && p.length >= 5 && current != null) {
                    Double score = null;
                    if (!p[3].equals("-")) { score = Double.valueOf(p[3]); }
                    current.addAssessment(URLDecoder.decode(p[1], "UTF-8"), URLDecoder.decode(p[2], "UTF-8"),
                            score, Double.parseDouble(p[4]));
                }
            } catch (InvalidInputException | NumberFormatException e) {
                // damaged line: skip it and keep reading
            }
        }
        return courses;
    }
}
