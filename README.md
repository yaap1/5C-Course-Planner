# 5C-Course-Planner

## Description

The 5C Course Planner is a Java-based application designed to help students at Pomona College and the other Claremont Colleges simplify their academic planning. Our application brings together course information, major and minor requirements, and prerequisite information together in one place. Students can search for courses across the 5Cs, explore majors and minors, select study tracks based on their interests, and view direct and indirect course prerequisites (prerequisites of a course and prerequisites of its prerequisites). The application also allows students to manage completed courses, track their academic progress, and generate personalized four-year schedules based on their selected program and recorded prerequisite requirements.

## Authors

- Ohemaa Premuh
- Franklyn Forson
- Andrei Motchenko
- Jack He

## Features

- **Browse majors and minors:** Explore Computer Science, Mathematics and Economics majors and minors, view their core courses and academic requirements, and select study tracks based on areas of interest.

- **Course search:** Search for courses across the 5Cs by course code, title, department or instructor. The application supports partial searches and displays matching courses, sections, instructors, meeting days, times and locations. 

- **Prerequisite lookup (CS only):** View direct and indirect course prerequisites (prerequisites of a course and prerequisites of its prerequisites). For example, CS140 requires CS62 (direct prerequisite), and CS62 requires CS51 or an equivalent introductory course (indirect prerequisite of CS140). The application distinguishes between prerequisites that must all be satisfied (AND) and alternative prerequisite options (OR).

- **Generate 4-year schedule:** Generate a four-year schedule based on the selected major or minor, study track, completed courses and recorded prerequisites. The application distributes courses across eight semesters, excludes previously completed courses and attempts to schedule prerequisites before dependent courses. Courses that cannot be scheduled are displayed separately.

- **Add/remove courses for your progress:** Add, remove and view completed courses during the current session. The application validates course codes against the course catalog and prevents duplicate entries. Completed courses are used in prerequisite checking, schedule generation and progress tracking.

- **Degree progress tracking:** Select track in feature #1 (Browse majors and minors), select specific track, then exit and enter Degree progress tracking feature. View completed and remaining core courses (courses associated with a major or minor) and track courses (courses associated with the selected area of specialization). The application displays the number of completed courses, total required courses and completion percentages for both categories.

## Project Structure

We organized our application into separate classes based on their functionality.

| Class | Description |
|---|---|
| `FiveCCoursePlanner.java` | Serves as the main entry point, loads the datasets, initializes the application components and launches the main menu. |
| `PlannerMenu.java` | Handles user interaction, menu navigation, input validation and integration of the different features. |
| `Course.java` | Represents an individual course and stores its course code, title, department, college and associated sections. |
| `CourseSection.java` | Represents an individual course section, including its instructors, meeting days, times and location. |
| `CourseCatalog.java` | Loads course information from the CSV dataset and uses an ArrayList and HashMap to store and efficiently retrieve courses. |
| `Search.java` | Handles course searches by course code, title, department and instructor. |
| `Major.java` | Represents a major or minor and manages its foundation courses, study tracks and academic requirements. |
| `ProgramCatalog.java` | Creates and manages the supported majors, minors and their associated study tracks. |
| `PrerequisiteGraph.java` | Uses a directed graph to represent prerequisite relationships, handle alternative prerequisite options, check eligibility and explore direct and indirect prerequisites using depth-first search (DFS). |
| `StudentProgress.java` | Uses a HashSet to store completed courses and supports adding, removing and checking completed courses. |
| `ScheduleGenerator.java` | Generates personalized four-year schedules based on the selected major or minor, study track, completed courses and recorded prerequisite relationships. |

This GitDiagram may also be helpful in understanding the overall structure of our application and how its different components are connected: https://gitdiagram.com/yaap1/5c-course-planner

## Example Usage

After launching the application by running the `FiveCCoursePlanner.java` class, the following main menu will appear:

```text
Main menu:
1. Browse/search majors and minors
2. Search courses
3. Look up course prerequisites (currently for CS only)
4. Generate 4-year schedule
5. Add/remove courses for your progress
6. Degree progress tracking
0. Exit
Enter your choice: 
```

### Example 1: Searching for a Course

1. Select option 2 from the main menu.
2. Select option 1 to search by course code.
3. Enter `CSCI062 PO`.

The application displays matching courses, sections, instructors and meeting times.

### Example 2: Checking Course Prerequisites

1. Select option 3 from the main menu.
2. Enter `CSCI140 PO`.
3. Select Algorithms from the matching courses.

The application displays the prerequisite chain and determines whether the recorded prerequisites have been satisfied.

### Example 3: Generating a Personalized Schedule

1. Select option 5 and add `CSCI051 PO` and `CSCI054 PO` as completed courses.
2. Return to the main menu and select option 4.
3. Select Majors and search for Computer Science.
4. Select the Computer Science Major.
5. Select the Artificial Intelligence and Machine Learning track.

The application generates a four-year schedule that excludes the previously completed courses and considers recorded prerequisites.

### Example 4: Tracking progress of degree 

uses feature #1 (Browse/search majors and minors) and feature #5 (Add/remove courses for your progress). 

Scenario: Let's say Jack has completed CS51 and CS62 and wants to check his progress towards the 'Human-Centered and Responsible Computing' track for CS majors. Here's what he would do to check his degree progress:

1. Select option 1 on main menu: Browse/search majors and minors
2. Select option 1 to enter Majors
3. Enter subject name (CS)
4. Select option 5: Human-Centered and Responsible Computing
5. Enter 0 until you are back at the main menu
6. Select option 5: Add/remove courses for your progress
7. Select option 1: Add a completed course, and enter CSCI051 PO
8. Repeat above step for CSCI062 PO
9. Enter 0 to return to main menu
10. Select option 6: Degree progress tracking
11. Select option 1 to view major/minor progress, and enter cs
12. Select option 1 to view Computer Science major

These are just a few examples of how to use our application. Our application can do much more, so make sure to explore the different features it offers!

Note: When searching for courses and manipulating schedules, make sure to follow the correct course code format where necessary. In general, the format consists of the department code, course number and college code. For example, `CSCI062 PO` and `csci054 po` are valid course codes, but `CSCI62 PO` (missing the leading zero before 62) and `CSCI062` (missing the college code) are not valid course codes.

## JavaDoc Documentation

The generated JavaDoc documentation describes the classes and methods used in the application.

[View JavaDoc Documentation](docs/index.html)

To view the documentation locally, open `docs/index.html` in a web browser.