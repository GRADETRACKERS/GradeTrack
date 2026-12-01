package gradetrack.model;

import gradetrack.exception.DuplicateEntryException;
import gradetrack.exception.InvalidInputException;
import gradetrack.logic.GradeCalculator;
import gradetrack.storage.FileManager;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/** All the courses (an ArrayList) with searching, sorting and saving. */
public class GradeBook {
    public static final String SORT_ADDED = "Order added";
    public static final String SORT_NAME = "Name (A-Z)";
    public static final String SORT_GRADE = "Grade (high to low)";

    private List<Course> courses = new ArrayList<>();
    private File file;

    public GradeBook(File file) { this.file = file; }

    /** Loads the saved file, or the sample courses on the very first run. */
    public void load() throws IOException {
        courses.clear();
        if (file.exists()) { courses.addAll(FileManager.load(file)); } else { addSamples(); }
    }

    public void save() throws IOException { FileManager.save(courses, file); }

    public List<Course> getCourses() { return new ArrayList<>(courses); }

    public void removeCourse(Course c) { courses.remove(c); }

    public void addCourse(Course c) throws DuplicateEntryException {
        if (findByName(c.getName()) != null) { throw new DuplicateEntryException("That course already exists.", c.getName()); }
        courses.add(c);
    }

    public Course findById(String id) {
        for (Course c : courses) {
            if (c.getId().equals(id)) { return c; }
        }
        return null;
    }

    public Course findByName(String name) {
        for (Course c : courses) {
            if (c.getName().equalsIgnoreCase(name)) { return c; }
        }
        return null;
    }

    /** SEARCH by name, then SORT by name or by current grade. */
    public List<Course> search(String keyword, String sortMode) {
        String k = "";
        if (keyword != null) { k = keyword.trim().toLowerCase(); }
        List<Course> out = new ArrayList<>();
        for (Course c : courses) {
            if (c.getName().toLowerCase().contains(k)) { out.add(c); }
        }
        for (int i = 0; i < out.size() - 1; i++) {            // bubble sort: swap neighbours in the wrong order
            for (int j = 0; j < out.size() - 1 - i; j++) {
                if (mustSwap(out.get(j), out.get(j + 1), sortMode)) {
                    Course temp = out.get(j);
                    out.set(j, out.get(j + 1));
                    out.set(j + 1, temp);
                }
            }
        }
        return out;   // SORT_ADDED never swaps, so the order created stays
    }

    /** True when course a must go after course b. */
    private boolean mustSwap(Course a, Course b, String sortMode) {
        if (SORT_NAME.equals(sortMode)) { return a.getName().compareToIgnoreCase(b.getName()) > 0; }
        if (SORT_GRADE.equals(sortMode)) {
            Double gradeA = GradeCalculator.stats(a).grade;
            Double gradeB = GradeCalculator.stats(b).grade;
            if (gradeA == null) { return gradeB != null; }          // courses without a grade go last
            return gradeB != null && gradeB > gradeA;               // best grade first
        }
        return false;
    }

    private void addSamples() {
        try {
            Course physics = new Course("Physics 101", 4);
            physics.setWeight("Quiz", 20);
            physics.setWeight("Test", 20);
            physics.setWeight("Examination", 40);
            physics.setWeight("Laboratory", 20);
            physics.addAssessment(new Quiz("Quiz 1", 18.0, 20));
            physics.addAssessment(new Quiz("Quiz 2", 16.0, 20));
            physics.addAssessment(new Test("Test 1", 42.0, 50));
            physics.addAssessment(new Laboratory("Lab 1", 45.0, 50));
            physics.addAssessment(new Examination("Final exam", null, 100));   // not graded yet

            Course calculus = new Course("Calculus II", 3);
            calculus.addAssessment(new Quiz("Quiz 1", 45.0, 50));
            calculus.addAssessment(new Test("Test 1", 83.0, 100));
            calculus.addAssessment(new Examination("Final exam", null, 100));

            Course programming = new Course("Intro to Programming");   // overloaded constructor: 3 credits
            programming.addAssessment(new Quiz("Quiz 1", 90.0, 100));
            programming.addAssessment(new Test("Test 1", 85.0, 100));
            programming.addAssessment(new Examination("Final exam", 89.0, 100));

            courses.add(physics);
            courses.add(calculus);
            courses.add(programming);
        } catch (InvalidInputException e) {
            throw new IllegalStateException("Sample data is invalid");
        }
    }
}
