import java.util.ArrayList;

/**
 * Builds an 8-semester plan from a major/minor foundation plus one track.
 * Orders courses using PrerequisiteGraph when data exists. Does not pack GEs
 * or check section time conflicts.
 *
 * @author Franklyn Forson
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
     * @return exactly eight semester lists (some may be empty)
     * @throws IllegalArgumentException if the track index or load is invalid
     */
    public ArrayList<ArrayList<Course>> generate(Major program, int trackIndex,
                                                 int maxPerSemester) {
        if (maxPerSemester < 1) {
            throw new IllegalArgumentException("maxPerSemester must be at least 1.");
        }
        if (trackIndex < 0 || trackIndex >= program.getTrackCount()) {
            throw new IllegalArgumentException("Invalid track index: " + trackIndex);
        }

        lastUnplaced = new ArrayList<>();
        ArrayList<Course> remaining = collectPlanCourses(program, trackIndex);
        ArrayList<String> planCodes = new ArrayList<>();
        for (Course course : remaining) {
            planCodes.add(course.getCourseCode());
        }

        ArrayList<String> plannedCodes = new ArrayList<>();
        ArrayList<ArrayList<Course>> semesters = new ArrayList<>();
        for (int i = 0; i < SEMESTER_COUNT; i++) {
            semesters.add(new ArrayList<Course>());
        }

        for (int sem = 0; sem < SEMESTER_COUNT; sem++) {
            ArrayList<Course> semester = semesters.get(sem);
            // Readiness uses only earlier semesters so a course and its
            // prerequisite are never packed into the same term.
            ArrayList<String> priorCodes = new ArrayList<>(plannedCodes);
            int remainingSemesters = SEMESTER_COUNT - sem;
            // Spread courses across the full 4 years instead of filling
            // early terms to the max and leaving later years empty.
            int target = 0;
            if (!remaining.isEmpty()) {
                int evenly = (remaining.size() + remainingSemesters - 1) / remainingSemesters;
                target = Math.min(maxPerSemester, Math.max(1, evenly));
            }

            boolean placedSomething = true;
            while (semester.size() < target && placedSomething) {
                placedSomething = false;
                for (int i = 0; i < remaining.size(); i++) {
                    Course candidate = remaining.get(i);
                    if (isReady(candidate, priorCodes, planCodes)) {
                        semester.add(candidate);
                        plannedCodes.add(candidate.getCourseCode());
                        remaining.remove(i);
                        placedSomething = true;
                        break;
                    }
                }
            }
        }

        lastUnplaced = new ArrayList<>(remaining);
        return semesters;
    }

    /**
     * Unions foundation then track courses, skipping duplicate course codes.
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
     * True when every AND-group of prerequisites is satisfied by planned
     * courses, or only references courses outside this plan (assumed done).
     */
    private boolean isReady(Course course, ArrayList<String> plannedCodes,
                            ArrayList<String> planCodes) {
        ArrayList<ArrayList<String>> groups =
                prerequisites.getPrerequisiteGroups(course.getCourseCode());
        if (groups.isEmpty()) {
            return true;
        }
        for (ArrayList<String> group : groups) {
            if (!groupSatisfied(group, plannedCodes, planCodes)) {
                return false;
            }
        }
        return true;
    }

    /**
     * A group is satisfied if any member is already planned, or if no member
     * appears in the plan course set (external prerequisite).
     */
    private boolean groupSatisfied(ArrayList<String> group,
                                   ArrayList<String> plannedCodes,
                                   ArrayList<String> planCodes) {
        boolean anyInPlan = false;
        for (String prerequisite : group) {
            if (plannedCodes.contains(prerequisite)) {
                return true;
            }
            if (planCodes.contains(prerequisite)) {
                anyInPlan = true;
            }
        }
        return !anyInPlan;
    }

    /**
     * Smoke tests over a tiny in-memory major and prerequisite graph.
     */
    public static void main(String[] args) {
        PrerequisiteGraph graph = new PrerequisiteGraph();
        graph.addCourse("TESTA");
        graph.addEdge("TESTB", 1, "TESTA");
        graph.addEdge("TESTC", 1, "TESTB");

        Course a = new Course("TESTA", "Course A", "TEST", "PO", "", new ArrayList<String>());
        Course b = new Course("TESTB", "Course B", "TEST", "PO", "", new ArrayList<String>());
        Course c = new Course("TESTC", "Course C", "TEST", "PO", "", new ArrayList<String>());

        Major major = new Major("Test Major");
        major.addFoundationCourse(a);
        major.addFoundationCourse(b);
        ArrayList<Course> track = new ArrayList<>();
        track.add(c);
        major.addTrack("Track", "Test track", track);

        ScheduleGenerator generator = new ScheduleGenerator(graph);

        ArrayList<ArrayList<Course>> onePer = generator.generate(major, 0, 1);
        System.out.println("max1 sem0 -> " + codes(onePer.get(0)) + " (expect [TESTA])");
        System.out.println("max1 sem1 -> " + codes(onePer.get(1)) + " (expect [TESTB])");
        System.out.println("max1 sem2 -> " + codes(onePer.get(2)) + " (expect [TESTC])");
        System.out.println("max1 empty tail -> " + onePer.get(7).size() + " (expect 0)");
        System.out.println("max1 unplaced -> " + generator.getLastUnplaced().size() + " (expect 0)");
        System.out.println("label0 -> " + semesterLabel(0) + " (expect Year 1 Fall)");
        System.out.println("label7 -> " + semesterLabel(7) + " (expect Year 4 Spring)");

        ArrayList<ArrayList<Course>> twoPer = generator.generate(major, 0, 2);
        System.out.println("max2 sem0 -> " + codes(twoPer.get(0)) + " (expect [TESTA])");
        System.out.println("max2 sem1 -> " + codes(twoPer.get(1)) + " (expect [TESTB])");
        System.out.println("max2 sem2 -> " + codes(twoPer.get(2)) + " (expect [TESTC])");

        // External prereq only: should not block placement.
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
        ArrayList<ArrayList<Course>> extPlan = gen2.generate(externalMajor, 0, 4);
        System.out.println("external prereq sem0 -> " + codes(extPlan.get(0)) + " (expect [TESTD])");

        try {
            generator.generate(major, 0, 0);
            System.out.println("max0 threw -> false (expect true)");
        } catch (IllegalArgumentException exception) {
            System.out.println("max0 threw -> true (expect true)");
        }
        try {
            generator.generate(major, -1, 4);
            System.out.println("bad track threw -> false (expect true)");
        } catch (IllegalArgumentException exception) {
            System.out.println("bad track threw -> true (expect true)");
        }
    }

    private static ArrayList<String> codes(ArrayList<Course> courses) {
        ArrayList<String> result = new ArrayList<>();
        for (Course course : courses) {
            result.add(course.getCourseCode());
        }
        return result;
    }
}
