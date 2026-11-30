import java.io.IOException;
import java.util.ArrayList;
import java.util.Scanner;

/**
 * Runs the Status Report 1 prototype: choose a major, view tracks, select a track,
 * or search courses by code, title, department, or instructor.
 * Only Computer Science tracks are implemented. Courses come from the uploaded CSV.
 * The five themes are suggested study areas, not official major tracks.
 *
 * @author Andrey Motchenko
 * @author Franklyn Forson (Search menu)
 * @author Ohemaa Yaa Premuh (Instructor search filtering & instructor selection menu)
 */
public class MajorTrackPlanner {

    /**
     * Loads the CSV and runs the major, search, and track menus until the user exits.
     *
     * @param args optional CSV filename; otherwise uses fall_2026_course_schedule.csv
     */
    public static void main(String[] args) {
        String filename = "fall_2026_course_schedule.csv";
        if (args.length > 0) {
            filename = args[0];
        }

        try {
            CourseCatalog catalog = new CourseCatalog(filename);
            ArrayList<Major> majors = new ArrayList<>();
            majors.add(createComputerScienceMajor(catalog));
            Search search = new Search(catalog.getCourses());
            int searchMenuNumber = majors.size() + 1;

            System.out.println("5C Course Planner - Status Report 1 Prototype");
            System.out.println("Loaded " + catalog.size() + " distinct course codes.");
            System.out.println("Source: Fall 2026 schedule, not a future course catalog.");
            System.out.println("Tracks are suggestions, not official degree requirements.");
            System.out.println("Prerequisites, progress, and time conflicts are not checked yet.");

            Scanner keyboard = new Scanner(System.in);
            boolean running = true;
            while (running) {
                System.out.println("\nMain menu:");
                for (int i = 0; i < majors.size(); i++) {
                    System.out.println((i + 1) + ". " + majors.get(i).getName());
                }
                System.out.println(searchMenuNumber + ". Search courses");
                System.out.println("0. Exit");

                int choice = readChoice(keyboard, searchMenuNumber);
                if (choice == 0) {
                    running = false;
                } else if (choice == searchMenuNumber) {
                    showSearchMenu(keyboard, search);
                } else {
                    // Menu numbers start at 1, but ArrayList indexes start at 0.
                    showTrackMenu(keyboard, majors.get(choice - 1));
                }
            }
            System.out.println("Goodbye!");
        } catch (IOException exception) {
            System.out.println("Could not load the CSV: " + exception.getMessage());
        } catch (IllegalArgumentException exception) {
            System.out.println("Could not build the tracks: " + exception.getMessage());
        }
    }

    /**
     * Builds five project-created CS themes using exact course codes in the CSV.
     * Shared foundation examples are stored once, separately from the tracks.
     * List order is for display; it does not assert prerequisite relationships.
     *
     * @param catalog the distinct CS courses read from the supplied schedule
     * @return the Computer Science major and its suggested tracks
     */
    public static Major createComputerScienceMajor(CourseCatalog catalog) {
        Major major = new Major("Computer Science");
        major.addFoundationCourse(catalog.getCourse("CSCI051 PO"));
        major.addFoundationCourse(catalog.getCourse("CSCI054 PO"));
        major.addFoundationCourse(catalog.getCourse("CSCI062 PO"));
        major.addFoundationCourse(catalog.getCourse("CSCI101 PO"));
        major.addFoundationCourse(catalog.getCourse("CSCI105 PO"));
        major.addFoundationCourse(catalog.getCourse("CSCI140 PO"));

        ArrayList<Course> software = new ArrayList<>();
        software.add(catalog.getCourse("CSCI123 HM"));
        software.add(catalog.getCourse("CSCI131 HM"));
        software.add(catalog.getCourse("CSCI133 HM"));
        software.add(catalog.getCourse("CSCI134 PO"));
        major.addTrack("Software Engineering and Systems",
                "Explore software projects, programming languages, databases, and operating systems.",
                software);

        ArrayList<Course> artificialIntelligence = new ArrayList<>();
        artificialIntelligence.add(catalog.getCourse("CSCI158 PZ"));
        artificialIntelligence.add(catalog.getCourse("CSCI152 HM"));
        artificialIntelligence.add(catalog.getCourse("CSCI159 HM"));
        major.addTrack("Artificial Intelligence and Machine Learning",
                "Explore machine learning, neural networks, and natural language processing.",
                artificialIntelligence);

        ArrayList<Course> data = new ArrayList<>();
        data.add(catalog.getCourse("CSCI036 CM"));
        data.add(catalog.getCourse("CSCI133 HM"));
        data.add(catalog.getCourse("CSCI143 CM"));
        data.add(catalog.getCourse("CSCI145 CM"));
        major.addTrack("Data Science and Databases",
                "Explore data science foundations, database systems, big data, and data mining.",
                data);

        ArrayList<Course> theory = new ArrayList<>();
        theory.add(catalog.getCourse("CSCI181AFHM"));
        theory.add(catalog.getCourse("CSCI181AGPO"));
        major.addTrack("Theory and Advanced Algorithms",
                "Explore advanced data structures and algorithmic game theory.",
                theory);

        ArrayList<Course> humanCentered = new ArrayList<>();
        humanCentered.add(catalog.getCourse("CSCI120 HM"));
        humanCentered.add(catalog.getCourse("CSCI181ACHM"));
        humanCentered.add(catalog.getCourse("CSCI181E PO"));
        major.addTrack("Human-Centered and Responsible Computing",
                "Explore human-centered methods, experiments in human vision, and software ethics.",
                humanCentered);

        return major;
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
                System.out.print("Enter search text: ");
                if (!keyboard.hasNextLine()) {
                    searching = false;
                    continue;
                }
                String query = keyboard.nextLine();
                ArrayList<Course> results;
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
                printSearchResults(results, choice, query, search); //new method to print more accurate results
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
        if (results.isEmpty()) { //if the prof teaches to courses
            System.out.println("No matching courses found."); 
            return; //exit the method
        }

        System.out.println("Found " + results.size() + " course(s):"); //print the number of courses the prof teachers

        for (Course course : results) {
            System.out.println("  " + course.getCourseCode() + " - " + course.getCourseName()); //print each matching course name and code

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
     * Entering zero returns to the major menu.
     *
     * @param keyboard the existing console-input Scanner
     * @param major the major selected by the user
     */
    private static void showTrackMenu(Scanner keyboard, Major major) {
        boolean choosing = true;
        while (choosing) {
            System.out.println("\nSuggested tracks for " + major.getName() + ":");
            for (int i = 0; i < major.getTrackCount(); i++) {
                System.out.println((i + 1) + ". " + major.getTrackName(i));
            }
            System.out.println("0. Back to majors");

            int choice = readChoice(keyboard, major.getTrackCount());
            if (choice == 0) {
                choosing = false;
            } else {
                major.selectTrack(choice - 1);
                int selected = major.getSelectedTrackIndex();
                System.out.println("\nSelected track: " + major.getTrackName(selected));
                System.out.println(major.getTrackDescription(selected));
                System.out.println("\nShared foundation examples:");
                printCourses(major.getFoundationCourses());
                System.out.println("\nTrack-specific course suggestions:");
                printCourses(major.getTrackCourses(selected));
                System.out.println("These lists are not a complete degree checklist or prerequisite sequence.");
                System.out.println("Check required labs, permissions, and prerequisites before enrolling.");
            }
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
}
