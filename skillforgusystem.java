package dsa.project;

import java.io.*;
import java.util.*;
import java.time.LocalDate;

public class skillforgusystem {

    static String basePath = System.getProperty("user.dir");

    static String studentFile = basePath + "/student.csv";
    static String assignmentFile = basePath + "/assignments.csv";
    static String scoreFile = basePath + "/scores.csv";

    public static void main(String[] args) {

        resetAssignmentsFile(); // silently recreate assignments file

        Scanner sc = new Scanner(System.in);

        while (true) {

            System.out.println("\n===== SkillForge System =====");
            System.out.println("1 Faculty Login");
            System.out.println("2 Student Login");
            System.out.println("3 Exit");

            System.out.print("Enter choice: ");
            int ch = sc.nextInt();
            sc.nextLine();

            switch (ch) {

                case 1:
                    System.out.print("Enter FacultyID: ");
                    String fid = sc.nextLine();

                    if (facultyExists(fid)) {
                        facultyMenu(sc, fid);
                    } else {
                        System.out.println("Invalid FacultyID");
                    }
                    break;

                case 2:
                    System.out.print("Enter StudentID: ");
                    String sid = sc.nextLine();

                    if (studentExists(sid)) {
                        studentMenu(sc, sid);
                    } else {
                        System.out.println("Student not found");
                    }
                    break;

                case 3:
                    return;

                default:
                    System.out.println("Invalid choice");
            }
        }
    }

    // recreate assignments.csv silently
    static void resetAssignmentsFile() {

        try {

            File file = new File(assignmentFile);

            if (file.exists()) {
                file.delete();
            }

            FileWriter fw = new FileWriter(assignmentFile);
            fw.close();

        } catch (Exception e) {
        }
    }

    // Check Faculty
    static boolean facultyExists(String fid) {

        try {

            BufferedReader br = new BufferedReader(new FileReader(studentFile));
            String line;

            while ((line = br.readLine()) != null) {

                String data[] = line.split(",");

                if (data.length >= 6 && data[5].equals(fid)) {
                    br.close();
                    return true;
                }
            }

            br.close();

        } catch (Exception e) {
        }

        return false;
    }

    // Check Student
    static boolean studentExists(String sid) {

        try {

            BufferedReader br = new BufferedReader(new FileReader(studentFile));
            String line;

            while ((line = br.readLine()) != null) {

                String data[] = line.split(",");

                if (data[0].equals(sid)) {
                    br.close();
                    return true;
                }
            }

            br.close();

        } catch (Exception e) {
        }

        return false;
    }

    // Faculty Menu
    static void facultyMenu(Scanner sc, String fid) {

        while (true) {

            System.out.println("\n----- Faculty Menu -----");
            System.out.println("1 View My Students");
            System.out.println("2 Search Student");
            System.out.println("3 Add Assignment");
            System.out.println("4 View My Assignments");
            System.out.println("5 Add Student Score");
            System.out.println("6 View Scores Given By Me");
            System.out.println("7 Back");

            int ch = sc.nextInt();
            sc.nextLine();

            switch (ch) {

                case 1:
                    viewMyStudents(fid);
                    break;

                case 2:
                    searchStudent(sc, fid);
                    break;

                case 3:
                    addAssignment(sc, fid);
                    break;

                case 4:
                    viewMyAssignments(fid);
                    break;

                case 5:
                    addScore(sc, fid);
                    break;

                case 6:
                    viewScoresByFaculty(fid);
                    break;

                case 7:
                    return;
            }
        }
    }

    // View Students assigned to Faculty
    static void viewMyStudents(String fid) {

        try {

            BufferedReader br = new BufferedReader(new FileReader(studentFile));
            String line;

            System.out.println("\nID   Name   Course");

            while ((line = br.readLine()) != null) {

                String data[] = line.split(",");

                if (data.length >= 6 && data[5].equals(fid)) {

                    System.out.printf("%-6s %-10s %-10s\n",
                            data[0], data[1], data[3]);
                }
            }

            br.close();

        } catch (Exception e) {
        }
    }

    // Search Student
    static void searchStudent(Scanner sc, String fid) {

        System.out.print("Enter StudentID: ");
        String id = sc.nextLine();

        try {

            BufferedReader br = new BufferedReader(new FileReader(studentFile));
            String line;

            while ((line = br.readLine()) != null) {

                String data[] = line.split(",");

                if (data[0].equals(id) && data[5].equals(fid)) {

                    System.out.println("Name: " + data[1]);
                    System.out.println("Course: " + data[3]);
                    br.close();
                    return;
                }
            }

            br.close();
            System.out.println("Student not assigned to you");

        } catch (Exception e) {
        }
    }

    // Add Assignment with duplicate check
    static void addAssignment(Scanner sc, String fid) {

        try {

            System.out.print("Enter AssignmentID: ");
            String id = sc.nextLine();

            BufferedReader br = new BufferedReader(new FileReader(assignmentFile));
            String line;

            while ((line = br.readLine()) != null) {

                String data[] = line.split(",");

                if (data[0].equals(id)) {
                    System.out.println("Assignment ID already exists");
                    br.close();
                    return;
                }
            }

            br.close();

            System.out.print("Enter Title: ");
            String title = sc.nextLine();

            System.out.print("Enter Course: ");
            String course = sc.nextLine();

            FileWriter fw = new FileWriter(assignmentFile, true);

            fw.write(id + "," + title + "," + course + "," + fid + "\n");

            fw.close();

            System.out.println("Assignment Added Successfully");

        } catch (Exception e) {
            System.out.println("Error writing assignment");
        }
    }

    // View Assignments by Faculty
    static void viewMyAssignments(String fid) {

        try {

            BufferedReader br = new BufferedReader(new FileReader(assignmentFile));
            String line;

            System.out.println("\nAssignmentID Title Course");

            while ((line = br.readLine()) != null) {

                String data[] = line.split(",");

                if (data.length >= 4 && data[3].equals(fid)) {

                    System.out.printf("%-12s %-10s %-10s\n",
                            data[0], data[1], data[2]);
                }
            }

            br.close();

        } catch (Exception e) {
        }
    }

    // Add Score
    static void addScore(Scanner sc, String fid) {

        try {

            System.out.print("Enter StudentID: ");
            String sid = sc.nextLine();

            if (!studentBelongsToFaculty(sid, fid)) {
                System.out.println("Student not assigned to you");
                return;
            }

            System.out.print("Enter AssignmentID: ");
            String aid = sc.nextLine();

            System.out.print("Enter Score: ");
            String score = sc.nextLine();

            String date = LocalDate.now().toString();

            FileWriter fw = new FileWriter(scoreFile, true);

            fw.write(UUID.randomUUID() + "," + sid + "," + aid + "," + score + "," + date + "," + fid + "\n");

            fw.close();

            System.out.println("Score Added");

        } catch (Exception e) {
        }
    }

    // Check Student belongs to Faculty
    static boolean studentBelongsToFaculty(String sid, String fid) {

        try {

            BufferedReader br = new BufferedReader(new FileReader(studentFile));
            String line;

            while ((line = br.readLine()) != null) {

                String data[] = line.split(",");

                if (data[0].equals(sid) && data[5].equals(fid)) {
                    br.close();
                    return true;
                }
            }

            br.close();

        } catch (Exception e) {
        }

        return false;
    }

    // View Scores by Faculty
    static void viewScoresByFaculty(String fid) {

        try {

            BufferedReader br = new BufferedReader(new FileReader(scoreFile));
            String line;

            System.out.println("\nStudentID AssignmentID Score Date");

            while ((line = br.readLine()) != null) {

                String data[] = line.split(",");

                if (data.length >= 6 && data[5].equals(fid)) {

                    System.out.printf("%-10s %-12s %-6s %-10s\n",
                            data[1], data[2], data[3], data[4]);
                }
            }

            br.close();

        } catch (Exception e) {
        }
    }

    // Student Menu
    static void studentMenu(Scanner sc, String sid) {

        while (true) {

            System.out.println("\n----- Student Menu -----");
            System.out.println("1 View My Profile");
            System.out.println("2 View My Assignments");
            System.out.println("3 View My Scores");
            System.out.println("4 Back");

            int ch = sc.nextInt();
            sc.nextLine();

            switch (ch) {

                case 1:
                    viewProfile(sid);
                    break;

                case 2:
                    viewAssignmentsForStudent(sid);
                    break;

                case 3:
                    viewMyScores(sid);
                    break;

                case 4:
                    return;
            }
        }
    }

    // View Profile
    static void viewProfile(String sid) {

        try {

            BufferedReader br = new BufferedReader(new FileReader(studentFile));
            String line;

            while ((line = br.readLine()) != null) {

                String data[] = line.split(",");

                if (data[0].equals(sid)) {

                    System.out.println("Name: " + data[1]);
                    System.out.println("Course: " + data[3]);
                    System.out.println("Faculty: " + data[5]);
                }
            }

            br.close();

        } catch (Exception e) {
        }
    }

    // View Assignments for Student
    static void viewAssignmentsForStudent(String sid) {

        String course = getCourse(sid);

        try {

            BufferedReader br = new BufferedReader(new FileReader(assignmentFile));
            String line;

            System.out.println("\nAssignmentID Title");

            while ((line = br.readLine()) != null) {

                String data[] = line.split(",");

                if (data.length >= 3 && data[2].equalsIgnoreCase(course)) {

                    System.out.printf("%-12s %-10s\n",
                            data[0], data[1]);
                }
            }

            br.close();

        } catch (Exception e) {
        }
    }

    // Get Course
    static String getCourse(String sid) {

        try {

            BufferedReader br = new BufferedReader(new FileReader(studentFile));
            String line;

            while ((line = br.readLine()) != null) {

                String data[] = line.split(",");

                if (data[0].equals(sid)) {
                    br.close();
                    return data[3];
                }
            }

            br.close();

        } catch (Exception e) {
        }

        return null;
    }

    // View Student Scores
    static void viewMyScores(String sid) {

        try {

            BufferedReader br = new BufferedReader(new FileReader(scoreFile));
            String line;

            System.out.println("\nAssignmentID Score Date");

            while ((line = br.readLine()) != null) {

                String data[] = line.split(",");

                if (data[1].equals(sid)) {

                    System.out.printf("%-12s %-6s %-10s\n",
                            data[2], data[3], data[4]);
                }
            }

            br.close();

        } catch (Exception e) {
        }
    }
}