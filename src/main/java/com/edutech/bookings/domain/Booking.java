package com.edutech.bookings.domain;

import com.edutech.bookings.domain.enums.*;
import jakarta.persistence.*;
import lombok.Getter; import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity @Table(name = "bookings")
@Getter @Setter
public class Booking {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false) private Long studentId;
    @Column(nullable = false) private Long scheduleId;

    @Enumerated(EnumType.STRING) @Column(nullable = false)
    private BookingStatus status = BookingStatus.PENDING;

    @Enumerated(EnumType.STRING) @Column(nullable = false)
    private PaymentStatus paymentStatus = PaymentStatus.UNPAID;

    @Enumerated(EnumType.STRING) @Column(nullable = false)
    private PaymentMethod paymentMethod = PaymentMethod.SEPAY;

    @Column(name="price_decimal", precision=12, scale=2, nullable=false)
    private BigDecimal priceDecimal = BigDecimal.ZERO;

    @Column(nullable = false, length = 3)
    private String currency = "VND";

    private String note;

    @CreationTimestamp private LocalDateTime createdAt;
    @UpdateTimestamp private LocalDateTime updatedAt;
}
