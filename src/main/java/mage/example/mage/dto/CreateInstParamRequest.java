package mage.example.mage.dto;

import lombok.Data;

@Data
public class CreateInstParamRequest {
    private Integer product_id;
    private String param_code;
    private String param_name;
    private String param_desc;     // Description selected from dropdown
    private String default_value;
    private String enabled_flag;   // User input (Y or N)
    private String instance_type;  // Required if param_code not found
    private String mv_db_name;     // Required if param_code not found
}

