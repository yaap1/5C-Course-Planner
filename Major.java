import java.util.ArrayList;

/**
 * Stores a major or minor, its tracks, and display-only requirement summaries.
 *
 * @author Andrei Motchenko
 */
public class Major {
    private String name;
    private String type;
    private ArrayList<Course> foundationCourses;
    private ArrayList<String> trackNames;
    private ArrayList<String> trackDescriptions;
    private String trackHeading;
    private ArrayList<String> sharedRequirements;
    private ArrayList<ArrayList<String>> trackRequirements;

    // Matching indexes connect a track's name, description, and course list.
    // Each inner ArrayList contains the courses for exactly one track.
    private ArrayList<ArrayList<Course>> courseTracks;
    private int selectedTrackIndex;

    /**
     * Creates a major with no courses or tracks and no selected track.
     *
     * @param name the name displayed in the major menu
     */
    public Major(String name) {
        this(name, "Major");
    }

    /** Creates an empty major or minor. 
     * 
     * @param name the name of the academic program
     * @param type the type of program (Major or Minor)
     */
    public Major(String name, String type) {
        if (!type.equals("Major") && !type.equals("Minor")) {
            throw new IllegalArgumentException("Type must be Major or Minor.");
        }
        this.name = name;
        this.type = type;
        foundationCourses = new ArrayList<>();
        trackNames = new ArrayList<>();
        trackDescriptions = new ArrayList<>();
        trackHeading = "Suggested tracks";
        sharedRequirements = new ArrayList<>();
        trackRequirements = new ArrayList<>();
        courseTracks = new ArrayList<>();
        selectedTrackIndex = -1;
    }

    /**
     * Adds a course to the shared foundation, avoiding repeated course codes.
     *
     * @param course the course to add
     */
    public void addFoundationCourse(Course course) {
        for (Course existing : foundationCourses) {
            if (existing.getCourseCode().equals(course.getCourseCode())) {
                return;
            }
        }
        foundationCourses.add(course);
    }

    /**
     * Adds a named track and copies its course list into the nested ArrayList.
     * Courses are suggestions, not a verified prerequisite sequence.
     *
     * @param trackName the name of the track
     * @param description a short explanation of the track
     * @param courses the courses belonging to the track
     */
    public void addTrack(String trackName, String description,
                         ArrayList<Course> courses) {
        trackNames.add(trackName);
        trackDescriptions.add(description);
        courseTracks.add(new ArrayList<>(courses));
        trackRequirements.add(new ArrayList<>());
    }

    /** Sets the menu label for official tracks or suggested themes. 
     * 
     * @param heading the heading displayed for the program's tracks
     * 
    */
    public void setTrackHeading(String heading) {
        trackHeading = heading;
    }

    /** Returns the track menu label. 
     * 
     * @return the heading for the program's tracks
     * 
    */
    public String getTrackHeading() {
        return trackHeading;
    }

    /** Adds a requirement summary shared by every track. 
     * 
     * @param requirement the requirement shared across all tracks
     * 
    */
    public void addSharedRequirement(String requirement) {
        sharedRequirements.add(requirement);
    }

    /** Returns a copy of the shared requirement summaries. 
     * 
     * @return a list of shared program requirements
    */
    public ArrayList<String> getSharedRequirements() {
        return new ArrayList<>(sharedRequirements);
    }

    /** Adds a requirement summary to one track. 
     * 
     * @param index the index of the track
     * @param requirement the requirement to add to the track
     * 
    */
    public void addTrackRequirement(int index, String requirement) {
        trackRequirements.get(index).add(requirement);
    }

    /** Returns a copy of one track's requirement summaries. 
     * 
     * @param index the index of the track
     * @return a list of requirements for the specified track
     * 
    */
    public ArrayList<String> getTrackRequirements(int index) {
        return new ArrayList<>(trackRequirements.get(index));
    }

    /**
     * Returns the major's name.
     *
     * @return the name displayed in the major menu
     */
    public String getName() {
        return name;
    }

    /** Returns Major or Minor. 
     * 
     * @return the program type (Major or Minor)
     * 
    */
    public String getType() {
        return type;
    }

    /** Returns the subject name and program type for menus. 
     * 
     * @return the display name of the program
     * 
    */
    public String getDisplayName() {
        return name + " " + type;
    }

    /**
     * Returns a copy of the shared foundation list.
     *
     * @return foundation courses without exposing the internal list
     * 
     */
    public ArrayList<Course> getFoundationCourses() {
        return new ArrayList<>(foundationCourses);
    }

    /**
     * Returns the number of tracks available for this major.
     *
     * @return the number of inner lists in courseTracks
     * 
     */
    public int getTrackCount() {
        return courseTracks.size();
    }

    /**
     * Returns a track's name using its zero-based list index.
     *
     * @param index the track index, from zero through getTrackCount() - 1
     * @return the track name
     * 
     */
    public String getTrackName(int index) {
        return trackNames.get(index);
    }

    /**
     * Returns the description of a track using its zero-based list index.
     *
     * @param index the track index
     * @return the track description
     * 
     */
    public String getTrackDescription(int index) {
        return trackDescriptions.get(index);
    }

    /**
     * Returns a copy of one track's course list.
     *
     * @param index the track index
     * @return the suggested courses in that track
     * 
     */
    public ArrayList<Course> getTrackCourses(int index) {
        return new ArrayList<>(courseTracks.get(index));
    }

    /**
     * Saves the selected track for this major during the current program run.
     *
     * @param index the zero-based index of the selected track
     * @throws IllegalArgumentException if the track index does not exist
     */
    public void selectTrack(int index) {
        if (index < 0 || index >= courseTracks.size()) {
            throw new IllegalArgumentException("Invalid track index: " + index);
        }
        selectedTrackIndex = index;
    }

    /**
     * Returns the current track selection, or -1 if no track has been selected.
     *
     * @return the selected track's zero-based index
     */
    public int getSelectedTrackIndex() {
        return selectedTrackIndex;
    }
}
