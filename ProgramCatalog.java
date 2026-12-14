import java.util.ArrayList;

/**
 * Builds and searches major and minor tracks.
 * Math major rules follow the supplied catalog. Economics themes are suggestions.
 *
 * @author Andrey Motchenko
 */
public class ProgramCatalog {
    private ArrayList<Major> programs;

    /**
     * Creates the six programs supported by this prototype.
     *
     * @param catalog the catalog containing available courses
     * @throws IllegalArgumentException if a required course is missing from the catalog
     */
    public ProgramCatalog(CourseCatalog catalog) {
        programs = new ArrayList<>();

        // Create and store the six supported majors and minors
        programs.add(createComputerScienceMajor(catalog));
        programs.add(createComputerScienceMinor(catalog));
        programs.add(createMathematicsMajor(catalog));
        programs.add(createMathematicsMinor(catalog));
        programs.add(createEconomicsMajor(catalog));
        programs.add(createEconomicsMinor(catalog));
    }

    /** Searches subject names and filters by Major, Minor, or All. 
     * 
     * @param query the search text used to find programs
     * @param type the type of program to search for
     * @return a list of matching programs
     * 
    */
    public ArrayList<Major> searchPrograms(String query, String type) {
        ArrayList<Major> matches = new ArrayList<>();

        // Remove extra whitespace and convert the query to lowercase
        String text = query.trim().toLowerCase();

        // Allow users to search for Computer Science using "CS"
        if (text.equals("cs")) {
            text = "computer science";
        }

        // Find programs that match both the search query and the selected program type
        for (Major program : programs) {
            boolean matchesName = program.getName().toLowerCase().contains(text);
            boolean matchesType = type.equals("All") || program.getType().equals(type);
            if (matchesName && matchesType) {
                matches.add(program);
            }
        }
        return matches;
    }

    /**
     * Builds the Computer Science major with five suggested study tracks.
     *
     * @param catalog the catalog containing available courses
     * @return the Computer Science major
     * @throws IllegalArgumentException if a required course is missing from the catalog
     */
    public static Major createComputerScienceMajor(CourseCatalog catalog) {
        Major major = new Major("Computer Science");

        // Add the foundation courses shared by all tracks in this program
        addFoundationCourses(major, catalog, new String[] {
            "CSCI051 PO", "CSCI054 PO", "CSCI062 PO",
            "CSCI101 PO", "CSCI105 PO", "CSCI140 PO"
        });

        // Add the suggested study tracks and their associated courses
        major.addTrack("Software Engineering and Systems",
                "Explore software projects, programming languages, databases, and operating systems.",
                courseList(catalog, new String[] {
                    "CSCI123 HM", "CSCI131 HM", "CSCI133 HM", "CSCI134 PO"
                }));
        major.addTrack("Artificial Intelligence and Machine Learning",
                "Explore machine learning, neural networks, and natural language processing.",
                courseList(catalog, new String[] {
                    "CSCI158 PZ", "CSCI152 HM", "CSCI159 HM"
                }));
        major.addTrack("Data Science and Databases",
                "Explore data science foundations, database systems, big data, and data mining.",
                courseList(catalog, new String[] {
                    "CSCI036 CM", "CSCI133 HM", "CSCI143 CM", "CSCI145 CM"
                }));
        major.addTrack("Theory and Advanced Algorithms",
                "Explore advanced data structures and algorithmic game theory.",
                courseList(catalog, new String[] {
                    "CSCI181AFHM", "CSCI181AGPO"
                }));
        major.addTrack("Human-Centered and Responsible Computing",
                "Explore human-centered methods, experiments in human vision, and software ethics.",
                courseList(catalog, new String[] {
                    "CSCI120 HM", "CSCI181ACHM", "CSCI181E PO"
                }));
        return major;
    }

    /**
     * Builds three suggested Computer Science minor tracks.
     *
     * @param catalog the catalog containing available courses
     * @return the Computer Science minor
     * @throws IllegalArgumentException if a required course is missing from the catalog
     */
    private static Major createComputerScienceMinor(CourseCatalog catalog) {
        Major minor = new Major("Computer Science", "Minor");

        // Add the foundation courses shared by all tracks in this program
        addFoundationCourses(minor, catalog, new String[] {
            "CSCI051 PO", "CSCI054 PO", "CSCI062 PO"
        });

        // Add the suggested study tracks and their associated courses
        minor.addTrack("Programming and Databases",
                "Explore programming languages and database systems.",
                courseList(catalog, new String[] {"CSCI131 HM", "CSCI133 HM"}));
        minor.addTrack("AI and Data",
                "Explore machine learning and natural language processing.",
                courseList(catalog, new String[] {"CSCI158 PZ", "CSCI159 HM"}));
        minor.addTrack("Theory and Algorithms",
                "Explore languages, computation, and algorithm design.",
                courseList(catalog, new String[] {"CSCI101 PO", "CSCI140 PO"}));
        return minor;
    }

    /**
     * Builds Pomona's four mathematics tracks and their requirement summaries.
     *
     * @param catalog the catalog containing available courses
     * @return the Mathematics major
     * @throws IllegalArgumentException if a required course is missing from the catalog
     */
    private static Major createMathematicsMajor(CourseCatalog catalog) {
        Major major = new Major("Mathematics");
        major.setTrackHeading("Official tracks");

        // Add the foundation courses shared by all tracks in this program
        addFoundationCourses(major, catalog, new String[] {
            "MATH030 PO", "MATH031 PO", "MATH032 PO", "MATH060 PO",
            "MATH058 PO", "ECON057 PO", "MATH190 PO"
        });

        // Add requirement summaries that apply to all tracks in the major
        major.addSharedRequirement("Single-variable calculus: complete BOTH "
                + options(catalog, new String[] {"MATH030 PO", "MATH031 PO"}));
        major.addSharedRequirement("Multivariable or vector calculus: choose ONE of "
                + options(catalog, new String[] {"MATH032 PO", "MATH067 PO"}));
        major.addSharedRequirement("Linear algebra: "
                + options(catalog, new String[] {"MATH060 PO"}));
        major.addSharedRequirement("Statistics: choose ONE of "
                + options(catalog, new String[] {"MATH058 PO", "MATH058B PO"})
                + ". Catalog alternatives include ECON 057, PSYCH 158, or another MATH 15X course except MATH 151.");
        major.addSharedRequirement("Complete eight additional upper-division courses within the selected track.");
        major.addSharedRequirement("Senior exercise: complete BOTH "
                + options(catalog, new String[] {"MATH190 PO", "MATH191 PO"})
                + ", including the thesis paper and oral presentation.");
        major.addSharedRequirement("A math professor must be an academic advisor. Prior work may waive calculus or linear algebra.");
        major.addSharedRequirement("At most one upper-division course may count with pass/no-credit grading.");
        major.addSharedRequirement("Distinction: excellent thesis plus at least two additional math courses numbered 120 or above for letter grades.");
        major.addSharedRequirement("Fall graduates are expected to finish the thesis on-cycle the year before graduation.");

        // Add the General Mathematics track and its specific requirements
        major.addTrack("General Mathematics",
                "Broad study across statistics, continuous mathematics, analysis, and algebra or combinatorics.",
                courseList(catalog, new String[] {
                    "MATH152 PO", "MATH154 PO", "MATH102 PO", "MATH113 PO", "MATH151 PO",
                    "MATH101 PO", "MATH131 PO", "MATH103 PO", "MATH137 PO", "CSCI140 PO"
                }));
        major.addTrackRequirement(0, "Choose ONE statistics course: "
                + options(catalog, new String[] {
                    "MATH150 PO", "MATH152 PO", "MATH153 PO", "MATH154 PO", "MATH155 PO", "MATH158 PO"
                }));
        major.addTrackRequirement(0, "Choose ONE course from this group: "
                + options(catalog, new String[] {
                    "MATH102 PO", "MATH112 PO", "MATH113 PO", "MATH151 PO", "MATH187 PO"
                }));
        major.addTrackRequirement(0, "Choose ONE analysis course: "
                + options(catalog, new String[] {"MATH101 PO", "MATH131 PO", "MATH135 PO", "MATH136 HM"}));
        major.addTrackRequirement(0, "Choose ONE algebra or combinatorics course: "
                + options(catalog, new String[] {"MATH103 PO", "MATH171 PO", "MATH173 PO"}));
        major.addTrackRequirement(0, "Choose TWO additional full-credit courses: math numbered above 100, or related options "
                + options(catalog, new String[] {
                    "BIOL173 PO", "CHEM001B PO", "CHEM051 PO", "CHEM158A PO", "CHEM158B PO",
                    "ECON052 PO", "ECON101 PO", "ECON102 PO", "ECON107 PO", "ECON154 PO", "ECON167 PO",
                    "GEOL129 PO", "GEOL185 PO", "PHYS042 PO", "PHYS070 PO", "PHYS072 PO"
                }) + "; CS numbered above 50; or physics numbered above 100. Other related courses need approval.");
        major.addTrackRequirement(0, "Choose TWO additional mathematics courses numbered 120 or above.");

        // Add the Pure Mathematics track and its specific requirements
        major.addTrack("Pure Mathematics",
                "Study analysis, algebra, and geometry or topology, with further upper-division mathematics.",
                courseList(catalog, new String[] {
                    "MATH101 PO", "MATH102 PO", "MATH103 PO", "MATH131 PO",
                    "MATH113 PO", "MATH151 PO", "MATH154 PO", "MATH137 PO", "MATH152 PO"
                }));
        major.addTrackRequirement(1, "Transition course: choose ONE of "
                + options(catalog, new String[] {"MATH101 PO", "MATH102 PO", "MATH103 PO"}));
        major.addTrackRequirement(1, "Complete BOTH "
                + options(catalog, new String[] {"MATH131 PO", "MATH171 PO"}));
        major.addTrackRequirement(1, "Choose ONE second-semester course: "
                + options(catalog, new String[] {"MATH132 PO", "MATH172 PO", "MATH174 PO"})
                + ", or another approved second-semester abstract algebra course.");
        major.addTrackRequirement(1, "Choose ONE geometry/topology or complex-analysis course: "
                + options(catalog, new String[] {"MATH135 PO", "MATH136 HM", "MATH145 PO", "MATH147 PO"}));
        major.addTrackRequirement(1, "Choose ONE course from this group: "
                + options(catalog, new String[] {
                    "MATH102 PO", "MATH103 PO", "MATH106 HM", "MATH112 PO", "MATH113 PO", "MATH151 PO",
                    "MATH154 PO", "MATH155 PO", "MATH158 PO", "MATH160 CM", "MATH173 PO", "MATH187 PO"
                }));
        major.addTrackRequirement(1, "Choose TWO additional full-credit mathematics courses numbered 120 or above.");
        major.addTrackRequirement(1, "If MATH131 PO replaces the MATH101 PO transition requirement, choose THREE additional courses instead of two in the final group.");

        // Add the Applied Mathematics track and its specific requirements
        major.addTrack("Applied Mathematics",
                "Combine differential equations, probability, modeling, and mathematics related to other fields.",
                courseList(catalog, new String[] {
                    "MATH102 PO", "MATH151 PO", "MATH131 PO", "MATH152 PO", "MATH154 PO",
                    "CSCI140 PO", "ECON101 PO", "ECON102 PO", "ECON107 PO", "ECON154 PO"
                }));
        major.addTrackRequirement(2, "Complete ALL THREE: "
                + options(catalog, new String[] {"MATH102 PO", "MATH151 PO", "MATH183 PO"}));
        major.addTrackRequirement(2, "Choose TWO from "
                + options(catalog, new String[] {"MATH131 PO", "MATH132 PO"})
                + "; (" + options(catalog, new String[] {"MATH135 PO"})
                + " OR " + options(catalog, new String[] {"MATH136 HM"}) + "); "
                + options(catalog, new String[] {"MATH180 PO", "MATH181 PO", "MATH189B PO"}));
        major.addTrackRequirement(2, "Choose THREE additional full-credit courses across categories (a), (b), and (c), with AT LEAST ONE from (a).");
        major.addTrackRequirement(2, "Category (a): "
                + options(catalog, new String[] {
                    "MATH150 PO", "MATH152 PO", "MATH154 PO", "MATH155 PO", "MATH156 HM", "MATH158 PO",
                    "MATH160 CM", "MATH164 HM", "MATH165 HM", "MATH186 HM", "MATH187 PO", "CSCI140 PO"
                }));
        major.addTrackRequirement(2, "Category (b): mathematics courses numbered above 100.");
        major.addTrackRequirement(2, "Category (c): "
                + options(catalog, new String[] {
                    "BIOL104 PO", "BIOL133L KS", "BIOL173 PO", "CHEM158A PO", "CHEM158B PO",
                    "ECON101 PO", "ECON102 PO", "ECON107 PO", "ECON154 PO", "ECON167 PO",
                    "GEOL129 PO", "GEOL185 PO", "PHYS125 PO", "PHYS142 PO", "PHYS160 PO", "PHYS170 PO", "PHYS175 PO"
                }));

        // Add the Statistics track and its specific requirements
        major.addTrack("Statistics",
                "Combine probability and statistical theory with data analysis and further mathematics.",
                courseList(catalog, new String[] {
                    "MATH151 PO", "MATH152 PO", "MATH058 PO", "MATH101 PO", "MATH131 PO",
                    "MATH103 PO", "MATH113 PO", "MATH137 PO", "MATH154 PO"
                }));
        major.addTrackRequirement(3, "Complete BOTH "
                + options(catalog, new String[] {"MATH151 PO", "MATH152 PO"}));
        major.addTrackRequirement(3, "Complete an APPROVED data-analysis experience from "
                + options(catalog, new String[] {
                    "MATH058 PO", "MATH058B PO", "MATH150 PO", "MATH153 PO", "MATH154 PO", "MATH155 PO", "MATH158 PO"
                }));
        major.addTrackRequirement(3, "Choose ONE analysis course: "
                + options(catalog, new String[] {"MATH101 PO", "MATH131 PO"}));
        major.addTrackRequirement(3, "Choose FOUR additional full-credit courses from "
                + options(catalog, new String[] {
                    "MATH103 PO", "MATH112 PO", "MATH113 PO", "MATH131 PO", "MATH132 PO"
                }) + "; (" + options(catalog, new String[] {"MATH135 PO"})
                + " OR " + options(catalog, new String[] {"MATH136 HM"}) + "); "
                + options(catalog, new String[] {
                    "MATH137 PO", "MATH150 PO", "MATH153 PO", "MATH154 PO", "MATH155 PO", "MATH156 HM",
                    "MATH158 PO", "MATH160 CM", "MATH173 PO", "MATH183 PO", "MATH186 HM", "MATH187 PO", "MATH188 HM"
                }) + "; or courses numbered in the 350s at Claremont Graduate University.");
        return major;
    }

    /**
     * Builds three suggested Mathematics minor tracks.
     *
     * @param catalog the catalog containing available courses
     * @return the Mathematics minor
     * @throws IllegalArgumentException if a required course is missing from the catalog
     */
    private static Major createMathematicsMinor(CourseCatalog catalog) {
        Major minor = new Major("Mathematics", "Minor");

        // Add the foundation courses shared by all tracks in this program
        addFoundationCourses(minor, catalog, new String[] {
            "MATH030 PO", "MATH031 PO", "MATH060 PO"
        });

        // Add the suggested study tracks and their associated courses
        minor.addTrack("Discrete Mathematics",
                "Explore proofs, combinatorics, and cryptography.",
                courseList(catalog, new String[] {
                    "MATH055 HM", "MATH103 PO", "MATH113 PO"
                }));
        minor.addTrack("Applied Mathematics",
                "Explore multivariable calculus, differential equations, and modeling.",
                courseList(catalog, new String[] {
                    "MATH032 PO", "MATH102 PO", "MATH183 SC"
                }));
        minor.addTrack("Probability and Data",
                "Explore probability, statistical theory, and computational statistics.",
                courseList(catalog, new String[] {
                    "MATH151 PO", "MATH152 PO", "MATH154 PO"
                }));
        return minor;
    }

    /**
     * Builds the Economics major with its core courses and four suggested elective themes.
     *
     * @param catalog the catalog containing available courses
     * @return the Economics major
     * @throws IllegalArgumentException if a required course is missing from the catalog
     */
    private static Major createEconomicsMajor(CourseCatalog catalog) {
        Major major = new Major("Economics");
        major.setTrackHeading("Suggested elective themes");

        // Add the foundation courses shared by all tracks in this program
        addFoundationCourses(major, catalog, new String[] {
            "ECON051 PO", "ECON052 PO", "ECON057 PO",
            "ECON101 PO", "ECON102 PO", "ECON107 PO", "MATH030 PO"
        });

        // Add requirement summaries that apply to all tracks in the major
        major.addSharedRequirement("Introductory core: complete ALL THREE "
                + options(catalog, new String[] {"ECON051 PO", "ECON052 PO", "ECON057 PO"}));
        major.addSharedRequirement("Intermediate core: complete BOTH "
                + options(catalog, new String[] {"ECON101 PO", "ECON102 PO"}));
        major.addSharedRequirement("Econometrics core: choose ONE of "
                + options(catalog, new String[] {"ECON107 PO", "ECON167 PO"}));
        major.addSharedRequirement("Complete FIVE additional economics electives numbered 115 or above.");
        major.addSharedRequirement("At least TWO electives must require an intermediate core course; Pomona courses numbered 150 or above meet this category.");
        major.addSharedRequirement("Take the SIX core courses and at least THREE of the five electives at Pomona unless an exception is approved.");
        major.addSharedRequirement("Complete a course at Pomona in calculus (MATH030 PO or higher), or mathematics with calculus as a prerequisite.");
        major.addSharedRequirement("Senior exercise: complete BOTH "
                + options(catalog, new String[] {"ECON190 PO", "ECON195 PO"}));
        major.addSharedRequirement("ECON190 PO is offered in spring. Take ECON195 PO in the graduation semester.");
        major.addSharedRequirement("Economics and the math requirement need letter grades; core courses require C- or better. At most one accounting elective may count.");
        major.addSharedRequirement("Placement may waive ECON051 PO or ECON052 PO; skipping BOTH requires an additional economics elective.");
        major.addSharedRequirement("An economics advisor is expected when declaring the major. Course approvals and exceptions are not checked here.");

        // Add the four suggested elective paths and their associated courses
        major.addTrack("Finance and Markets",
                "Five suggested electives in corporate finance, monetary policy, international macro, investments, and banking.",
                courseList(catalog, new String[] {
                    "ECON157 PO", "ECON152 PO", "ECON163 PO", "ECON139 CM", "ECON135 CM"
                }));
        major.addTrack("Economic Data Analysis",
                "Five suggested electives in empirical methods, urban and strategic behavior, statistical learning, and experiments.",
                courseList(catalog, new String[] {
                    "ECON132 PO", "ECON153 PO", "ECON154 PO", "ECON122 CM", "ECON179 CM"
                }));
        major.addTrack("Policy and Development",
                "Five suggested electives in development, resource policy, urban economics, monetary policy, and Latin America.",
                courseList(catalog, new String[] {
                    "ECON126 PO", "ECON125 PO", "ECON153 PO", "ECON152 PO", "ECON124 PO"
                }));
        major.addTrack("Economic Theory and Strategy",
                "Five suggested electives in game theory, monetary and international macro, industrial organization, and experiments.",
                courseList(catalog, new String[] {
                    "ECON154 PO", "ECON152 PO", "ECON163 PO", "ECON165 CM", "ECON179 CM"
                }));
        return major;
    }

    /**
     * Builds three suggested Economics minor tracks.
     *
     * @param catalog the catalog containing available courses
     * @return the Economics minor
     * @throws IllegalArgumentException if a required course is missing from the catalog
     */
    private static Major createEconomicsMinor(CourseCatalog catalog) {
        Major minor = new Major("Economics", "Minor");

        // Add the foundation courses shared by all tracks in this program
        addFoundationCourses(minor, catalog, new String[] {"ECON051 PO", "ECON052 PO"});

        // Add the suggested study tracks and their associated courses
        minor.addTrack("Finance and Markets",
                "Explore corporate finance and monetary policy.",
                courseList(catalog, new String[] {"ECON157 PO", "ECON152 PO"}));
        minor.addTrack("Data and Policy",
                "Explore economic statistics, econometrics, and urban economics.",
                courseList(catalog, new String[] {
                    "ECON057 PO", "ECON107 PO", "ECON153 PO"
                }));
        minor.addTrack("International Economics and Development",
                "Explore international economics and economic development.",
                courseList(catalog, new String[] {"ECON123 PO", "ECON126 PO", "ECON124 PO"}));
        return minor;
    }

    /**
     * Looks up exact CSV codes and returns the matching Course objects.
     *
     * @param catalog the catalog containing available courses
     * @param codes the course codes to look up
     * @return a list of the matching Course objects
     * @throws IllegalArgumentException if a course code is not found in the catalog
     */
    private static ArrayList<Course> courseList(CourseCatalog catalog, String[] codes) {
        ArrayList<Course> courses = new ArrayList<>();

        // Retrieve the Course object associated with each course code
        for (String code : codes) {
            courses.add(catalog.getCourse(code));
        }
        return courses;
    }

    /**
     * Creates a string of course code options and identifies courses
     * that are not available in the CSV.
     *
     * @param catalog the catalog containing available courses
     * @param codes the course codes to display
     * @return a string of course codes separated by semicolons
     */
    private static String options(CourseCatalog catalog, String[] codes) {
        ArrayList<Course> available = catalog.getCourses();
        String result = "";
        for (String code : codes) {
            boolean found = false;
            for (Course course : available) {
                if (course.getCourseCode().equals(code)) {
                    found = true;
                    break;
                }
            }

            // Separate the course codes using semicolons
            if (!result.isEmpty()) {
                result += "; ";
            }
            result += code;

            // Indicate when a course is not available in the CSV
            if (!found) {
                result += " [not in CSV]";
            }
        }
        return result;
    }

    /**
     * Adds shared starting-course examples, not an official requirement list.
     *
     * @param program the major or minor to add foundation courses to
     * @param catalog the catalog containing available courses
     * @param codes the course codes of the foundation courses
     * @throws IllegalArgumentException if a course code is not found in the catalog
     */
    private static void addFoundationCourses(Major program, CourseCatalog catalog, String[] codes) {
        // Look up each course and add it to the program's foundation courses
        for (String code : codes) {
            program.addFoundationCourse(catalog.getCourse(code));
        }
    }
}
