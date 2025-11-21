package mage.example.mage.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mage.example.mage.dto.CreateLookupValueRequest;
import mage.example.mage.dto.LookupCodeResponse;
import mage.example.mage.dto.LookupStatusResponse;
import mage.example.mage.dto.LookupValueResponse;
import mage.example.mage.entity.EngineLookupValue;
import mage.example.mage.repository.EngineLookupValueRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class LookupValueService {
    
    private final EngineLookupValueRepository lookupValueRepository;
    private static final String VERSION_DB_TYPE = "VERSION_DB";
    
    @Transactional
    public EngineLookupValue createLookupValue(CreateLookupValueRequest request) {
        log.info("Creating lookup value: lookup_code={}", request.getLookup_code());
        
        // Validate request
        if (request.getLookup_code() == null || request.getLookup_code().trim().isEmpty()) {
            throw new RuntimeException("lookup_code is required");
        }
        if (request.getMeaning() == null || request.getMeaning().trim().isEmpty()) {
            throw new RuntimeException("meaning is required");
        }
        if (request.getDescription() == null || request.getDescription().trim().isEmpty()) {
            throw new RuntimeException("description is required");
        }
        
        // Normalize: trim and uppercase lookup_code
        String normalizedLookupCode = request.getLookup_code().trim().toUpperCase();
        
        // Check for duplicate lookup_code
        if (lookupValueRepository.existsByLookupCode(normalizedLookupCode)) {
            throw new RuntimeException("DUPLICATE_LOOKUP_CODE: lookup_code '" + normalizedLookupCode + 
                "' already exists in the database. Please use a different lookup code.");
        }
        
        // Get max elv_id and add 1 (manual ID generation)
        Long nextId = lookupValueRepository.findMaxElvId()
            .map(maxId -> maxId + 1)
            .orElse(1L); // If table is empty, start with 1
        
        // Create new lookup value
        EngineLookupValue lookupValue = new EngineLookupValue();
        lookupValue.setElvId(nextId); // Set the ID manually (max + 1)
        lookupValue.setLookupType(VERSION_DB_TYPE); // Fixed to VERSION_DB
        lookupValue.setLookupCode(normalizedLookupCode);
        lookupValue.setMeaning(request.getMeaning().trim());
        lookupValue.setDescription(request.getDescription().trim());
        lookupValue.setCreatedByUserId(0);
        lookupValue.setCreatedDate(LocalDateTime.now());
        lookupValue.setLastUpdatedByUserId(0);
        lookupValue.setLastUpdatedDate(LocalDateTime.now());
        
        EngineLookupValue saved = lookupValueRepository.save(lookupValue);
        log.info("Lookup value created successfully: id={}, lookup_code={}", saved.getElvId(), saved.getLookupCode());
        
        return saved;
    }
    
    public LookupStatusResponse getLookupStatus() {
        // Check if ANY lookup value with lookup_type = "VERSION_DB" exists
        boolean hasVersionDb = lookupValueRepository.existsByLookupType(VERSION_DB_TYPE);
        return new LookupStatusResponse(hasVersionDb);
    }
    
    public List<LookupCodeResponse> getVersionDbLookupCodes() {
        List<EngineLookupValue> lookupValues = lookupValueRepository.findByLookupTypeOrderByLookupCode(VERSION_DB_TYPE);
        return lookupValues.stream()
            .filter(lv -> lv != null)  // Filter out null values
            .map(lv -> new LookupCodeResponse(
                lv.getLookupCode() != null ? lv.getLookupCode() : "",
                lv.getMeaning() != null ? lv.getMeaning() : ""
            ))
            .collect(Collectors.toList());
    }
    
    public List<String> getDescriptions() {
        return lookupValueRepository.findDistinctDescriptionsByLookupType(VERSION_DB_TYPE);
    }
    
    public LookupValueResponse getLookupValueByDescription(String description) {
        Optional<EngineLookupValue> lookupValue = lookupValueRepository.findByDescriptionAndLookupType(description, VERSION_DB_TYPE);
        if (lookupValue.isPresent()) {
            EngineLookupValue lv = lookupValue.get();
            return new LookupValueResponse(
                lv.getLookupCode() != null ? lv.getLookupCode() : "",
                lv.getMeaning() != null ? lv.getMeaning() : "",
                lv.getDescription() != null ? lv.getDescription() : ""
            );
        }
        return null;
    }
    
    public boolean lookupCodeExists(String lookupCode) {
        if (lookupCode == null || lookupCode.trim().isEmpty()) {
            return false;
        }
        String normalizedLookupCode = lookupCode.trim().toUpperCase();
        return lookupValueRepository.existsByLookupCode(normalizedLookupCode);
    }
}

