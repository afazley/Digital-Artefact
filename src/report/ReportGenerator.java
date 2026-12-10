
package report;

import java.util.ArrayList;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import model.ImpactAssessment;
import model.ProjectChange;
import model.Risk;
import model.Stakeholder;

public class ReportGenerator {

    public static Path generateReport(ImpactAssessment a) {
        if (a == null || a.getProjectChange() == null) {
            return null;
        }

        try {
            Path folder = Path.of("reports");
            Files.createDirectories(folder);

            // Replace spaces and unusual characters in filenames.
            String name = a.getProjectChange().getProjectName()
                    .replaceAll("[^A-Za-z0-9_-]", "_");

            if (name.length() > 50) {
                name = name.substring(0, 50);
            }

            String base = "ImpactAssessment_" + name;
            Path file = folder.resolve(base + ".txt");
            int count = 2;

            // Give repeated reports new names so nothing gets overwritten.
            while (Files.exists(file)) {
                file = folder.resolve(base + "_" + count++ + ".txt");
            }

            ProjectChange p = a.getProjectChange();
            // Sort a copy of the risks, highest score first.
            List<Risk> risks = new ArrayList<>(a.getRisks());

            risks.sort((x, y) -> Integer.compare(
                    y.calculateRiskScore(), x.calculateRiskScore()));
            try (PrintWriter out = new PrintWriter(
                    Files.newBufferedWriter(file))) {

                out.println("IMPACT ASSESSMENT REPORT");
                out.println("Project: " + p.getProjectName());
                out.println("Change: " + p.getDescription());
                out.println("Reason: " + p.getReason());
                out.println("Date: " + p.getImplementationDate());
                out.println("Assessment status: " + a.getStatus());

                out.println("\nRISKS");

                for (Risk r : risks) {
                    out.println("- " + r.getDescription());
                    out.println("  Probability: " + r.getProbability() + "/5");
                    out.println("  Impact: " + r.getImpact() + "/5");
                    out.println("  Score: " + r.calculateRiskScore() + "/25");
                    out.println("  Rating: " + r.getRiskPercentage() + "% of maximum");
                    out.println("  Level: " + r.getRiskLevel());
                    out.println("  Mitigation: " + r.getMitigation());
                }

                out.println("\nSTAKEHOLDERS");

                for (Stakeholder s : a.getStakeholders()) {
                    out.println("- " + s.getName()
                            + " (" + s.getDepartment() + ")");
                }

                if (out.checkError()) {
                    throw new IOException("File could not be written");
                }
            }

            System.out.println("Report saved to: " + file.toAbsolutePath());
            return file;

        } catch (IOException e) {
            System.out.println("Could not save report: " + e.getMessage());
            return null;
        }
    }
}
