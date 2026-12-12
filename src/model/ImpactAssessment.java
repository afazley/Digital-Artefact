package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ImpactAssessment {

    private ProjectChange projectChange;
    private final List<Risk> risks;
    private final List<Stakeholder> stakeholders;
    private final List<ReviewRecord> reviewHistory;
    private AssessmentStatus status;

    // Creates an empty assessment in the draft state ready for a new project change.
    // Separate lists and explicit status values let the project details, risks and
    // approval stage develop independently within the same assessment.
    public ImpactAssessment() {
        risks = new ArrayList<>();
        stakeholders = new ArrayList<>();
        reviewHistory = new ArrayList<>();
        status = AssessmentStatus.DRAFT;
    }

    // Returns true only while an assessment is in a state employees may edit.
    // The draft and in-progress states allow work, while submitted and decided
    // states prevent later edits because a manager may already have acted on them.
    public boolean isEditable() {
        return status == AssessmentStatus.DRAFT
                || status == AssessmentStatus.IN_PROGRESS;
    }

    // Stores project change details only when the assessment is still editable.
    // Ignoring changes after submission protects the submitted information from
    // employees changing it after a manager has started the review process.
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

    // Returns a read-only view of risks instead of the private list itself.
    // This keeps the controlled addRisk method as the normal way to change the list,
    // while callers can still inspect and sort a separate copy if needed.
    public List<Risk> getRisks() {
        return Collections.unmodifiableList(risks);
    }

    // Returns a read-only view of stakeholders instead of the private list itself.
    // This prevents classes outside ImpactAssessment from bypassing its edit and
    // approval rules, even though they can still read the selected stakeholders.
    public List<Stakeholder> getStakeholders() {
        return Collections.unmodifiableList(stakeholders);
    }

    // Returns a read-only view so other classes cannot delete or rearrange
    // previous manager decisions. New records can only be added by this class.
    public List<ReviewRecord> getReviewHistory() {
        return Collections.unmodifiableList(reviewHistory);
    }

    // Adds a risk while the assessment is editable.
    // The check keeps manager decisions and submitted work separate from employee edits.
    public void addRisk(Risk risk) {
        if (!isEditable()) {
            System.out.println("Cannot add risk. Assessment is " + status);
            return;
        }

        risks.add(risk);
    }

    // Adds a stakeholder while the assessment is editable.
    // The check prevents stakeholder changes after the assessment is submitted or decided.
    public void addStakeholder(Stakeholder stakeholder) {
        if (!isEditable()) {
            System.out.println(
                    "Cannot add stakeholder. Assessment is " + status);
            return;
        }

        stakeholders.add(stakeholder);
    }

    // Checks that the project and at least one complete risk and stakeholder exist.
    // Submission is blocked until this check passes because an empty or partial
    // assessment would give a manager insufficient information to review.
    public boolean isComplete() {
        if (projectChange == null || !projectChange.isComplete()
                || risks.isEmpty() || stakeholders.isEmpty()) {
            return false;
        }

        // Check each item's contents, not just whether the lists contain entries.
        // A list could otherwise contain an object with missing fields.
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

    // Moves a draft or changes-required assessment into the in-progress state.
    // These are the two states where an employee can continue work; rejected or
    // approved assessments are left unchanged because those decisions are final.
    public boolean startProgress() {
        // Checking the workflow state here keeps the allowed status change explicit.
        // Other statuses represent waiting or a manager decision, not active work.
        if (status == AssessmentStatus.DRAFT
                || status == AssessmentStatus.CHANGES_REQUIRED) {

            status = AssessmentStatus.IN_PROGRESS;
            return true;
        }

        return false;
    }

    // Changes an in-progress assessment to pending approval if every detail is complete.
    // Submission is limited to this state and isComplete so incomplete work cannot
    // enter the manager queue and completed work cannot be submitted twice.
    public boolean submitForApproval() {
        // The status and completion checks ensure one valid path into manager approval.
        // Once pending approval, this method will not submit the assessment again.
        if (status == AssessmentStatus.IN_PROGRESS && isComplete()) {
            status = AssessmentStatus.PENDING_APPROVAL;
            return true;
        }

        return false;
    }

    // Records a named manager's decision only when an assessment is awaiting review.
    // Rejections and change requests require a reason so employees know what
    // needs to be addressed.
    public boolean reviewAssessment(AssessmentStatus decision,
            Manager reviewer, String reason) {

        if (status != AssessmentStatus.PENDING_APPROVAL
                || reviewer == null
                || reviewer.getName() == null
                || reviewer.getName().isBlank()) {
            return false;
        }

        // Only these three statuses are valid manager decisions.
        if (decision != AssessmentStatus.APPROVED
                && decision != AssessmentStatus.REJECTED
                && decision != AssessmentStatus.CHANGES_REQUIRED) {
            return false;
        }

        String explanation = reason == null ? "" : reason.trim();

        // Approval may have an optional note, but rejection and requested
        // changes need an explanation.
        if (decision != AssessmentStatus.APPROVED
                && explanation.isEmpty()) {
            return false;
        }

        // Keep earlier decisions instead of replacing them.
        // This makes it possible to follow an assessment through several reviews.
        reviewHistory.add(
                new ReviewRecord(reviewer, decision, explanation));

        status = decision;
        return true;
    }

    // Keeps the original method working for the existing automated tests.
    // Older calls have no manager identity, so this is marked clearly rather
    // than inventing a reviewer's name.
    public boolean reviewAssessment(AssessmentStatus decision) {

        return reviewAssessment(
                decision,
                new Manager("Not recorded", "Manager"),
                "Not recorded (original review method)"
        );
    }
}
