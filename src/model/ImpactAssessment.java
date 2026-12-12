package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ImpactAssessment {

    private ProjectChange projectChange;
    private final List<Risk> risks;
    private final List<Stakeholder> stakeholders;
    private AssessmentStatus status;

    // Creates an empty assessment with draft status for a new project change.
    public ImpactAssessment() {
        risks = new ArrayList<>();
        stakeholders = new ArrayList<>();
        status = AssessmentStatus.DRAFT;
    }

    // Returns true while the assessment can still be edited.
    // Submitted or approved assessments are locked against further changes.
    public boolean isEditable() {
        return status == AssessmentStatus.DRAFT
                || status == AssessmentStatus.IN_PROGRESS;
    }

    // Stores the project change if the assessment is still editable.
    // Changes are ignored after submission or approval.
    public void setProjectChange(ProjectChange projectChange) {
        if (!isEditable()) {
            System.out.println("Assessment cannot be modified: " + status);
            return;
        }

        this.projectChange = projectChange;
    }

    // Returns the project details stored for this assessment.
    public ProjectChange getProjectChange() {
        return projectChange;
    }

    // Returns the risk list without allowing other classes to change it directly.
    public List<Risk> getRisks() {
        return Collections.unmodifiableList(risks);
    }

    // Returns the stakeholder list without allowing other classes to change it directly.
    public List<Stakeholder> getStakeholders() {
        return Collections.unmodifiableList(stakeholders);
    }

    // Adds a risk while the assessment is editable.
    // It does not add the risk after submission or approval.
    public void addRisk(Risk risk) {
        if (!isEditable()) {
            System.out.println("Cannot add risk. Assessment is " + status);
            return;
        }

        risks.add(risk);
    }

    // Adds a stakeholder while the assessment is editable.
    // It does not add the stakeholder after submission or approval.
    public void addStakeholder(Stakeholder stakeholder) {
        if (!isEditable()) {
            System.out.println(
                    "Cannot add stakeholder. Assessment is " + status);
            return;
        }

        stakeholders.add(stakeholder);
    }

    // Checks that the project, risks and stakeholders are complete.
    // Both lists and their contents must be valid before manager approval is possible.
    public boolean isComplete() {
        if (projectChange == null || !projectChange.isComplete()
                || risks.isEmpty() || stakeholders.isEmpty()) {
            return false;
        }

        // Check the contents, not just whether the lists have entries.
        for (Risk risk : risks) {
            if (risk == null || !risk.isComplete()) {
                return false;
            }
        }

        for (Stakeholder stakeholder : stakeholders) {
            if (stakeholder == null || !stakeholder.isComplete()) {
                return false;
            }
        }

        return true;
    }

    // Returns the assessment's current workflow status.
    public AssessmentStatus getStatus() {
        return status;
    }

    // Moves draft or changes-required assessments into the in-progress state.
    // It leaves submitted or already decided assessments unchanged.
    public boolean startProgress() {
        // These statuses are the only ones where the employee can continue editing.
        if (status == AssessmentStatus.DRAFT
                || status == AssessmentStatus.CHANGES_REQUIRED) {

            status = AssessmentStatus.IN_PROGRESS;
            return true;
        }

        return false;
    }

    // Changes an in-progress assessment to pending approval if every detail is complete.
    // Incomplete or already submitted assessments are not sent again.
    public boolean submitForApproval() {
        // Submission is only allowed after progress begins and all required
        // project, risk and stakeholder details are complete.
        if (status == AssessmentStatus.IN_PROGRESS && isComplete()) {
            status = AssessmentStatus.PENDING_APPROVAL;
            return true;
        }

        return false;
    }

    // Applies an allowed manager decision when the assessment is pending approval.
    // Draft and previously decided assessments cannot be reviewed again.
    public boolean reviewAssessment(AssessmentStatus decision) {
        if (status != AssessmentStatus.PENDING_APPROVAL) {
            return false;
        }

        if (decision == AssessmentStatus.APPROVED
                || decision == AssessmentStatus.REJECTED
                || decision == AssessmentStatus.CHANGES_REQUIRED) {

            status = decision;
            return true;
        }

        return false;
    }
}
