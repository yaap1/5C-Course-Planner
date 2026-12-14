import java.util.ArrayList;

/**
 * Builds an 8-semester plan from a major/minor foundation plus one track.
 * Excludes completed courses and orders remaining courses using
 * PrerequisiteGraph and StudentProgress. Does not pack GEs
 * or check section time conflicts.
 *
 * @author Franklyn Forson
 * @author Ohemaa Premuh (Personalized schedule generation using completed
 * courses, improved prerequisite checking)
 */
public class ScheduleGenerator {
    private static final int SEMESTER_COUNT = 8;

    private PrerequisiteGraph prerequisites;
    private ArrayList<Course> lastUnplaced;

    /**
     * Creates a generator that consults the given prerequisite graph.
     *
     * @param prerequisites the loaded PrerequisiteGraph (may be empty)
     */
    public ScheduleGenerator(PrerequisiteGraph prerequisites) {
        this.prerequisites = prerequisites;
        this.lastUnplaced = new ArrayList<>();
    }

    /**
     * Courses that could not be placed in any of the eight semesters
     * during the most recent generate call.
     *
     * @return a copy of the unplaced list
     */
    public ArrayList<Course> getLastUnplaced() {
        return new ArrayList<>(lastUnplaced);
    }

    /**
     * Returns a display label for semester index 0..7.
     *
     * @param semesterIndex zero-based semester index
     * @return label such as "Year 1 Fall"
     * @throws IllegalArgumentException if the index is out of range
     */
    public static String semesterLabel(int semesterIndex) {
        if (semesterIndex < 0 || semesterIndex >= SEMESTER_COUNT) {
            throw new IllegalArgumentException("Semester index out of range: " + semesterIndex);
        }

        // Calculate the year and determine whether the semester is Fall or Spring
        int year = (semesterIndex / 2) + 1;
        String term = (semesterIndex % 2 == 0) ? "Fall" : "Spring";
        return "Year " + year + " " + term;
    }

    /**
     * Builds an eight-semester plan for the program's foundation plus the
     * selected track, packing at most maxPerSemester courses per term.
     *
     * @param program the major or minor
     * @param trackIndex zero-based track index
     * @param maxPerSemester maximum major/minor courses in one semester
     * @param student the student's completed course tracker
     * 
     * @return exactly eight semester lists (some may be empty)
     * 
     * @throws IllegalArgumentException if the track index or load is invalid
     */
    public ArrayList<ArrayList<Course>> generate(Major program, int trackIndex, int maxPerSemester, StudentProgress student) {
        
        // Check that the maximum course load and track index are valid
        if (maxPerSemester < 1) {
            throw new IllegalArgumentException("maxPerSemester must be at least 1.");
        }
        if (trackIndex < 0 || trackIndex >= program.getTrackCount()) {
            throw new IllegalArgumentException("Invalid track index: " + trackIndex);
        }

        // Reset the unplaced courses and collect all foundation and track courses
        lastUnplaced = new ArrayList<>();
        ArrayList<Course> remaining = collectPlanCourses(program, trackIndex);
        // Remove courses the student has already completed
        for (int i = remaining.size() - 1; i >= 0; i--) {
            if (student.hasCompletedCourse(remaining.get(i).getCourseCode())) {
                remaining.remove(i);
            }
        }

        // Include courses the student has already completed.
        ArrayList<String> plannedCodes = new ArrayList<>(student.getCompletedCourses());
        ArrayList<ArrayList<Course>> semesters = new ArrayList<>();
        for (int i = 0; i < SEMESTER_COUNT; i++) {
            semesters.add(new ArrayList<Course>());
        }

        for (int sem = 0; sem < SEMESTER_COUNT; sem++) {
            ArrayList<Course> semester = semesters.get(sem);
            // Readiness uses only earlier semesters so a course and its
            // prerequisite are never packed into the same term
            ArrayList<String> priorCodes = new ArrayList<>(plannedCodes);
            int remainingSemesters = SEMESTER_COUNT - sem;
            // Spread courses across the full 4 years instead of filling
            // early terms to the max and leaving later years empty
            int target = 0;
            if (!remaining.isEmpty()) {
                int evenly = (remaining.size() + remainingSemesters - 1) / remainingSemesters;
                target = Math.min(maxPerSemester, Math.max(1, evenly));
            }

            // Continue adding courses until the target is reached or no more
            // courses have their prerequisites satisfied
            boolean placedSomething = true;
            while (semester.size() < target && placedSomething) {
                placedSomething = false;
                for (int i = 0; i < remaining.size(); i++) {
                    Course candidate = remaining.get(i);

                    // If the course is ready, add it to the semester and remove
                    // it from the list of remaining courses
                    if (isReady(candidate, priorCodes)) {
                        semester.add(candidate);
                        plannedCodes.add(candidate.getCourseCode());
                        remaining.remove(i);
                        placedSomething = true;
                        break;
                    }
                }
            }
        }
        
        // Save any courses that could not be scheduled and return the completed plan
        lastUnplaced = new ArrayList<>(remaining);
        return semesters;
    }

    /**
     * Combines foundation and track courses and avoids duplicate course codes
     *
     * @param program the selected major or minor
     * @param trackIndex the index of the selected track
     * @return a list of distinct foundation and track courses
     */
    private ArrayList<Course> collectPlanCourses(Major program, int trackIndex) {
        ArrayList<Course> plan = new ArrayList<>();
        ArrayList<String> seen = new ArrayList<>();
        for (Course course : program.getFoundationCourses()) {
            if (!seen.contains(course.getCourseCode())) {
                plan.add(course);
                seen.add(course.getCourseCode());
            }
        }
        for (Course course : program.getTrackCourses(trackIndex)) {
            if (!seen.contains(course.getCourseCode())) {
                plan.add(course);
                seen.add(course.getCourseCode());
            }
        }
        return plan;
    }

    /**
     * Checks whether all recorded prerequisite groups for a course are satisfied
     * Courses without recorded prerequisite data are allowed
     *
     * @param course the course being checked
     * @param plannedCodes the codes of completed courses and courses
     *                     scheduled in earlier semesters
     * @return true if the course can be scheduled, false otherwise
     */
    private boolean isReady(Course course, ArrayList<String> plannedCodes) {

        // get the prerequisite groups for the course
        ArrayList<ArrayList<String>> groups = prerequisites.getPrerequisiteGroups(course.getCourseCode());

        // Allow courses that have no recorded prerequisite information
        if (groups.isEmpty()) {
            return true;
        }

        // Every prerequisite group must be satisfied before the course can be scheduled
        for (ArrayList<String> group : groups) {
            if (!groupSatisfied(group, plannedCodes)) {
                return false;
            }
        }
        return true;
    }

    /**
     * Checks whether at least one course in a prerequisite group has been
     * completed or scheduled in an earlier semester.
     *
     * @param group the list of course codes in the prerequisite group
     * @param plannedCodes the codes of completed courses and courses
     *                     scheduled in earlier semesters
     * @return true if at least one prerequisite is satisfied, false otherwise
     */
    private boolean groupSatisfied(ArrayList<String> group, ArrayList<String> plannedCodes) {
        for (String prerequisite : group) {
            if (plannedCodes.contains(prerequisite)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Retrieves the course codes from a list of courses.
     *
     * @param courses the list of Course objects
     * @return a list containing the course codes
     */
    private static ArrayList<String> codes(ArrayList<Course> courses) {
        ArrayList<String> result = new ArrayList<>();
        for (Course course : courses) {
            result.add(course.getCourseCode());
        }
        return result;
    }

    /**
     * Smoke tests over a tiny in-memory major and prerequisite graph.
     * @param args command-line arguments (not used)
     */
    public static void main(String[] args) {
        // Create a test prerequisite graph where A must be taken before B, and B must be taken before C
        PrerequisiteGraph graph = new PrerequisiteGraph();
        graph.addCourse("TESTA");
        graph.addEdge("TESTB", 1, "TESTA");
        graph.addEdge("TESTC", 1, "TESTB");

        Course a = new Course("TESTA", "Course A", "TEST", "PO", "", new ArrayList<String>());
        Course b = new Course("TESTB", "Course B", "TEST", "PO", "", new ArrayList<String>());
        Course c = new Course("TESTC", "Course C", "TEST", "PO", "", new ArrayList<String>());

        // Create a sample major with foundation and track courses
        Major major = new Major("Test Major");
        major.addFoundationCourse(a);
        major.addFoundationCourse(b);
        ArrayList<Course> track = new ArrayList<>();
        track.add(c);
        major.addTrack("Track", "Test track", track);

        ScheduleGenerator generator = new ScheduleGenerator(graph);
        StudentProgress student = new StudentProgress();

        // Test schedule generation with a maximum of one course per semester
        ArrayList<ArrayList<Course>> onePer = generator.generate(major, 0, 1, student);
        System.out.println("max1 sem0 -> " + codes(onePer.get(0)) + " (expect [TESTA])");
        System.out.println("max1 sem1 -> " + codes(onePer.get(1)) + " (expect [TESTB])");
        System.out.println("max1 sem2 -> " + codes(onePer.get(2)) + " (expect [TESTC])");
        System.out.println("max1 empty tail -> " + onePer.get(7).size() + " (expect 0)");
        System.out.println("max1 unplaced -> " + generator.getLastUnplaced().size() + " (expect 0)");
        System.out.println("label0 -> " + semesterLabel(0) + " (expect Year 1 Fall)");
        System.out.println("label7 -> " + semesterLabel(7) + " (expect Year 4 Spring)");

        // Test that prerequisites are respected even when two courses are allowed per semester
        ArrayList<ArrayList<Course>> twoPer = generator.generate(major, 0, 2, student);
        System.out.println("max2 sem0 -> " + codes(twoPer.get(0)) + " (expect [TESTA])");
        System.out.println("max2 sem1 -> " + codes(twoPer.get(1)) + " (expect [TESTB])");
        System.out.println("max2 sem2 -> " + codes(twoPer.get(2)) + " (expect [TESTC])");

        // Unsatisfied external prerequisite should block placement
        PrerequisiteGraph external = new PrerequisiteGraph();
        external.addEdge("TESTD", 1, "OUTSIDE");
        Course d = new Course("TESTD", "Course D", "TEST", "PO", "", new ArrayList<String>());
        Major externalMajor = new Major("External");
        externalMajor.addFoundationCourse(d);
        ArrayList<Course> emptyTrack = new ArrayList<>();
        emptyTrack.add(d);
        externalMajor.addTrack("Only", "one course", new ArrayList<Course>());
        // Track with no extra courses — foundation alone via empty track courses still needs a track.
        // Re-add D only on foundation; track empty list is allowed.
        ScheduleGenerator gen2 = new ScheduleGenerator(external);
        ArrayList<ArrayList<Course>> extPlan = gen2.generate(externalMajor, 0, 4, student);
        System.out.println("external prereq sem0 -> " + codes(extPlan.get(0)) + " (expect [])");
        System.out.println("external prereq unplaced -> " + gen2.getLastUnplaced().size() + " (expect 1)");

        // Test that completed courses are excluded from the schedule but still count toward satisfying prerequisites
        student.addCompletedCourse("TESTA");

        ArrayList<ArrayList<Course>> personalized =
                generator.generate(major, 0, 4, student);

        System.out.println("personalized sem0 -> " + codes(personalized.get(0)) + " (expect [TESTB])");

        System.out.println("personalized sem1 -> " + codes(personalized.get(1)) + " (expect [TESTC])");

        System.out.println("personalized unplaced -> " + generator.getLastUnplaced().size() + " (expect 0)");

        // Test that invalid course loads and track indices throw exceptions.
        try {
            generator.generate(major, 0, 0, student);
            System.out.println("max0 threw -> false (expect true)");
        } catch (IllegalArgumentException exception) {
            System.out.println("max0 threw -> true (expect true)");
        }
        try {
            generator.generate(major, -1, 4, student);
            System.out.println("bad track threw -> false (expect true)");
        } catch (IllegalArgumentException exception) {
            System.out.println("bad track threw -> true (expect true)");
        }
    }
}
