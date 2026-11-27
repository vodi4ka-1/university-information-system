package university;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Institute {
    private String name;
    private String address;
    private final List<ResearchAssociate> members = new ArrayList<>();

    Institute(String name, String address) {
        this.name = name;
        this.address = address;
    }

    public String getName() {
        return name;
    }

    public String getAddress() {
        return address;
    }

    public List<ResearchAssociate> getMembers() {
        return Collections.unmodifiableList(members);
    }

    void addMember(ResearchAssociate researcher) {
        if (!members.contains(researcher)) {
            members.add(researcher);
        }
    }

    @Override
    public String toString() {
        return String.format("institute \"%s\" (%s)", name, address);
    }
}
