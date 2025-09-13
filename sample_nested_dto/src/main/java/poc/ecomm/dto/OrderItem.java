package poc.ecomm.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class OrderItem {
    private String id;
    private String productId;
    private String sku;
    private String name;
    private String description;
    private int quantity;
    private BigDecimal unitPrice;
    private BigDecimal discountAmount;
    private BigDecimal taxAmount;
    private BigDecimal totalPrice;
    private String currency;
    private Map<String, String> attributes;
    private List<String> giftWrappingOptions;
    private String notes;

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getProductId() { return productId; }
    public void setProductId(String productId) { this.productId = productId; }

    public String getSku() { return sku; }
    public void setSku(String sku) { this.sku = sku; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public BigDecimal getUnitPrice() { return unitPrice; }
    public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; }

    public BigDecimal getDiscountAmount() { return discountAmount; }
    public void setDiscountAmount(BigDecimal discountAmount) { this.discountAmount = discountAmount; }

    public BigDecimal getTaxAmount() { return taxAmount; }
    public void setTaxAmount(BigDecimal taxAmount) { this.taxAmount = taxAmount; }

    public BigDecimal getTotalPrice() { return totalPrice; }
    public void setTotalPrice(BigDecimal totalPrice) { this.totalPrice = totalPrice; }

    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }

    public Map<String, String> getAttributes() { return attributes; }
    public void setAttributes(Map<String, String> attributes) { this.attributes = attributes; }

    public List<String> getGiftWrappingOptions() { return giftWrappingOptions; }
    public void setGiftWrappingOptions(List<String> giftWrappingOptions) { this.giftWrappingOptions = giftWrappingOptions; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        OrderItem orderItem = (OrderItem) o;
        return quantity == orderItem.quantity &&
               Objects.equals(id, orderItem.id) &&
               Objects.equals(productId, orderItem.productId) &&
               Objects.equals(sku, orderItem.sku) &&
               Objects.equals(name, orderItem.name) &&
               Objects.equals(description, orderItem.description) &&
               Objects.equals(unitPrice, orderItem.unitPrice) &&
               Objects.equals(discountAmount, orderItem.discountAmount) &&
               Objects.equals(taxAmount, orderItem.taxAmount) &&
               Objects.equals(totalPrice, orderItem.totalPrice) &&
               Objects.equals(currency, orderItem.currency);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, productId, sku, name, description, quantity, unitPrice,
                          discountAmount, taxAmount, totalPrice, currency);
    }

    @Override
    public String toString() {
        return "OrderItem{" +
               "id='" + id + '\'' +
               ", productId='" + productId + '\'' +
               ", sku='" + sku + '\'' +
               ", name='" + name + '\'' +
               ", quantity=" + quantity +
               ", unitPrice=" + unitPrice +
               ", totalPrice=" + totalPrice +
               ", currency='" + currency + '\'' +
               '}';
    }
}
