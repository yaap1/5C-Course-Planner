import java.util.HashSet;

/**
 * Stores and manages the courses a student has completed.
 * @author Ohemaa Yaa Premuh
 */
public class StudentProgress {

    private HashSet<String> completedCourses;

    /**
     * Creates a student progress tracker with no completed courses.
     */
    public StudentProgress() {
        completedCourses = new HashSet<>();
    }

    /**
     * Adds a course to the student's completed courses.
     *
     * @param code the course code to add
     * @return true if the course was added, false if already completed
     */
    public boolean addCompletedCourse(String code) {
        return completedCourses.add(code);
    }

    /**
     * Removes a course from the student's completed courses.
     *
     * @param code the course code to remove
     * @return true if the course was removed, false if it was not present
     */
    public boolean removeCompletedCourse(String code) {
        return completedCourses.remove(code);
    }

    /**
     * Checks whether the student has completed a particular course.
     *
     * @param code the course code to check
     * @return true if the course has been completed, false otherwise
     */
    public boolean hasCompletedCourse(String code) {
        return completedCourses.contains(code);
    }

    /**
     * Returns a copy of the student's completed courses.
     *
     * @return a HashSet containing all completed course codes
     */
    public HashSet<String> getCompletedCourses() {
        return new HashSet<>(completedCourses); //return a copy so other classes cant modify the original hashset
    }

    /**
     * Tests the completed course management methods.
     *
     * @param args command-line arguments (not used)
     */
    public static void main(String[] args) {
        StudentProgress student = new StudentProgress();

        // Testing adding courses
        System.out.println(student.addCompletedCourse("CSCI051 PO")); // true
        System.out.println(student.addCompletedCourse("CSCI062 PO")); // true

        // Testing adding a duplicate
        System.out.println(student.addCompletedCourse("CSCI051 PO")); // false

        // Testing checking completed courses
        System.out.println(student.hasCompletedCourse("CSCI051 PO")); // true
        System.out.println(student.hasCompletedCourse("CSCI140 PO")); // false

        // Testing removing courses
        System.out.println(student.removeCompletedCourse("CSCI051 PO")); // true
        System.out.println(student.removeCompletedCourse("CSCI051 PO")); // false

        // Testing retrieving completed courses
        System.out.println(student.getCompletedCourses());

        // Testing defensive copying
        student.getCompletedCourses().clear();
        System.out.println(student.getCompletedCourses());
    }
}