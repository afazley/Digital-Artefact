
package app;

import java.util.Scanner;

import model.AssessmentStatus;
import model.ImpactAssessment;
import model.ProjectChange;

public class AssessmentWizard {

    private final Scanner scanner;
    private final AssessmentController controller;

    public AssessmentWizard(Scanner scanner,
                            AssessmentController controller) {
        this.scanner = scanner;
        this.controller = controller;
    }

    public void createGuidedAssessment() {

        System.out.println("\nSTEP 1 OF 4: PROJECT DETAILS");

        controller.createAssessment();
        controller.startAssessment();

        // Start at the risk stage once project details have been entered.
        navigateSteps(2);
    }

    public void continueAssessment() {

        if (!controller.selectAssessment()) {
            return;
        }

        ImpactAssessment assessment =
                controller.getSelectedAssessment();

        AssessmentStatus status = assessment.getStatus();

        if (status == AssessmentStatus.DRAFT
                || status == AssessmentStatus.CHANGES_REQUIRED) {
            controller.startAssessment();
        }

        if (!assessment.isEditable()) {
            System.out.println(
                    "This assessment is " + assessment.getStatus()
                    + " and cannot be edited."
            );

            showAssessmentSummary();
            return;
        }

        // Show the summary first so users can decide what needs updating.
        navigateSteps(4);
    }

    private boolean askYesNo(String question) {
        while (true) {
            System.out.print(question);
            String answer = scanner.nextLine().trim();

            if (answer.equals("0")) {
            return false;
        }

            if (answer.equalsIgnoreCase("Y")) {
                return true;
            }

            if (answer.equalsIgnoreCase("N")) {
                return false;
            }

            System.out.println("Please enter Y or N.");
        }
    }

    private void showAssessmentSummary() {
        ImpactAssessment assessment =
                controller.getSelectedAssessment();

        ProjectChange change = assessment.getProjectChange();

        System.out.println("\n--- ASSESSMENT SUMMARY ---");
        System.out.println("Project: " + change.getProjectName());
        System.out.println("Proposed change: "
                + change.getDescription());
        System.out.println("Reason: " + change.getReason());
        System.out.println("Implementation date: "
                + change.getImplementationDate());
        System.out.println("Status: " + assessment.getStatus());

        controller.viewRisks();
        controller.viewStakeholders();
        controller.checkMissingInformation();
    }


    private void navigateSteps(int step) {

        while (true) {

            if (step == 2) {

                System.out.println("\n--- STEP 2 OF 4: RISKS ---");
                System.out.println("1. Add a risk");
                System.out.println("2. Continue to stakeholders");
                System.out.println("0. Save and return to main menu");
                System.out.print("Choose an option: ");

                String choice = scanner.nextLine().trim();

                switch (choice) {
                    case "1":
                        controller.addRisk();
                        break;

                    case "2":
                        step = 3;
                        break;

                    case "0":
                        System.out.println(
                                "Your progress has been kept for this session."
                        );
                        return;

                    default:
                        System.out.println("Invalid choice.");
                }

            } else if (step == 3) {

                System.out.println("\n--- STEP 3 OF 4: STAKEHOLDERS ---");
                System.out.println("1. Add a stakeholder");
                System.out.println("2. Continue to review");
                System.out.println("0. Back to risks");
                System.out.print("Choose an option: ");

                String choice = scanner.nextLine().trim();

                switch (choice) {
                    case "1":
                        controller.addStakeholder();
                        break;

                    case "2":
                        step = 4;
                        break;

                    case "0":
                        step = 2;
                        break;

                    default:
                        System.out.println("Invalid choice.");
                }

            } else if (step == 4) {

                showAssessmentSummary();

                System.out.println("\n--- STEP 4 OF 4: REVIEW ---");
                System.out.println("1. Submit for manager approval");
                System.out.println("2. Go to risks");
                System.out.println("3. Go to stakeholders");
                System.out.println("4. Save and return to main menu");
                System.out.println("0. Back to stakeholders");
                System.out.print("Choose an option: ");

                String choice = scanner.nextLine().trim();

                switch (choice) {
                    case "1":
                        controller.submitAssessment();

                        if (controller.getSelectedAssessment().getStatus()
                                == AssessmentStatus.PENDING_APPROVAL) {
                            return;
                        }
                        break;

                    case "2":
                        step = 2;
                        break;

                    case "3":
                    case "0":
                        step = 3;
                        break;

                    case "4":
                        System.out.println(
                                "Your progress has been kept for this session."
                        );
                        return;

                    default:
                        System.out.println("Invalid choice.");
                }
            }
        }
    }


    public void reviewPendingAssessment() {
        if (!controller.selectPendingAssessment()) {
            return;
        }

        showAssessmentSummary();

        if (askYesNo("Review this assessment now? (Y/N, 0 to go back): ")) {
            controller.reviewAssessment();
        }
    }

    public void chooseAndGenerateReport() {
        if (controller.selectAssessment()) {
            controller.generateReport();
        }
    }
}
