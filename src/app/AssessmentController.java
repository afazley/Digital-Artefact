package app;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import model.AssessmentStatus;
import model.ImpactAssessment;
import model.Risk;
import model.Stakeholder;
import model.UserRole;
import report.ReportGenerator;
import service.AssessmentService;

public class AssessmentController {

    private final Scanner scanner;
    private final AssessmentService service;
    private final AssessmentInput input;
    private final AssessmentDisplay display;

    private final List<ImpactAssessment> assessments;

    private ImpactAssessment selectedAssessment;
    private UserRole currentRole;

    public AssessmentController(Scanner scanner) {
        this.scanner = scanner;
        service = new AssessmentService();
        input = new AssessmentInput(scanner, service);
        display = new AssessmentDisplay(service);

        assessments = new ArrayList<>();
        selectedAssessment = null;
    }

    public UserRole getCurrentRole() {
        return currentRole;
    }

    public void setCurrentRole(UserRole role) {
        currentRole = role;
    }

    public ImpactAssessment getSelectedAssessment() {
        return selectedAssessment;
    }

    // returns true when at least one assessment is present
    public boolean hasAssessments() {
        return !assessments.isEmpty();
    }

    private boolean hasSelectedAssessment() {
        if (selectedAssessment == null) {
            System.out.println(
                    "Please create or select an assessment first.");
            return false;
        }
        return true;
    }

    private boolean hasEditableAssessment() {
        if (!hasSelectedAssessment()) {
            return false;
        }

        if (!selectedAssessment.isEditable()) {
            System.out.println(
                    "Assessment cannot be edited while its status is "
                            + selectedAssessment.getStatus() + ".");
            return false;
        }

        return true;
    }

    public void createAssessment() {
        selectedAssessment = input.createAssessment();
        service.addAssessment(assessments, selectedAssessment);

        System.out.println("\nAssessment created successfully!");
        System.out.println("Assessment ID: " + assessments.size());
    }

    public void viewRisks() {
        if (hasSelectedAssessment()) {
            display.viewRisks(selectedAssessment);
        }
    }

    public void addRisk() {
        if (!hasEditableAssessment()) {
            return;
        }

        Risk risk = input.addRisk();
        service.addRisk(selectedAssessment, risk);

        System.out.println("Risk successfully saved!");
        
        System.out.println("Risk score: " + risk.calculateRiskScore());
        System.out.println("Risk rating: " + risk.getRiskPercentage() + "% of maximum");
        System.out.println("Risk level: " + risk.getRiskLevel());
    }

    public void addStakeholder() {
        if (!hasEditableAssessment()) {
            return;
        }

        Stakeholder stakeholder = input.addStakeholder();
        service.addStakeholder(selectedAssessment, stakeholder);

        System.out.println("Stakeholder successfully saved!");
    }

    public void checkMissingInformation() {
        if (hasSelectedAssessment()) {
            display.checkMissingInformation(selectedAssessment);
        }
    }

    public void generateReport() {
        if (!hasSelectedAssessment()) {
            return;
        }

        ReportGenerator.generateReport(selectedAssessment);
    }

    public void viewStakeholders() {
        if (hasSelectedAssessment()) {
            display.viewStakeholders(selectedAssessment);
        }
    }

    public void viewAllAssessments() {
        display.viewAllAssessments(assessments);
    }


    public boolean selectAssessment() {
        if (assessments.isEmpty()) {
            System.out.println("No assessments available.");
            return false;
        }

        viewAllAssessments();

        while (true) {
            System.out.print(
                    "\nChoose an assessment number (0 to go back): "
            );

            String choice = scanner.nextLine().trim();

            if (choice.equals("0")) {
                return false;
            }

            try {
                int number = Integer.parseInt(choice);

                if (number >= 1 && number <= assessments.size()) {
                    selectedAssessment = assessments.get(number - 1);

                    System.out.println("Selected: "
                            + selectedAssessment.getProjectChange()
                                    .getProjectName());

                    return true;
                }
            } catch (NumberFormatException e) {
                // Invalid text is handled by the message below.
            }

            System.out.println("Please enter a number from the list.");
        }
    }


    public boolean selectPendingAssessment() {

        List<ImpactAssessment> pending = new ArrayList<>();

        // Only show assessments that need a manager decision.
        for (ImpactAssessment assessment : assessments) {
            if (assessment.getStatus()
                    == AssessmentStatus.PENDING_APPROVAL) {
                pending.add(assessment);
            }
        }

        if (pending.isEmpty()) {
            System.out.println(
                    "No assessments are waiting for approval."
            );
            return false;
        }

        System.out.println("\n--- WAITING FOR APPROVAL ---");

        for (int i = 0; i < pending.size(); i++) {
            System.out.println(
                    (i + 1) + ". "
                    + pending.get(i).getProjectChange().getProjectName()
            );
        }

        while (true) {
            System.out.print(
                    "Choose an assessment (0 to go back): "
            );

            String choice = scanner.nextLine().trim();

            if (choice.equals("0")) {
                return false;
            }

            try {
                int number = Integer.parseInt(choice);

                if (number >= 1 && number <= pending.size()) {
                    selectedAssessment = pending.get(number - 1);
                    return true;
                }
            } catch (NumberFormatException e) {
                // Invalid input is handled below.
            }

            System.out.println(
                    "Please choose a number shown above."
            );
        }
    }



    public void startAssessment() {
        if (!hasSelectedAssessment()) {
            return;
        }

        if (service.startAssessment(selectedAssessment)) {
            System.out.println("Assessment is now IN PROGRESS.");
        } else {
            System.out.println(
                    "Cannot start assessment from status: "
                            + selectedAssessment.getStatus());
        }
    }

    public void submitAssessment() {
        if (!hasSelectedAssessment()) {
            return;
        }

        if (service.submitAssessment(selectedAssessment)) {
            System.out.println("Assessment submitted for approval!");
        } else {
            System.out.println(
                    "Submission failed. Assessment must be IN PROGRESS "
                            + "and contain all required information.");
        }
    }

    public void reviewAssessment() {

        if (currentRole != UserRole.MANAGER) {
            System.out.println(
                    "Access denied. Only managers can review assessments.");
            return;
        }

        if (!hasSelectedAssessment()) {
            return;
        }

        if (selectedAssessment.getStatus() != AssessmentStatus.PENDING_APPROVAL) {

            System.out.println(
                    "Assessment must be PENDING APPROVAL before review.");
            return;
        }

        // Store the available manager decisions in a standard Java array.
        AssessmentStatus[] decisions = {
                AssessmentStatus.APPROVED,
                AssessmentStatus.REJECTED,
                AssessmentStatus.CHANGES_REQUIRED
        };

        System.out.println("\n--- MANAGER REVIEW ---");

        // Display the available options using the array.
        for (int i = 0; i < decisions.length; i++) {
            System.out.println(
                    (i + 1) + ". "
                            + decisions[i].name().replace('_', ' '));
        }

        System.out.println("0. Back without reviewing");

        System.out.print("Enter decision: ");
        String input = scanner.nextLine().trim();

        if (input.equals("0")) {
            System.out.println("Returning without making a decision.");
            return;
        }

        try {
            int choice = Integer.parseInt(input);

            if (choice < 1 || choice > decisions.length) {
                System.out.println("Invalid review decision.");
                return;
            }

            // Arrays start at index 0, while menu choices start at 1.
            AssessmentStatus decision = decisions[choice - 1];

            if (service.reviewAssessment(
                    selectedAssessment, decision, currentRole)) {

                System.out.println(
                        "Assessment status updated to: "
                                + selectedAssessment.getStatus());
            }

        } catch (NumberFormatException e) {
            System.out.println(
                    "Invalid input. Please enter a whole number.");
        }
    }

}