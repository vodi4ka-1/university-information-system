package university;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Faculty {
    private String name;
    private Employee dean;
    private final List<Institute> institutes = new ArrayList<>();

    Faculty(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public Employee getDean() {
        return dean;
    }

    public void setDean(Employee dean) {
        this.dean = dean;
    }

    public List<Institute> getInstitutes() {
        return Collections.unmodifiableList(institutes);
    }

    public Institute addInstitute(String name, String address) {
        Institute institute = new Institute(name, address);
        institutes.add(institute);
        return institute;
    }

    public Institute findInstitute(String name) {
        for (Institute i : institutes) {
            if (i.getName().equalsIgnoreCase(name)) {
                return i;
            }
        }
        return null;
    }

    @Override
    public String toString() {
        return String.format("faculty \"%s\"", name);
    }
}
