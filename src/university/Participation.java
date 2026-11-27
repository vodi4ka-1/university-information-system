package university;

public class Participation {
    private final ResearchAssociate researcher;
    private final Project project;
    private int hours;

    public Participation(ResearchAssociate researcher, Project project, int hours) {
        if (hours <= 0) {
            throw new IllegalArgumentException("Hours must be positive");
        }
        this.researcher = researcher;
        this.project = project;
        this.hours = hours;
    }

    public ResearchAssociate getResearcher() {
        return researcher;
    }

    public Project getProject() {
        return project;
    }

    public int getHours() {
        return hours;
    }

    public void setHours(int hours) {
        this.hours = hours;
    }
}
