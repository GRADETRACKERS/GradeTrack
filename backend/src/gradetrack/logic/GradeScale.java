package gradetrack.logic;

import gradetrack.model.Course;

import java.util.List;

/** The school grading scale (1.00 is the highest) and the GPA formula. */
public class GradeScale {
    public static final int PASSING_MARK = 75;

    // Three arrays that go together: the same position in each array is one row of the scale.
    private static final int[] LOWEST_PERCENT = {97, 94, 91, 88, 85, 82, 79, 76, 75, 0};
    private static final double[] GRADE = {1.00, 1.25, 1.50, 1.75, 2.00, 2.25, 2.50, 2.75, 3.00, 5.00};
    private static final String[] DESCRIPTION = {"Excellent", "Excellent", "Very Good", "Very Good", "Good",
        "Good", "Satisfactory", "Passing", "Passing", "Failed"};

    /** The first row whose lowest percent is reached. */
    private static int rowOf(double percent) {
        for (int i = 0; i < LOWEST_PERCENT.length; i++) {
            if (percent >= LOWEST_PERCENT[i]) { return i; }
        }
        return LOWEST_PERCENT.length - 1;
    }

    public static double points(double percent) { return GRADE[rowOf(percent)]; }

    public static String describe(double percent) { return DESCRIPTION[rowOf(percent)]; }

    // Initial grade (total score per component) -> final grade: final = initial x 0.625 + 37.5
    public static final double BASE = 37.5;
    public static final double FACTOR = 0.625;

    public static double finalGrade(double initial) { return initial * FACTOR + BASE; }

    /** The initial grade that gives this final grade (the reverse of finalGrade). */
    public static double initialFor(double finalGrade) { return (finalGrade - BASE) / FACTOR; }

    /** Snaps a GPA to the nearest grade of the scale (1.00, 1.25 ... 3.00, 5.00); 1.98 becomes 2.00. */
    public static double roundToScale(double gpa) {
        double best = GRADE[0];
        for (double g : GRADE) {
            if (Math.abs(g - gpa) <= Math.abs(best - gpa)) { best = g; }   // a tie goes to the higher number
        }
        return best;
    }

    /** GPA weighted by credits using each course's final grade, NaN when no course has a grade yet. Not rounded. */
    public static double weightedAverage(List<Course> courses) {
        double totalPoints = 0;
        double totalCredits = 0;
        for (Course c : courses) {
            Double grade = GradeCalculator.stats(c).finalGrade;
            if (grade != null) {
                totalPoints += points(grade) * c.getCredits();
                totalCredits += c.getCredits();
            }
        }
        if (totalCredits == 0) { return Double.NaN; }
        return totalPoints / totalCredits;
    }

    /** The GPA shown to the student: the credit-weighted average snapped to the scale, or NaN. */
    public static double gpa(List<Course> courses) {
        double avg = weightedAverage(courses);
        if (Double.isNaN(avg)) { return Double.NaN; }
        return roundToScale(avg);
    }
}
