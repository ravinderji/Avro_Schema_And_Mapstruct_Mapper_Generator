package poc.ecomm.dto;

public enum PaymentStatus {
    PENDING,
    AUTHORIZED,
    CAPTURED,
    PARTIALLY_REFUNDED,
    REFUNDED,
    VOIDED,
    FAILED,
    DECLINED,
    EXPIRED,
    PROCESSING,
    REQUIRES_ACTION,
    REQUIRES_CAPTURE,
    CANCELED,
    REVERSED,
    DISPUTED
}
