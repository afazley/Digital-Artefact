package model;

import java.time.LocalDateTime;

public class ReviewRecord {

    private final Manager reviewer;
    private final AssessmentStatus decision;
    private final String reason;
    private final LocalDateTime reviewedAt;

    // Each review gets its own object so previous decisions are not overwritten.
    // Final fields prevent the details of a completed review being changed.
    public ReviewRecord(Manager reviewer, AssessmentStatus decision,
            String reason) {

        this.reviewer = reviewer;
        this.decision = decision;
        this.reason = reason == null ? "" : reason.trim();
        this.reviewedAt = LocalDateTime.now();
    }

    public Manager getReviewer() {
        return reviewer;
    }

    public AssessmentStatus getDecision() {
        return decision;
    }

    public String getReason() {
        return reason;
    }

    public LocalDateTime getReviewedAt() {
        return reviewedAt;
    }
}