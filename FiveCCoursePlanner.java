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
        String filename = "fall_2026_course_schedule.csv";
        if (args.length > 0) {
            filename = args[0];
        }

        try {
            CourseCatalog catalog = new CourseCatalog(filename);
            ProgramCatalog programs = new ProgramCatalog(catalog);
            Search search = new Search(catalog.getCourses());
            StudentProgress student = new StudentProgress();

            // A missing prerequisites file should not stop the rest of the planner.
            PrerequisiteGraph prerequisites;
            try {
                prerequisites = new PrerequisiteGraph("prerequisites.csv");
            } catch (IOException exception) {
                System.out.println("Could not load prerequisites.csv: " + exception.getMessage());
                prerequisites = new PrerequisiteGraph();
            }

            System.out.println("\"Welcome to the 5C Course Planner!\"");
            System.out.println("Loaded " + catalog.size() + " distinct course codes.");
            System.out.println("Loaded prerequisite data for " + prerequisites.size() + " courses (Pomona CS so far).");
            System.out.println("Source: Fall 2026 schedule, not a future course catalog.");
            System.out.println("Math major tracks follow the supplied Pomona catalog.");
            System.out.println("Other study themes are suggestions; requirements are display-only summaries.");
            System.out.println("Generated schedules omit GE and curiosity courses and assume every-semester offerings.");
            System.out.println("Progress tracking is available for listed foundation and track courses.");
            System.out.println("Full degree requirements and time conflicts are not checked yet.");

            Scanner keyboard = new Scanner(System.in);
            PlannerMenu.run(keyboard, catalog, programs, search, prerequisites, student);
        } catch (IOException exception) {
            System.out.println("Could not load the CSV: " + exception.getMessage());
        } catch (IllegalArgumentException exception) {
            System.out.println("Could not build the tracks: " + exception.getMessage());
        }
    }
}
