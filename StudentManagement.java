import java.util.*;

/**
 * Student Management System - console application in Java.
 * Shows OOP (abstraction, inheritance, polymorphism, interface), collections
 * (ArrayList, HashMap, PriorityQueue, Stack), sorting with Comparator,
 * binary search, and exception handling.
 * Author: Balaji Battina
 */
public class StudentManagement {

    // Custom exception
    static class StudentNotFoundException extends Exception {
        StudentNotFoundException(int id) { super("No student found with ID " + id); }
    }

    // Interface
    interface Gradable { String grade(); }

    // Abstract base class
    static abstract class Person {
        protected final String name;
        Person(String name) { this.name = name; }
        abstract String role();
    }

    // Inheritance + interface implementation
    static class Student extends Person implements Gradable {
        private final int id;
        private final Map<String, Integer> marks = new HashMap<>();

        Student(int id, String name) { super(name); this.id = id; }

        int getId() { return id; }
        String getName() { return name; }
        void addMarks(String subject, int score) {
            if (score < 0 || score > 100) throw new IllegalArgumentException("Marks must be 0-100");
            marks.put(subject, score);
        }
        double average() {
            if (marks.isEmpty()) return 0;
            int total = 0;
            for (int m : marks.values()) total += m;
            return (double) total / marks.size();
        }
        @Override String role() { return "Student"; }
        @Override public String grade() {
            double a = average();
            if (a >= 90) return "A+";
            if (a >= 75) return "A";
            if (a >= 60) return "B";
            if (a >= 40) return "C";
            return "F";
        }
        @Override public String toString() {
            return String.format("ID %d | %-10s | Avg %.1f | Grade %s", id, name, average(), grade());
        }
    }

    // Repository using HashMap for O(1) lookup by ID
    static class StudentRepository {
        private final Map<Integer, Student> students = new HashMap<>();
        private final Stack<Integer> undoStack = new Stack<>();   // for undo of last added student

        void add(Student s) { students.put(s.getId(), s); undoStack.push(s.getId()); }

        Student find(int id) throws StudentNotFoundException {
            Student s = students.get(id);
            if (s == null) throw new StudentNotFoundException(id);
            return s;
        }
        boolean undoLastAdd() {
            if (undoStack.isEmpty()) return false;
            students.remove(undoStack.pop());
            return true;
        }
        List<Student> sortedByAverage() {
            List<Student> list = new ArrayList<>(students.values());
            list.sort(Comparator.comparingDouble(Student::average).reversed());
            return list;
        }
        List<Student> topN(int n) {
            PriorityQueue<Student> pq = new PriorityQueue<>(Comparator.comparingDouble(Student::average));
            for (Student s : students.values()) {
                pq.offer(s);
                if (pq.size() > n) pq.poll();
            }
            List<Student> result = new ArrayList<>(pq);
            result.sort(Comparator.comparingDouble(Student::average).reversed());
            return result;
        }
        // Search students by name (case-insensitive)
        List<Student> searchByName(String text) {
            List<Student> result = new ArrayList<>();
            for (Student s : students.values())
                if (s.getName().toLowerCase().contains(text.toLowerCase())) result.add(s);
            return result;
        }
        // Binary search by ID on a sorted list: O(log n)
        Student binarySearchById(int id) {
            List<Student> list = new ArrayList<>(students.values());
            list.sort(Comparator.comparingInt(Student::getId));
            int lo = 0, hi = list.size() - 1;
            while (lo <= hi) {
                int mid = (lo + hi) / 2;
                int cur = list.get(mid).getId();
                if (cur == id) return list.get(mid);
                if (cur < id) lo = mid + 1; else hi = mid - 1;
            }
            return null;
        }
    }

    public static void main(String[] args) {
        StudentRepository repo = new StudentRepository();

        Student s1 = new Student(101, "Ravi");   s1.addMarks("Maths", 88); s1.addMarks("Java", 92);
        Student s2 = new Student(102, "Sneha");  s2.addMarks("Maths", 95); s2.addMarks("Java", 97);
        Student s3 = new Student(103, "Arjun");  s3.addMarks("Maths", 55); s3.addMarks("Java", 62);
        Student s4 = new Student(104, "Divya");  s4.addMarks("Maths", 72); s4.addMarks("Java", 80);
        Student s5 = new Student(105, "Kiran");  s5.addMarks("Maths", 81); s5.addMarks("Java", 86);
        repo.add(s1); repo.add(s2); repo.add(s3); repo.add(s4); repo.add(s5);

        System.out.println("--- Students ranked by average ---");
        for (Student s : repo.sortedByAverage()) System.out.println(s);

        System.out.println("\n--- Top 2 students (PriorityQueue) ---");
        for (Student s : repo.topN(2)) System.out.println(s);

        System.out.println("\n--- Binary search for ID 103 ---");
        Student found = repo.binarySearchById(103);
        System.out.println(found != null ? found : "Not found");

        System.out.println("\n--- Search by name 'an' ---");
        for (Student s : repo.searchByName("an")) System.out.println(s);

        System.out.println("\n--- Exception handling ---");
        try {
            repo.find(999);
        } catch (StudentNotFoundException e) {
            System.out.println("Error: " + e.getMessage());
        }
        try {
            s1.addMarks("Science", 150);
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }

        System.out.println("\n--- Undo last added student ---");
        System.out.println("Undo done: " + repo.undoLastAdd());
        System.out.println("Students left: " + repo.sortedByAverage().size());
    }
}
