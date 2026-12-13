package app;

import java.util.Scanner;
import model.AssessmentStatus;
import model.ImpactAssessment;
import model.Manager;

// Handles the manager menus and approval input separately from employee menus.
// AssessmentConsole provides shared input and display methods, while
// ImpactAssessment checks the approval rules and stores review history.
public class ManagerReviewConsole {

    private static final String GREY = "\u001B[90m";
    private static final String RESET = "\u001B[0m";

    private final AssessmentConsole console;
    private final Scanner scanner;
    private Manager activeManager;

    // Reuses the main console's input and display methods.
    // Sharing the same Scanner avoids conflicting input handling.
    public ManagerReviewConsole(AssessmentConsole console, Scanner scanner) {
        this.console = console;
        this.scanner = scanner;
    }

    // A manager is active only while the user is in manager mode.
    // This is a demonstration workflow, not a secure login.
    public boolean isActive() {
        return activeManager != null;
    }

    // Recording a name identifies who made each decision.
    public void enterManagerMode() {
        System.out.println(GREY
                + "\nDemo manager mode: names are not verified." + RESET);

        activeManager = new Manager(
                console.text("Manager name: "), "Manager");

        System.out.println("Reviewing as: " + activeManager.getName());
    }

    // Keeps the manager-specific menu out of the main console class.
    // Returns false only when the user chooses to exit the program.
    public boolean showMenu() {
        System.out.println("MANAGER MENU");
        System.out.println(GREY
                + "Review and manage submitted assessments.\n" + RESET);

        console.menuOption(1, "Review pending assessments",
                "Approve, reject or request changes.");

        console.menuOption(2, "View assessments",
                "See all assessments and their current status.");

        console.menuOption(3, "Generate report",
                "Save an assessment as a text report.");

        console.menuOption(4, "Switch to employee",
                "Return to creating and editing assessments.");

        console.menuOption(0, "Exit",
                "Close the program.");

        switch (console.number("Choose: ", 0, 4)) {
            case 1:
                reviewAssessment();
                break;

            case 2:
                console.viewAssessments();
                break;

            case 3:
                console.generateReport();
                break;

            case 4:
                activeManager = null;
                break;

            case 0:
                return false;

            default:
                break;
        }

        return true;
    }

    // Managers only review assessments waiting for approval.
    // The assessment model validates decisions and records the history.
    private void reviewAssessment() {
        if (activeManager == null) {
            return;
        }

        ImpactAssessment assessment = console.chooseAssessment(true);

        if (assessment == null) {
            return;
        }

        console.showAssessment(assessment);

        // Menu choices start at 1, but array positions start at 0.
        AssessmentStatus[] decisions = {
            AssessmentStatus.APPROVED,
            AssessmentStatus.REJECTED,
            AssessmentStatus.CHANGES_REQUIRED
        };

        System.out.println("1. Approve");
        System.out.println("2. Reject");
        System.out.println("3. Request changes");
        System.out.println("0. Cancel");

        int choice = console.number("Decision: ", 0, decisions.length);

        if (choice == 0) {
            return;
        }

        String reason;

        if (decisions[choice - 1] == AssessmentStatus.APPROVED) {

            // Approval notes are optional, but other decisions need reasons.
            System.out.print("Reason (optional, Enter to skip): ");
            reason = scanner.nextLine().trim();

        } else {

            // Employees need to know why their assessment was not approved.
            reason = console.text("Reason for this decision: ");
        }

        if (activeManager.review(
                assessment, decisions[choice - 1], reason)) {

            System.out.println(
                    "Decision saved: " + assessment.getStatus());

            System.out.println(
                    "Reviewed by: " + activeManager.getName());

        } else {
            System.out.println("Could not save the manager decision.");
        }
    }
}
