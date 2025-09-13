package poc.ecomm.dto;

import java.time.YearMonth;
import java.util.Objects;

public abstract class PaymentMethod {
    private String id;
    private String nameOnCard;
    private boolean isDefault;
    private PaymentMethodType type;

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getNameOnCard() { return nameOnCard; }
    public void setNameOnCard(String nameOnCard) { this.nameOnCard = nameOnCard; }

    public boolean isDefault() { return isDefault; }
    public void setDefault(boolean aDefault) { isDefault = aDefault; }

    public PaymentMethodType getType() { return type; }
    public void setType(PaymentMethodType type) { this.type = type; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PaymentMethod that = (PaymentMethod) o;
        return isDefault == that.isDefault &&
               Objects.equals(id, that.id) &&
               Objects.equals(nameOnCard, that.nameOnCard) &&
               type == that.type;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, nameOnCard, isDefault, type);
    }

    public static class CreditCard extends PaymentMethod {
        private String cardNumber;
        private YearMonth expiryDate;
        private String cvv;
        private String cardBrand;

        // Getters and Setters
        public String getCardNumber() { return cardNumber; }
        public void setCardNumber(String cardNumber) { this.cardNumber = cardNumber; }

        public YearMonth getExpiryDate() { return expiryDate; }
        public void setExpiryDate(YearMonth expiryDate) { this.expiryDate = expiryDate; }

        public String getCvv() { return cvv; }
        public void setCvv(String cvv) { this.cvv = cvv; }

        public String getCardBrand() { return cardBrand; }
        public void setCardBrand(String cardBrand) { this.cardBrand = cardBrand; }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            if (!super.equals(o)) return false;
            CreditCard that = (CreditCard) o;
            return Objects.equals(cardNumber, that.cardNumber) &&
                   Objects.equals(expiryDate, that.expiryDate) &&
                   Objects.equals(cvv, that.cvv) &&
                   Objects.equals(cardBrand, that.cardBrand);
        }

        @Override
        public int hashCode() {
            return Objects.hash(super.hashCode(), cardNumber, expiryDate, cvv, cardBrand);
        }
    }

    public static class BankAccount extends PaymentMethod {
        private String accountNumber;
        private String routingNumber;
        private String accountType; // CHECKING, SAVINGS
        private String bankName;

        // Getters and Setters
        public String getAccountNumber() { return accountNumber; }
        public void setAccountNumber(String accountNumber) { this.accountNumber = accountNumber; }

        public String getRoutingNumber() { return routingNumber; }
        public void setRoutingNumber(String routingNumber) { this.routingNumber = routingNumber; }

        public String getAccountType() { return accountType; }
        public void setAccountType(String accountType) { this.accountType = accountType; }

        public String getBankName() { return bankName; }
        public void setBankName(String bankName) { this.bankName = bankName; }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            if (!super.equals(o)) return false;
            BankAccount that = (BankAccount) o;
            return Objects.equals(accountNumber, that.accountNumber) &&
                   Objects.equals(routingNumber, that.routingNumber) &&
                   Objects.equals(accountType, that.accountType) &&
                   Objects.equals(bankName, that.bankName);
        }

        @Override
        public int hashCode() {
            return Objects.hash(super.hashCode(), accountNumber, routingNumber, accountType, bankName);
        }
    }

    public static class DigitalWallet extends PaymentMethod {
        private String walletId;
        private String walletProvider; // PAYPAL, APPLE_PAY, GOOGLE_PAY
        private String email;

        // Getters and Setters
        public String getWalletId() { return walletId; }
        public void setWalletId(String walletId) { this.walletId = walletId; }

        public String getWalletProvider() { return walletProvider; }
        public void setWalletProvider(String walletProvider) { this.walletProvider = walletProvider; }

        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            if (!super.equals(o)) return false;
            DigitalWallet that = (DigitalWallet) o;
            return Objects.equals(walletId, that.walletId) &&
                   Objects.equals(walletProvider, that.walletProvider) &&
                   Objects.equals(email, that.email);
        }

        @Override
        public int hashCode() {
            return Objects.hash(super.hashCode(), walletId, walletProvider, email);
        }
    }
}
