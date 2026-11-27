package university;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ResearchAssociate extends Employee {
    private String fieldOfStudy;
    private final List<Institute> institutes = new ArrayList<>();
    private final List<Participation> participations = new ArrayList<>();

    @SuppressWarnings("this-escape")
    public ResearchAssociate(int ssNo, String name, String email, String fieldOfStudy, Institute institute) {
        super(ssNo, name, email);
        this.fieldOfStudy = fieldOfStudy;
        assignTo(institute);
    }

    public String getFieldOfStudy() {
        return fieldOfStudy;
    }

    public void setFieldOfStudy(String fieldOfStudy) {
        this.fieldOfStudy = fieldOfStudy;
    }

    public List<Institute> getInstitutes() {
        return Collections.unmodifiableList(institutes);
    }

    public List<Participation> getParticipations() {
        return Collections.unmodifiableList(participations);
    }

    public final void assignTo(Institute institute) {
        if (institute == null) {
            throw new IllegalArgumentException("A research associate must belong to at least one institute");
        }
        if (!institutes.contains(institute)) {
            institutes.add(institute);
            institute.addMember(this);
        }
    }

    public Participation joinProject(Project project, int hours) {
        Participation participation = new Participation(this, project, hours);
        participations.add(participation);
        project.addParticipation(participation);
        return participation;
    }

    public int getTotalProjectHours() {
        int total = 0;
        for (Participation p : participations) {
            total += p.getHours();
        }
        return total;
    }

    @Override
    public String getRole() {
        return "research associate, " + fieldOfStudy;
    }
}
