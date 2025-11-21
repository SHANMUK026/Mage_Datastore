package mage.example.mage.dto;

import lombok.Data;

@Data
public class CreateLookupValueRequest {
    private String lookup_code;
    private String meaning;
    private String description;
}

