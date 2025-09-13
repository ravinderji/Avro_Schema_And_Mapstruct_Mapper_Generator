package poc.ecomm.dto;

import java.time.LocalDate;
import java.util.*;

public class User {
    private String id;
    private String username;
    private String email;
    private String firstName;
    private String lastName;
    private LocalDate dateOfBirth;
    private boolean active;
    private AccountStatus status;
    private Map<String, String> preferences;
    private List<Address> addresses;
    private Set<String> roles;
    private User manager;
    private List<User> directReports;
    private Map<String, PaymentMethod> paymentMethods;
    private List<Order> orders;

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public LocalDate getDateOfBirth() { return dateOfBirth; }
    public void setDateOfBirth(LocalDate dateOfBirth) { this.dateOfBirth = dateOfBirth; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public AccountStatus getStatus() { return status; }
    public void setStatus(AccountStatus status) { this.status = status; }

    public Map<String, String> getPreferences() { return preferences; }
    public void setPreferences(Map<String, String> preferences) { this.preferences = preferences; }

    public List<Address> getAddresses() { return addresses; }
    public void setAddresses(List<Address> addresses) { this.addresses = addresses; }

    public Set<String> getRoles() { return roles; }
    public void setRoles(Set<String> roles) { this.roles = roles; }

    public User getManager() { return manager; }
    public void setManager(User manager) { this.manager = manager; }

    public List<User> getDirectReports() { return directReports; }
    public void setDirectReports(List<User> directReports) { this.directReports = directReports; }

    public Map<String, PaymentMethod> getPaymentMethods() { return paymentMethods; }
    public void setPaymentMethods(Map<String, PaymentMethod> paymentMethods) { this.paymentMethods = paymentMethods; }

    public List<Order> getOrders() { return orders; }
    public void setOrders(List<Order> orders) { this.orders = orders; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        User user = (User) o;
        return active == user.active &&
               Objects.equals(id, user.id) &&
               Objects.equals(username, user.username) &&
               Objects.equals(email, user.email) &&
               Objects.equals(firstName, user.firstName) &&
               Objects.equals(lastName, user.lastName) &&
               Objects.equals(dateOfBirth, user.dateOfBirth) &&
               status == user.status;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, username, email, firstName, lastName, dateOfBirth, active, status);
    }

    @Override
    public String toString() {
        return "User{" +
               "id='" + id + '\'' +
               ", username='" + username + '\'' +
               ", email='" + email + '\'' +
               ", firstName='" + firstName + '\'' +
               ", lastName='" + lastName + '\'' +
               ", dateOfBirth=" + dateOfBirth +
               ", active=" + active +
               ", status=" + status +
               '}';
    }
}
