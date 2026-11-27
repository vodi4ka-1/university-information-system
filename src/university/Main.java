package university;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

public class Main {
    private final University university;
    private final Scanner in = new Scanner(System.in);

    public Main(University university) {
        this.university = university;
    }

    public static void main(String[] args) {
        University university = new University("Voronezh State University");
        Main app = new Main(university);
        if (args.length > 0 && args[0].equals("--demo")) {
            app.loadDemoData();
        }
        app.run();
    }

    void loadDemoData() {
        Faculty fkn = university.addFaculty("Computer Sciences");
        Institute is = fkn.addInstitute("Information Systems", "Universitetskaya pl. 1, room 380");
        Institute pm = fkn.addInstitute("Programming and IT", "Universitetskaya pl. 1, room 290");
        AdministrativeEmployee admin = university.hireAdministrative(100, "Anna Petrova", "petrova@vsu.ru");
        Lecturer ivanov = university.hireLecturer(101, "Ivan Ivanov", "ivanov@vsu.ru", "software engineering", is);
        ResearchAssociate sidorov = university.hireResearcher(102, "Petr Sidorov", "sidorov@vsu.ru", "machine learning", pm);
        sidorov.assignTo(is);
        university.appointDean(fkn, ivanov);
        Project project = university.createProject("System Dynamics", LocalDate.of(2026, 9, 1), LocalDate.of(2027, 6, 30));
        ivanov.joinProject(project, 120);
        sidorov.joinProject(project, 200);
        Course course = university.createCourse(1, "Information Systems Design", 4);
        ivanov.teach(course);
        System.out.println("Demo data loaded: " + admin.getName() + ", " + ivanov.getName() + ", " + sidorov.getName());
    }

    void run() {
        while (true) {
            System.out.println();
            System.out.println("--- University Information System ---");
            System.out.println(" 1. Add faculty");
            System.out.println(" 2. Add institute to faculty");
            System.out.println(" 3. Hire employee");
            System.out.println(" 4. Appoint dean");
            System.out.println(" 5. Assign research associate to institute");
            System.out.println(" 6. Create project");
            System.out.println(" 7. Add research associate to project");
            System.out.println(" 8. Create course");
            System.out.println(" 9. Assign lecturer to course");
            System.out.println("10. Show report");
            System.out.println(" 0. Exit");
            String choice = ask("Choice");
            try {
                switch (choice) {
                    case "1": addFaculty(); break;
                    case "2": addInstitute(); break;
                    case "3": hireEmployee(); break;
                    case "4": appointDean(); break;
                    case "5": assignToInstitute(); break;
                    case "6": createProject(); break;
                    case "7": addToProject(); break;
                    case "8": createCourse(); break;
                    case "9": assignLecturer(); break;
                    case "10": university.printReport(System.out, LocalDate.now()); break;
                    case "0": System.out.println("Bye."); return;
                    default: System.out.println("Unknown menu item: " + choice);
                }
            } catch (IllegalArgumentException | DateTimeParseException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private String ask(String prompt) {
        System.out.print(prompt + ": ");
        if (!in.hasNextLine()) {
            System.out.println();
            return "0";
        }
        String line = in.nextLine().trim();
        if (System.console() == null) {
            System.out.println(line);
        }
        return line;
    }

    private int askInt(String prompt) {
        String s = ask(prompt);
        try {
            return Integer.parseInt(s);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("\"" + s + "\" is not a whole number");
        }
    }

    private float askFloat(String prompt) {
        String s = ask(prompt);
        try {
            return Float.parseFloat(s);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("\"" + s + "\" is not a number");
        }
    }

    private Faculty askFaculty() {
        String name = ask("Faculty name");
        Faculty faculty = university.findFaculty(name);
        if (faculty == null) {
            throw new IllegalArgumentException("Faculty \"" + name + "\" not found");
        }
        return faculty;
    }

    private Institute askInstitute() {
        String name = ask("Institute name");
        Institute institute = university.findInstitute(name);
        if (institute == null) {
            throw new IllegalArgumentException("Institute \"" + name + "\" not found");
        }
        return institute;
    }

    private Employee askEmployee() {
        int ssNo = askInt("Social security number");
        Employee employee = university.findEmployee(ssNo);
        if (employee == null) {
            throw new IllegalArgumentException("Employee " + ssNo + " not found");
        }
        return employee;
    }

    private ResearchAssociate askResearcher() {
        Employee employee = askEmployee();
        if (!(employee instanceof ResearchAssociate)) {
            throw new IllegalArgumentException(employee.getName() + " is not a research associate");
        }
        return (ResearchAssociate) employee;
    }

    private void addFaculty() {
        Faculty faculty = university.addFaculty(ask("Faculty name"));
        System.out.println("Added " + faculty);
    }

    private void addInstitute() {
        Faculty faculty = askFaculty();
        Institute institute = faculty.addInstitute(ask("Institute name"), ask("Institute address"));
        System.out.println("Added " + institute + " to " + faculty);
    }

    private void hireEmployee() {
        String kind = ask("Kind (a - administrative, r - research associate, l - lecturer)");
        if (!kind.equals("a") && !kind.equals("r") && !kind.equals("l")) {
            throw new IllegalArgumentException("Unknown kind: " + kind);
        }
        int ssNo = askInt("Social security number");
        String name = ask("Name");
        String email = ask("E-mail");
        Employee employee;
        if (kind.equals("a")) {
            employee = university.hireAdministrative(ssNo, name, email);
        } else {
            String field = ask("Field of study");
            Institute institute = askInstitute();
            employee = kind.equals("l")
                    ? university.hireLecturer(ssNo, name, email, field, institute)
                    : university.hireResearcher(ssNo, name, email, field, institute);
        }
        System.out.println("Hired " + employee + ". Number of employees: " + Employee.getCounter());
    }

    private void appointDean() {
        Faculty faculty = askFaculty();
        Employee employee = askEmployee();
        university.appointDean(faculty, employee);
        System.out.println(employee.getName() + " is now the dean of " + faculty);
    }

    private void assignToInstitute() {
        ResearchAssociate researcher = askResearcher();
        Institute institute = askInstitute();
        researcher.assignTo(institute);
        System.out.println(researcher.getName() + " is assigned to " + institute);
    }

    private void createProject() {
        String name = ask("Project name");
        LocalDate start = LocalDate.parse(ask("Start date (YYYY-MM-DD)"));
        LocalDate end = LocalDate.parse(ask("End date (YYYY-MM-DD)"));
        Project project = university.createProject(name, start, end);
        System.out.println("Created " + project + ", status: " + project.getStatus(LocalDate.now()));
    }

    private void addToProject() {
        ResearchAssociate researcher = askResearcher();
        String name = ask("Project name");
        Project project = university.findProject(name);
        if (project == null) {
            throw new IllegalArgumentException("Project \"" + name + "\" not found");
        }
        int hours = askInt("Hours");
        Participation participation = researcher.joinProject(project, hours);
        System.out.println(researcher.getName() + " joined " + project + " for " + participation.getHours()
                + " h (total in projects: " + researcher.getTotalProjectHours() + " h)");
    }

    private void createCourse() {
        int id = askInt("Course ID");
        String name = ask("Course name");
        float hours = askFloat("Hours per week");
        System.out.println("Created " + university.createCourse(id, name, hours));
    }

    private void assignLecturer() {
        Employee employee = askEmployee();
        if (!(employee instanceof Lecturer)) {
            throw new IllegalArgumentException(employee.getName() + " is not a lecturer");
        }
        Lecturer lecturer = (Lecturer) employee;
        int id = askInt("Course ID");
        Course course = university.findCourse(id);
        if (course == null) {
            throw new IllegalArgumentException("Course " + id + " not found");
        }
        lecturer.teach(course);
        System.out.println(lecturer.getName() + " teaches " + course + " (weekly load " + lecturer.getWeeklyLoad() + " h)");
    }
}
