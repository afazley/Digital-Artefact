package model;

public class Risk {

    private String description;
    private int probability;
    private int impact;
    private String mitigation;

    // Stores the risk description, probability, impact and mitigation together.
    // Keeping each risk as an object lets it calculate its own score and display
    // the same values consistently in summaries and reports.
    public Risk(String description, int probability,
            int impact, String mitigation) {

        this.description = description;
        this.probability = probability;
        this.impact = impact;
        this.mitigation = mitigation;
    }

    // Calculates risk by multiplying probability and impact.
    // This gives a low or high score to reflect both how likely and how serious
    // a risk could be, rather than considering either rating on its own.
    public int calculateRiskScore() {
        return probability * impact;
    }

    // Returns the score as a percentage of the maximum possible score of 25.
    // This is a percentage of maximum risk score, not the chance that the risk happens.
    // Rounding makes the displayed value a whole number.
    public int getRiskPercentage() {
        return (int) Math.round(calculateRiskScore() * 100.0 / 25);
    }

    // Converts the score into Low, Medium or High using simple score bands.
    // The groups give the user an easy description while preserving the exact
    // score behind the rating.
    public String getRiskLevel() {
        int score = calculateRiskScore();

        // 1-4 is Low, 5-9 is Medium and 10-25 is High.
        // The bands keep the report and console summary consistent.
        if (score <= 4) {
            return "Low";
        } else if (score <= 9) {
            return "Medium";
        } else {
            return "High";
        }
    }

    // Checks that the text details exist and both ratings are in the 1 to 5 range.
    // The fixed scale gives the user a small, understandable choice and keeps
    // the maximum possible score at 5 multiplied by 5.
    public boolean isComplete() {
        return description != null && !description.isBlank()
                && mitigation != null && !mitigation.isBlank()
                && probability >= 1 && probability <= 5
                && impact >= 1 && impact <= 5;
    }

    // Returns the description of what could go wrong.
    public String getDescription() {
        return description;
    }

    // Returns the suggested way to reduce the risk.
    public String getMitigation() {
        return mitigation;
    }

    // Returns the probability rating from 1 to 5.
    public int getProbability() {
        return probability;
    }

    // Returns the impact rating from 1 to 5.
    public int getImpact() {
        return impact;
    }

}
