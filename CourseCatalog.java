import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Scanner;
import java.util.HashMap;

/**
 * Loads distinct courses from the supplied Fall 2026 schedule CSV.
 * One Course per course code; each CSV row becomes a CourseSection.
 * Uses an ArrayList to store courses for iteration and a HashMap
 * to retrieve courses by their exact course codes in O(1) average time.
 * 
 *
 * @author Andrey Motchenko
 * @author Franklyn Forson (sections for all departments, getCourses)
 * @author Ohemaa Premuh (implementing use of hashmap for O(1) find course runtime)
 */
public class CourseCatalog {
    private ArrayList<Course> courses;
    private HashMap<String, Course> courseMap;

    /**
     * Reads the CSV and creates one Course per distinct course code.
     * Repeated sections, rooms, and instructors become additional CourseSections.
     *
     * @param filename the path to fall_2026_course_schedule.csv
     * @throws IOException if the file cannot be read or has an unexpected header or number of columns
     * @throws IllegalArgumentException if a CSV row has unmatched quotation marks
     */
    public CourseCatalog(String filename) throws IOException {
        courses = new ArrayList<>();
        courseMap = new HashMap<>();

        // Open the CSV file and check that it is not empty
        try (Scanner input = new Scanner(new File(filename), "UTF-8")) {
            if (!input.hasNextLine()) {
                throw new IOException("The CSV file is empty.");
            }

            // Remove any extra encoding character at the start of the file
            String headerLine = input.nextLine();
            if (headerLine.startsWith("\uFEFF")) {
                headerLine = headerLine.substring(1);
            }

            // Check that the CSV contains the right columns
            ArrayList<String> header = parseCsvLine(headerLine);
            if (header.size() < 12
                    || !header.get(0).equals("course_number")
                    || !header.get(1).equals("course_title")
                    || !header.get(2).equals("department")
                    || !header.get(3).equals("college")) {
                throw new IOException("Expected the supplied course schedule CSV header.");
            }

            // read each row in the csv
            while (input.hasNextLine()) {
                String line = input.nextLine();
                if (!line.trim().isEmpty()) { //skip empty lines
                    ArrayList<String> fields = parseCsvLine(line);
                    if (fields.size() != header.size()) { // Make sure the row has the correct number of columns
                        throw new IOException("Unexpected number of columns in CSV row.");
                    }

                    // Extract the course and section information from the row.
                    String code = fields.get(0).trim();
                    String title = fields.get(1).trim();
                    String department = fields.get(2).trim();
                    String college = fields.get(3).trim();
                    String sectionNumber = fields.get(4).trim();
                    String instructor = fields.get(5).trim();
                    String days = fields.get(7).trim();
                    String beginTime = fields.get(8).trim();
                    String endTime = fields.get(9).trim();
                    String building = fields.get(10).trim();
                    String room = fields.get(11).trim();
                    String comments = fields.size() > 12 ? fields.get(12).trim() : "";

                    // Only create a new Course object if the course does not exist
                    // This prevents duplicate courses from being added
                    Course course = findCourse(code);
                    if (course == null) {
                        // Descriptions/prerequisites are unknown in this CSV
                        course = new Course(code, title, department, college,
                                            comments, new ArrayList<String>());
                        courses.add(course); //add the course to the arraylist
                        courseMap.put(code, course); //put the course in the hashmap
                    }

                    // Create a list of professors for this section
                    ArrayList<String> professors = new ArrayList<>();
                    if (!instructor.isEmpty()) {
                        professors.add(instructor);
                    }

                    // Combine the building and room into one location
                    String location = (building + " " + room).trim();

                    // Add the section to the existing or newly created course
                    course.addSection(new CourseSection(sectionNumber, professors,
                            days, beginTime, endTime, location));
                }
            }

            if (input.ioException() != null) {
                throw input.ioException();
            }
        }
    }

    /**
     * Finds a course by its exact CSV code using a HashMap.
     * Spaces and college suffixes are part of the code and are preserved.
     *
     * @param code a code such as CSCI140 PO or CSCI181AGPO
     * @return the matching Course, or null if it is absent
     */
    private Course findCourse(String code) {
        return courseMap.get(code);
    }

    /**
     * Gets a course needed by a track, reporting missing data explicitly.
     *
     * @param code the exact course code in the CSV
     * @return the existing Course object from this catalog
     * @throws IllegalArgumentException if the CSV does not contain that course
     */
    public Course getCourse(String code) {
        Course course = findCourse(code);
        if (course == null) {
            throw new IllegalArgumentException("Course not found in the CSV: " + code);
        }
        return course;
    }

    /**
     * Returns a copy of all loaded courses for Search and other callers.
     * Mutating the returned list does not change the catalog.
     *
     * @return a shallow copy of the course list
     */
    public ArrayList<Course> getCourses() {
        return new ArrayList<>(courses);
    }

    /**
     * Returns the number of distinct course codes read from the schedule.
     *
     * @return the catalog size, including lab and research course codes
     */
    public int size() {
        return courses.size();
    }

    /**
     * Splits one CSV row while keeping quoted commas and escaped quotes intact.
     * The supplied CSV has one complete record per line. Multiline quoted fields
     * are deliberately not supported and produce an error rather than wrong data.
     *
     * @param line one complete line from the CSV file
     * @return the fields in their original column order
     * @throws IllegalArgumentException if quotation marks do not close
     */
    private ArrayList<String> parseCsvLine(String line) {
        ArrayList<String> fields = new ArrayList<>();

        // Builds the current field one character at a time
        StringBuilder field = new StringBuilder();

        // Keeps track of whether we are inside quotation marks
        boolean insideQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char character = line.charAt(i);
            if (character == '"') {

                // Two consecutive quotes inside a quoted field represent one quote
                if (insideQuotes && i + 1 < line.length()
                        && line.charAt(i + 1) == '"') {
                    field.append('"');
                    i++; // Skip the second quotation mark
                } else {
                    insideQuotes = !insideQuotes;
                }
            } else if (character == ',' && !insideQuotes) {
                // A comma outside quotation marks separates two fields
                fields.add(field.toString());

                // Clear the current field before starting the next one
                field.setLength(0);
            } else {
                // Add the character to the current field
                field.append(character);
            }
        }

         // Check that all quotation marks were properly closed
        if (insideQuotes) {
            throw new IllegalArgumentException("Unclosed quoted field in CSV row.");
        }
        fields.add(field.toString()); // Add the last field, since it is not followed by a comma
        return fields;
    }
}
