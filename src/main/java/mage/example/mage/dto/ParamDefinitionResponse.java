package mage.example.mage.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ParamDefinitionResponse {
    private String instance_type;
    private String enabled_flag;
    private String mv_db_name;
}

