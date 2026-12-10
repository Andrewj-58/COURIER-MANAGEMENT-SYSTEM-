package com.courier.model;

/** Lifecycle of a courier booking. */
public enum ShipmentStatus {
    BOOKED("Booked"),
    PICKED_UP("Picked up"),
    IN_TRANSIT("In transit"),
    OUT_FOR_DELIVERY("Out for delivery"),
    DELIVERED("Delivered"),
    CANCELLED("Cancelled");

    private final String label;

    ShipmentStatus(String label) { this.label = label; }

    public String getLabel() { return label; }

    /** Delivered and cancelled shipments can no longer be updated. */
    public boolean isTerminal() { return this == DELIVERED || this == CANCELLED; }

    /** @return matching status, or null when the text is not a valid status. */
    public static ShipmentStatus parse(String text) {
        if (text == null) return null;
        try { return valueOf(text.trim().toUpperCase()); }
        catch (IllegalArgumentException e) { return null; }
    }
}
