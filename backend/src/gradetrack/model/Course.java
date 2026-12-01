package gradetrack.model;

import gradetrack.exception.InvalidInputException;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** A subject: its credits, the weight of each category and all of its assessments. */
public class Course {
    private static final String[] BUILT_IN = {"Quiz", "Test", "Examination", "Laboratory"};   // STATIC member
    private static int nextId = 1;                                                           // STATIC member

    private String id;
    private String name;
    private double credits;
    private Map<String, Double> weights = new LinkedHashMap<>();   // category -> percent
    private List<Assessment> items = new ArrayList<>();

    public Course(String name, double credits) throws InvalidInputException {
        this.id = "c" + nextId;
        nextId++;
        setName(name);
        setCredits(credits);
        weights.put("Quiz", 20.0);
        weights.put("Test", 30.0);
        weights.put("Examination", 50.0);
        weights.put("Laboratory", 0.0);
    }

    /** CONSTRUCTOR OVERLOADING: credits default to 3. */
    public Course(String name) throws InvalidInputException { this(name, 3); }

    public String getId() { return id; }
    public String getName() { return name; }
    public double getCredits() { return credits; }
    public List<Assessment> getItems() { return new ArrayList<>(items); }            // a copy, so the real list is safe
    public Map<String, Double> getWeights() { return new LinkedHashMap<>(weights); }

    public void setName(String name) throws InvalidInputException {
        if (name == null || name.trim().isEmpty()) { throw new InvalidInputException("Enter a subject name."); }
        this.name = name.trim();
    }

    public void setCredits(double credits) throws InvalidInputException {
        if (Double.isNaN(credits) || credits < 0) { throw new InvalidInputException("Credits must be 0 or more."); }
        this.credits = credits;
    }

    public void setWeight(String category, double weight) throws InvalidInputException {
        if (Double.isNaN(weight) || weight < 0) { throw new InvalidInputException("Weight must be 0 or more."); }
        weights.put(category, weight);
    }

    public double getWeight(String category) {
        if (!weights.containsKey(category)) { return 0; }
        return weights.get(category);
    }

    /** METHOD OVERLOADING (1 of 2): add an object that was already built. */
    public void addAssessment(Assessment a) {
        items.add(a);
        if (!weights.containsKey(a.getCategory())) { weights.put(a.getCategory(), 0.0); }   // a new custom type starts at 0%
    }

    /** METHOD OVERLOADING (2 of 2): build the right kind of assessment from raw values. */
    public void addAssessment(String category, String name, Double score, double max) throws InvalidInputException {
        addAssessment(Assessment.create(category, name, score, max));
    }

    public void removeAssessment(Assessment a) { items.remove(a); }

    public Assessment findItem(String itemId) {
        for (Assessment a : items) {
            if (a.getId().equals(itemId)) { return a; }
        }
        return null;
    }

    /** SEARCH the scores by name or type, then SORT them by "name", "type" or "score" (best first). */
    public List<Assessment> searchItems(String keyword, String sortMode) {
        String k = "";
        if (keyword != null) { k = keyword.trim().toLowerCase(); }
        List<Assessment> out = new ArrayList<>();
        for (Assessment a : items) {
            if (a.getName().toLowerCase().contains(k) || a.getCategory().toLowerCase().contains(k)) { out.add(a); }
        }
        for (int i = 0; i < out.size() - 1; i++) {            // bubble sort: swap neighbours in the wrong order
            for (int j = 0; j < out.size() - 1 - i; j++) {
                if (mustSwap(out.get(j), out.get(j + 1), sortMode)) {
                    Assessment temp = out.get(j);
                    out.set(j, out.get(j + 1));
                    out.set(j + 1, temp);
                }
            }
        }
        return out;   // any other mode never swaps, so the order added stays
    }

    /** True when a must go after b. */
    private boolean mustSwap(Assessment a, Assessment b, String sortMode) {
        if ("name".equals(sortMode)) { return a.getName().compareToIgnoreCase(b.getName()) > 0; }
        if ("type".equals(sortMode)) { return a.getCategory().compareToIgnoreCase(b.getCategory()) > 0; }
        if ("score".equals(sortMode)) {
            if (!a.isGraded()) { return b.isGraded(); }            // not graded yet goes last
            return b.isGraded() && b.getPercent() > a.getPercent();
        }
        return false;
    }

    /** The built-in categories first, then every custom category used by this course. */
    public List<String> categories() {
        List<String> out = new ArrayList<>(Arrays.asList(BUILT_IN));
        for (Assessment a : items) {
            boolean found = false;
            for (String c : out) {
                if (c.equalsIgnoreCase(a.getCategory())) { found = true; }
            }
            if (!found) { out.add(a.getCategory()); }
        }
        return out;
    }

    /** Total score and total possible points of the graded work in one category: {score, max}. */
    public double[] totals(String category) {
        double score = 0;
        double max = 0;
        for (Assessment a : items) {
            if (a.getCategory().equalsIgnoreCase(category) && a.isGraded()) {
                score += a.getScore();
                max += a.getMax();
            }
        }
        return new double[] {score, max};
    }
}
