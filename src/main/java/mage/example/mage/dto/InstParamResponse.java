package mage.example.mage.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class InstParamResponse {
    private Long id;
    private Integer product_id;
    private String instance_type;
    private String param_code;
    private String param_name;
    private String param_desc;
    private String default_value;
    private String enabled_flag;
    private String mv_db_name;
}

