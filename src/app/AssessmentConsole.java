
package app;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import model.AssessmentStatus;
import model.ImpactAssessment;
import model.ProjectChange;
import model.Risk;
import model.Stakeholder;
import report.ReportGenerator;

public class AssessmentConsole {

    // Colours used for the menu text.
    private static final String BLUE = "\u001B[96m";
    private static final String GREY = "\u001B[90m";
    private static final String RESET = "\u001B[0m";

    private final Scanner scanner = new Scanner(System.in);
    private final List<ImpactAssessment> assessments = new ArrayList<>();
    private boolean manager = false;

    public void run() {
        showWelcome();
        while (true) {

            printHeader();

            if (assessments.isEmpty()) {
                System.out.println("WELCOME\n");
                System.out.println(GREY
                        + "Create your first assessment to get started."
                        + RESET);

                menuOption(1, "Create assessment",
                        "Start a new impact assessment.");
                menuOption(0, "Exit",
                        "Close the program.");

                if (number("Choose: ", 0, 1) == 0) {
                    break;
                }

                createAssessment();

            } else if (!manager) {
                System.out.println("EMPLOYEE MENU");
                System.out.println(GREY
                        + "Choose what you would like to do.\n"
                        + RESET);

                menuOption(1, "Create new assessment",
                        "Start a guided assessment for a project change.");

                menuOption(2, "Continue assessment",
                        "Finish an assessment you have already started.");

                menuOption(3, "View assessments",
                        "See project details, risks and approval status.");

                menuOption(4, "Generate report",
                        "Save an assessment as a text report.");

                menuOption(5, "Switch to manager",
                        "Review assessments waiting for approval.");

                menuOption(0, "Exit",
                        "Close the program.");

                switch (number("Choose: ", 0, 5)) {
                    case 1: createAssessment(); break;
                    case 2: continueAssessment(); break;
                    case 3: viewAssessments(); break;
                    case 4: generateReport(); break;
                    case 5: manager = true; break;
                    case 0:
                        scanner.close();
                        return;
                }

            } else {
                System.out.println("MANAGER MENU");
                System.out.println(GREY
                        + "Review and manage submitted assessments.\n"
                        + RESET);

                menuOption(1, "Review pending assessments",
                        "Approve, reject or request changes.");

                menuOption(2, "View assessments",
                        "See all assessments and their current status.");

                menuOption(3, "Generate report",
                        "Save an assessment as a text report.");

                menuOption(4, "Switch to employee",
                        "Return to creating and editing assessments.");

                menuOption(0, "Exit",
                        "Close the program.");

                switch (number("Choose: ", 0, 4)) {
                    case 1: reviewAssessment(); break;
                    case 2: viewAssessments(); break;
                    case 3: generateReport(); break;
                    case 4: manager = false; break;
                    case 0:
                        scanner.close();
                        return;
                }
            }
        }

        scanner.close();
        System.out.println("Goodbye!");
    }

        // Prints the main heading at the top of every menu.
    private void printHeader() {
        System.out.println();
        System.out.println(BLUE + "==========================================");
        System.out.println("    IMPACT ASSESSMENT MANAGEMENT SYSTEM");
        System.out.println("==========================================" + RESET);
        System.out.println();
    }

    // Prints a menu option with a short explanation underneath.
    private void menuOption(int number, String title, String description) {
        System.out.println(BLUE + "  " + number + ". " + title + RESET);
        System.out.println(GREY + "     " + description + RESET);
        System.out.println();
    }

    private void createAssessment() {
        System.out.println("\nSTEP 1: PROJECT DETAILS");

        System.out.println(BLUE + "\nSTEP 1: PROJECT DETAILS" + RESET);

        System.out.println(GREY
                + "Give your IT project a short name."
                + "\nExample: New Server Installation." + RESET);
        String name = text("Project name: ");

        System.out.println(GREY
                + "\nExplain what will be added, upgraded or replaced."
                + RESET);
        String description = text("What is changing? ");

        System.out.println(GREY
                + "\nExplain why the change is needed."
                + "\nExample: To improve performance or security."
                + RESET);
        String reason = text("Why is it changing? ");

        System.out.println(GREY
                + "\nWhen is the change planned to happen?"
                + RESET);

        String date;

        do {
            date = text("Date (dd/MM/yyyy): ");

            if (!ProjectChange.isValidImplementationDate(date)) {
                System.out.println("Please enter a real date.");
            }
        } while (!ProjectChange.isValidImplementationDate(date));

        ImpactAssessment a = new ImpactAssessment();

        a.setProjectChange(
                new ProjectChange(name, description, reason, date)
        );

        a.startProgress();
        assessments.add(a);

        System.out.println("Assessment started. You can finish it later.");

        addRisks(a);
        addStakeholders(a);
        editAssessment(a);
    }

    private void continueAssessment() {
        ImpactAssessment a = chooseAssessment(false);

        if (a == null) {
            return;
        }

        if (a.getStatus() == AssessmentStatus.DRAFT
                || a.getStatus() == AssessmentStatus.CHANGES_REQUIRED) {
            a.startProgress();
        }

        if (!a.isEditable()) {
            System.out.println("This assessment is " + a.getStatus()
                    + " and cannot be changed.");
            showAssessment(a);
            return;
        }

        editAssessment(a);
    }


    private void editAssessment(ImpactAssessment a) {
        while (true) {
            System.out.println(BLUE
                    + "\n=== STEP 4: REVIEW AND SUBMIT ===" + RESET);

            System.out.println("Project: "
                    + a.getProjectChange().getProjectName());
            System.out.println("Risks added: " + a.getRisks().size());
            System.out.println("Stakeholders selected: "
                    + a.getStakeholders().size());

            if (a.isComplete()) {
                System.out.println(GREY
                        + "\nYour assessment is ready."
                        + "\nThe next step is to send it to a manager."
                        + RESET);
            } else {
                System.out.println(GREY
                        + "\nYou need at least one risk and stakeholder."
                        + RESET);
            }

            System.out.println(BLUE + "\n  1. Add another risk");
            System.out.println("  2. Add another stakeholder");
            System.out.println("  3. Submit to manager");
            System.out.println("  0. Save and go back" + RESET);

            switch (number("\nChoose: ", 0, 3)) {
                case 1:
                    addRisks(a);
                    break;

                case 2:
                    addStakeholders(a);
                    break;

                case 3:
                    if (a.submitForApproval()) {
                        System.out.println(BLUE
                                + "\nAssessment submitted successfully!"
                                + RESET);

                        System.out.println(GREY
                                + "Next step: A manager needs to review it."
                                + "\nYou can switch to Manager mode to test this."
                                + RESET);

                        int switchRole = number(
                                "\nSwitch to Manager now? (1 = Yes, 0 = Later): ",
                                0, 1);

                        if (switchRole == 1) {
                            manager = true;
                        }

                        return;
                    }

                    System.out.println(
                            "Please complete the missing details first.");
                    break;

                case 0:
                    System.out.println("Assessment saved for later.");
                    return;
            }
        }
    }

        // Explain the program to someone using it for the first time.
    private void showWelcome() {
        System.out.println(BLUE
                + "\n==========================================");
        System.out.println("   IMPACT ASSESSMENT MANAGEMENT SYSTEM");
        System.out.println("==========================================" + RESET);

        System.out.println("\nWELCOME");
        System.out.println("This program helps you assess planned IT changes.");

        System.out.println("\nWhat is an impact assessment?");
        System.out.println(GREY
                + "It checks what could go wrong, who might be affected,"
                + "\nand how risks can be reduced." + RESET);

        System.out.println("\nWhat kind of projects can I assess?");
        System.out.println(GREY
                + "Examples include building a server, upgrading software,"
                + "\nchanging a network or moving systems to the cloud."
                + RESET);

        System.out.println("\nThe program will guide you through each step.");
        System.out.println("You can also return to unfinished assessments.");
    }

    private void addRisks(ImpactAssessment a) {

        System.out.println("\nSTEP 2: RISKS (what could go wrong?)");
                System.out.println(GREY
        + "A risk is something that could go wrong during a change."
        + "\nExample: The server might become unavailable."
        + RESET);

        while (number("\nAdd a risk? (1 = Yes, 0 = Continue): ", 0, 1) == 1) {
            String description = text("Describe the risk: ");

            System.out.println("Probability: 1 = unlikely, 5 = very likely.");
            int probability = number("Probability (1-5): ", 1, 5);

            System.out.println("Impact: 1 = minor, 5 = very serious.");
            int impact = number("Impact (1-5): ", 1, 5);

            String mitigation = text("How could you reduce the risk? ");

            Risk risk = new Risk(
                    description, probability, impact, mitigation);

            a.addRisk(risk);

            System.out.println(BLUE
                    + "\nRisk added successfully!" + RESET);

            System.out.println(GREY
                    + "Risk rating: " + risk.getRiskPercentage()
                    + "% of maximum (" + risk.getRiskLevel() + ")"
                    + RESET);
        }
        System.out.println(GREY
        + "\nRisks finished. Next step: Select stakeholders."
        + RESET);
    }


    private void addStakeholders(ImpactAssessment a) {

        String[] names = {
                "Project Manager",
                "IT Department",
                "Employees / Staff",
                "Customers",
                "Senior Management"
        };

        String[] roles = {
                "Project Management",
                "Technical Support",
                "End Users",
                "External Users",
                "Decision Makers"
        };

        String[] departments = {
                "Management",
                "IT",
                "Operations",
                "Customer Services",
                "Management"
        };

        System.out.println(BLUE + "\nSTEP 3: SELECT STAKEHOLDERS" + RESET);
        System.out.println(GREY
                + "Select the people or teams affected by this change."
                + "\nYou can choose more than one.\n" + RESET);

        // Print the choices in two columns to save space.
        for (int i = 0; i < names.length; i += 2) {
            String left = (i + 1) + ". " + names[i];

            String right = "";
            if (i + 1 < names.length) {
                right = (i + 2) + ". " + names[i + 1];
            }
            // code here is to space the text, and align to the left
            System.out.printf(BLUE + "  %-28s %s" + RESET + "%n",
                    left, right);
        }

        System.out.println(BLUE + "  0. Done" + RESET);
        System.out.println();

        while (true) {

            int choice = number("Select stakeholder (0 = Done): ",
                    0, names.length);

            if (choice == 0) {
                System.out.println(GREY
                        + "\nStakeholders finished."
                        + "\nNext step: Review and submit your assessment."
                        + RESET);
                return;
            }

            // Subtract 1 because array positions start at zero.
            int index = choice - 1;
            boolean alreadyAdded = false;

            for (Stakeholder s : a.getStakeholders()) {
                if (s.getName().equals(names[index])) {
                    alreadyAdded = true;
                    break;
                }
            }

            if (alreadyAdded) {
                System.out.println(GREY
                        + "  Already added. Pick another option."
                        + RESET);
            } else {
                a.addStakeholder(new Stakeholder(
                        names[index],
                        roles[index],
                        departments[index]
                ));

                System.out.println("  " + names[index] + " added.");
            }
        }
    }

    private void reviewAssessment() {
        if (!manager) {
            return;
        }

        ImpactAssessment a = chooseAssessment(true);

        if (a == null) {
            return;
        }

        showAssessment(a);

        // The menu numbers match the positions in this array.
        AssessmentStatus[] decisions = {
                AssessmentStatus.APPROVED,
                AssessmentStatus.REJECTED,
                AssessmentStatus.CHANGES_REQUIRED
        };

        System.out.println("1. Approve");
        System.out.println("2. Reject");
        System.out.println("3. Request changes");
        System.out.println("0. Cancel");

        int choice = number("Decision: ", 0, decisions.length);

        if (choice == 0) {
            return;
        }

        if (a.reviewAssessment(decisions[choice - 1])) {
            System.out.println("Decision saved: " + a.getStatus());
        }
    }

    private void generateReport() {
        ImpactAssessment a = chooseAssessment(false);

        if (a != null) {
            ReportGenerator.generateReport(a);
        }
    }

    private void viewAssessments() {
        ImpactAssessment a = chooseAssessment(false);

        if (a != null) {
            showAssessment(a);
        }
    }

    private ImpactAssessment chooseAssessment(boolean pendingOnly) {
        List<ImpactAssessment> choices = new ArrayList<>();

        // Managers only need assessments waiting for approval.
        for (ImpactAssessment a : assessments) {
            if (!pendingOnly
                    || a.getStatus() == AssessmentStatus.PENDING_APPROVAL) {
                choices.add(a);
            }
        }

        if (choices.isEmpty()) {
            System.out.println("No assessments available here.");
            return null;
        }

        for (int i = 0; i < choices.size(); i++) {
            System.out.println((i + 1) + ". "
                    + choices.get(i).getProjectChange().getProjectName()
                    + " (" + choices.get(i).getStatus() + ")");
        }

        int choice = number(
                "Assessment number (0 = Back): ", 0, choices.size());

        return choice == 0 ? null : choices.get(choice - 1);
    }


    private void showAssessment(ImpactAssessment a) {
        ProjectChange p = a.getProjectChange();

        System.out.println(BLUE
                + "\n=== ASSESSMENT SUMMARY ===" + RESET);

        System.out.println("Project: " + p.getProjectName());
        System.out.println("Status: " + a.getStatus());
        System.out.println("Change: " + p.getDescription());
        System.out.println("Reason: " + p.getReason());
        System.out.println("Date: " + p.getImplementationDate());

        // Sort a copy so the original risk list stays the same.
        List<Risk> sorted = new ArrayList<>(a.getRisks());

        sorted.sort((x, y) -> Integer.compare(
                y.calculateRiskScore(), x.calculateRiskScore()));

        System.out.println(BLUE + "\nRISKS" + RESET);

        if (sorted.isEmpty()) {
            System.out.println(GREY + "  No risks added." + RESET);
        }

        for (int i = 0; i < sorted.size(); i++) {
            Risk risk = sorted.get(i);

            System.out.println("  " + (i + 1) + ". "
                    + risk.getDescription());

            System.out.println("     "
                    + risk.getRiskPercentage() + "% of maximum | "
                    + risk.getRiskLevel());

            System.out.println(GREY + "     Mitigation: "
                    + risk.getMitigation() + RESET);
        }

        System.out.println(BLUE + "\nSTAKEHOLDERS" + RESET);

        if (a.getStakeholders().isEmpty()) {
            System.out.println(GREY
                    + "  No stakeholders selected." + RESET);
        }

        for (Stakeholder s : a.getStakeholders()) {
            System.out.println("  - " + s.getName());
        }

        System.out.println();
    }

    // Keep asking until the user types something.
    private String text(String prompt) {
        while (true) {
            System.out.print(prompt);

            String value = scanner.nextLine().trim();

            if (!value.isEmpty()) {
                return value;
            }

            System.out.println("Please enter something.");
        }
    }

    // Wrong numbers or letters should not crash the program.
    private int number(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);

            try {
                int value = Integer.parseInt(scanner.nextLine().trim());

                if (value >= min && value <= max) {
                    return value;
                }

            } catch (NumberFormatException e) {
                // It was not a number, so ask again.
            }

            System.out.println("Please enter a number from "
                    + min + " to " + max + ".");
        }
    }
}
