# Impact Assessment Management System

## What is this program?

I made this project in Java to help someone create and review an impact assessment for a proposed change. An impact assessment is basically a way of looking at what is changing, what could go wrong, who might be affected and what could be done to reduce the risks.

The program runs in the console. I changed the original menu after another student tried it and found it a bit confusing. It now guides the user through the assessment one step at a time, instead of expecting them to know which option to pick next.

## What can it do?

- Create and manage more than one impact assessment.
- Guide an employee through project details, risks, stakeholders and a final review.
- Calculate risk scores and show the highest risks first.
- Check for missing information and reject invalid inputs.
- Let an employee submit an assessment for approval.
- Let a manager approve, reject or request changes.
- Prevent changes to an assessment while it is waiting for approval or after it has been approved.
- Generate a text report with the project information, risks, stakeholders and assessment status.
- Keep previous reports by giving new report files different names.

## How to run it

You will need Java installed, preferably JDK 21, and a Java IDE such as Visual Studio Code with the Java extensions installed.

1. Open the project folder in VS Code.
2. Open `src/app/ImpactAssessmentApp.java`.
3. Click **Run** above the `main` method, or use the Java Run option.
4. The program will open in the terminal and ask you to choose **Employee** or **Manager**.
5. Enter the number shown next to an option and press Enter.

You can also run it from a Linux terminal, including GitHub Codespaces:

```bash
mkdir -p bin
javac -d bin $(find src -name "*.java")
java -cp bin app.ImpactAssessmentApp
```

## How to use it

### Employee

1. Choose **Employee** when the program starts.
2. Select **Create a new assessment**.
3. Enter the project name, explain the change, give the reason and enter the implementation date in `dd/MM/yyyy` format.
4. Add a risk. Describe what might go wrong, choose a probability from 1 to 5, choose an impact from 1 to 5, then explain how you would manage it.
5. Add any other risks and enter the stakeholders who could be affected.
6. Read through the assessment summary.
7. Submit it for manager approval, or return to the main menu and continue it later during the same session.

Use **Continue an existing assessment** if you want to go back to something you started. The menus have Back options, so you do not have to restart the whole process if you want to check an earlier stage.

### Manager

1. Choose **Manager**, or switch roles from the main menu.
2. Select **Review assessments awaiting approval**.
3. Choose an assessment from the list.
4. Read the project information, risks and stakeholders.
5. Choose to **Approve**, **Reject** or **Request changes**.

The role selection is only for demonstrating the workflow. There is no username or password login, so it is not a secure authentication system.

## How risk scores work

The person completing the assessment chooses two ratings:

- **Probability**, how likely the risk is, from 1 (very unlikely) to 5 (very likely).
- **Impact**, how serious the result could be, from 1 (minor) to 5 (severe).

The program calculates the score like this:

**Risk score = Probability × Impact**

For example, a risk with probability 4 and impact 5 has a score of **20**, so it is classed as **High**.

| Risk score | Level |
| --- | --- |
| 1 to 4 | Low |
| 5 to 9 | Medium |
| 10 to 25 | High |

Risks are displayed from the highest score to the lowest, so the most serious ones are easier to spot.

## Assessment statuses

An assessment starts as **Draft**. It can then move to **In Progress** and **Pending Approval**. A manager can change a pending assessment to **Approved**, **Rejected** or **Changes Required**.

If changes are required, the employee can resume the assessment, update it and submit it again. Approved assessments are locked to stop information being changed after approval.

## Where does the information go?

Assessments are held in an `ArrayList` while the program is running. This means you can work on more than one assessment and switch between them, but **they are not saved permanently when you close the program**.

If you generate a report, the program saves a `.txt` file in the `reports` folder. Each new report gets a separate filename, so earlier reports are not overwritten. Reports include the project details, risk scores, stakeholders and the assessment status.

## How the code is organised

| Folder | What it is used for |
| --- | --- |
| `src/app` | Starts the program, displays the menus, gets user input and guides the assessment steps. |
| `src/model` | Contains the assessment, project, risk, stakeholder, role and status classes. |
| `src/service` | Handles assessment operations, approval checks and risk sorting. |
| `src/report` | Creates the text reports. |
| `test` | Contains the JUnit tests. |
| `lib` | Contains the JUnit library used for testing. |

I split the code into packages because it was becoming difficult to read when the menu and all the logic were kept in one large class.

## Testing

I tested the program using **JUnit 5** and manual testing of the console menus.

- **49 automated JUnit tests** passed, covering risk calculations, assessment rules, validation, sorting and reports.
- **19 manual tests** passed, covering the original menu workflow and the newer guided navigation.
- One defect found during testing was that approved assessments could still be changed. I added tests for this, fixed the checks in the code and reran the tests to make sure the fix worked.

To run the tests in VS Code, open the **Testing** panel and choose **Run All Tests**.

The full test cases, results, screenshots and defect record are in the separate Excel test plan.

## Screenshots

![Employee main menu](screenshots/employee-menu.png)

![Guided assessment creation](screenshots/guided-assessment.png)

![Example generated report](screenshots/generate-report.png)

## Limitations

This is a console-based university project, not a live company system. Assessments do not reload after closing the program, and choosing Manager does not require a password. The risk scores are based on the ratings entered by the user, not an automatic prediction.
