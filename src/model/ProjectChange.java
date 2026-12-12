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

    // Checks that an implementation date is present, real and in dd/MM/uuuu format.
    // Strict validation is used because a valid-looking pattern is not enough:
    // for example, 31/02/2026 matches the pattern but is not a real calendar date.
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

    // Stores the project details needed by an impact assessment.
    // Keeping these values together describes one project change rather than
    // scattering the details across several variables.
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

    // Checks for missing project information and validates the implementation date.
    // All text fields are required because a useful assessment needs to explain
    // what is changing, why it is changing and when it is planned.
    public boolean isComplete() {
        return projectName != null && !projectName.isBlank()
                && description != null && !description.isBlank()
                && reason != null && !reason.isBlank()
                && isValidImplementationDate(implementationDate);
    }
}
