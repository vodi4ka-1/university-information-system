package university;

import java.io.PrintStream;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class University {
    private String name;
    private final List<Faculty> faculties = new ArrayList<>();
    private final List<Employee> employees = new ArrayList<>();
    private final List<Project> projects = new ArrayList<>();
    private final List<Course> courses = new ArrayList<>();

    public University(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public List<Faculty> getFaculties() {
        return Collections.unmodifiableList(faculties);
    }

    public List<Employee> getEmployees() {
        return Collections.unmodifiableList(employees);
    }

    public List<Project> getProjects() {
        return Collections.unmodifiableList(projects);
    }

    public List<Course> getCourses() {
        return Collections.unmodifiableList(courses);
    }

    public Faculty addFaculty(String name) {
        Faculty faculty = new Faculty(name);
        faculties.add(faculty);
        return faculty;
    }

    public Faculty findFaculty(String name) {
        for (Faculty f : faculties) {
            if (f.getName().equalsIgnoreCase(name)) {
                return f;
            }
        }
        return null;
    }

    public Institute findInstitute(String name) {
        for (Faculty f : faculties) {
            Institute i = f.findInstitute(name);
            if (i != null) {
                return i;
            }
        }
        return null;
    }

    public Employee findEmployee(int ssNo) {
        for (Employee e : employees) {
            if (e.getSsNo() == ssNo) {
                return e;
            }
        }
        return null;
    }

    public Project findProject(String name) {
        for (Project p : projects) {
            if (p.getName().equalsIgnoreCase(name)) {
                return p;
            }
        }
        return null;
    }

    public Course findCourse(int id) {
        for (Course c : courses) {
            if (c.getId() == id) {
                return c;
            }
        }
        return null;
    }

    private void checkNewSsNo(int ssNo) {
        if (findEmployee(ssNo) != null) {
            throw new IllegalArgumentException("Employee with social security number " + ssNo + " already exists");
        }
    }

    public AdministrativeEmployee hireAdministrative(int ssNo, String name, String email) {
        checkNewSsNo(ssNo);
        AdministrativeEmployee e = new AdministrativeEmployee(ssNo, name, email);
        employees.add(e);
        return e;
    }

    public ResearchAssociate hireResearcher(int ssNo, String name, String email, String field, Institute institute) {
        checkNewSsNo(ssNo);
        ResearchAssociate e = new ResearchAssociate(ssNo, name, email, field, institute);
        employees.add(e);
        return e;
    }

    public Lecturer hireLecturer(int ssNo, String name, String email, String field, Institute institute) {
        checkNewSsNo(ssNo);
        Lecturer e = new Lecturer(ssNo, name, email, field, institute);
        employees.add(e);
        return e;
    }

    public void appointDean(Faculty faculty, Employee employee) {
        faculty.setDean(employee);
    }

    public Project createProject(String name, LocalDate start, LocalDate end) {
        if (findProject(name) != null) {
            throw new IllegalArgumentException("Project \"" + name + "\" already exists");
        }
        Project project = new Project(name, start, end);
        projects.add(project);
        return project;
    }

    public Course createCourse(int id, String name, float hours) {
        if (findCourse(id) != null) {
            throw new IllegalArgumentException("Course with ID " + id + " already exists");
        }
        Course course = new Course(id, name, hours);
        courses.add(course);
        return course;
    }

    public void printReport(PrintStream out, LocalDate today) {
        out.println("=== " + name + " ===");
        out.println("Number of employees: " + Employee.getCounter());
        out.println();
        out.println("Structure:");
        for (Faculty f : faculties) {
            Employee dean = f.getDean();
            out.println("  " + f + ", dean: " + (dean == null ? "not appointed" : dean.getName()));
            for (Institute i : f.getInstitutes()) {
                out.println("    " + i);
                for (ResearchAssociate r : i.getMembers()) {
                    out.println("      " + r);
                }
            }
        }
        out.println();
        out.println("Employees:");
        for (Employee e : employees) {
            out.println("  " + e);
        }
        out.println();
        out.println("Projects:");
        for (Project p : projects) {
            out.println("  " + p + ", status: " + p.getStatus(today) + ", total hours: " + p.getTotalHours());
            for (Participation part : p.getParticipations()) {
                out.println("    " + part.getResearcher().getName() + ": " + part.getHours() + " h");
            }
        }
        out.println();
        out.println("Courses:");
        for (Course c : courses) {
            out.println("  " + c);
            for (Lecturer l : c.getLecturers()) {
                out.println("    lecturer: " + l.getName() + " (weekly load " + l.getWeeklyLoad() + " h)");
            }
        }
    }
}
