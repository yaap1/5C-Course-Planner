import java.util.ArrayList;
import java.util.HashSet;
import java.util.Collections;

/**
 * Searches a catalog of courses by course code, title, department, or instructor.
 * All searches are case-insensitive. Searches by course code, title, department, and instructor name use partial matching.
 * Searching for courses taught by a selected instructor uses exact matching.
 * The catalog list is supplied by the caller (typically CourseCatalog.getCourses()).
 *
 * @author Franklyn Forson
 * @author Ohemaa Yaa Premuh (Instructor search)
 */
public class Search {
    private ArrayList<Course> courses;

    /**
     * Constructs a Search object over the given list of courses.
     *
     * @param courses the catalog of courses to search
     */
    public Search(ArrayList<Course> courses) {
        this.courses = courses;
    }

    /**
     * Finds courses whose course code contains the query.
     *
     * @param query the course code or fragment to search for
     * @return matching courses, or an empty list if the query is null/empty
     */
    public ArrayList<Course> searchByCourseCode(String query) {
        ArrayList<Course> results = new ArrayList<>();
        if (isBlank(query)) {
            return results;
        }
        for (Course course : courses) {
            if (containsIgnoreCase(course.getCourseCode(), query)) {
                results.add(course);
            }
        }
        return results;
    }

    /**
     * Finds courses whose title (course name) contains the query.
     *
     * @param query the title (or fragment) to search for
     * @return matching courses, or an empty list if the query is null/empty
     */
    public ArrayList<Course> searchByTitle(String query) {
        ArrayList<Course> results = new ArrayList<>();
        if (isBlank(query)) {
            return results;
        }
        for (Course course : courses) {
            if (containsIgnoreCase(course.getCourseName(), query)) {
                results.add(course);
            }
        }
        return results;
    }

    /**
     * Finds courses whose department contains the query.
     *
     * @param query the department (or fragment) to search for
     * @return matching courses, or an empty list if the query is null/empty
     */
    public ArrayList<Course> searchByDepartment(String query) {
        ArrayList<Course> results = new ArrayList<>();
        if (isBlank(query)) {
            return results;
        }
        for (Course course : courses) {
            if (containsIgnoreCase(course.getDepartment(), query)) {
                results.add(course);
            }
        }
        return results;
    }

    /**
     * Finds courses that have at least one section taught by an instructor
     * whose name exactly matches the query.
     *
     * @param query the instructor name to search for
     * @return matching courses, or an empty list if the query is null/empty
     */
    public ArrayList<Course> searchByInstructor(String query) {
        ArrayList<Course> results = new ArrayList<>();
        if (isBlank(query)) {
            return results;
        }
        for (Course course : courses) {
            if (hasMatchingInstructor(course, query)) {
                results.add(course);
            }
        }
        return results;
    }

    /**
     * Finds instructors whose names contain the query.
     * @param query the instructor name or fragment to search for
     * @return a sorted ArrayList of matching instructor names without duplicates
     */
    public ArrayList<String> searchInstructorNames(String query) {
        HashSet<String> instructors = new HashSet<>(); // using a HashSet to avoid duplicate instructor names

        if (isBlank(query)) { //if the query is blank
            return new ArrayList<>(); //return an empty list
        }

        // Search through the professors in every section of each course.
        for (Course course : courses) {
            for (CourseSection section : course.getSections()) {
                for (String professor : section.getProfessors()) {

                    // Add the professor if their name matches the query
                    if (containsIgnoreCase(professor, query)) {
                        instructors.add(professor);
                    }
                }
            }
        }
        
        ArrayList<String> results = new ArrayList<>(instructors); // Convert the HashSet to an ArrayList
        Collections.sort(results); //sort alphabetically

        return results;
    }

    /**
     * Returns true if any section of the course has an exact instructor match.
     * 
     * @param course the course to check
     * @param query the instructor name to search for
     * @return true if at least one section has a matching professor, false otherwise
     */
    private boolean hasMatchingInstructor(Course course, String query){
        for (CourseSection section : course.getSections()) {
            if (matchesInstructor(section, query)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Returns true if the section has a professor whose name exactly matches the query, ignoring case.
     *
     * @param section the course section to check
     * @param query the instructor name to search for
     * @return true if a professor matches the query
     */
    public boolean matchesInstructor(CourseSection section, String query) {
        if (isBlank(query)) {
            return false;
        }

        for (String professor : section.getProfessors()) {
            if (professor != null && professor.equalsIgnoreCase(query)) { //if professor's name is not null and exactly matches the query (ignoring case)
                return true;
            }
        }
        return false;
    }

    /**
     * Returns true if text contains query, ignoring case.
     * Null text does not match.
     *
     * @param text the text being searched
     * @param query the text to search for
     * @return true if the text contains the query, false otherwise
     */
    private boolean containsIgnoreCase(String text, String query) {
        if (text == null) {
            return false;
        }
        return text.toLowerCase().contains(query.toLowerCase());
    }

    /**
     * Checks whether the query is null, empty or contains only whitespace.
     *
     * @param query the query being checked
     * @return true if the query is blank, false otherwise
     */
    private boolean isBlank(String query) {
        return query == null || query.trim().isEmpty();
    }

    /**
     * Smoke tests over a tiny in-memory catalog.
     * @param args command-line arguments (not used)
     */
    public static void main(String[] args) {
        // Create a sample course catalog for testing
        ArrayList<Course> catalog = new ArrayList<>();

        Course cs62 = new Course("CSCI062 PO", "Data Structures Adv Programming",
                "CSCI", "PO", "", new ArrayList<String>());
        ArrayList<String> kauchak = new ArrayList<>();
        kauchak.add("Kauchak, David");
        cs62.addSection(new CourseSection("01", kauchak, "MW", "11:00", "12:15", "Edmunds 101"));
        catalog.add(cs62);

        Course afri = new Course("AFRI010A PO", "Intro to Africana Studies",
                "AFRI", "PO", "", new ArrayList<String>());
        ArrayList<String> staff = new ArrayList<>();
        staff.add("Staff");
        afri.addSection(new CourseSection("01", staff, "TR", "09:35", "10:50", "Carnegie 01"));
        catalog.add(afri);

        Course noSections = new Course("CSCI999 XX", "Ghost Course",
                "CSCI", "PO", "", new ArrayList<String>());
        catalog.add(noSections);

        Search search = new Search(catalog);

        // Test searches by course code, title, department and instructor
        System.out.println("code 062 -> " + search.searchByCourseCode("062").size()
                + " (expect 1)");
        System.out.println("title Data Structures -> " + search.searchByTitle("Data Structures").size()
                + " (expect 1)");
        System.out.println("dept CSCI -> " + search.searchByDepartment("CSCI").size()
                + " (expect 2)");
        System.out.println("instructor kauch -> " + search.searchByInstructor("Kauchak, David").size()
                + " (expect 1)");
        System.out.println("blank query -> " + search.searchByCourseCode("").size()
                + " (expect 0)");
        System.out.println("null query -> " + search.searchByInstructor(null).size()
                + " (expect 0)");
        System.out.println("instructor on course with no sections -> "
                + search.searchByInstructor("Ghost").size() + " (expect 0)");

        // testing case-insensitive exact instructor matching
        System.out.println("Exact instructor uppercase -> " + search.searchByInstructor("KAUCHAK, DAVID").size()
                + " (expect 1)");

        // testing that partial names do not match when searching for courses
        System.out.println("Partial instructor match -> " + search.searchByInstructor("David").size()
                + " (expect 0)");

        // testing instructor name matching
        System.out.println("Instructor names david -> " + search.searchInstructorNames("david")
                + " (expect [Kauchak, David])");

        // testing case-insensitive matching.
        System.out.println("Instructor names DAVID -> " + search.searchInstructorNames("DAVID")
                + " (expect [Kauchak, David])");

        // testing a nonexistent instructor.
        System.out.println("Instructor names xyz -> " + search.searchInstructorNames("xyz")
                + " (expect [])");

        // testing a blank query.
        System.out.println("Instructor names blank -> " + search.searchInstructorNames("")
                + " (expect [])");

        // testing a null query.
        System.out.println("Instructor names null -> " + search.searchInstructorNames(null)
                + " (expect [])");

        //adding duplicate instructor
        cs62.addSection(new CourseSection("02", kauchak, "TR", "13:15", "14:30", "Edmunds 101"));

        // testing that duplicate instructor names are only returned once
        System.out.println("Duplicate instructor test -> " + search.searchInstructorNames("kauchak").size()
                + " (expect 1)");
    }
}
