package model;

public abstract class AssessmentParticipant {

    private String name;
    private String role;

    // Stores the basic name and role shared by participant types.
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

    // Prints details held by all participants before a subclass adds more details.
    public void displayDetails() {
        System.out.println("Name: " + name);
        System.out.println("Role: " + role);
        System.out.println("Type: " + getParticipantType());
    }
}
