import java.io.IOException;
import java.util.Scanner;

/**
 * Main entry point for the 5C Course Planner.
 * Loads course and prerequisite data, initializes the required
 * objects, and launches the planner menu.
 *
 * @author Ohemaa Premuh (Application structure and main entry point for our program)
 */
public class FiveCCoursePlanner {

    /**
     * Loads the course and prerequisite data to initialize the application
     * and launches the main menu.
     *
     * @param args optional command-line arguments specifying the course CSV file
     */
    public static void main(String[] args) {
        // Set the default course schedule file which is provided
        String filename = "fall_2026_course_schedule.csv";

        // Use a different file if one is provided by the user
        if (args.length > 0) {
            filename = args[0];
        }

        try {
            // Initialize the objects needed for the application, including course data,
            // available programs, course search, student progress and prerequisites.
            CourseCatalog catalog = new CourseCatalog(filename);
            ProgramCatalog programs = new ProgramCatalog(catalog);
            Search search = new Search(catalog.getCourses());
            StudentProgress student = new StudentProgress();

            // A missing prerequisites file should not stop the rest of the planner
            PrerequisiteGraph prerequisites;
            try {
                prerequisites = new PrerequisiteGraph("prerequisites.csv");
            } catch (IOException exception) {
                System.out.println("Could not load prerequisites.csv: " + exception.getMessage());
                // Create an empty graph so the rest of the application can still run.
                prerequisites = new PrerequisiteGraph(); 
            }

            // Display the welcome message, data information and the limitations to the application
            System.out.println("\"Welcome to the 5C Course Planner!\"");
            System.out.println("Loaded " + catalog.size() + " distinct course codes.");
            System.out.println("Loaded prerequisite data for " + prerequisites.size() + " courses (Pomona CS so far).");
            System.out.println("Source: Fall 2026 schedule, not a future course catalog.");
            System.out.println("Math major tracks follow the supplied Pomona catalog.");
            System.out.println("Other study themes are suggestions; requirements are display-only summaries.");
            System.out.println("Generated schedules omit GE and curiosity courses and assume every-semester offerings.");
            System.out.println("Progress tracking is available for listed foundation and track courses.");
            System.out.println("Full degree requirements and time conflicts are not checked yet.");

            // Create a Scanner to read user input
            Scanner keyboard = new Scanner(System.in);

            // Launch the main menu with all the initialized objects
            PlannerMenu.run(keyboard, catalog, programs, search, prerequisites, student);
        } catch (IOException exception) {
            System.out.println("Could not load the CSV: " + exception.getMessage());
        } catch (IllegalArgumentException exception) {
            System.out.println("Could not build the tracks: " + exception.getMessage());
        }
    }
}
