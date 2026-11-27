package university;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Lecturer extends ResearchAssociate {
    private final List<Course> courses = new ArrayList<>();

    public Lecturer(int ssNo, String name, String email, String fieldOfStudy, Institute institute) {
        super(ssNo, name, email, fieldOfStudy, institute);
    }

    public List<Course> getCourses() {
        return Collections.unmodifiableList(courses);
    }

    public void teach(Course course) {
        if (!courses.contains(course)) {
            courses.add(course);
            course.addLecturer(this);
        }
    }

    public float getWeeklyLoad() {
        float total = 0;
        for (Course c : courses) {
            total += c.getHours();
        }
        return total;
    }

    @Override
    public String getRole() {
        return "lecturer, " + getFieldOfStudy();
    }
}
