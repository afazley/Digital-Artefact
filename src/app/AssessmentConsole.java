package app;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import model.AssessmentParticipant;
import model.AssessmentStatus;
import model.ImpactAssessment;
import model.Manager;
import model.ProjectChange;
import model.ReviewRecord;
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
    // A null manager means employee mode.
    // Storing a Manager object also tells us who is making each review decision.
    private Manager activeManager;

    private static final DateTimeFormatter REVIEW_DATE_FORMAT
            = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    // Displays the welcome screen and keeps the appropriate menu running until Exit.
    // Menu choices and input stay in this class so that the complete user session
    // is easy to follow, while the model classes remain responsible for assessment rules.
    public void run() {
        showWelcome();
        while (true) {
            printHeader();
            // With no assessments, there is nothing to continue, view or report.
            // Restricting the menu prevents the user choosing an action that has no data.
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

            } else if (activeManager == null) {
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
                    case 1:
                        createAssessment();
                        break;
                    case 2:
                        continueAssessment();
                        break;
                    case 3:
                        viewAssessments();
                        break;
                    case 4:
                        generateReport();
                        break;
                    case 5:
                        enterManagerMode();
                        break;
                    case 0:
                        scanner.close();
                        return;
                    default:
                        break;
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
                    case 1:
                        reviewAssessment();
                        break;
                    case 2:
                        viewAssessments();
                        break;
                    case 3:
                        generateReport();
                        break;
                    case 4:
                        activeManager = null;
                        break;
                    case 0:
                        scanner.close();
                        return;
                    default:
                        break;
                }
            }
        }

        scanner.close();
        System.out.println("Goodbye!");
    }

    // Prints the same main heading for every menu screen.
    // A consistent heading makes it clear that the user has not left the application.
    private void printHeader() {
        System.out.println();
        System.out.println(BLUE + "==========================================");
        System.out.println("    IMPACT ASSESSMENT MANAGEMENT SYSTEM");
        System.out.println("==========================================" + RESET);
        System.out.println();
    }

    // Prints a numbered menu choice with a short description.
    // This keeps all menu items in the same format and helps the user choose quickly.
    private void menuOption(int number, String title, String description) {
        System.out.println(BLUE + "  " + number + ". " + title + RESET);
        System.out.println(GREY + "     " + description + RESET);
        System.out.println();
    }

    // Creates an assessment through four short steps: project details, risks,
    // stakeholders and review. The guided order collects information in a sensible
    // order and means the user can see what information is still missing.
    private void createAssessment() {

        System.out.println(BLUE + "\nSTEP 1: PROJECT DETAILS" + RESET);

        System.out.println(GREY
                + "Give your IT project a short name."
                + "\nExample: New Server Installation." + RESET);
        String projectName = text("Project name: ");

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

        String implementationDate;

        // Keep asking until strict date validation accepts a real calendar date.
        do {
            implementationDate = text("Date (dd/MM/yyyy): ");

            if (!ProjectChange.isValidImplementationDate(implementationDate)) {
                System.out.println("Please enter a real date.");
            }
        } while (!ProjectChange.isValidImplementationDate(implementationDate));

        // Keeping the assessment as a separate object lets each step add details
        // to the same project, rather than passing many separate values around.
        ImpactAssessment assessment = new ImpactAssessment();

        assessment.setProjectChange(
                new ProjectChange(
                        projectName, description, reason, implementationDate)
        );

        assessment.startProgress();
        assessments.add(assessment);

        System.out.println("Assessment started. You can finish it later.");

        addRisks(assessment);
        addStakeholders(assessment);
        editAssessment(assessment);
    }

    // Finds an assessment that is not locked and opens it in the editing screen.
    // Submitted and approved assessments are left unchanged because their workflow
    // decision should not be altered while an employee is working.
    private void continueAssessment() {
        ImpactAssessment assessment = chooseAssessment(false);

        if (assessment == null) {
            return;
        }

        if (assessment.getStatus() == AssessmentStatus.DRAFT
                || assessment.getStatus() == AssessmentStatus.CHANGES_REQUIRED) {
            assessment.startProgress();
        }

        // Draft and in-progress assessments can be reopened. Submitted, approved
        // and rejected assessments must keep their final workflow state.
        if (!assessment.isEditable()) {
            System.out.println("This assessment is " + assessment.getStatus()
                    + " and cannot be changed.");
            showAssessment(assessment);
            return;
        }

        editAssessment(assessment);
    }

    // Displays the review screen and lets the user add details, submit or save.
    // The loop keeps the unfinished assessment available for changes and gives
    // the user a clear route back to the employee menu.
    private void editAssessment(ImpactAssessment assessment) {
        while (true) {
            System.out.println(BLUE
                    + "\n=== STEP 4: REVIEW AND SUBMIT ===" + RESET);

            System.out.println("Project: "
                    + assessment.getProjectChange().getProjectName());
            System.out.println("Risks added: " + assessment.getRisks().size());
            System.out.println("Stakeholders selected: "
                    + assessment.getStakeholders().size());

            if (assessment.isComplete()) {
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
                    addRisks(assessment);
                    break;

                case 2:
                    addStakeholders(assessment);
                    break;

                case 3:
                    if (assessment.submitForApproval()) {
                        System.out.println(BLUE
                                + "\nAssessment submitted successfully!"
                                + RESET);

                        // The next action is manager review, so the message explains
                        // that the assessment is now waiting and where to find it.
                        System.out.println(GREY
                                + "Next step: A manager needs to review it."
                                + "\nYou can switch to Manager mode to test this."
                                + RESET);

                        int switchRole = number(
                                "\nSwitch to Manager now? (1 = Yes, 0 = Later): ",
                                0, 1);

                        if (switchRole == 1) {
                            enterManagerMode();
                        }

                        return;
                    }

                    System.out.println(
                            "Please complete the missing details first.");
                    break;

                case 0:
                    // Saving means keeping the assessment in memory rather than
                    // submitting it. This lets the user finish it on another visit.
                    System.out.println("Assessment saved for later.");
                    return;
            }
        }
    }

    // Explains impact assessments and gives a new user an overview before the menus.
    // This context helps the user understand the purpose of the guided steps.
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

    // Collects any number of risks, including their probability, impact and mitigation.
    // A loop is used instead of a fixed total because project changes vary in size
    // and users should be able to add as many risks as they need.
    private void addRisks(ImpactAssessment assessment) {
        System.out.println("\nSTEP 2: RISKS (what could go wrong?)");
        System.out.println(GREY
                + "A risk is something that could go wrong during a change."
                + "\nExample: The server might become unavailable."
                + RESET);

        // The loop allows several risks, so the user can stop when the list is
        // complete instead of being forced to enter a fixed number.
        while (number("\nAdd a risk? (1 = Yes, 0 = Continue): ",
                0, 1) == 1) {
            String description = text("Describe the risk: ");

            System.out.println("Probability: 1 = unlikely, 5 = very likely.");
            int probability = number("Probability (1-5): ", 1, 5);

            System.out.println("Impact: 1 = minor, 5 = very serious.");
            int impact = number("Impact (1-5): ", 1, 5);

            String mitigation = text("How could you reduce the risk? ");

            Risk risk = new Risk(
                    description, probability, impact, mitigation);

            assessment.addRisk(risk);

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

    // Lets the user choose from a fixed set of stakeholders using the supplied
    // name, role and department arrays. Fixed choices keep this first-year console
    // consistent and stop the user having to type the same details repeatedly.
    private void addStakeholders(ImpactAssessment assessment) {
        // Arrays at the same position describe one stakeholder. This keeps a menu
        // choice connected to its name, role and department without extra objects.
        String[] stakeholderNames = {
            "Project Manager",
            "IT Department",
            "Employees / Staff",
            "Customers",
            "Senior Management"
        };

        String[] stakeholderRoles = {
            "Project Management",
            "Technical Support",
            "End Users",
            "External Users",
            "Decision Makers"
        };

        String[] stakeholderDepartments = {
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
        for (int i = 0; i < stakeholderNames.length; i += 2) {
            String left = (i + 1) + ". " + stakeholderNames[i];

            String right = "";
            if (i + 1 < stakeholderNames.length) {
                right = (i + 2) + ". " + stakeholderNames[i + 1];
            }
            // The fixed column width aligns the two stakeholder choices neatly.
            System.out.printf(BLUE + "  %-28s %s" + RESET + "%n",
                    left, right);
        }

        System.out.println(BLUE + "  0. Done" + RESET);
        System.out.println();

        while (true) {

            int choice = number("Select stakeholder (0 = Done): ",
                    0, stakeholderNames.length);

            if (choice == 0) {
                System.out.println(GREY
                        + "\nStakeholders finished."
                        + "\nNext step: Review and submit your assessment."
                        + RESET);
                return;
            }

            // Menu choices begin at 1, but Java array positions begin at 0.
            // Subtracting 1 converts the user's choice into the matching array index.
            int index = choice - 1;
            boolean alreadyAdded = false;

            // A stakeholder is identified by name here so selecting the same menu
            // option again does not add an unnecessary duplicate entry.
            for (Stakeholder stakeholder : assessment.getStakeholders()) {
                if (stakeholder.getName().equals(stakeholderNames[index])) {
                    alreadyAdded = true;
                    break;
                }
            }

            if (alreadyAdded) {
                System.out.println(GREY
                        + "  Already added. Pick another option."
                        + RESET);
            } else {
                assessment.addStakeholder(new Stakeholder(
                        stakeholderNames[index],
                        stakeholderRoles[index],
                        stakeholderDepartments[index]
                ));

                System.out.println("  " + stakeholderNames[index] + " added.");
            }
        }
    }

    // Manager mode demonstrates the approval workflow without authentication.
    // Asking for a name allows each decision to show who entered it.
    private void enterManagerMode() {

        System.out.println(GREY
                + "\nDemo manager mode: names are not verified."
                + RESET);

        activeManager = new Manager(
                text("Manager name: "),
                "Manager"
        );

        System.out.println(
                "Reviewing as: " + activeManager.getName());
    }

    // Allows an active manager to approve, reject or request changes to one assessment.
    // The employee/manager flag and pending-assessment filter keep review actions
    // separate from normal assessment editing.
    private void reviewAssessment() {
        if (activeManager == null) {
            return;
        }

        ImpactAssessment assessment = chooseAssessment(true);

        if (assessment == null) {
            return;
        }

        showAssessment(assessment);

        // The menu numbers 1-3 match these array positions.
        // Subtracting 1 below converts the selected number into the same array index.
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

    String reason;

    if (decisions[choice - 1] == AssessmentStatus.APPROVED) {

        // Approval can include a note, but it does not require one.
        System.out.print("Reason (optional, Enter to skip): ");
        reason = scanner.nextLine().trim();

    } else {

        // Rejections and change requests need an explanation.
        // Otherwise the employee would not know what to address.
        reason = text("Reason for this decision: ");
    }

    if (activeManager.review(
            assessment,
            decisions[choice - 1],
            reason)) {

        System.out.println(
                "Decision saved: " + assessment.getStatus());

        System.out.println(
                "Reviewed by: " + activeManager.getName());

    } else {
        System.out.println("Could not save the manager decision.");
    }
    }

    // Lets the user select an assessment and sends it to the report generator.
    // This is separate from report formatting so menu and report duties remain clear.
    private void generateReport() {
        ImpactAssessment assessment = chooseAssessment(false);

        if (assessment != null) {
            ReportGenerator.generateReport(assessment);
        }
    }

    // Lets the user select an assessment and prints a summary of its details.
    // Selecting here keeps viewing logic separate from the menu structure.
    private void viewAssessments() {
        ImpactAssessment assessment = chooseAssessment(false);

        if (assessment != null) {
            showAssessment(assessment);
        }
    }

    // Builds a numbered list of assessments and waits for one valid choice.
    // The pendingOnly option is used by managers so they are not shown drafts or
    // previously reviewed assessments, only work waiting for a decision.
    private ImpactAssessment chooseAssessment(boolean pendingOnly) {
        List<ImpactAssessment> choices = new ArrayList<>();

        // Managers only need assessments waiting for approval, while employees
        // can choose from the complete list when continuing or viewing work.
        for (ImpactAssessment assessment : assessments) {
            if (!pendingOnly
                    || assessment.getStatus() == AssessmentStatus.PENDING_APPROVAL) {
                choices.add(assessment);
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

    // Prints the project details, risks and stakeholders for one assessment.
    // A copy is sorted for display so the original stored order is not changed.
    private void showAssessment(ImpactAssessment assessment) {
        ProjectChange projectChange = assessment.getProjectChange();

        System.out.println(BLUE
                + "\n=== ASSESSMENT SUMMARY ===" + RESET);

        System.out.println("Project: " + projectChange.getProjectName());
        System.out.println("Status: " + assessment.getStatus());
        System.out.println("Change: " + projectChange.getDescription());
        System.out.println("Reason: " + projectChange.getReason());
        System.out.println("Date: " + projectChange.getImplementationDate());

        // Sorting a copy puts the highest score first for display without changing
        // the assessment's original risk list or the order in which risks were entered.
        List<Risk> sortedRisks = new ArrayList<>(assessment.getRisks());

        sortedRisks.sort((firstRisk, secondRisk) -> Integer.compare(
                secondRisk.calculateRiskScore(), firstRisk.calculateRiskScore()));

        System.out.println(BLUE + "\nRISKS" + RESET);

        if (sortedRisks.isEmpty()) {
            System.out.println(GREY + "  No risks added." + RESET);
        }

        for (int i = 0; i < sortedRisks.size(); i++) {
            Risk risk = sortedRisks.get(i);

            System.out.println("  " + (i + 1) + ". "
                    + risk.getDescription());

            System.out.println("     "
                    + risk.getRiskPercentage() + "% of maximum | "
                    + risk.getRiskLevel());

            System.out.println(GREY + "     Mitigation: "
                    + risk.getMitigation() + RESET);
        }

        System.out.println(BLUE + "\nSTAKEHOLDERS" + RESET);

        if (assessment.getStakeholders().isEmpty()) {
            System.out.println(GREY
                    + "  No stakeholders selected." + RESET);
        }

        for (Stakeholder stakeholder : assessment.getStakeholders()) {
            System.out.println("  - " + participantLabel(stakeholder)
                    + " - " + stakeholder.getDepartment());
        }

        // Previous reviews stay visible after resubmission.
        // Employees can see what was requested and how the decision changed.
        System.out.println(BLUE + "\nMANAGER REVIEW HISTORY" + RESET);

        if (assessment.getReviewHistory().isEmpty()) {
            System.out.println(GREY
                    + "  No decisions recorded yet." + RESET);
        }

        for (ReviewRecord review : assessment.getReviewHistory()) {

            System.out.println(
                    "  Reviewer: " + participantLabel(review.getReviewer()));

            System.out.println(
                    "  Decision: " + review.getDecision());

            System.out.println(
                    "  Date: "
                    + review.getReviewedAt().format(REVIEW_DATE_FORMAT));

            if (!review.getReason().isEmpty()) {
                System.out.println("  Reason: " + review.getReason());
            }

            System.out.println();
        }

        System.out.println();
    }

    // Managers and stakeholders use the same parent reference here.
    // Java chooses the correct child class's participant type at runtime.
    // This is polymorphism being used by the actual application.
    private String participantLabel(AssessmentParticipant participant) {
        return participant.getName()
                + " (" + participant.getParticipantType() + ")";
    }

    // Keeps asking until the user enters a non-empty line of text.
    // The prompt is reused for several fields because the same basic check
    // should apply to each text answer.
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

    // Keeps asking until the user enters a whole number within the given range.
    // Reusing this method gives every numbered menu one consistent validation rule,
    // so invalid text and out-of-range choices are handled in the same way.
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
