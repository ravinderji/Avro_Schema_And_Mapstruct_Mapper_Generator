package poc.ecomm.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

public class PaymentInfo {
    private String id;
    private String paymentMethodId;
    private PaymentMethodType paymentMethodType;
    private String transactionId;
    private BigDecimal amount;
    private String currency;
    private PaymentStatus status;
    private LocalDateTime paymentDate;
    private String gatewayResponseCode;
    private String gatewayResponseMessage;
    private String gatewayTransactionId;
    private List<PaymentTransaction> transactions;
    private Map<String, String> metadata;
    private String failureReason;

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getPaymentMethodId() { return paymentMethodId; }
    public void setPaymentMethodId(String paymentMethodId) { this.paymentMethodId = paymentMethodId; }

    public PaymentMethodType getPaymentMethodType() { return paymentMethodType; }
    public void setPaymentMethodType(PaymentMethodType paymentMethodType) { this.paymentMethodType = paymentMethodType; }

    public String getTransactionId() { return transactionId; }
    public void setTransactionId(String transactionId) { this.transactionId = transactionId; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }

    public PaymentStatus getStatus() { return status; }
    public void setStatus(PaymentStatus status) { this.status = status; }

    public LocalDateTime getPaymentDate() { return paymentDate; }
    public void setPaymentDate(LocalDateTime paymentDate) { this.paymentDate = paymentDate; }

    public String getGatewayResponseCode() { return gatewayResponseCode; }
    public void setGatewayResponseCode(String gatewayResponseCode) { this.gatewayResponseCode = gatewayResponseCode; }

    public String getGatewayResponseMessage() { return gatewayResponseMessage; }
    public void setGatewayResponseMessage(String gatewayResponseMessage) { this.gatewayResponseMessage = gatewayResponseMessage; }

    public String getGatewayTransactionId() { return gatewayTransactionId; }
    public void setGatewayTransactionId(String gatewayTransactionId) { this.gatewayTransactionId = gatewayTransactionId; }

    public List<PaymentTransaction> getTransactions() { return transactions; }
    public void setTransactions(List<PaymentTransaction> transactions) { this.transactions = transactions; }

    public Map<String, String> getMetadata() { return metadata; }
    public void setMetadata(Map<String, String> metadata) { this.metadata = metadata; }

    public String getFailureReason() { return failureReason; }
    public void setFailureReason(String failureReason) { this.failureReason = failureReason; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PaymentInfo that = (PaymentInfo) o;
        return Objects.equals(id, that.id) &&
               Objects.equals(paymentMethodId, that.paymentMethodId) &&
               paymentMethodType == that.paymentMethodType &&
               Objects.equals(transactionId, that.transactionId) &&
               Objects.equals(amount, that.amount) &&
               Objects.equals(currency, that.currency) &&
               status == that.status &&
               Objects.equals(paymentDate, that.paymentDate) &&
               Objects.equals(gatewayTransactionId, that.gatewayTransactionId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, paymentMethodId, paymentMethodType, transactionId,
                          amount, currency, status, paymentDate, gatewayTransactionId);
    }

    @Override
    public String toString() {
        return "PaymentInfo{" +
               "id='" + id + '\'' +
               ", paymentMethodType=" + paymentMethodType +
               ", transactionId='" + transactionId + '\'' +
               ", amount=" + amount +
               ", currency='" + currency + '\'' +
               ", status=" + status +
               ", paymentDate=" + paymentDate +
               '}';
    }

    public static class PaymentTransaction {
        private String id;
        private String referenceId;
        private BigDecimal amount;
        private TransactionType type;
        private TransactionStatus status;
        private LocalDateTime processedAt;
        private String processorResponseCode;
        private String processorResponseMessage;

        // Getters and Setters
        public String getId() { return id; }
        public void setId(String id) { this.id = id; }

        public String getReferenceId() { return referenceId; }
        public void setReferenceId(String referenceId) { this.referenceId = referenceId; }

        public BigDecimal getAmount() { return amount; }
        public void setAmount(BigDecimal amount) { this.amount = amount; }

        public TransactionType getType() { return type; }
        public void setType(TransactionType type) { this.type = type; }

        public TransactionStatus getStatus() { return status; }
        public void setStatus(TransactionStatus status) { this.status = status; }

        public LocalDateTime getProcessedAt() { return processedAt; }
        public void setProcessedAt(LocalDateTime processedAt) { this.processedAt = processedAt; }

        public String getProcessorResponseCode() { return processorResponseCode; }
        public void setProcessorResponseCode(String processorResponseCode) { this.processorResponseCode = processorResponseCode; }

        public String getProcessorResponseMessage() { return processorResponseMessage; }
        public void setProcessorResponseMessage(String processorResponseMessage) { this.processorResponseMessage = processorResponseMessage; }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            PaymentTransaction that = (PaymentTransaction) o;
            return Objects.equals(id, that.id) &&
                   Objects.equals(referenceId, that.referenceId) &&
                   Objects.equals(amount, that.amount) &&
                   type == that.type &&
                   status == that.status &&
                   Objects.equals(processedAt, that.processedAt);
        }

        @Override
        public int hashCode() {
            return Objects.hash(id, referenceId, amount, type, status, processedAt);
        }
    }

    public enum TransactionType {
        AUTHORIZATION,
        CAPTURE,
        REFUND,
        VOID,
        AUTHENTICATION,
        SETTLEMENT
    }

    public enum TransactionStatus {
        PENDING,
        PROCESSING,
        COMPLETED,
        FAILED,
        DECLINED,
        VOIDED,
        REFUNDED
    }
}
