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
}