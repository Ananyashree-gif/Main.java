import java.util.*;

// Abstract Person class demonstrating Abstraction and Inheritance
abstract class Person {
    private String name;
    private String id;
    private int age;

    // Parameterized Constructor
    public Person(String name, String id, int age) {
        this.name = name;
        this.id = id;
        this.age = age;
    }

    // Default Constructor
    public Person() {
        this.name = "";
        this.id = "";
        this.age = 0;
    }

    // Encapsulation - Getters and Setters
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    // Abstract method
    public abstract void displayInfo();
}

// Student class
class Student extends Person {
    private double[] grades;
    private String department;
    private static int totalStudents = 0;

    public Student(String name, String id, int age, String department, double[] grades) {
        super(name, id, age);
        this.department = department;
        this.grades = grades;
        totalStudents++;
    }

    public double[] getGrades() {
        return grades;
    }

    public void setGrades(double[] grades) {
        this.grades = grades;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public static int getTotalStudents() {
        return totalStudents;
    }

    public static void decrementTotal() {
        totalStudents--;
    }

    @Override
    public void displayInfo() {
        System.out.println("\n--- Student Information ---");
        System.out.println("Name: " + getName());
        System.out.println("ID: " + getId());
        System.out.println("Age: " + getAge());
        System.out.println("Department: " + department);
        System.out.println("Average Grade: " + calculateAverage());
    }

    public double calculateAverage() {
        if (grades == null || grades.length == 0)
            return 0;
        double sum = 0;
        for (double g : grades) {
            sum += g;
        }
        return sum / grades.length;
    }

    @Override
    public String toString() {
        return "Student[ID=" + getId() + ", Name=" + getName() +
                ", Dept=" + department + ", Avg=" + calculateAverage() + "]";
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (!(obj instanceof Student))
            return false;
        Student s = (Student) obj;
        return getId().equals(s.getId());
    }
}

// Teacher class
class Teacher extends Person {
    private String subject;

    public Teacher(String name, String id, int age, String subject) {
        super(name, id, age);
        this.subject = subject;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    @Override
    public void displayInfo() {
        System.out.println("\n--- Teacher Information ---");
        System.out.println("Name: " + getName());
        System.out.println("ID: " + getId());
        System.out.println("Subject: " + subject);
    }
}

// Operation class for undo functionality
class Operation {
    String type;
    Student student;

    public Operation(String type, Student student) {
        this.type = type;
        this.student = student;
    }
}

// Main Management System
class StudentManagementSystem {
    private final LinkedList<Student> students;
    private final Stack<Operation> operationHistory;
    private final Queue<Student> pendingAdmissions;
    private final Scanner scanner;

    public StudentManagementSystem() {
        students = new LinkedList<>();
        operationHistory = new Stack<>();
        pendingAdmissions = new LinkedList<>();
        scanner = new Scanner(System.in);
    }

    public void addStudent(Student student) {
        students.add(student);
        operationHistory.push(new Operation("ADD", student));
        System.out.println("Student added successfully.");
    }

    public void addToPending(Student student) {
        pendingAdmissions.offer(student);
        System.out.println("Student added to pending admissions.");
    }

    public void processPendingAdmission() {
        if (pendingAdmissions.isEmpty()) {
            System.out.println("No pending admissions.");
            return;
        }
        Student student = pendingAdmissions.poll();
        addStudent(student);
        System.out.println("Pending admission processed.");
    }

    public void removeStudent(String id) {
        Iterator<Student> it = students.iterator();
        while (it.hasNext()) {
            Student s = it.next();
            if (s.getId().equals(id)) {
                it.remove();
                operationHistory.push(new Operation("REMOVE", s));
                Student.decrementTotal();
                System.out.println("Student removed.");
                return;
            }
        }
        System.out.println("Student not found.");
    }

    public Student searchStudent(String id) {
        for (Student s : students) {
            if (s.getId().equals(id))
                return s;
        }
        return null;
    }

    public Student searchStudent(String name, boolean byName) {
        for (Student s : students) {
            if (s.getName().equalsIgnoreCase(name))
                return s;
        }
        return null;
    }

    public Student binarySearchById(String id) {
        List<Student> sorted = new ArrayList<>(students);
        sorted.sort(Comparator.comparing(Student::getId));

        int left = 0, right = sorted.size() - 1;
        while (left <= right) {
            int mid = (left + right) / 2;
            int cmp = sorted.get(mid).getId().compareTo(id);
            if (cmp == 0)
                return sorted.get(mid);
            else if (cmp < 0)
                left = mid + 1;
            else
                right = mid - 1;
        }
        return null;
    }

    public void displayAllStudents() {
        if (students.isEmpty()) {
            System.out.println("No students in the system.");
            return;
        }
        for (Student s : students) {
            s.displayInfo();
        }
    }

    public void sortByGrade() {
        students.sort((a, b) -> Double.compare(b.calculateAverage(), a.calculateAverage()));
        displayAllStudents();
    }

    public void sortByName() {
        students.sort(Comparator.comparing(Student::getName));
        displayAllStudents();
    }

    public void displayStatistics() {
        if (students.isEmpty()) {
            System.out.println("No students.");
            return;
        }
        double total = 0;
        Student top = students.getFirst();
        for (Student s : students) {
            total += s.calculateAverage();
            if (s.calculateAverage() > top.calculateAverage()) {
                top = s;
            }
        }
        System.out.println("Total Students: " + Student.getTotalStudents());
        System.out.println("Overall Average: " + (total / students.size()));
        System.out.println("Top Performer: " + top.getName());
    }

    public void undoLastOperation() {
        if (operationHistory.isEmpty()) {
            System.out.println("Nothing to undo.");
            return;
        }
        Operation op = operationHistory.pop();
        if (op.type.equals("ADD")) {
            students.remove(op.student);
            Student.decrementTotal();
            System.out.println("Undo add successful.");
        } else {
            students.add(op.student);
            System.out.println("Undo remove successful.");
        }
    }

    // Menu
    public void showMenu() {
        while (true) {
            System.out.println("\n1.Add  2.Pending  3.Process  4.Remove  5.SearchID  6.SearchName");
            System.out.println("7.BinarySearch  8.Display  9.SortGrade  10.SortName");
            System.out.println("11.Stats  12.Undo  13.Exit");
            System.out.print("Choice: ");

            try {
                int choice = scanner.nextInt();
                scanner.nextLine();

                // ✅ ONLY FIX IS HERE
                switch (choice) {
                    case 1:
                        addNewStudent();
                        break;
                    case 2:
                        addToPendingAdmissions();
                        break;
                    case 3:
                        processPendingAdmission();
                        break;
                    case 4:
                        removeStudentById();
                        break;
                    case 5:
                        searchById();
                        break;
                    case 6:
                        searchByName();
                        break;
                    case 7:
                        binarySearchMenu();
                        break;
                    case 8:
                        displayAllStudents();
                        break;
                    case 9:
                        sortByGrade();
                        break;
                    case 10:
                        sortByName();
                        break;
                    case 11:
                        displayStatistics();
                        break;
                    case 12:
                        undoLastOperation();
                        break;
                    case 13:
                        System.out.println("Exiting...");
                        return;
                    default:
                        System.out.println("Invalid choice.");
                }
            } catch (Exception e) {
                System.out.println("Invalid input.");
                scanner.nextLine();
            }
        }
    }

    private void addNewStudent() {
        System.out.print("Name: ");
        String name = scanner.nextLine();
        System.out.print("ID: ");
        String id = scanner.nextLine();
        System.out.print("Age: ");
        int age = scanner.nextInt();
        scanner.nextLine();
        System.out.print("Dept: ");
        String dept = scanner.nextLine();
        System.out.print("Grades count: ");
        int n = scanner.nextInt();
        double[] g = new double[n];
        for (int i = 0; i < n; i++) {
            g[i] = scanner.nextDouble();
        }
        scanner.nextLine();
        addStudent(new Student(name, id, age, dept, g));
    }

    private void addToPendingAdmissions() {
        System.out.print("Name: ");
        String name = scanner.nextLine();
        System.out.print("ID: ");
        String id = scanner.nextLine();
        System.out.print("Age: ");
        int age = scanner.nextInt();
        scanner.nextLine();
        System.out.print("Dept: ");
        String dept = scanner.nextLine();
        addToPending(new Student(name, id, age, dept, new double[] { 0 }));
    }

    private void removeStudentById() {
        System.out.print("ID: ");
        removeStudent(scanner.nextLine());
    }

    private void searchById() {
        Student s = searchStudent(scanner.nextLine());
        if (s != null)
            s.displayInfo();
        else
            System.out.println("Not found.");
    }

    private void searchByName() {
        Student s = searchStudent(scanner.nextLine(), true);
        if (s != null)
            s.displayInfo();
        else
            System.out.println("Not found.");
    }

    private void binarySearchMenu() {
        Student s = binarySearchById(scanner.nextLine());
        if (s != null)
            s.displayInfo();
        else
            System.out.println("Not found.");
    }
}

// Main class
public class Main {
    public static void main(String[] args) {
        StudentManagementSystem sms = new StudentManagementSystem();
        sms.showMenu();
    }
}
