package model;

public class Manager extends AssessmentParticipant {
    // Managers share names and roles with stakeholders, but can make decisions.
    // The parent class prevents the same participant details being stored twice.
    public Manager(String name, String role) {
        super(name, role);
    }

    // Each participant type provides its own label.
    @Override
    public String getParticipantType() {
        return "Manager Reviewer";
    }

    // The manager makes a decision through the assessment's workflow rules.
    // This keeps the status checks and review history inside ImpactAssessment.
    public boolean review(ImpactAssessment assessment,
            AssessmentStatus decision, String reason) {

            return assessment != null
                && assessment.reviewAssessment(decision, this, reason);
    }
}
