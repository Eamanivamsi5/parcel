package com.courier.backend.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "bookings")
public class Booking {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false, length = 20)
    private String bookingId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private User customer;

    @NotBlank(message = "Receiver name is required")
    @Size(max = 100, message = "Receiver name cannot exceed 100 characters")
    @Column(nullable = false, length = 100)
    private String receiverName;

    @NotBlank(message = "Receiver address is required")
    @Column(nullable = false, columnDefinition = "TEXT")
    private String receiverAddress;

    @NotBlank(message = "Receiver PIN is required")
    @Pattern(regexp = "\\d{6}", message = "PIN must be 6 digits")
    @Column(nullable = false, length = 6)
    private String receiverPin;

    @NotBlank(message = "Receiver mobile is required")
    @Pattern(regexp = "\\d{10}", message = "Mobile number must be 10 digits")
    @Column(nullable = false, length = 10)
    private String receiverMobile;

    @NotNull(message = "Parcel weight is required")
    @Min(value = 1, message = "Parcel weight must be at least 1 gram")
    @Column(nullable = false)
    private Integer parcelWeightInGram;

    @NotBlank(message = "Parcel contents description is required")
    @Column(nullable = false, columnDefinition = "TEXT")
    private String parcelContentsDescription;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DeliveryType parcelDeliveryType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PackingPreference parcelPackingPreference;

    @Column
    private LocalDateTime parcelPickupTime;

    @Column
    private LocalDateTime parcelDropoffTime;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal parcelServiceCost;

    @Column(nullable = false)
    private LocalDateTime parcelPaymentTime = LocalDateTime.now();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BookingStatus status = BookingStatus.NEW;

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(nullable = false)
    private LocalDateTime updatedAt = LocalDateTime.now();

    @OneToOne(mappedBy = "booking", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Payment payment;

    @OneToMany(mappedBy = "booking", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Feedback> feedbacks;

    public enum DeliveryType {
        STANDARD, EXPRESS, SAME_DAY
    }

    public enum PackingPreference {
        BASIC, PREMIUM
    }

    public enum BookingStatus {
        NEW, SCHEDULED, PICKED_UP, ASSIGNED, BOOKED, IN_TRANSIT, DELIVERED, CANCELLED
    }

    // Constructors
    public Booking() {}

    public Booking(User customer, String receiverName, String receiverAddress, String receiverPin,
                   String receiverMobile, Integer parcelWeightInGram, String parcelContentsDescription,
                   DeliveryType parcelDeliveryType, PackingPreference parcelPackingPreference,
                   LocalDateTime parcelPickupTime, LocalDateTime parcelDropoffTime, BigDecimal parcelServiceCost) {
        this.customer = customer;
        this.receiverName = receiverName;
        this.receiverAddress = receiverAddress;
        this.receiverPin = receiverPin;
        this.receiverMobile = receiverMobile;
        this.parcelWeightInGram = parcelWeightInGram;
        this.parcelContentsDescription = parcelContentsDescription;
        this.parcelDeliveryType = parcelDeliveryType;
        this.parcelPackingPreference = parcelPackingPreference;
        this.parcelPickupTime = parcelPickupTime;
        this.parcelDropoffTime = parcelDropoffTime;
        this.parcelServiceCost = parcelServiceCost;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getBookingId() { return bookingId; }
    public void setBookingId(String bookingId) { this.bookingId = bookingId; }

    public User getCustomer() { return customer; }
    public void setCustomer(User customer) { this.customer = customer; }

    public String getReceiverName() { return receiverName; }
    public void setReceiverName(String receiverName) { this.receiverName = receiverName; }

    public String getReceiverAddress() { return receiverAddress; }
    public void setReceiverAddress(String receiverAddress) { this.receiverAddress = receiverAddress; }

    public String getReceiverPin() { return receiverPin; }
    public void setReceiverPin(String receiverPin) { this.receiverPin = receiverPin; }

    public String getReceiverMobile() { return receiverMobile; }
    public void setReceiverMobile(String receiverMobile) { this.receiverMobile = receiverMobile; }

    public Integer getParcelWeightInGram() { return parcelWeightInGram; }
    public void setParcelWeightInGram(Integer parcelWeightInGram) { this.parcelWeightInGram = parcelWeightInGram; }

    public String getParcelContentsDescription() { return parcelContentsDescription; }
    public void setParcelContentsDescription(String parcelContentsDescription) { this.parcelContentsDescription = parcelContentsDescription; }

    public DeliveryType getParcelDeliveryType() { return parcelDeliveryType; }
    public void setParcelDeliveryType(DeliveryType parcelDeliveryType) { this.parcelDeliveryType = parcelDeliveryType; }

    public PackingPreference getParcelPackingPreference() { return parcelPackingPreference; }
    public void setParcelPackingPreference(PackingPreference parcelPackingPreference) { this.parcelPackingPreference = parcelPackingPreference; }

    public LocalDateTime getParcelPickupTime() { return parcelPickupTime; }
    public void setParcelPickupTime(LocalDateTime parcelPickupTime) { this.parcelPickupTime = parcelPickupTime; }

    public LocalDateTime getParcelDropoffTime() { return parcelDropoffTime; }
    public void setParcelDropoffTime(LocalDateTime parcelDropoffTime) { this.parcelDropoffTime = parcelDropoffTime; }

    public BigDecimal getParcelServiceCost() { return parcelServiceCost; }
    public void setParcelServiceCost(BigDecimal parcelServiceCost) { this.parcelServiceCost = parcelServiceCost; }

    public LocalDateTime getParcelPaymentTime() { return parcelPaymentTime; }
    public void setParcelPaymentTime(LocalDateTime parcelPaymentTime) { this.parcelPaymentTime = parcelPaymentTime; }

    public BookingStatus getStatus() { return status; }
    public void setStatus(BookingStatus status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public Payment getPayment() { return payment; }
    public void setPayment(Payment payment) { this.payment = payment; }

    public List<Feedback> getFeedbacks() { return feedbacks; }
    public void setFeedbacks(List<Feedback> feedbacks) { this.feedbacks = feedbacks; }

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}