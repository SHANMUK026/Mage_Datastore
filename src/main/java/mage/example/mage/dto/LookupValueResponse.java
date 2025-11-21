package mage.example.mage.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LookupValueResponse {
    private String lookup_code;
    private String meaning;
    private String description;
}

