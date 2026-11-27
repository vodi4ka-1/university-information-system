package university;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Course {
    private final int id;
    private String name;
    private float hours;
    private final List<Lecturer> lecturers = new ArrayList<>();

    public Course(int id, String name, float hours) {
        this.id = id;
        this.name = name;
        this.hours = hours;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public float getHours() {
        return hours;
    }

    public List<Lecturer> getLecturers() {
        return Collections.unmodifiableList(lecturers);
    }

    void addLecturer(Lecturer lecturer) {
        if (!lecturers.contains(lecturer)) {
            lecturers.add(lecturer);
        }
    }

    @Override
    public String toString() {
        return String.format("course %d \"%s\", %.1f h/week", id, name, hours);
    }
}
