package mage.example.mage.controller;

import lombok.RequiredArgsConstructor;
import mage.example.mage.dto.CreateLookupValueRequest;
import mage.example.mage.dto.LookupCodeResponse;
import mage.example.mage.dto.LookupStatusResponse;
import mage.example.mage.dto.LookupValueResponse;
import mage.example.mage.service.LookupValueService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/lookup-values")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class LookupValueController {
    
    private final LookupValueService lookupValueService;
    
    @PostMapping
    public ResponseEntity<?> createLookupValue(@RequestBody CreateLookupValueRequest request) {
        try {
            lookupValueService.createLookupValue(request);
            return ResponseEntity.status(HttpStatus.CREATED).build();
        } catch (RuntimeException e) {
            if (e.getMessage() != null && (e.getMessage().contains("DUPLICATE_LOOKUP_CODE") || e.getMessage().contains("already exist"))) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("{\"error\": \"DUPLICATE_LOOKUP_CODE\", \"message\": \"" + e.getMessage() + "\"}");
            }
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body("{\"message\": \"" + (e.getMessage() != null ? e.getMessage() : "Validation failed") + "\"}");
        } catch (Exception e) {
            // Catch any other exceptions (like DataAccessException)
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("{\"message\": \"" + (e.getMessage() != null ? e.getMessage() : "Internal server error") + "\"}");
        }
    }
    
    @GetMapping("/status")
    public ResponseEntity<LookupStatusResponse> getLookupStatus() {
        LookupStatusResponse status = lookupValueService.getLookupStatus();
        return ResponseEntity.ok(status);
    }
    
    @GetMapping("/version-db-codes")
    public ResponseEntity<List<LookupCodeResponse>> getVersionDbLookupCodes() {
        List<LookupCodeResponse> codes = lookupValueService.getVersionDbLookupCodes();
        return ResponseEntity.ok(codes);
    }
    
    @GetMapping("/descriptions")
    public ResponseEntity<List<String>> getDescriptions() {
        List<String> descriptions = lookupValueService.getDescriptions();
        return ResponseEntity.ok(descriptions);
    }
    
    @GetMapping("/by-description")
    public ResponseEntity<LookupValueResponse> getLookupValueByDescription(@RequestParam String description) {
        LookupValueResponse response = lookupValueService.getLookupValueByDescription(description);
        if (response != null) {
            return ResponseEntity.ok(response);
        }
        return ResponseEntity.notFound().build();
    }
    
    @GetMapping("/check-code")
    public ResponseEntity<?> checkLookupCodeExists(@RequestParam String lookup_code) {
        boolean exists = lookupValueService.lookupCodeExists(lookup_code);
        if (exists) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                .body("{\"exists\": true, \"message\": \"This lookup code already exists. Please use a different lookup code.\"}");
        }
        return ResponseEntity.ok("{\"exists\": false}");
    }
}

