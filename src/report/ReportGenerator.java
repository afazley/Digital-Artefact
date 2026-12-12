package report;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import model.ImpactAssessment;
import model.ProjectChange;
import model.Risk;
import model.Stakeholder;

public class ReportGenerator {

    // Creates a text report for the selected assessment and returns its file path.
    // It uses the project name safely and keeps an existing report instead of overwriting it.
    public static Path generateReport(ImpactAssessment assessment) {
        if (assessment == null || assessment.getProjectChange() == null) {
            return null;
        }

        try {
            Path folder = Path.of("reports");
            Files.createDirectories(folder);

            // Replace spaces and unusual characters in filenames.
            String projectName = assessment.getProjectChange().getProjectName()
                    .replaceAll("[^A-Za-z0-9_-]", "_");

            if (projectName.length() > 50) {
                projectName = projectName.substring(0, 50);
            }

            String filenameBase = "ImpactAssessment_" + projectName;
            Path reportFile = folder.resolve(filenameBase + ".txt");
            int count = 2;

            // Repeated reports need a new suffix so an older report is not
            // overwritten when the same project is generated again.
            while (Files.exists(reportFile)) {
                reportFile = folder.resolve(
                        filenameBase + "_" + count++ + ".txt");
            }

            ProjectChange projectChange = assessment.getProjectChange();

            // Sort a copy of the risks, highest score first.
            List<Risk> sortedRisks = new ArrayList<>(assessment.getRisks());

            sortedRisks.sort((firstRisk, secondRisk) -> Integer.compare(
                    secondRisk.calculateRiskScore(),
                    firstRisk.calculateRiskScore()));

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

                if (out.checkError()) {
                    throw new IOException("File could not be written");
                }
            }

            System.out.println("Report saved to: "
                    + reportFile.toAbsolutePath());
            return reportFile;

        } catch (IOException e) {
            System.out.println("Could not save report: " + e.getMessage());
            return null;
        }
    }
}
