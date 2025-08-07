package com.example.demo.domain.enums;

/**
 * Enumeration representing the various states a ticket can be in.
 * Follows a typical helpdesk workflow from creation to resolution.
 */
public enum TicketStatus {
    OPEN("Open", "Ticket has been created and is awaiting assignment"),
    IN_PROGRESS("In Progress", "Ticket is currently being worked on"),
    PENDING_CUSTOMER("Pending Customer", "Waiting for customer response"),
    PENDING_VENDOR("Pending Vendor", "Waiting for vendor/third-party response"),
    RESOLVED("Resolved", "Issue has been resolved, awaiting customer confirmation"),
    CLOSED("Closed", "Ticket has been completed and closed"),
    CANCELLED("Cancelled", "Ticket has been cancelled");

    private final String displayName;
    private final String description;

    TicketStatus(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }

    /**
     * Check if the status allows for modifications
     */
    public boolean isModifiable() {
        return this != CLOSED && this != CANCELLED;
    }

    /**
     * Check if the status is a pending state
     */
    public boolean isPending() {
        return this == PENDING_CUSTOMER || this == PENDING_VENDOR;
    }

    /**
     * Check if the status is final (no further changes expected)
     */
    public boolean isFinal() {
        return this == CLOSED || this == CANCELLED;
    }
}
