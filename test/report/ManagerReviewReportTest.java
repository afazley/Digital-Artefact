package report;

import static org.junit.jupiter.api.Assertions.*;
import java.nio.file.Files;
import java.nio.file.Path;
import model.AssessmentStatus;
import model.ImpactAssessment;
import model.Manager;
import model.ProjectChange;
import model.Risk;
import model.Stakeholder;
import org.junit.jupiter.api.Test;

public class ManagerReviewReportTest {

    @Test
    void reportIncludesNamedManagerAndReviewReason() throws Exception {

        // Checks that a report records both review decisions with the manager's details and reasons.
        ImpactAssessment assessment = new ImpactAssessment();

        assessment.setProjectChange(new ProjectChange(
                "Network Upgrade",
                "Replace switch",
                "Improve speed",
                "20/12/2026"));

        assessment.addRisk(new Risk(
                "Outage", 3, 4, "Fallback switch"));

        assessment.addStakeholder(new Stakeholder(
                "IT", "Support", "IT"));

        assessment.startProgress();
        assessment.submitForApproval();

        Manager manager = new Manager("Jamie", "IT Manager");

        assertTrue(manager.review(
                assessment,
                AssessmentStatus.CHANGES_REQUIRED,
                "Add a fallback plan"));

        assertTrue(assessment.startProgress());
        assertTrue(assessment.submitForApproval());

        assertTrue(manager.review(
                assessment,
                AssessmentStatus.APPROVED,
                "Fallback plan now added"));

        Path file = ReportGenerator.generateReport(assessment);
        assertNotNull(file);

        try {
            String content = Files.readString(file);

            assertTrue(content.contains("MANAGER REVIEW HISTORY"));
            assertTrue(content.contains("Reviewer: Jamie (IT Manager)"));
            assertTrue(content.contains("Decision: CHANGES_REQUIRED"));
            assertTrue(content.contains("Reason: Add a fallback plan"));
            assertTrue(content.contains("Decision: APPROVED"));

        } finally {
            Files.deleteIfExists(file);
        }
    }
}