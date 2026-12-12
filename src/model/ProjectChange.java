package model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

public class ProjectChange {

    private String projectName;
    private String description;
    private String reason;
    private String implementationDate;

    private static final DateTimeFormatter DATE_FORMAT
            = DateTimeFormatter.ofPattern("dd/MM/uuuu")
                    .withResolverStyle(ResolverStyle.STRICT);

    // Checks whether the date is real and uses the strict dd/MM/uuuu format.
    // It returns false for empty values or dates that cannot be parsed.
    public static boolean isValidImplementationDate(String date) {
        if (date == null || date.isBlank()) {
            return false;
        }

        try {
            LocalDate.parse(date.trim(), DATE_FORMAT);
            return true;
        } catch (DateTimeParseException e) {
            return false;
        }
    }

    // Stores the project name, change, reason and implementation date.
    public ProjectChange(String projectName, String description,
            String reason, String implementationDate) {
        this.projectName = projectName;
        this.description = description;
        this.reason = reason;
        this.implementationDate = implementationDate;
    }

    // Returns the project's short name.
    public String getProjectName() {
        return projectName;
    }

    // Returns a description of what is changing.
    public String getDescription() {
        return description;
    }

    // Returns the reason the change is needed.
    public String getReason() {
        return reason;
    }

    // Returns the planned implementation date.
    public String getImplementationDate() {
        return implementationDate;
    }

    // Checks that all project fields contain text and the date is valid.
    public boolean isComplete() {
        return projectName != null && !projectName.isBlank()
                && description != null && !description.isBlank()
                && reason != null && !reason.isBlank()
                && isValidImplementationDate(implementationDate);
    }
}
