package university;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Project {
    private String name;
    private LocalDate start;
    private LocalDate end;
    private final List<Participation> participations = new ArrayList<>();

    public Project(String name, LocalDate start, LocalDate end) {
        if (end.isBefore(start)) {
            throw new IllegalArgumentException("End date must not be before start date");
        }
        this.name = name;
        this.start = start;
        this.end = end;
    }

    public String getName() {
        return name;
    }

    public LocalDate getStart() {
        return start;
    }

    public LocalDate getEnd() {
        return end;
    }

    public List<Participation> getParticipations() {
        return Collections.unmodifiableList(participations);
    }

    void addParticipation(Participation participation) {
        participations.add(participation);
    }

    public ProjectStatus getStatus(LocalDate today) {
        if (today.isBefore(start)) {
            return ProjectStatus.PLANNED;
        }
        if (today.isAfter(end)) {
            return ProjectStatus.FINISHED;
        }
        return ProjectStatus.ACTIVE;
    }

    public int getTotalHours() {
        int total = 0;
        for (Participation p : participations) {
            total += p.getHours();
        }
        return total;
    }

    @Override
    public String toString() {
        return String.format("project \"%s\" (%s .. %s)", name, start, end);
    }
}
