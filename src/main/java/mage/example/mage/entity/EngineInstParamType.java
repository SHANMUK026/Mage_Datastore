package mage.example.mage.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@Entity
@Table(name = "new_inst_param_types", schema = "mage")
// No unique constraints - same param_code can be saved multiple times for same product_id
// Using composite primary key: (product_id, param_code, mv_db_name)
@IdClass(EngineInstParamTypeId.class)
public class EngineInstParamType {

    @Id
    @Column(name = "product_id", nullable = false)
    private Integer productId;

    @Id
    @Column(name = "param_code", length = 255, nullable = false)
    private String paramCode;

    @Id
    @Column(name = "mv_db_name", length = 255)
    private String mvDbName;

    @Column(name = "instance_type", length = 255, nullable = false)
    private String instanceType;

    @Column(name = "param_name", length = 255, nullable = false)
    private String paramName;

    @Column(name = "param_desc", length = 255, nullable = false)
    private String paramDesc;

    @Column(name = "default_value", length = 255, nullable = false)
    private String defaultValue;

    @Column(name = "enabled_flag", length = 1, nullable = false)
    private String enabledFlag;

    // Removed created_by_user_id and last_updated_by_user_id - not needed
}

