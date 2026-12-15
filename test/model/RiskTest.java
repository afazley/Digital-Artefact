
package model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

public class RiskTest {

    @Test
    void minimumRiskScore() {
        // Checks the lowest possible score and its low-risk classification.
        Risk risk = new Risk("Minor delay", 1, 1, "Monitor");

        assertEquals(1, risk.calculateRiskScore());
        assertEquals("Low", risk.getRiskLevel());
    }

    @Test
    void lowRiskUpperBoundary() {
        // Checks that a score of four remains in the low-risk range.
        Risk risk = new Risk("Minor issue", 2, 2, "Monitor");

        assertEquals(4, risk.calculateRiskScore());
        assertEquals("Low", risk.getRiskLevel());
    }

    @Test
    void mediumRiskLowerBoundary() {
        // Checks that a score of five starts the medium-risk range.
        Risk risk = new Risk("Training delay", 1, 5, "Training");

        assertEquals(5, risk.calculateRiskScore());
        assertEquals("Medium", risk.getRiskLevel());
    }

    @Test
    void mediumRiskUpperBoundary() {
        // Checks that a score of nine remains in the medium-risk range.
        Risk risk = new Risk("Staff disruption", 3, 3, "Communication");

        assertEquals(9, risk.calculateRiskScore());
        assertEquals("Medium", risk.getRiskLevel());
    }

    @Test
    void highRiskLowerBoundary() {
        // Checks that a score of ten starts the high-risk range.
        Risk risk = new Risk("Security breach", 2, 5, "Audit");

        assertEquals(10, risk.calculateRiskScore());
        assertEquals("High", risk.getRiskLevel());
    }

    @Test
    void maximumRiskScore() {
        // Checks the highest possible score and its high-risk classification.
        Risk risk = new Risk("System outage", 5, 5, "Rollback");

        assertEquals(25, risk.calculateRiskScore());
        assertEquals("High", risk.getRiskLevel());
    }

    @Test 
    void riskPercentageCalculatedCorrectly() {
        // Checks that a score of twelve is converted to the expected percentage of the maximum.
        Risk risk = new Risk("System downtime", 3, 4, "Rollback plan");

        assertEquals(48, risk.getRiskPercentage());
    }
}
