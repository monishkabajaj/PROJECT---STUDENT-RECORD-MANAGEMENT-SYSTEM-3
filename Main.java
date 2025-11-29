import java.io.*;
import java.util.*;
abstract class Person {
    protected String name;
    protected String email;

    public Person(String name, String email) {
        this.name = name;
        this.email = email;
    }

    public abstract void displayInfo();
}
class Student extends Person {
    private int rollNo;
    private String course;
    private double marks;
    private String grade;

    public Student(int rollNo, String name, String email, String course, double marks) {
        super(name, email);
        this.rollNo = rollNo;
        this.course = course;
        this.marks = marks;
        calculateGrade();
    }
    public int getRollNo() { return rollNo; }
    public String getName() { return name; }
    public double getMarks() { return marks; }

    public void calculateGrade() {
        if (marks >= 90) grade = "A";
        else if (marks >= 75) grade = "B";
        else if (marks >= 50) grade = "C";
        else grade = "D";
    }

    @Override
    public void displayInfo() {
        System.out.println("Roll No: " + rollNo);
        System.out.println("Name: " + name);
        System.out.println("Email: " + email);
        System.out.println("Course: " + course);
        System.out.println("Marks: " + marks);
        System.out.println("Grade: " + grade);
        System.out.println("-----------------------------");
    }

    @Override
    public String toString() {
        return rollNo + "," + name + "," + email + "," + course + "," + marks;
    }
}
class StudentNotFoundException extends Exception {
    public StudentNotFoundException(String msg) {
        super(msg);
    }
}
interface RecordActions {
    void addStudent();
    void searchStudent();
    void deleteStudent();
    void updateStudent();
    void viewAllStudents();
}
class Loader implements Runnable {
    @Override
    public void run() {
        try {
            System.out.print("Loading");
            for (int i = 0; i < 3; i++) {
                Thread.sleep(400);
                System.out.print(".");
            }
            System.out.println();
        } catch (Exception e) {}
    }
}
class StudentManager implements RecordActions {

    private List<Student> list = new ArrayList<>();
    private final String FILE = "students.txt";
    Scanner sc = new Scanner(System.in);

    public StudentManager() {
        loadFile();
    }
    private void loadFile() {
        try {
            BufferedReader br = new BufferedReader(new FileReader(FILE));
            String line;

            while ((line = br.readLine()) != null) {
                String[] a = line.split(",");
                list.add(new Student(
                        Integer.parseInt(a[0]),
                        a[1], a[2], a[3], Double.parseDouble(a[4])
                ));
            }

            br.close();
        } catch (Exception e) {
            System.out.println("No previous data found.");
        }
    }
    public void saveFile() {
        try {
            BufferedWriter bw = new BufferedWriter(new FileWriter(FILE));
            for (Student s : list)
                bw.write(s.toString() + "\n");
            bw.close();
        } catch (Exception e) {
            System.out.println("Error saving file.");
        }
    }
    @Override
    public void addStudent() {
        try {
            System.out.print("Enter Roll No: ");
            int r = sc.nextInt(); sc.nextLine();
            for (Student s : list)
                if (s.getRollNo() == r)
                    throw new Exception("Duplicate Roll Number!");

            System.out.print("Enter Name: ");
            String n = sc.nextLine();

            System.out.print("Enter Email: ");
            String e = sc.nextLine();

            System.out.print("Enter Course: ");
            String c = sc.nextLine();

            System.out.print("Enter Marks: ");
            double m = sc.nextDouble();

            list.add(new Student(r, n, e, c, m));

            new Thread(new Loader()).start();

        } catch (Exception ex) {
            System.out.println("Error: " + ex.getMessage());
        }
    }
    @Override
    public void viewAllStudents() {
        if (list.isEmpty()) {
            System.out.println("No records found.");
            return;
        }
        for (Student s : list)
            s.displayInfo();
    }
    @Override
    public void searchStudent() {
        System.out.print("Enter name: ");
        String name = sc.next();

        try {
            boolean found = false;
            for (Student s : list) {
                if (s.getName().equalsIgnoreCase(name)) {
                    s.displayInfo();
                    found = true;
                }
            }
            if (!found)
                throw new StudentNotFoundException("Student Not Found!");

        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }
    @Override
    public void deleteStudent() {
        System.out.print("Enter name to delete: ");
        String name = sc.next();

        boolean removed = list.removeIf(s -> s.getName().equalsIgnoreCase(name));

        if (removed)
            System.out.println("Record deleted.");
        else
            System.out.println("Student not found.");
    }
    @Override
    public void updateStudent() {
        System.out.print("Enter roll number to update: ");
        int r = sc.nextInt();

        for (Student s : list) {
            if (s.getRollNo() == r) {
                System.out.print("Enter new marks: ");
                double m = sc.nextDouble();
                s.calculateGrade();
                System.out.println("Marks updated.");
                return;
            }
        }
        System.out.println("Roll No not found.");
    }
    public void sortByMarks() {
        if (list.isEmpty()) {
            System.out.println("No data to sort.");
            return;
        }

        list.sort((a, b) -> Double.compare(b.getMarks(), a.getMarks()));
        System.out.println("Sorted by Marks:");
        viewAllStudents();
    }
}
public class Main {
    public static void main(String[] args) {

        StudentManager sm = new StudentManager();
        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.println("\n===== Capstone Student Menu =====");
            System.out.println("1. Add Student");
            System.out.println("2. View All Students");
            System.out.println("3. Search Student");
            System.out.println("4. Delete Student");
            System.out.println("5. Sort by Marks");
            System.out.println("6. Save and Exit");
            System.out.print("Enter choice: ");
            int ch = sc.nextInt();
            switch (ch) {
                case 1: sm.addStudent(); break;
                case 2: sm.viewAllStudents(); break;
                case 3: sm.searchStudent(); break;
                case 4: sm.deleteStudent(); break;
                case 5: sm.sortByMarks(); break;
                case 6:
                    sm.saveFile();
                    System.out.println("Saved and exiting...");
                    System.exit(0);
                default:
                    System.out.println("Invalid choice!");
            }
        }
    }
}