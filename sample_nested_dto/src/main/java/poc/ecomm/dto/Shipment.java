package poc.ecomm.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

public class Shipment {
    private String id;
    private String trackingNumber;
    private String carrier;
    private String service;
    private ShipmentStatus status;
    private LocalDateTime shippedDate;
    private LocalDateTime deliveredDate;
    private Address origin;
    private Address destination;
    private List<ShipmentItem> items;
    private List<ShipmentEvent> events;
    private Map<String, String> attributes;
    private BigDecimal weight;
    private String weightUnit;
    private List<String> trackingUrls;
    private String notes;

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTrackingNumber() { return trackingNumber; }
    public void setTrackingNumber(String trackingNumber) { this.trackingNumber = trackingNumber; }

    public String getCarrier() { return carrier; }
    public void setCarrier(String carrier) { this.carrier = carrier; }

    public String getService() { return service; }
    public void setService(String service) { this.service = service; }

    public ShipmentStatus getStatus() { return status; }
    public void setStatus(ShipmentStatus status) { this.status = status; }

    public LocalDateTime getShippedDate() { return shippedDate; }
    public void setShippedDate(LocalDateTime shippedDate) { this.shippedDate = shippedDate; }

    public LocalDateTime getDeliveredDate() { return deliveredDate; }
    public void setDeliveredDate(LocalDateTime deliveredDate) { this.deliveredDate = deliveredDate; }

    public Address getOrigin() { return origin; }
    public void setOrigin(Address origin) { this.origin = origin; }

    public Address getDestination() { return destination; }
    public void setDestination(Address destination) { this.destination = destination; }

    public List<ShipmentItem> getItems() { return items; }
    public void setItems(List<ShipmentItem> items) { this.items = items; }

    public List<ShipmentEvent> getEvents() { return events; }
    public void setEvents(List<ShipmentEvent> events) { this.events = events; }

    public Map<String, String> getAttributes() { return attributes; }
    public void setAttributes(Map<String, String> attributes) { this.attributes = attributes; }

    public BigDecimal getWeight() { return weight; }
    public void setWeight(BigDecimal weight) { this.weight = weight; }

    public String getWeightUnit() { return weightUnit; }
    public void setWeightUnit(String weightUnit) { this.weightUnit = weightUnit; }

    public List<String> getTrackingUrls() { return trackingUrls; }
    public void setTrackingUrls(List<String> trackingUrls) { this.trackingUrls = trackingUrls; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Shipment shipment = (Shipment) o;
        return Objects.equals(id, shipment.id) &&
               Objects.equals(trackingNumber, shipment.trackingNumber) &&
               Objects.equals(carrier, shipment.carrier) &&
               Objects.equals(service, shipment.service) &&
               status == shipment.status &&
               Objects.equals(shippedDate, shipment.shippedDate) &&
               Objects.equals(deliveredDate, shipment.deliveredDate);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, trackingNumber, carrier, service, status, shippedDate, deliveredDate);
    }

    @Override
    public String toString() {
        return "Shipment{" +
               "id='" + id + '\'' +
               ", trackingNumber='" + trackingNumber + '\'' +
               ", carrier='" + carrier + '\'' +
               ", service='" + service + '\'' +
               ", status=" + status +
               ", shippedDate=" + shippedDate +
               ", deliveredDate=" + deliveredDate +
               '}';
    }

    public static class ShipmentItem {
        private String id;
        private String orderItemId;
        private int quantity;
        private String sku;
        private String description;

        // Getters and Setters
        public String getId() { return id; }
        public void setId(String id) { this.id = id; }

        public String getOrderItemId() { return orderItemId; }
        public void setOrderItemId(String orderItemId) { this.orderItemId = orderItemId; }

        public int getQuantity() { return quantity; }
        public void setQuantity(int quantity) { this.quantity = quantity; }

        public String getSku() { return sku; }
        public void setSku(String sku) { this.sku = sku; }

        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            ShipmentItem that = (ShipmentItem) o;
            return quantity == that.quantity &&
                   Objects.equals(id, that.id) &&
                   Objects.equals(orderItemId, that.orderItemId) &&
                   Objects.equals(sku, that.sku);
        }

        @Override
        public int hashCode() {
            return Objects.hash(id, orderItemId, quantity, sku);
        }
    }

    public static class ShipmentEvent {
        private LocalDateTime date;
        private String status;
        private String location;
        private String description;
        private String eventCode;
        private String carrierStatus;

        // Getters and Setters
        public LocalDateTime getDate() { return date; }
        public void setDate(LocalDateTime date) { this.date = date; }

        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }

        public String getLocation() { return location; }
        public void setLocation(String location) { this.location = location; }

        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }

        public String getEventCode() { return eventCode; }
        public void setEventCode(String eventCode) { this.eventCode = eventCode; }

        public String getCarrierStatus() { return carrierStatus; }
        public void setCarrierStatus(String carrierStatus) { this.carrierStatus = carrierStatus; }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            ShipmentEvent that = (ShipmentEvent) o;
            return Objects.equals(date, that.date) &&
                   Objects.equals(status, that.status) &&
                   Objects.equals(location, that.location) &&
                   Objects.equals(description, that.description) &&
                   Objects.equals(eventCode, that.eventCode);
        }

        @Override
        public int hashCode() {
            return Objects.hash(date, status, location, description, eventCode);
        }
    }
}
