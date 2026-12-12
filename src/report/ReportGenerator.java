package report;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import model.ImpactAssessment;
import model.ProjectChange;
import model.ReviewRecord;
import model.Risk;
import model.Stakeholder;

public class ReportGenerator {

    private static final DateTimeFormatter REVIEW_DATE_FORMAT
        = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    // Exports the selected assessment to a text file and returns that file's path.
    // Text export gives the user a simple, readable record that can be opened without
    // extra software or a special report format.
    public static Path generateReport(ImpactAssessment assessment) {
        if (assessment == null || assessment.getProjectChange() == null) {
            return null;
        }

        try {
            // Keeping reports in one folder makes them easy to find and organise.
            // createDirectories is used because the folder may not exist on first use.
            Path folder = Path.of("reports");
            Files.createDirectories(folder);

            // Cleaning the project name prevents spaces and symbols from becoming
            // invalid or confusing parts of a filename on different systems.
            String projectName = assessment.getProjectChange().getProjectName()
                    .replaceAll("[^A-Za-z0-9_-]", "_");

            if (projectName.length() > 50) {
                projectName = projectName.substring(0, 50);
            }

            String filenameBase = "ImpactAssessment_" + projectName;
            Path reportFile = folder.resolve(filenameBase + ".txt");
            int count = 2;

            // Checking existing filenames preserves earlier reports. A numbered suffix
            // is added instead of overwriting a report that belongs to the same project.
            while (Files.exists(reportFile)) {
                reportFile = folder.resolve(
                        filenameBase + "_" + count++ + ".txt");
            }

            ProjectChange projectChange = assessment.getProjectChange();

            // Sort a copy with the highest-risk score first for an easy-to-read report.
            // Copying leaves the assessment's original list and risk order unchanged.
            List<Risk> sortedRisks = new ArrayList<>(assessment.getRisks());

            sortedRisks.sort((firstRisk, secondRisk) -> Integer.compare(
                    secondRisk.calculateRiskScore(),
                    firstRisk.calculateRiskScore()));

            // try-with-resources closes the writer automatically after success or failure.
            // This is safer than relying on the method to remember to close the file.
            try (PrintWriter out = new PrintWriter(
                    Files.newBufferedWriter(reportFile))) {

                out.println("IMPACT ASSESSMENT REPORT");
                out.println("Project: " + projectChange.getProjectName());
                out.println("Change: " + projectChange.getDescription());
                out.println("Reason: " + projectChange.getReason());
                out.println("Date: " + projectChange.getImplementationDate());
                out.println("Assessment status: " + assessment.getStatus());

                out.println("\nRISKS");

                for (Risk risk : sortedRisks) {
                    out.println("- " + risk.getDescription());
                    out.println("  Probability: "
                            + risk.getProbability() + "/5");
                    out.println("  Impact: " + risk.getImpact() + "/5");
                    out.println("  Score: "
                            + risk.calculateRiskScore() + "/25");
                    out.println("  Rating: "
                            + risk.getRiskPercentage() + "% of maximum");
                    out.println("  Level: " + risk.getRiskLevel());
                    out.println("  Mitigation: " + risk.getMitigation());
                }

                out.println("\nSTAKEHOLDERS");

                for (Stakeholder stakeholder : assessment.getStakeholders()) {
                    out.println("- " + stakeholder.getName()
                            + " (" + stakeholder.getDepartment() + ")");
                }
                
                // Save every manager decision in the report, not just the latest status.
                // This helps explain why changes were requested before final approval.
                out.println("\nMANAGER REVIEW HISTORY");

                if (assessment.getReviewHistory().isEmpty()) {
                    out.println("No decisions recorded yet.");
                }

                for (ReviewRecord review : assessment.getReviewHistory()) {

                    out.println("Reviewer: "
                            + review.getReviewer().getName()
                            + " (" + review.getReviewer().getRole() + ")");

                    out.println("Decision: " + review.getDecision());

                    out.println("Reviewed on: "
                            + review.getReviewedAt().format(REVIEW_DATE_FORMAT));

                    out.println("Reason: "
                            + (review.getReason().isEmpty()
                                    ? "Not supplied"
                                    : review.getReason()));

                    out.println();
                }

                if (out.checkError()) {
                    throw new IOException("File could not be written");
                }
            }

            System.out.println("Report saved to: "
                    + reportFile.toAbsolutePath());
            return reportFile;

        } catch (IOException e) {
            // File and folder operations can fail, so the method returns null and
            // gives the user a short message instead of stopping the whole program.
            System.out.println("Could not save report: " + e.getMessage());
            return null;
        }
    }
}
