package poc.ecomm.dto;

public enum ShipmentStatus {
    PENDING,
    LABEL_CREATED,
    IN_TRANSIT,
    OUT_FOR_DELIVERY,
    DELIVERED,
    RETURNED,
    FAILED_ATTEMPT,
    EXCEPTION,
    AVAILABLE_FOR_PICKUP,
    IN_CUSTOMS,
    ON_HOLD,
    CANCELLED
}
