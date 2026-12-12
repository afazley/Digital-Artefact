package model;

public class Stakeholder extends AssessmentParticipant {

    private String department;

    // Checks that the inherited name and role, plus the department, are not blank.
    // Stakeholders reuse the parent checks through its getter methods rather than
    // storing another copy of name or role in this class.
    public boolean isComplete() {
        return getName() != null && !getName().isBlank()
                && getRole() != null && !getRole().isBlank()
                && department != null && !department.isBlank();
    }

    // Stores the stakeholder department and passes shared details to the parent.
    // Inheritance keeps common participant values in one place and lets this class
    // add only the information specific to a project stakeholder.
    public Stakeholder(String name, String role, String department) {
        super(name, role);
        this.department = department;
    }

    // Returns the stakeholder's department.
    public String getDepartment() {
        return department;
    }

    // Supplies the participant label that Stakeholder uses when details are displayed.
    // The child can provide its own behaviour because this label differs for each
    // kind of participant even though the stored details are shared.
    @Override
    public String getParticipantType() {
        return "Project Stakeholder";
    }

    // Uses the shared participant details, then prints this stakeholder's department.
    // Calling super.displayDetails avoids repeating name, role and type output.
    @Override
    public void displayDetails() {
        super.displayDetails();
        System.out.println("Department: " + department);
    }
}
