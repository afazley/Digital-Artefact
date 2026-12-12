package app;

public class ImpactAssessmentApp {

    // Starts the application by creating and running the console.
    // Keeping startup separate from menu logic gives the program a simple entry
    // point and leaves the user interaction in AssessmentConsole.
    public static void main(String[] args) {
        AssessmentConsole console = new AssessmentConsole();
        console.run();
    }
}
