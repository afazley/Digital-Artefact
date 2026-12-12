package model;

public abstract class AssessmentParticipant {

    private String name;
    private String role;

    // Stores the name and role shared by every participant type.
    // A parent class is used so stakeholder data does not need repeated fields,
    // constructors or getters in every future participant child class.
    public AssessmentParticipant(String name, String role) {
        this.name = name;
        this.role = role;
    }

    // Returns the participant's name.
    public String getName() {
        return name;
    }

    // Returns the participant's role.
    public String getRole() {
        return role;
    }

    // Requires each participant type to provide its own display label.
    public abstract String getParticipantType();

    // Prints details held by all participants, including the child-specific type.
    // The child calls this method first through super, then adds information
    // that belongs only to that kind of participant.
    public void displayDetails() {
        System.out.println("Name: " + name);
        System.out.println("Role: " + role);
        System.out.println("Type: " + getParticipantType());
    }
}
