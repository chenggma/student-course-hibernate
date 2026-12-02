package com.guicheng.hibernate;

import com.guicheng.hibernate.entity.Course;
import com.guicheng.hibernate.entity.Student;
import com.guicheng.hibernate.util.HibernateUtil;
import org.hibernate.SessionFactory;

import java.util.List;

public class Main {

    public static void main(String[] args) {
        SessionFactory factory = HibernateUtil.getSessionFactory();
        try {
            saveData(factory);
            printAll(factory, "After insert");
            dropCourse(factory, "alice@example.com", "Database");
            printAll(factory, "After Alice drops Database");
            deleteStudent(factory, "bob@example.com");
            printAll(factory, "After Bob is deleted");
        } finally {
            HibernateUtil.shutdown();
        }
    }

    private static void saveData(SessionFactory factory) {
        factory.inTransaction(session -> {
            Course java = new Course("Java");
            Course database = new Course("Database");
            Course aws = new Course("AWS");

            Student alice = new Student("Alice", "alice@example.com");
            alice.addCourse(java);
            alice.addCourse(database);

            Student bob = new Student("Bob", "bob@example.com");
            bob.addCourse(java);
            bob.addCourse(aws);

            session.persist(alice);
            session.persist(bob);
        });
    }

    private static void dropCourse(SessionFactory factory, String email, String title) {
        factory.inTransaction(session -> {
            Student student = session.createSelectionQuery(
                            "from Student s where s.email = :email", Student.class)
                    .setParameter("email", email)
                    .getSingleResult();
            Course course = session.createSelectionQuery(
                            "from Course c where c.title = :title", Course.class)
                    .setParameter("title", title)
                    .getSingleResult();
            student.removeCourse(course);
        });
    }

    private static void deleteStudent(SessionFactory factory, String email) {
        factory.inTransaction(session -> {
            Student student = session.createSelectionQuery(
                            "from Student s where s.email = :email", Student.class)
                    .setParameter("email", email)
                    .getSingleResult();
            session.remove(student);
        });
    }

    private static void printAll(SessionFactory factory, String label) {
        factory.inTransaction(session -> {
            List<Student> students = session.createSelectionQuery(
                            "select s from Student s left join fetch s.courses order by s.id", Student.class)
                    .getResultList();
            List<Course> courses = session.createSelectionQuery(
                            "select c from Course c left join fetch c.students order by c.id", Course.class)
                    .getResultList();

            System.out.println("=== " + label + " ===");
            for (Student student : students) {
                List<String> titles = student.getCourses().stream().map(Course::getTitle).sorted().toList();
                System.out.println("Student " + student.getName() + " -> " + titles);
            }
            for (Course course : courses) {
                List<String> names = course.getStudents().stream().map(Student::getName).sorted().toList();
                System.out.println("Course " + course.getTitle() + " <- " + names);
            }
        });
    }
}
