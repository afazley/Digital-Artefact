package model;

public class Risk {

    private String description;
    private int probability;
    private int impact;
    private String mitigation;

    // Stores the risk description, ratings and suggested mitigation.
    public Risk(String description, int probability,
            int impact, String mitigation) {

        this.description = description;
        this.probability = probability;
        this.impact = impact;
        this.mitigation = mitigation;
    }

    // Calculates the risk score by multiplying probability by impact.
    // The score ranges from 1 to 25 and is the basis for sorting and levels.
    public int calculateRiskScore() {
        return probability * impact;
    }

    // Returns the score as a percentage of the maximum 25-point risk score.
    // Rounding makes the displayed percentage a whole number.
    public int getRiskPercentage() {
        return (int) Math.round(calculateRiskScore() * 100.0 / 25);
    }

    // Converts the score into Low, Medium or High using the project's bands.
    // This is the level shown to the user after the risk is added.
    public String getRiskLevel() {
        int score = calculateRiskScore();

        // These bands match the three score ranges shown in the README.
        if (score <= 4) {
            return "Low";
        } else if (score <= 9) {
            return "Medium";
        } else {
            return "High";
        }
    }

    // Checks that the text details exist and both ratings are from 1 to 5.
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
