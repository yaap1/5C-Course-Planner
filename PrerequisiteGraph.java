import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Scanner;
import java.util.HashSet;

/**
 * A directed graph of course prerequisites.
 * Each vertex is a course code. Each edge points from a course to one of its
 * prerequisites and carries a group number:
 *   - edges in the SAME group are alternatives (any one is enough, OR)
 *   - edges in DIFFERENT groups are all required (AND)
 *
 * Vertices live in an ArrayList, so a course's position in that list is its
 * vertex number. Each Vertex keeps its own code, outgoing edges and notes together.
 *
 * @author Jack
 * @author Ohemaa Yaa Premuh (Prerequisite eligibility checking
 * (meetsPrerequisites method), DFS prerequisite chain traversal 
 * (describePrerequisiteChain and buildPrerequisiteChain),
 * cycle detection, and testing)
 */
public class PrerequisiteGraph
{
    /**
     * One "requires" relationship: which vertex is the prerequisite,
     * and which OR-group it belongs to.
     */
    private static class Edge
    {
        private int prerequisite;
        private int group;

        /**
         * Creates an edge representing a prerequisite relationship.
         *
         * @param prerequisite the vertex number of the prerequisite course
         * @param group the group number of the prerequisite
         */
        private Edge(int prerequisite, int group)
        {
            this.prerequisite = prerequisite;
            this.group = group;
        }
    }

    /**
     * One course in the graph. recorded is true when the course has its own rows
     * in the data, and false when it only appears as someone else's prerequisite
     * (for example MATH060 PO), so we know nothing about its own prerequisites.
     */
    private static class Vertex
    {
        private String code;
        private ArrayList<Edge> edges;
        private String notes;
        private boolean recorded;

        /**
         * Creates a vertex representing a course with no recorded prerequisite data.
         *
         * @param code the course code
         */
        private Vertex(String code)
        {
            this.code = code;
            this.edges = new ArrayList<>();
            this.notes = "";
            this.recorded = false;
        }
    }

    private ArrayList<Vertex> vertices; // vertex number -> that course's data

    /**
     * Creates an empty graph with no courses and no edges.
     */
    public PrerequisiteGraph()
    {
        vertices = new ArrayList<>();
    }

    /**
     * Builds the graph from a prerequisites CSV with the header
     * course,group,prerequisite,notes,source.
     * A row with an empty prerequisite records a course that has no course prerequisites.
     * The source column is for people checking the data and is not loaded.
     *
     * @param filename the path to prerequisites.csv
     * @throws IOException if the file cannot be read or a row is malformed
     * @throws IllegalArgumentException if a CSV row contains unclosed quotation marks
     */
    public PrerequisiteGraph(String filename) throws IOException
    {
        this();

        try (Scanner input = new Scanner(new File(filename), "UTF-8"))
        {
            if (!input.hasNextLine())
            {
                throw new IOException("The prerequisites file is empty.");
            }

            // Read the header and remove the byte order mark if it is present
            String headerLine = input.nextLine();
            if (headerLine.startsWith("﻿"))
            {
                headerLine = headerLine.substring(1);
            }

            // Check that the CSV contains the expected prerequisite columns
            ArrayList<String> header = parseCsvLine(headerLine);
            if (header.size() < 3
                    || !header.get(0).equals("course")
                    || !header.get(1).equals("group")
                    || !header.get(2).equals("prerequisite"))
            {
                throw new IOException("Expected the header course,group,prerequisite,notes,source.");
            }

            // Read and process each non-empty row in the CSV
            int lineNumber = 1;
            while (input.hasNextLine())
            {
                String line = input.nextLine();
                lineNumber++;
                if (!line.trim().isEmpty())
                {
                    // Extract the course code, prerequisite group, prerequisite and notes
                    ArrayList<String> fields = parseCsvLine(line);
                    String course = fields.get(0).trim();
                    String group = fields.size() > 1 ? fields.get(1).trim() : "";
                    String prerequisite = fields.size() > 2 ? fields.get(2).trim() : "";
                    String note = fields.size() > 3 ? fields.get(3).trim() : "";

                    if (course.isEmpty())
                    {
                        throw new IOException("Line " + lineNumber + ": the course code is missing.");
                    }

                    if (prerequisite.isEmpty())
                    {
                        // A course that is in the data but has no course prerequisites.
                        addCourse(course);
                    }
                    else
                    {
                        // Convert the group number to an integer before adding the prerequisite edge
                        int groupNumber;
                        try
                        {
                            groupNumber = Integer.parseInt(group);
                        }
                        catch (NumberFormatException exception)
                        {
                            throw new IOException("Line " + lineNumber + ": the group must be a whole number.");
                        }
                        addEdge(course, groupNumber, prerequisite);
                    }

                    if (!note.isEmpty())
                    {
                        addNote(course, note);
                    }
                }
            }

            if (input.ioException() != null)
            {
                throw input.ioException();
            }
        }
    }

    /**
     * Finds a course's vertex number with a linear search.
     *
     * @param code an exact course code such as CSCI140 PO
     * @return the vertex number, or -1 if the course is not in the graph
     */
    public int indexOf(String code)
    {
        for (int i = 0; i < vertices.size(); i++)
        {
            if (vertices.get(i).code.equals(code))
            {
                return i;
            }
        }
        return -1;
    }

    /**
     * Adds a course as a vertex if it is not already in the graph.
     *
     * @param code the course code
     * @return the course's vertex number (new or existing)
     */
    private int addVertex(String code)
    {
        int index = indexOf(code);
        if (index == -1)
        {
            vertices.add(new Vertex(code));
            index = vertices.size() - 1;
        }
        return index;
    }

    /**
     * Records a course that has no course prerequisites, so it can be told apart
     * from a course that is missing from the data.
     *
     * @param code the course code
     */
    public void addCourse(String code)
    {
        int index = addVertex(code);
        vertices.get(index).recorded = true;
    }

    /**
     * Records that course requires prerequisite, as part of the given OR-group.
     * Either course is added as a vertex if missing, so prerequisites that are
     * not offered this semester still appear in the graph.
     *
     * @param course the course that has the requirement
     * @param group the OR-group number (same number = alternatives)
     * @param prerequisite the course that must be taken first
     */
    public void addEdge(String course, int group, String prerequisite)
    {
        int from = addVertex(course);
        int to = addVertex(prerequisite);
        vertices.get(from).edges.add(new Edge(to, group));
        vertices.get(from).recorded = true;
    }

    /**
     * Attaches a catalog note to a course, after any note it already has.
     *
     * @param course the course code
     * @param note text such as "Other-college route: CSCI070 HM."
     */
    public void addNote(String course, String note)
    {
        Vertex vertex = vertices.get(addVertex(course));
        if (vertex.notes.isEmpty())
        {
            vertex.notes = note;
        }
        else
        {
            vertex.notes = vertex.notes + " " + note;
        }
    }

    /**
     * Returns a course's catalog notes.
     *
     * @param course the exact course code
     * @return the notes, or "" if there are none or the course is absent
     */
    public String getNotes(String course)
    {
        int index = indexOf(course);
        if (index == -1)
        {
            return "";
        }
        return vertices.get(index).notes;
    }

    /**
     * Returns a course's direct prerequisites, grouped.
     * Outer list = AND (every group must be satisfied).
     * Inner list = OR (any one course in the group is enough).
     *
     * @param course the exact course code
     * @return the groups, or an empty list if the course has none or is absent
     */
    public ArrayList<ArrayList<String>> getPrerequisiteGroups(String course)
    {
        ArrayList<ArrayList<String>> result = new ArrayList<>();
        ArrayList<Integer> groupNumbers = new ArrayList<>(); // groupNumbers.get(k) is the label of result.get(k)

        int index = indexOf(course);
        if (index == -1)
        {
            return result;
        }

        // Organize the prerequisite courses into groups based on their group numbers
        for (Edge edge : vertices.get(index).edges)
        {
            int position = groupNumbers.indexOf(edge.group);
            if (position == -1)
            {
                // First edge seen with this group number: start a new group.
                groupNumbers.add(edge.group);
                result.add(new ArrayList<String>());
                position = result.size() - 1;
            }
            result.get(position).add(vertices.get(edge.prerequisite).code);
        }
        return result;
    }

    /**
     * Tells whether the data has rows for this course itself, as opposed to the
     * course only being listed as another course's prerequisite.
     *
     * @param course the exact course code
     * @return true if the course's own prerequisites are recorded
     */
    public boolean isRecorded(String course)
    {
        int index = indexOf(course);
        return index != -1 && vertices.get(index).recorded;
    }

    /**
     * Checks whether a student meets all recorded course prerequisites.
     *
     * @param course the course code
     * @param student the student's progress tracker
     * @return true if prerequisite data exists and all groups are satisfied
     */
    public boolean meetsPrerequisites(String course, StudentProgress student) {
        // Return false if prerequisite information is unavailable
        if (!isRecorded(course)) {
            return false;
        }

        ArrayList<ArrayList<String>> groups = getPrerequisiteGroups(course);

        // Check that every prerequisite group is satisfied (AND)
        for (ArrayList<String> group : groups) {
            boolean satisfied = false;

            // Only one completed course within each group is needed (OR)
            for (String prerequisite : group) {
                if (student.hasCompletedCourse(prerequisite)) {
                    satisfied = true;
                    break;
                }
            }

            // The student is not eligible if any prerequisite group is unsatisfied
            if (!satisfied) {
                return false;
            }
        }

        // All recorded prerequisite groups have been satisfied
        return true;
    }

    /**
     * Returns the direct and indirect prerequisites of a course
     * using depth-first search.
     *
     * @param course the course code
     * @return a description of the prerequisite chain
     */
    public String describePrerequisiteChain(String course) {
        // Track courses on the current DFS path to detect cycles
        HashSet<String> path = new HashSet<>();
        StringBuilder result = new StringBuilder(); // Stores and builds the prerequisite chain as a string

        // Begin the recursive traversal at depth zero
        buildPrerequisiteChain(course, path, result, 0);

        return result.toString();
    }

    /**
     * Recursively displays the prerequisite chain of a course.
     *
     * @param course the current course
     * @param path courses on the current DFS path
     * @param result the prerequisite chain being constructed
     * @param depth the current depth of the traversal
     */
    private void buildPrerequisiteChain(String course, HashSet<String> path, StringBuilder result, int depth) {

        // Indent each course according to its depth in the prerequisite chain
        String indent = "  ".repeat(depth); // repeat() repeats the two spaces depth times

        // Prevent infinite recursion if the course already exists on the current DFS path
        if (path.contains(course)) {
            result.append(indent + course + " (cycle detected)\n");
            return;
        }

        // Add the current course to the prerequisite chain
        result.append(indent + course + "\n");

        // Stop exploring this path if prerequisite data for the course is unavailable
        if (!isRecorded(course)) {
            result.append(indent + "  (Prerequisite data unavailable)\n");
            return;
        }

        // Add the current course to the DFS path before exploring its prerequisites
        path.add(course);

        // Retrieve the prerequisite groups for the current course
        // All groups must be satisfied, but only one course within each group is required
        ArrayList<ArrayList<String>> groups = getPrerequisiteGroups(course);

        // Only continue exploring if the course has prerequisites
        if (!groups.isEmpty()) {
            // Increase the depth so prerequisites appear below the current course
            int groupDepth = depth + 1;

            // Display "Requires all of" if there are multiple prerequisite groups (AND)
            if (groups.size() > 1) {
                result.append(indent + "  Requires all of:\n");
                groupDepth++;
            }

            // Repeat two spaces groupDepth times to indent the prerequisite groups
            String groupIndent = "  ".repeat(groupDepth);

            // Iterate through each prerequisite group
            for (int i = 0; i < groups.size(); i++) {

                // get the courses in the current prerequisite group
                ArrayList<String> group = groups.get(i);

                // Add a blank line between prerequisite groups.
                if (i > 0) {
                    result.append("\n");
                }

                 // If the group contains only one course then that course is required
                if (group.size() == 1) {

                    // Recursively explore the prerequisites of the required course
                    buildPrerequisiteChain(group.get(0), path,
                            result, groupDepth);
                } else {
                    // If the group contains multiple courses, only one is required (OR)
                    result.append(groupIndent + "Requires one of:\n");

                    // Recursively explore the prerequisites of each alternative course
                    for (String prerequisite : group) {
                        buildPrerequisiteChain(prerequisite, path,
                                result, groupDepth + 1);
                    }
                }
            }
        }

        // Remove the course from the current DFS path when backtracking
        // This allows the same course to appear in other prerequisite paths
        // without incorrectly identifying it as a cycle
        path.remove(course);
    }

    /**
     * Builds a readable sentence for the menu, such as
     * "CSCI140 PO requires CSCI054 PO and CSCI062 PO."
     * Groups with several courses are shown as "(A or B)".
     *
     * @param course the exact course code
     * @return a description of the course's prerequisites and notes
     */
    public String describe(String course)
    {
        if (!isRecorded(course))
        {
            return "No prerequisite data has been recorded for " + course + " yet.";
        }

        String text;
        ArrayList<ArrayList<String>> groups = getPrerequisiteGroups(course);

        // Distinguish courses with no prerequisites from those with recorded requirements
        if (groups.isEmpty())
        {
            text = course + " has no course prerequisites.";
        }
        else
        {
            text = course + " requires ";

            // Join separate prerequisite groups using AND and alternatives within groups using OR
            for (int i = 0; i < groups.size(); i++)
            {
                if (i > 0)
                {
                    text += " and ";
                }
                ArrayList<String> group = groups.get(i);
                if (group.size() == 1)
                {
                    text += group.get(0);
                }
                else
                {
                    text += "(" + String.join(" or ", group) + ")";
                }
            }
            text += ".";
        }

        // Append any additional catalog notes to the description
        String note = getNotes(course);
        if (!note.isEmpty())
        {
            text += "\n  Note: " + note;
        }
        return text;
    }

    /**
     * Returns the number of courses (vertices) in the graph.
     *
     * @return the vertex count
     */
    public int size()
    {
        return vertices.size();
    }

    /**
     * Splits one CSV row while keeping quoted commas and escaped quotes intact.
     * Copied from CourseCatalog, where the same method is private.
     *
     * @param line one complete line from the CSV file
     * @return the fields in their original column order
     * @throws IllegalArgumentException if quotation marks do not close
     */
    private static ArrayList<String> parseCsvLine(String line)
    {
        ArrayList<String> fields = new ArrayList<>();
        StringBuilder field = new StringBuilder();
        boolean insideQuotes = false;

        for (int i = 0; i < line.length(); i++)
        {
            char character = line.charAt(i);
            if (character == '"')
            {
                if (insideQuotes && i + 1 < line.length() && line.charAt(i + 1) == '"')
                {
                    field.append('"');
                    i++; // Two quotes inside a quoted field represent one quote.
                }
                else
                {
                    insideQuotes = !insideQuotes;
                }
            }
            else if (character == ',' && !insideQuotes)
            {
                fields.add(field.toString());
                field.setLength(0);
            }
            else
            {
                field.append(character);
            }
        }

        if (insideQuotes)
        {
            throw new IllegalArgumentException("Unclosed quoted field in CSV row.");
        }
        fields.add(field.toString()); // Also preserves an empty final column.
        return fields;
    }

    /**
     * Part 1 tests the graph structure on made-up course codes.
     * Part 2 loads the real prerequisites.csv and prints a few courses.
     * @param args optional path to the prerequisites CSV file
     * 
     */
    public static void main(String[] args)
    {
        // ---- Part 1: structure tests (made-up codes, not real prerequisites) ----
        PrerequisiteGraph graph = new PrerequisiteGraph();
        graph.addEdge("TEST300", 1, "TEST100");
        graph.addEdge("TEST300", 1, "TEST101");
        graph.addEdge("TEST300", 2, "TEST200");
        graph.addCourse("TEST050");

        System.out.println("vertices -> " + graph.size() + " (expect 5)");
        System.out.println("TEST300 groups -> " + graph.getPrerequisiteGroups("TEST300")
                + " (expect [[TEST100, TEST101], [TEST200]])");
        System.out.println("course with no prerequisites -> " + graph.getPrerequisiteGroups("TEST050")
                + " (expect [])");
        System.out.println("course not in graph -> index " + graph.indexOf("FAKE999")
                + " (expect -1)");
        System.out.println(graph.describe("TEST300")
                + " (expect: TEST300 requires (TEST100 or TEST101) and TEST200.)");
        System.out.println("TEST050 recorded -> " + graph.isRecorded("TEST050") + " (expect true)");
        System.out.println("TEST200 recorded -> " + graph.isRecorded("TEST200")
                + " (expect false: it only appears as a prerequisite)");

        StudentProgress student = new StudentProgress();

        // No completed courses
        System.out.println(graph.meetsPrerequisites("TEST300", student)); // false

        // Complete one prerequisite from the first group
        student.addCompletedCourse("TEST100");
        System.out.println(graph.meetsPrerequisites("TEST300", student)); // false

        // Satisfy both groups
        student.addCompletedCourse("TEST200");
        System.out.println(graph.meetsPrerequisites("TEST300", student)); // true

        // Test the alternative prerequisite
        student.removeCompletedCourse("TEST100");
        student.addCompletedCourse("TEST101");
        System.out.println(graph.meetsPrerequisites("TEST300", student)); // true

        // Course with no prerequisites
        System.out.println(graph.meetsPrerequisites("TEST050", student)); // true

        // Course with unknown prerequisites
        System.out.println(graph.meetsPrerequisites("FAKE999", student)); // false

        // Test direct and indirect prerequisites.
        graph.addEdge("TEST200", 1, "TEST050");

        System.out.println("\nPrerequisite chain:");
        System.out.println(graph.describePrerequisiteChain("TEST300"));

        // Test cycle detection.
        PrerequisiteGraph cycleGraph = new PrerequisiteGraph();

        cycleGraph.addEdge("A", 1, "B");
        cycleGraph.addEdge("B", 1, "C");
        cycleGraph.addEdge("C", 1, "A");

        System.out.println("\nCycle detection test:");
        System.out.println(cycleGraph.describePrerequisiteChain("A"));

        // ---- Part 2: the data ----
        String filename = "prerequisites.csv";
        if (args.length > 0)
        {
            filename = args[0];
        }
        try
        {
            PrerequisiteGraph catalog = new PrerequisiteGraph(filename);
            System.out.println("\nLoaded " + catalog.size() + " courses from " + filename);
            System.out.println(catalog.describe("CSCI140 PO"));
            System.out.println(catalog.describe("CSCI054 PO"));
            System.out.println(catalog.describe("CSCI190 PO"));
            System.out.println(catalog.describe("CSCI050 PO"));
            System.out.println(catalog.describe("MATH060 PO"));
            System.out.println(catalog.describe("CSCI999 PO"));
        }
        catch (IOException exception)
        {
            System.out.println("Could not load " + filename + ": " + exception.getMessage());
        }
    }
}
