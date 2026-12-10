
# Impact Assessment Management System

## About the program

I made this Java console program to help people assess planned IT changes, such as installing a server, upgrading software or changing a network. An impact assessment checks what could go wrong, who might be affected and how the risks could be reduced.

The program is designed for beginners. It explains what an assessment is when it starts and gives short instructions during each step.

## Features

- Create and work on more than one assessment during the same session.
- Follow simple steps for project details, risks, stakeholders and review.
- Calculate risk scores, percentages and Low, Medium or High levels.
- Display the highest-scoring risks first.
- Check missing details and invalid inputs.
- Submit an assessment for manager approval. The manager can approve, reject or request changes.
- Prevent editing when an assessment is pending approval or approved.
- Generate text reports without overwriting previous reports.

## Running the program

You need a Java JDK, preferably JDK 21, and a Java IDE such as VS Code or Eclipse.

1. Open the project folder in your IDE.
2. Open `src/app/ImpactAssessmentApp.java`.
3. Run the `main` method.
4. Read the welcome message and choose a numbered option.

You can also run it from a terminal opened in the project folder (Linux, macOS or Codespaces):

```bash
mkdir -p bin
javac -d bin $(find src -name "*.java")
java -cp bin app.ImpactAssessmentApp
```

## Using the program

### Employee

1. Choose **Create assessment**. The program starts in Employee mode.
2. Enter an IT project name, such as **New Server Installation**, and explain what is changing, why it is needed and the planned date (`dd/MM/yyyy`).
3. Add at least one risk. Enter what could go wrong, its probability (1–5), impact (1–5) and how it could be reduced.
4. Select at least one of the five stakeholder types. You can choose more than one.
5. Review the assessment and choose **Submit to manager**, or save it and continue later while the program is still open.

After submission, the program offers to switch to Manager mode to try the approval process.

![Employee main menu](screenshots/employee-menu.png)

![Guided assessment creation](screenshots/guided-assessment.png)

### Manager

1. Switch to **Manager** mode.
2. Select **Review pending assessments** and choose an assessment.
3. Read the summary and select **Approve**, **Reject** or **Request changes**.

An employee can update and resubmit an assessment marked **Changes Required**. Approved assessments cannot be edited.

## Risk scores

**Risk score = Probability × Impact**

Both ratings are between 1 and 5. For example, probability **3** and impact **4** give **12/25**, which is **48% of the maximum score** and is classed as **High**.

| Score | Level |
| --- | --- |
| 1–4 | Low |
| 5–9 | Medium |
| 10–25 | High |

The percentage is a share of the maximum score, **not** the chance of the risk happening.

## Reports and saving

Choose **Generate report** and select an assessment. The report is saved as a `.txt` file in the `reports` folder, relative to where Java is running. It includes the project information, status, risks, mitigations and stakeholders. Repeated reports get different filenames.

Assessments are kept in memory, so they disappear when the program closes. Generated text reports stay saved.

![Example generated report](screenshots/generate-report.png)

## Code structure

The project has nine Java source files:

| File | Purpose |
| --- | --- |
| `app/ImpactAssessmentApp.java` | Starts the program. |
| `app/AssessmentConsole.java` | Menus, questions and the guided steps. |
| `model/ImpactAssessment.java` | Assessment data and approval rules. |
| `model/ProjectChange.java` | Project information and date checks. |
| `model/Risk.java` | Risk information and calculations. |
| `model/Stakeholder.java` | Stakeholder details. |
| `model/AssessmentParticipant.java` | Parent class used by Stakeholder. |
| `model/AssessmentStatus.java` | The possible assessment statuses. |
| `report/ReportGenerator.java` | Creates and saves text reports. |

I kept the main class small and separated the console from the data and report code, so each part has a clear job.

## Testing

This has **24 automated JUnit tests**, which have all passed. The separate testing workbook also includes **12 manual cases** for the menus and full workflow. The final manual results have been checked against the latest version.

Testing also helped find an earlier issue where approved assessments could still be edited. I fixed the edit checks and retested them. The workbook includes the defect record and evidence.

To run JUnit tests from the project folder (Linux, macOS or Codespaces):

```bash
mkdir -p bin
javac -cp lib/junit-platform-console-standalone-1.14.4.jar -d bin $(find src test -name "*.java")
java -jar lib/junit-platform-console-standalone-1.14.4.jar execute --class-path bin --scan-class-path
```

## Limitations

This is a university demonstration program. Employee and Manager are simulated roles, not password-protected accounts. Assessments are not kept between runs, and risk ratings depend on the user's own inputs.
