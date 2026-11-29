import java.util.ArrayList;

/**
 * Represents a course at one of the Claremont Colleges
 * and stores its relevant information.
 *
 * @author Ohemaa Yaa Premuh
 * @author Andrey Motchenko (course-code and course-name getters)
 * @author Franklyn Forson (sections and remaining getters for Search)
 */

public class Course {
    private String courseCode;
    private String courseName;
    private String department;
    private String college;
    private ArrayList<CourseSection> sections;
    private String description;
    private ArrayList<String> prerequisites;

    /**
     * Constructs a Course object with the given course information.
     *
     * @param courseCode the code of the course
     * @param courseName the name of the course
     * @param department the department offering the course
     * @param college the college offering the course
     * @param description the description of the course
     * @param prerequisites the list of required prerequisite courses
     */
    public Course(String courseCode, String courseName, String department, String college,
                  String description, ArrayList<String> prerequisites) {
        this.courseCode = courseCode;
        this.courseName = courseName;
        this.department = department;
        this.college = college;
        this.description = description;
        this.prerequisites = prerequisites;
        this.sections = new ArrayList<>();
    }

    /**
     * Adds a section to this course.
     *
     * @param section the section to add
     */
    public void addSection(CourseSection section) {
        sections.add(section);
    }

    /**
     * Returns the course code so the track planner can identify this course.
     *
     * @return the code stored by the constructor
     */
    public String getCourseCode() {
        return courseCode;
    }

    /**
     * Returns the course name so the track planner can display the CSV title.
     *
     * @return the name stored by the constructor
     */
    public String getCourseName() {
        return courseName;
    }

    /**
     * Returns the department offering the course.
     *
     * @return department
     */
    public String getDepartment() {
        return department;
    }

    /**
     * Returns the college offering the course.
     *
     * @return college
     */
    public String getCollege() {
        return college;
    }

    /**
     * Returns the course description.
     *
     * @return description
     */
    public String getDescription() {
        return description;
    }

    /**
     * Returns a copy of the prerequisites list.
     *
     * @return prerequisites
     */
    public ArrayList<String> getPrerequisites() {
        return new ArrayList<>(prerequisites);
    }

    /**
     * Returns a copy of the sections list.
     *
     * @return sections
     */
    public ArrayList<CourseSection> getSections() {
        return new ArrayList<>(sections);
    }

    /**
     * Returns a short display string for menus and search results.
     *
     * @return code, name, department, and college
     */
    @Override
    public String toString() {
        return courseCode + ": " + courseName + " (" + department + ", " + college + ")";
    }
}
