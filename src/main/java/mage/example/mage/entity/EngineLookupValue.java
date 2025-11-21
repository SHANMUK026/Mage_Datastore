package mage.example.mage.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@Entity
@Table(
    name = "engine_lookup_values",
    schema = "mage",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_elv_lookup_code",
            columnNames = {"lookup_code"}
        )
    }
)
public class EngineLookupValue {

    @Id
    @Column(name = "elv_id")
    private Long elvId;  // ID is set manually (max + 1)

    @Column(name = "lookup_type", length = 50, nullable = false)
    private String lookupType;

    @Column(name = "lookup_code", length = 255, nullable = false)
    private String lookupCode;

    @Column(name = "meaning", length = 255, nullable = false)
    private String meaning;

    @Column(name = "description", length = 255, nullable = false)
    private String description;

    @Column(name = "created_by_user_id")
    private Integer createdByUserId;

    @Column(name = "created_date", nullable = false, updatable = false)
    private LocalDateTime createdDate;

    @Column(name = "last_updated_by_user_id")
    private Integer lastUpdatedByUserId;

    @Column(name = "last_updated_date", nullable = false)
    private LocalDateTime lastUpdatedDate;
}

