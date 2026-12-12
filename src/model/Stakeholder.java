package model;

public class Stakeholder extends AssessmentParticipant {

    private String department;

    // Checks that the inherited name and role plus the department are not blank.
    public boolean isComplete() {
        return getName() != null && !getName().isBlank()
                && getRole() != null && !getRole().isBlank()
                && department != null && !department.isBlank();
    }

    // Stores the department and passes the shared name and role to the parent class.
    public Stakeholder(String name, String role, String department) {
        super(name, role);
        this.department = department;
    }

    // Returns the stakeholder's department.
    public String getDepartment() {
        return department;
    }

    @Override
    // Identifies this participant as a project stakeholder.
    public String getParticipantType() {
        return "Project Stakeholder";
    }

    @Override
    // Uses the shared participant details, then prints this stakeholder's department.
    public void displayDetails() {
        super.displayDetails();
        System.out.println("Department: " + department);
    }
}
