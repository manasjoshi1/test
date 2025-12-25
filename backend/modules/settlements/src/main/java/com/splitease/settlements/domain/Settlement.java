package com.splitease.settlements.domain;

import com.splitease.common.domain.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "settlements", indexes = {
    @Index(name = "idx_settlement_group", columnList = "group_id"),
    @Index(name = "idx_settlement_from", columnList = "from_user_id"),
    @Index(name = "idx_settlement_to", columnList = "to_user_id")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Settlement extends BaseEntity {
    
    @Column(name = "from_user_id", nullable = false)
    private UUID fromUserId;
    
    @Column(name = "to_user_id", nullable = false)
    private UUID toUserId;
    
    @Column(name = "amount_minor", nullable = false)
    private Long amountMinor;
    
    @Column(length = 3, nullable = false)
    private String currency;
    
    @Column(name = "group_id")
    private UUID groupId;
    
    @Column(name = "settlement_date", nullable = false)
    private LocalDate settlementDate;
    
    @Column
    private String notes;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "payment_method")
    private PaymentMethod paymentMethod;
    
    @Column(name = "created_by", nullable = false)
    private UUID createdBy;
    
    public enum PaymentMethod {
        CASH,
        BANK_TRANSFER,
        UPI,
        VENMO,
        PAYPAL,
        OTHER
    }
}
