package model;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

public class ManagerReviewTest {

    // Each test starts with an assessment ready for a manager decision.
    private ImpactAssessment submittedAssessment() {
        ImpactAssessment assessment = new ImpactAssessment();

        assessment.setProjectChange(new ProjectChange(
                "Server Upgrade",
                "Upgrade servers",
                "Improve reliability",
                "20/12/2026"));

        assessment.addRisk(new Risk(
                "Downtime", 4, 4, "Prepare rollback"));

        assessment.addStakeholder(new Stakeholder(
                "IT Department", "Support", "IT"));

        assessment.startProgress();
        assessment.submitForApproval();

        return assessment;
    }

    @Test
    void approvalRecordsManagerAndDate() {
        // Checks that an approval records the manager, decision, reason and review date.
        ImpactAssessment assessment = submittedAssessment();
        Manager manager = new Manager("Alex", "IT Manager");

        assertTrue(manager.review(
                assessment, AssessmentStatus.APPROVED,
                "All checks passed"));

        assertEquals(1, assessment.getReviewHistory().size());

        ReviewRecord review = assessment.getReviewHistory().get(0);

        assertEquals("Alex", review.getReviewer().getName());
        assertEquals("IT Manager", review.getReviewer().getRole());
        assertEquals(AssessmentStatus.APPROVED, review.getDecision());
        assertEquals("All checks passed", review.getReason());
        assertNotNull(review.getReviewedAt());
    }

    @Test
    void reasonRequiredWhenRequestingChanges() {
        // Checks that blank reasons are rejected when changes are requested.
        ImpactAssessment assessment = submittedAssessment();
        Manager manager = new Manager("Alex", "IT Manager");

        assertFalse(manager.review(
                assessment, AssessmentStatus.CHANGES_REQUIRED, "   "));

        assertEquals(
                AssessmentStatus.PENDING_APPROVAL,
                assessment.getStatus());

        assertTrue(assessment.getReviewHistory().isEmpty());
    }

    @Test
    void reasonRequiredWhenRejecting() {
        // Checks that a missing reason prevents a rejection from being recorded.
        ImpactAssessment assessment = submittedAssessment();
        Manager manager = new Manager("Alex", "IT Manager");

        assertFalse(manager.review(
                assessment, AssessmentStatus.REJECTED, null));

        assertEquals(
                AssessmentStatus.PENDING_APPROVAL,
                assessment.getStatus());
    }

    @Test
    void approvalCanHaveNoReason() {
        // Checks that approval remains valid when no reason is provided.
        ImpactAssessment assessment = submittedAssessment();
        Manager manager = new Manager("Alex", "IT Manager");

        assertTrue(manager.review(
                assessment, AssessmentStatus.APPROVED, ""));

        assertEquals(
                "",
                assessment.getReviewHistory().get(0).getReason());
    }

    @Test
    void reviewHistoryRetainsEarlierDecisionAfterResubmission() {
        // Checks that resubmission preserves both the earlier and latest review decisions.
        ImpactAssessment assessment = submittedAssessment();
        Manager manager = new Manager("Alex", "IT Manager");

        assertTrue(manager.review(
                assessment,
                AssessmentStatus.CHANGES_REQUIRED,
                "Add more testing"));

        assertTrue(assessment.startProgress());

        assessment.addRisk(new Risk(
                "Data loss", 2, 5, "Make backups"));

        assertTrue(assessment.submitForApproval());

        assertTrue(manager.review(
                assessment,
                AssessmentStatus.APPROVED,
                "Done"));

        assertEquals(
                AssessmentStatus.APPROVED,
                assessment.getStatus());

        assertEquals(2, assessment.getReviewHistory().size());

        assertEquals(
                AssessmentStatus.CHANGES_REQUIRED,
                assessment.getReviewHistory().get(0).getDecision());

        assertEquals(
                "Add more testing",
                assessment.getReviewHistory().get(0).getReason());

        assertEquals(
                AssessmentStatus.APPROVED,
                assessment.getReviewHistory().get(1).getDecision());
    }

    @Test
    void historyCannotBeClearedFromOutsideAssessment() {
        // Checks that callers cannot remove saved review history from the assessment.
        ImpactAssessment assessment = submittedAssessment();
        Manager manager = new Manager("Alex", "IT Manager");

        manager.review(
                assessment, AssessmentStatus.APPROVED, "OK");

        assertThrows(
                UnsupportedOperationException.class,
                () -> assessment.getReviewHistory().clear());
    }

    @Test
    void managerCannotReviewDraftOrReviewTwice() {
        // Checks that a manager can only review a submitted assessment once.
        Manager manager = new Manager("Alex", "IT Manager");

        ImpactAssessment draft = new ImpactAssessment();

        assertFalse(manager.review(
                draft, AssessmentStatus.APPROVED, "OK"));

        ImpactAssessment submitted = submittedAssessment();

        assertTrue(manager.review(
                submitted, AssessmentStatus.APPROVED, "OK"));

        assertFalse(manager.review(
                submitted, AssessmentStatus.REJECTED, "No"));

        assertEquals(1, submitted.getReviewHistory().size());
    }

    @Test
    void participantTypeUsesChildClass() {
        // Checks that each participant reports its specific type rather than a generic one.
        AssessmentParticipant manager =
                new Manager("Alex", "IT Manager");

        AssessmentParticipant stakeholder =
                new Stakeholder("IT", "Support", "IT");

        assertEquals(
                "Manager Reviewer",
                manager.getParticipantType());

        assertEquals(
                "Project Stakeholder",
                stakeholder.getParticipantType());
    }
}