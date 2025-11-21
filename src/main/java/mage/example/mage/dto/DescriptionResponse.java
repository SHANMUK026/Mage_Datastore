package mage.example.mage.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DescriptionResponse {
    private String param_name;
    private String instance_type;
    private String mv_db_name;  // Lookup code
    private String param_code;
    private String default_value;
    private String enabled_flag;
}

