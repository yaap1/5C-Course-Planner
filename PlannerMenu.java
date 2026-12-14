import java.util.ArrayList;
import java.util.Scanner;

/**
 * Runs the major, minor, track, course-search, prerequisite, and schedule menus.
 * Math major tracks follow the supplied catalog; other themes are suggestions.
 *
 * @author Andrey Motchenko
 * @author Franklyn Forson (Search menu and 4-year schedule generator)
 * @author Ohemaa Premuh (Instructor search menu, completed course tracking and management,
 * completed foundation and track progress tracking for majors and minors, 
 * prerequisite eligibility checking and adding the options to menu, DFS prerequisite chain)
 */
public class PlannerMenu {

    /**
     * Lets the user find a course by code or title, pick one from a numbered list,
     * and see its prerequisites. Entering zero returns to the main menu.
     *
     * @param keyboard the existing console-input Scanner
     * @param search the Search object built from the shared catalog
     * @param prerequisites the graph loaded from prerequisites.csv
     * @param student the student's progress tracker
     * 
     */
    private static void showPrerequisiteMenu(Scanner keyboard, Search search,
                                    PrerequisiteGraph prerequisites, StudentProgress student) {
    
        boolean looking = true;
        while (looking) {
            System.out.print("\nEnter a course code or title (e.g. 140 or algorithms), or 0 to go back: ");
            if (!keyboard.hasNextLine()) {
                return;
            }
            String query = keyboard.nextLine().trim();
            if (query.equals("0") || query.isEmpty()) {
                looking = false;
            } else {
                // Code matches first, then title matches that were not already found.
                ArrayList<Course> matches = search.searchByCourseCode(query);
                for (Course course : search.searchByTitle(query)) {
                    if (!matches.contains(course)) {
                        matches.add(course);
                    }
                }

                if (matches.isEmpty()) {
                    System.out.println("No Fall 2026 courses match \"" + query + "\".");
                } else {
                    System.out.println("\nMatching courses:");
                    for (int i = 0; i < matches.size(); i++) {
                        System.out.println((i + 1) + ". " + matches.get(i).getCourseCode()
                                + " - " + matches.get(i).getCourseName());
                    }
                    System.out.println("0. Search again");

                    int choice = readChoice(keyboard, matches.size());
                    if (choice != 0) {
                        // Menu choices start at 1; ArrayList indexes start at 0.
                        Course selected = matches.get(choice - 1);
                        String code = selected.getCourseCode();
                        System.out.println("\n" + selected.getCourseCode() + " - " + selected.getCourseName());
                        System.out.println("\nPrerequisite chain:");
                        System.out.println(prerequisites.describePrerequisiteChain(selected.getCourseCode()));

                        // Retrieve any additional prerequisite notes for the selected course
                        String notes = prerequisites.getNotes(selected.getCourseCode());

                        if (!notes.isEmpty()) {
                            System.out.println("Catalog notes:");
                            System.out.println(notes);
                            System.out.println();
                        }

                        // Check whether prerequisite information is available.
                        if (!prerequisites.isRecorded(code)) {
                            System.out.println("Eligibility: Unknown (no prerequisite data).");
                        } else if (prerequisites.meetsPrerequisites(code, student)) {
                            System.out.println("Eligibility: Recorded course prerequisites satisfied.");
                        } else {
                            System.out.println("Eligibility: Recorded course prerequisites not satisfied.");
                        }

                        System.out.println("Check catalog notes for additional requirements.");
                    }
                }
            }
        }
    }

    /**
     * Lets the user pick a program and track, then prints an 8-semester plan
     * of foundation + track courses ordered by prerequisites.
     *
     * @param keyboard the existing console-input Scanner
     * @param programs the loaded majors and minors
     * @param prerequisites the prerequisite graph (may be empty)
     * @param student the student's progress tracker
     * 
     */
    private static void showScheduleMenu(Scanner keyboard, ProgramCatalog programs,
                    PrerequisiteGraph prerequisites, StudentProgress student) {
        boolean generating = true;
        while (generating) {
            System.out.println("\nGenerate 4-year schedule:");
            System.out.println("1. Majors");
            System.out.println("2. Minors");
            System.out.println("3. Both");
            System.out.println("0. Back to main menu");

            int choice = readChoice(keyboard, 3);
            if (choice == 0) {
                generating = false;
            } else {
                // Determine whether to search for majors, minors or both
                String type = "All";
                if (choice == 1) {
                    type = "Major";
                } else if (choice == 2) {
                    type = "Minor";
                }

                System.out.print("Enter subject name (CS, math, econ), or press Enter for all: ");
                if (!keyboard.hasNextLine()) {
                    return;
                }
                String query = keyboard.nextLine();
                ArrayList<Major> matches = programs.searchPrograms(query, type);
                if (matches.isEmpty()) {
                    System.out.println("No matching majors or minors found.");
                } else {
                    showScheduleProgramPicker(keyboard, matches, prerequisites, student);
                }
            }
        }
    }

    /**
     * Lists matching programs, asks for a track, and prints the generated plan.
     *
     * @param keyboard the scanner used to read user input
     * @param matches the matching majors and minors
     * @param prerequisites the prerequisite graph
     * @param student the student's progress tracker
     */
    private static void showScheduleProgramPicker(Scanner keyboard, ArrayList<Major> matches,
                                    PrerequisiteGraph prerequisites, StudentProgress student) {
        System.out.println("\nMatching programs:");
        for (int i = 0; i < matches.size(); i++) {
            System.out.println((i + 1) + ". " + matches.get(i).getDisplayName());
        }
        System.out.println("0. Back");

        int choice = readChoice(keyboard, matches.size());
        if (choice == 0) {
            return;
        }

        // Retrieve the selected program and display its available tracks
        Major program = matches.get(choice - 1);
        System.out.println("\n" + program.getTrackHeading() + " for " + program.getDisplayName() + ":");
        for (int i = 0; i < program.getTrackCount(); i++) {
            System.out.println((i + 1) + ". " + program.getTrackName(i));
        }
        System.out.println("0. Cancel");

        int trackChoice = readChoice(keyboard, program.getTrackCount());
        if (trackChoice == 0) {
            return;
        }

        // Save the selected track for the program
        program.selectTrack(trackChoice - 1);
        int trackIndex = program.getSelectedTrackIndex();

        // Generate a personalized schedule with a maximum of four courses per semester
        ScheduleGenerator generator = new ScheduleGenerator(prerequisites);
        ArrayList<ArrayList<Course>> plan = generator.generate(program, trackIndex, 4, student);

        System.out.println("\n4-year schedule for " + program.getDisplayName()
                + " / " + program.getTrackName(trackIndex));
        System.out.println("Assumptions and limits:");
        System.out.println("- Includes major/minor foundation + selected track courses only.");
        System.out.println("- Previously completed courses are excluded from the schedule.");
        System.out.println("- Recorded prerequisites must be completed or scheduled in earlier semesters.");
        System.out.println("- Does not include GE requirements or courses taken out of curiosity.");
        System.out.println("- Assumes Fall 2026 catalog courses are offered every semester.");
        System.out.println("- Courses without recorded prerequisite data may still be scheduled.");
        System.out.println("- Additional requirements in catalog notes are not checked.");
        System.out.println("- Track lists are suggestions/summaries, not an official degree checklist.");
        System.out.println("- Time conflicts are not checked; courses are spread across 8 semesters (max 4 major/minor courses each).");
        System.out.println("- Empty semesters/years mean no major/minor classes that term (room for GEs / electives).");

        // Print year by year so a quiet year (common for minors) is obvious.
        for (int year = 0; year < 4; year++) {
            int fallIndex = year * 2;
            int springIndex = fallIndex + 1;
            ArrayList<Course> fall = plan.get(fallIndex);
            ArrayList<Course> spring = plan.get(springIndex);

            if (fall.isEmpty() && spring.isEmpty()) {
                System.out.println("\nYear " + (year + 1) + ": no major/minor classes this year");
            } else {
                printSemesterCourses(ScheduleGenerator.semesterLabel(fallIndex), fall);
                printSemesterCourses(ScheduleGenerator.semesterLabel(springIndex), spring);
            }
        }

        // Display any courses that could not be placed in the schedule
        ArrayList<Course> unplaced = generator.getLastUnplaced();
        if (!unplaced.isEmpty()) {
            System.out.println("\nCould not place:");
            System.out.println("These courses may have unsatisfied prerequisites or insufficient scheduling space.");
            for (Course course : unplaced) {
                System.out.println("  " + course.getCourseCode() + " - " + course.getCourseName());
            }
        }
    }

    /**
     * Prints one semester label and its courses, or a no-classes note if empty.
     *
     * @param label the semester label
     * @param courses the courses scheduled for the semester
     */
    private static void printSemesterCourses(String label, ArrayList<Course> courses) {
        System.out.println("\n" + label + ":");
        if (courses.isEmpty()) {
            System.out.println("  No major/minor classes this semester");
        } else {
            for (Course course : courses) {
                System.out.println("  " + course.getCourseCode() + " - " + course.getCourseName());
            }
        }
    }

    /**
     * Opens the major/minor filter and subject-name search.
     *
     * @param keyboard the scanner used to read user input
     * @param programs the catalog of majors and minors
     */
    private static void showProgramMenu(Scanner keyboard, ProgramCatalog programs) {
        boolean browsing = true;
        while (browsing) {
            System.out.println("\nBrowse/search programs:");
            System.out.println("1. Majors");
            System.out.println("2. Minors");
            System.out.println("3. Both");
            System.out.println("0. Back to main menu");

            int choice = readChoice(keyboard, 3);
            if (choice == 0) {
                browsing = false;
            } else {
                // Filter the programs based on the user's selection
                String type = "All";
                if (choice == 1) {
                    type = "Major";
                } else if (choice == 2) {
                    type = "Minor";
                }

                System.out.print("Enter subject name (CS, math, econ), or press Enter for all: ");
                if (!keyboard.hasNextLine()) {
                    return;
                }
                String query = keyboard.nextLine();
                ArrayList<Major> matches = programs.searchPrograms(query, type);
                showProgramResults(keyboard, matches);
            }
        }
    }

    /**
     * Lists matching programs and opens the selected program's tracks.
     *
     * @param keyboard the scanner used to read user input
     * @param matches the matching majors and minors
     */
    private static void showProgramResults(Scanner keyboard, ArrayList<Major> matches) {
        if (matches.isEmpty()) {
            System.out.println("No matching majors or minors found.");
            return;
        }

        boolean choosing = true;
        while (choosing) {
            System.out.println("\nMatching programs:");
            for (int i = 0; i < matches.size(); i++) {
                System.out.println((i + 1) + ". " + matches.get(i).getDisplayName());
            }
            System.out.println("0. Back to program search");

            int choice = readChoice(keyboard, matches.size());
            if (choice == 0) {
                choosing = false;
            } else {
                // Menu choices start at 1; ArrayList indexes start at 0.
                showTrackMenu(keyboard, matches.get(choice - 1));
            }
        }
    }

    /**
     * Builds the Computer Science major with five suggested study tracks.
     *
     * @param catalog the catalog containing available courses
     * @return the Computer Science major
     * @throws IllegalArgumentException if a required course is missing from the catalog
     */
    public static Major createComputerScienceMajor(CourseCatalog catalog) {
        return ProgramCatalog.createComputerScienceMajor(catalog);
    }

    /**
     * Lets the user search by code, title, department, or instructor.
     * Entering zero returns to the main menu.
     *
     * @param keyboard the existing console-input Scanner
     * @param search the Search object built from the shared catalog
     */
    private static void showSearchMenu(Scanner keyboard, Search search) {
        boolean searching = true;
        while (searching) {
            System.out.println("\nSearch courses by:");
            System.out.println("1. Course code");
            System.out.println("2. Title");
            System.out.println("3. Department");
            System.out.println("4. Instructor");
            System.out.println("0. Back to main menu");

            int choice = readChoice(keyboard, 4);
            if (choice == 0) {
                searching = false;
            } else {
                if (choice == 3) {
                    System.out.print("Enter a department code (e.g. CSCI, MATH, ECON): ");
                } else if (choice == 4) {
                    System.out.print("Enter a last name, a first name, or \"Last, First\" (e.g. Smith, Jane): ");
                } else {
                    System.out.print("Enter search text: ");
                }
                if (!keyboard.hasNextLine()) {
                    searching = false;
                    continue;
                }
                String query = keyboard.nextLine();
                ArrayList<Course> results;
                // Perform the search based on the selected search type
                if (choice == 1) {
                    results = search.searchByCourseCode(query);
                } else if (choice == 2) {
                    results = search.searchByTitle(query);
                } else if (choice == 3) {
                    results = search.searchByDepartment(query);
                } else {
                    // allow the user to select from the matching instructors.
                    String selectedInstructor = selectInstructor(keyboard, search, query);

                    // return to the search menu if no instructor was selected.
                    if (selectedInstructor == null) {
                        continue;
                    }

                    // Update the query to the selected instructor's full name.
                    query = selectedInstructor;

                    // find courses taught by the selected instructor.
                    results = search.searchByInstructor(query);
                }
                printSearchResults(results, choice, query, search); // Display the matching courses and sections
            }
        }
    }

    /**
     * Displays matching instructors and allows the user to select one.
     *
     * @param keyboard the input Scanner
     * @param search the Search object
     * @param query the instructor name (or fragment) to search for
     * @return the selected instructor's name, or null if no instructor is selected
     */
    private static String selectInstructor(Scanner keyboard, Search search, String query) {

        // find all instructor names matching the query
        ArrayList<String> instructors = search.searchInstructorNames(query);

        // return null if no matching instructors are found
        if (instructors.isEmpty()) {
            System.out.println("No matching instructors found.");
            return null;
        }

        // display a numbered list of matching instructors (same format as showSearchMenu)
        System.out.println("\nMatching instructors:");
        for (int i = 0; i < instructors.size(); i++) {
            System.out.println((i + 1) + ". " + instructors.get(i));
        }

        System.out.println("0. Cancel");

        // allow the user to select an instructor
        int choice = readChoice(keyboard, instructors.size());

        // return null if the user decides to cancel the search
        if (choice == 0) {
            return null;
        }

        // return the full name of the selected instructor
        return instructors.get(choice - 1);
    }


    /**
     * Prints matching courses and their sections.
     * For instructor searches, only matching sections are displayed instead of
     * the whole course with all professors.
     *
     * @param results the matching courses
     * @param choice the type of search performed
     * @param search the Search object
     * @param query the search text
     */
    private static void printSearchResults(ArrayList<Course> results, int choice, String query, Search search) {
        if (results.isEmpty()) { // No courses match the search query
            System.out.println("No matching courses found."); 
            return; //exit the method
        }

        System.out.println("Found " + results.size() + " course(s):"); //print the number of matching courses

        for (Course course : results) {
            System.out.println("  " + course.getCourseCode() + " - " + course.getCourseName()); // Print matching courses

            for (CourseSection section : course.getSections()) {

                // If searching by instructor, skip sections that don't match the query.
                if (choice == 4 && !search.matchesInstructor(section, query)) {
                    continue; 
                }

                // Print the section if it was not skipped (matches the query)
                System.out.println("    Section " + section.getSectionNumber()
                        + " | " + section.getMeetingDays()
                        + " " + section.getStartTime() + "-" + section.getEndTime()
                        + " | " + section.getProfessors());
            }
        }
    }

    /**
     * Displays a major's tracks, saves each selection, and prints its courses.
     * Entering zero returns to the matching-programs menu.
     *
     * @param keyboard the existing console-input Scanner
     * @param major the major selected by the user
     */
    private static void showTrackMenu(Scanner keyboard, Major major) {
        boolean choosing = true;
        while (choosing) {
            System.out.println("\n" + major.getTrackHeading() + " for " + major.getDisplayName() + ":");
            for (int i = 0; i < major.getTrackCount(); i++) {
                String selected = "";

                // Indicate which track is currently selected
                if (i == major.getSelectedTrackIndex()) {
                    selected = " (selected)";
                }
                System.out.println((i + 1) + ". " + major.getTrackName(i) + selected);
            }
            System.out.println("0. Back to matching programs");

            int choice = readChoice(keyboard, major.getTrackCount());
            if (choice == 0) {
                choosing = false;
            } else {
                // Save the user's track selection
                major.selectTrack(choice - 1);
                int selected = major.getSelectedTrackIndex();
                System.out.println("\nSelected track: " + major.getTrackName(selected));
                System.out.println(major.getTrackDescription(selected));
                System.out.println("Selection saved for this program during this run.");

                // Display the requirements shared by all tracks
                ArrayList<String> shared = major.getSharedRequirements();
                if (!shared.isEmpty()) {
                    System.out.println("\nShared requirements (catalog summary):");
                    printRequirements(shared);
                }

                // Display the requirements specific to the selected track
                ArrayList<String> requirements = major.getTrackRequirements(selected);
                if (!requirements.isEmpty()) {
                    System.out.println("\nTrack requirements (catalog summary):");
                    printRequirements(requirements);
                }
                System.out.println("\nCore courses (shared by every track):");
                printCourses(major.getFoundationCourses());
                System.out.println("\nTrack-specific courses (not a complete plan):");
                printCourses(major.getTrackCourses(selected));
                System.out.println("[not in CSV] means the course isn't offered in Fall 2026.");
                System.out.println("Use option 3 to see a course's prerequisites, or option 4 to generate a schedule.");
            }
        }
    }

    /**
     * Prints the stored requirement groups without checking completion.
     *
     * @param requirements the requirement groups to display
     */
    private static void printRequirements(ArrayList<String> requirements) {
        for (String requirement : requirements) {
            System.out.println("  - " + requirement);
        }
    }

    /**
     * Prints course codes and titles from the existing Course objects.
     *
     * @param courses the courses to display
     */
    private static void printCourses(ArrayList<Course> courses) {
        for (Course course : courses) {
            System.out.println("  " + course.getCourseCode() + " - " + course.getCourseName());
        }
    }

    /**
     * Reads a menu number, repeating the prompt for invalid input.
     * End-of-input behaves like choosing zero, allowing redirected input to end.
     *
     * @param keyboard the existing console-input Scanner
     * @param maximum the largest accepted menu number
     * @return a valid number from zero through maximum
     */
    private static int readChoice(Scanner keyboard, int maximum) {
        while (true) {
            System.out.print("Enter your choice: ");
            if (!keyboard.hasNextLine()) {
                return 0;
            }

            String answer = keyboard.nextLine().trim();
            try {
                int choice = Integer.parseInt(answer);
                if (choice >= 0 && choice <= maximum) {
                    return choice;
                }
            } catch (NumberFormatException exception) {
                // A word, decimal, or oversized integer is not a valid menu number.
            }
            System.out.println("Please enter a whole number from 0 to " + maximum + ".");
        }
    }

    /**
     * Displays the menu for managing a student's completed courses.
     *
     * @param keyboard the scanner used to read user input
     * @param catalog the catalog of available courses
     * @param student the student's progress tracker
     */
    private static void showCompletedCoursesMenu(Scanner keyboard,
            CourseCatalog catalog, StudentProgress student) {

        while (true) {
            System.out.println("\nAdd/remove courses for your progress:");
            System.out.println("1. Add a completed course");
            System.out.println("2. Remove a completed course");
            System.out.println("3. View completed courses");
            System.out.println("0. Back to main menu");

            int choice = readChoice(keyboard, 3);

            if (choice == 0) {
                return;
            } else if (choice == 1) {
                System.out.print("Enter the course code to add ([dept][code] [campus], e.g csci051 po): ");

                if (!keyboard.hasNextLine()) {
                    return;
                }
                // Remove surrounding spaces and convert the course code to uppercase
                String code = keyboard.nextLine().trim().toUpperCase();

                try {
                    // Check that the course exists in the catalog before adding it
                    Course course = catalog.getCourse(code);

                    // Add the course if it has not already been marked as completed
                    if (student.addCompletedCourse(course.getCourseCode())) {
                        System.out.println("Course marked as completed.");
                    } else {
                        System.out.println("You have already completed this course.");
                    }
                } catch (IllegalArgumentException exception) {
                    System.out.println("Course not found in the catalog.");
                }
            } else if (choice == 2) {
                System.out.print("Enter the course code to remove ([dept][code] [campus], e.g csci051 po): ");

                if (!keyboard.hasNextLine()) {
                    return;
                }

                String code = keyboard.nextLine().trim().toUpperCase();

                // Remove the course if it exists in the student's completed courses
                if (student.removeCompletedCourse(code)) {
                    System.out.println("Course removed from completed courses.");
                } else {
                    System.out.println("Course is not in your completed courses.");
                }
            } else if (choice == 3) {
                if (student.getCompletedCourses().isEmpty()) {
                    System.out.println("No completed courses yet.");
                } else {
                    System.out.println("\nCompleted courses:");

                    // Display the course code and title of each completed course
                    for (String code : student.getCompletedCourses()) {
                        Course course = catalog.getCourse(code);
                        System.out.println("  " + code + " - " + course.getCourseName());
                    }

                    System.out.println("Total completed courses: " + student.getCompletedCourses().size());
                }
            }
        }
    }

    /**
 * Allows the student to select a major or minor to view their progress.
 *
 * @param keyboard the scanner used to read user input
 * @param programs the catalog of majors and minors
 * @param student the student's progress tracker
 */
private static void showProgressMenu(Scanner keyboard,
        ProgramCatalog programs, StudentProgress student) {

        while (true) {
            System.out.println("\nView major/minor progress:");
            System.out.println("1. Majors");
            System.out.println("2. Minors");
            System.out.println("3. Both");
            System.out.println("0. Back to main menu");

            int choice = readChoice(keyboard, 3);

            if (choice == 0) {
                return;
            }

            // Determine whether to search for majors, minors or both
            String type = "All";

            if (choice == 1) {
                type = "Major";
            } else if (choice == 2) {
                type = "Minor";
            }

            System.out.print("Enter subject name (CS, math, econ), or press Enter for all: ");

            if (!keyboard.hasNextLine()) {
                return;
            }

            String query = keyboard.nextLine();

            // Find programs matching the subject name and selected program type
            ArrayList<Major> matches = programs.searchPrograms(query, type);

            if (matches.isEmpty()) {
                System.out.println("No matching majors or minors found.");
                continue;
            }

            System.out.println("\nMatching programs:");

            for (int i = 0; i < matches.size(); i++) {
                System.out.println((i + 1) + ". " 
                        + matches.get(i).getDisplayName());
            }

            System.out.println("0. Back to program search");

            int programChoice = readChoice(keyboard, matches.size());

            if (programChoice == 0) {
                continue;
            }

            // Retrieve the selected program and display the student's progress
            Major selectedProgram = matches.get(programChoice - 1);

            displayProgress(selectedProgram, student);
        }
    }

    /**
     * Displays the student's progress toward a program's foundation
     * courses and selected track courses
     *
     * @param program the selected major or minor
     * @param student the student's progress tracker
     */
    private static void displayProgress(Major program, StudentProgress student) {
        ArrayList<Course> foundationCourses = program.getFoundationCourses();

        // Keep track of the number of completed foundation courses
        int completed = 0;

        System.out.println("\nProgress for " + program.getDisplayName());
        System.out.println("\nFoundation courses:");

        // Check and display the completion status of each foundation course
        for (Course course : foundationCourses) {
            String code = course.getCourseCode();

            if (student.hasCompletedCourse(code)) {
                System.out.println("  [Completed] " + code + " - " + course.getCourseName());
                completed++;
            } else {
                System.out.println("  [Not Completed] " + code + " - " + course.getCourseName());
            }
        }

        int total = foundationCourses.size();

        // Avoid division by zero if there are no foundation courses
        if (total == 0) {
            System.out.println("No foundation courses listed.");
            return;
        }

        // Calculate the percentage of foundation courses completed
        double percentage = (double) completed / total * 100;

        System.out.println("\nCompleted: " + completed + "/" + total);
        System.out.printf("Foundation course progress: %.2f%%\n", percentage);

        int trackIndex = program.getSelectedTrackIndex();

        if (trackIndex == -1) { //no track has been selected
            System.out.println("\nNo track selected yet.");
            System.out.println("Select a track through the browse programs menu.");
            return;
        }

        ArrayList<Course> trackCourses = program.getTrackCourses(trackIndex);

        System.out.println("\nSelected track: " + program.getTrackName(trackIndex));

        // Keep track of the number of completed track courses
        int trackCompleted = 0;

        // Check and display the completion status of each track course
        for (Course course : trackCourses) {
            String code = course.getCourseCode();

            if (student.hasCompletedCourse(code)) {
                System.out.println("  [Completed] " + code + " - " + course.getCourseName());
                trackCompleted++;
            } else {
                System.out.println("  [Not completed] " + code + " - " + course.getCourseName());
            }
        }

        int trackTotal = trackCourses.size();

        // Avoid division by zero if the selected track has no courses
        if (trackTotal == 0) {
            System.out.println("No courses listed for this track.");
            return;
        }

        // Calculate the percentage of track courses completed
        double trackPercentage = (double) trackCompleted / trackTotal * 100;

        System.out.println("\nTrack courses completed: " + trackCompleted + "/" + trackTotal);
        System.out.printf("Track course progress: %.2f%%\n", trackPercentage);

        System.out.println("Progress reflects listed courses, not all official degree requirements.");
    }

    /**
     * Runs the main menu until the user chooses to exit.
     *
     * @param keyboard the scanner used to read user input
     * @param catalog the course catalog
     * @param programs the catalog of majors and minors
     * @param search the course search object
     * @param prerequisites the prerequisite graph
     * @param student the student's progress tracker
     */
    public static void run(Scanner keyboard, CourseCatalog catalog,
            ProgramCatalog programs, Search search,
            PrerequisiteGraph prerequisites, StudentProgress student) {
                boolean running = true;

                // Continue displaying the main menu until the user chooses to exit
                while (running) {
                    System.out.println("\nMain menu:");
                    System.out.println("1. Browse/search majors and minors");
                    System.out.println("2. Search courses");
                    System.out.println("3. Look up course prerequisites (currently for CS only)");
                    System.out.println("4. Generate 4-year schedule");
                    System.out.println("5. Add/remove courses for your progress");
                    System.out.println("6. Degree progress tracking");
                    System.out.println("0. Exit");

                    // Read the user's choice and open the corresponding menu
                    int choice = readChoice(keyboard, 6);
                    if (choice == 0) {
                        running = false;
                    } else if (choice == 1) {
                        showProgramMenu(keyboard, programs);
                    } else if (choice == 2) {
                        showSearchMenu(keyboard, search);
                    } else if (choice == 3) {
                        showPrerequisiteMenu(keyboard, search, prerequisites, student);
                    } else if (choice == 5) {
                        showCompletedCoursesMenu(keyboard, catalog, student);
                    } else if (choice == 6) {
                        showProgressMenu(keyboard, programs, student);
                    } else {
                        showScheduleMenu(keyboard, programs, prerequisites, student);
                    }
                }
                System.out.println("Goodbye! Thank you for using 5C Course Planner!");
    }
}