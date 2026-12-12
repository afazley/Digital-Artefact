package model;

// Defines the small set of workflow states an assessment can have.
// An enum is used instead of ordinary strings so spelling mistakes and unknown
// states are prevented at compile time and valid transitions are easier to check.
public enum AssessmentStatus {
    DRAFT,
    IN_PROGRESS,
    PENDING_APPROVAL,
    APPROVED,
    REJECTED,
    CHANGES_REQUIRED
}
