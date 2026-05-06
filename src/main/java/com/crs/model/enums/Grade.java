package com.crs.model.enums;

/**
 * Letter grades on the standard 4.0 GPA scale.
 *
 * <p>The grade point and pass/fail flag are the source of truth for CGPA
 * computation in {@link com.crs.service.EligibilityService}. Storing them on the
 * enum avoids scattering 4.0/3.7/3.3 magic numbers across the codebase.
 *
 * <p>Pass threshold: a grade is considered a "pass" if its grade point is &ge; 2.0
 * (i.e. C or better). This matches the assignment's stated progression rule.
 */
public enum Grade {
    A_PLUS ("A+", 4.0),
    A      ("A",  4.0),
    A_MINUS("A-", 3.7),
    B_PLUS ("B+", 3.3),
    B      ("B",  3.0),
    B_MINUS("B-", 2.7),
    C_PLUS ("C+", 2.3),
    C      ("C",  2.0),
    C_MINUS("C-", 1.7),
    D_PLUS ("D+", 1.3),
    D      ("D",  1.0),
    F      ("F",  0.0);

    private final String label;
    private final double gradePoint;

    Grade(String label, double gradePoint) {
        this.label = label;
        this.gradePoint = gradePoint;
    }

    public String label() {
        return label;
    }

    public double gradePoint() {
        return gradePoint;
    }

    /** A grade is a pass if its grade point is at least 2.0 (C or better). */
    public boolean isPass() {
        return gradePoint >= 2.0;
    }

    public boolean isFail() {
        return !isPass();
    }

    /** Parse a grade from its label (e.g. "A-", "B+"). Case-insensitive. Throws if unknown. */
    public static Grade fromLabel(String label) {
        if (label == null) {
            throw new IllegalArgumentException("grade label must not be null");
        }
        String normalised = label.trim().toUpperCase();
        for (Grade g : values()) {
            if (g.label.equalsIgnoreCase(normalised)) {
                return g;
            }
        }
        throw new IllegalArgumentException("unknown grade: " + label);
    }
}
