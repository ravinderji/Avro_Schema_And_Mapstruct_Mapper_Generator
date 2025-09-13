package poc.ecomm.dto;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Objects;

public class OrderStatusHistory {
    private String id;
    private OrderStatus previousStatus;
    private OrderStatus newStatus;
    private LocalDateTime changedAt;
    private String changedBy;
    private String reason;
    private String notes;
    private Map<String, String> metadata;

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public OrderStatus getPreviousStatus() { return previousStatus; }
    public void setPreviousStatus(OrderStatus previousStatus) { this.previousStatus = previousStatus; }

    public OrderStatus getNewStatus() { return newStatus; }
    public void setNewStatus(OrderStatus newStatus) { this.newStatus = newStatus; }

    public LocalDateTime getChangedAt() { return changedAt; }
    public void setChangedAt(LocalDateTime changedAt) { this.changedAt = changedAt; }

    public String getChangedBy() { return changedBy; }
    public void setChangedBy(String changedBy) { this.changedBy = changedBy; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public Map<String, String> getMetadata() { return metadata; }
    public void setMetadata(Map<String, String> metadata) { this.metadata = metadata; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        OrderStatusHistory that = (OrderStatusHistory) o;
        return Objects.equals(id, that.id) &&
               previousStatus == that.previousStatus &&
               newStatus == that.newStatus &&
               Objects.equals(changedAt, that.changedAt) &&
               Objects.equals(changedBy, that.changedBy) &&
               Objects.equals(reason, that.reason);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, previousStatus, newStatus, changedAt, changedBy, reason);
    }

    @Override
    public String toString() {
        return "OrderStatusHistory{" +
               "id='" + id + '\'' +
               ", previousStatus=" + previousStatus +
               ", newStatus=" + newStatus +
               ", changedAt=" + changedAt +
               ", changedBy='" + changedBy + '\'' +
               ", reason='" + reason + '\'' +
               '}';
    }
}
