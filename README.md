# 5C-Course-Planner

## Description

The 5C Course Planner is a Java-based application designed to help students at Pomona College and the other Claremont Colleges simplify their academic planning. It brings course information, major and minor requirements, and prerequisite information together in one place. Students can search for courses across the 5Cs, explore majors and minors, select study tracks based on their interests, and view direct and indirect course prerequisites. The application also allows students to manage completed courses, track their academic progress, and generate personalized four-year schedules based on their selected program and recorded prerequisite requirements.

## Authors

- Ohemaa Premuh
- Franklyn Forson
- Andrei Motchenko
- Jack He

## Features

- **Browse majors and minors:** Explore Computer Science, Mathematics and Economics majors and minors, view associated courses and select study tracks.

- **Course search:** Search for courses across the 5Cs by course code, title, department or instructor. Each course
displays course sections, instructors and meeting times.

- **Prerequisite lookup:** View direct and indirect course prerequisites (prerequisites of a course and prerequisites of its prerequisites). For example, CS140 requires CS62 (direct prerequisite), and CS62 requires CS51 (indirect prerequisite of CS140). Users can also view alternative prerequisite options and check their eligibility based on completed courses.

- **Schedule generation:** Generate a personalized four-year schedule based on the selected major or minor, study track, completed courses and recorded prerequisites.

- **Completed course management:** Add, remove and view completed courses during the current session.

- **Progress tracking:** View completed and remaining foundation (core courses associated with a major or minor) and track courses (courses associated with the selected area of specialization), along with their completion percentages.

## How to Run the Application

Make sure you have the Java Development Kit (JDK) installed.

1. Clone the GitHub repository:

   ```bash
   git clone https://github.com/yaap1/5C-Course-Planner.git
   ```

2. Navigate to the project directory:

   ```bash
   cd 5C-Course-Planner
   ```

3. Compile the Java files:

   ```bash
   javac *.java
   ```

4. Run the application:

   ```bash
   java FiveCCoursePlanner
   ```

Alternatively, open the project in VS Code and run the main method in `FiveCCoursePlanner.java`.

Make sure `fall_2026_course_schedule.csv` and `prerequisites.csv` are in the project directory.

## Example Usage

After running the application, the following main menu will appear:

```text
Main menu:
1. Browse/search majors and minors
2. Search courses
3. Look up course prerequisites
4. Generate 4-year schedule
5. Manage completed courses
6. View major/minor progress
0. Exit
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

## JavaDoc Documentation

The generated JavaDoc documentation describes the classes and methods used in the application.

[View JavaDoc Documentation](docs/index.html)

To view the documentation locally, open `docs/index.html` in a web browser.