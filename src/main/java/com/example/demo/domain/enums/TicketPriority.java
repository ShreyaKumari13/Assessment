package com.example.demo.domain.enums;

/**
 * Enumeration representing ticket priority levels.
 * Used for SLA management and escalation workflows.
 */
public enum TicketPriority {
    LOW(1, "Low", "Non-urgent issues that can be addressed in normal business hours"),
    MEDIUM(2, "Medium", "Standard priority issues requiring timely attention"),
    HIGH(3, "High", "Important issues that need prompt resolution"),
    URGENT(4, "Urgent", "Critical issues requiring immediate attention"),
    CRITICAL(5, "Critical", "System-down or business-critical issues");

    private final int level;
    private final String displayName;
    private final String description;

    TicketPriority(int level, String displayName, String description) {
        this.level = level;
        this.displayName = displayName;
        this.description = description;
    }

    public int getLevel() {
        return level;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }

    /**
     * Check if this priority is higher than another
     */
    public boolean isHigherThan(TicketPriority other) {
        return this.level > other.level;
    }

    /**
     * Check if this priority requires immediate attention
     */
    public boolean requiresImmediateAttention() {
        return this == URGENT || this == CRITICAL;
    }
}
