package com.erasm.enums;

// Approval workflow: Draft -> Submitted -> Resource Manager Review -> Approved -> Allocated -> Completed
public enum RequestStatus {
    DRAFT, SUBMITTED, UNDER_REVIEW, APPROVED, REJECTED, ALLOCATED, COMPLETED
}
