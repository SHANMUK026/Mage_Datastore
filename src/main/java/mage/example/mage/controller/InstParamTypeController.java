package mage.example.mage.controller;

import lombok.RequiredArgsConstructor;
import mage.example.mage.dto.CreateInstParamRequest;
import mage.example.mage.dto.DescriptionResponse;
import mage.example.mage.dto.InstParamResponse;
import mage.example.mage.dto.ParamDefinitionResponse;
import mage.example.mage.dto.ProductResponse;
import mage.example.mage.service.InstParamTypeService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class InstParamTypeController {
    
    private final InstParamTypeService instParamTypeService;
    
    @GetMapping("/products")
    public ResponseEntity<?> getProducts(@RequestParam("ids") String ids) {
        try {
            // Check VERSION_DB prerequisite
            instParamTypeService.checkVersionDbPrerequisite();
            
            // Hardcoded products for allowed product IDs
            List<ProductResponse> products = List.of(
                new ProductResponse(0, "Framework"),
                new ProductResponse(1, "iScramble"),
                new ProductResponse(2, "iMonitor"),
                new ProductResponse(14, "iDiscover"),
                new ProductResponse(3, "iMask for Databases"),
                new ProductResponse(7, "iMask for Apps")
            );
            return ResponseEntity.ok(products);
        } catch (RuntimeException e) {
            if (e.getMessage() != null && e.getMessage().contains("PREREQUISITE_MISSING")) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("{\"error\": \"PREREQUISITE_MISSING\", \"message\": \"" + e.getMessage() + "\"}");
            }
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body("{\"message\": \"" + e.getMessage() + "\"}");
        }
    }
    
    @GetMapping("/param-definitions")
    public ResponseEntity<?> getParamDefinition(
            @RequestParam("product_id") Integer productId,
            @RequestParam("param_code") String paramCode) {
        try {
            instParamTypeService.checkVersionDbPrerequisite();
            instParamTypeService.validateProductId(productId);
            
            ParamDefinitionResponse definition = instParamTypeService.getParamDefinition(paramCode);
            
            if (definition == null) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("{\"message\": \"Param definition not found for param_code: " + paramCode + "\"}");
            }
            
            return ResponseEntity.ok(definition);
        } catch (RuntimeException e) {
            if (e.getMessage() != null && e.getMessage().contains("PREREQUISITE_MISSING")) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("{\"error\": \"PREREQUISITE_MISSING\", \"message\": \"" + e.getMessage() + "\"}");
            }
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body("{\"message\": \"" + e.getMessage() + "\"}");
        }
    }
    
    @PostMapping("/engine-inst-param-types")
    public ResponseEntity<?> createOrUpdateInstParam(@RequestBody CreateInstParamRequest request) {
        try {
            System.out.println("=== /engine-inst-param-types POST called ===");
            System.out.println("Request: product_id=" + request.getProduct_id() + 
                             ", param_code=" + request.getParam_code() + 
                             ", param_name=" + request.getParam_name() + 
                             ", param_desc=" + request.getParam_desc() + 
                             ", mv_db_name=" + request.getMv_db_name());
            InstParamResponse response = instParamTypeService.createOrUpdateInstParam(request);
            System.out.println("✅ Successfully saved: product_id=" + response.getProduct_id() + ", param_code=" + response.getParam_code());
            return ResponseEntity.ok(response);
        } catch (DataIntegrityViolationException e) {
            e.printStackTrace(); // Log full stack trace
            System.err.println("❌ Database constraint violation: " + e.getMessage());
            String errorMessage = e.getMessage();
            // Check if it's a duplicate/unique constraint error
            if (errorMessage != null && (errorMessage.contains("Duplicate") || errorMessage.contains("uk_eipt_prod_code") || errorMessage.contains("ASSERT") || errorMessage.contains("Duplicate entry"))) {
                // Database still has unique constraint - provide helpful message
                String helpfulMessage = "Database still has unique constraint 'uk_eipt_prod_code' on (product_id, param_code). " +
                    "Run this SQL to remove it: ALTER TABLE new_inst_param_types DROP INDEX uk_eipt_prod_code; " +
                    "Or use the SQL file: remove_unique_constraint.sql";
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("{\"error\": \"DATABASE_CONSTRAINT\", \"message\": \"" + helpfulMessage + "\"}");
            }
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body("{\"message\": \"Database constraint violation: " + (errorMessage != null ? errorMessage : "Unknown error") + "\"}");
        } catch (RuntimeException e) {
            e.printStackTrace(); // Log full stack trace
            System.err.println("❌ Error saving instance param: " + e.getMessage());
            if (e.getMessage() != null && e.getMessage().contains("PREREQUISITE_MISSING")) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("{\"error\": \"PREREQUISITE_MISSING\", \"message\": \"" + e.getMessage() + "\"}");
            }
            // No duplicate check for param_code - removed
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body("{\"message\": \"" + (e.getMessage() != null ? e.getMessage() : "Unknown error") + "\"}");
        } catch (Exception e) {
            e.printStackTrace(); // Log any other exceptions
            System.err.println("❌ Unexpected error saving instance param: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("{\"message\": \"" + (e.getMessage() != null ? e.getMessage() : "Internal server error") + "\"}");
        }
    }
    
    @GetMapping("/engine-inst-param-types")
    public ResponseEntity<?> getInstParamsByProductId(@RequestParam("product_id") Integer productId) {
        try {
            List<InstParamResponse> params = instParamTypeService.getInstParamsByProductId(productId);
            return ResponseEntity.ok(params);
        } catch (RuntimeException e) {
            if (e.getMessage() != null && e.getMessage().contains("PREREQUISITE_MISSING")) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("{\"error\": \"PREREQUISITE_MISSING\", \"message\": \"" + e.getMessage() + "\"}");
            }
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body("{\"message\": \"" + e.getMessage() + "\"}");
        }
    }
    
    @GetMapping("/param-descriptions")
    public ResponseEntity<?> getDescriptionsByProductId(
            @RequestParam("product_id") Integer productId,
            @RequestParam(value = "mv_db_name", required = false) String mvDbName) {
        try {
            System.out.println("=== /param-descriptions endpoint called ===");
            System.out.println("product_id: " + productId);
            System.out.println("mv_db_name param: " + mvDbName);
            List<String> descriptions;
            if (mvDbName != null && !mvDbName.trim().isEmpty()) {
                System.out.println("Calling getDescriptionsByProductIdAndMvDbName");
                descriptions = instParamTypeService.getDescriptionsByProductIdAndMvDbName(productId, mvDbName);
            } else {
                System.out.println("Calling getDescriptionsByProductId (no mv_db_name)");
                descriptions = instParamTypeService.getDescriptionsByProductId(productId);
            }
            System.out.println("Returning " + descriptions.size() + " descriptions");
            return ResponseEntity.ok(descriptions);
        } catch (RuntimeException e) {
            e.printStackTrace(); // Log the full stack trace
            if (e.getMessage() != null && e.getMessage().contains("PREREQUISITE_MISSING")) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("{\"error\": \"PREREQUISITE_MISSING\", \"message\": \"" + e.getMessage() + "\"}");
            }
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body("{\"message\": \"" + (e.getMessage() != null ? e.getMessage() : "Unknown error") + "\"}");
        } catch (Exception e) {
            e.printStackTrace(); // Log any other exceptions
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("{\"message\": \"" + (e.getMessage() != null ? e.getMessage() : "Internal server error") + "\"}");
        }
    }
    
    @GetMapping("/param-details-by-description")
    public ResponseEntity<?> getParamDetailsByDescription(
            @RequestParam("product_id") Integer productId,
            @RequestParam("param_desc") String paramDesc,
            @RequestParam(value = "mv_db_name", required = false) String mvDbName) {
        try {
            DescriptionResponse details = instParamTypeService.getParamDetailsByDescription(productId, paramDesc, mvDbName);
            if (details == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("{\"message\": \"No parameter found for description: " + paramDesc + "\"}");
            }
            return ResponseEntity.ok(details);
        } catch (RuntimeException e) {
            if (e.getMessage() != null && e.getMessage().contains("PREREQUISITE_MISSING")) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("{\"error\": \"PREREQUISITE_MISSING\", \"message\": \"" + e.getMessage() + "\"}");
            }
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body("{\"message\": \"" + e.getMessage() + "\"}");
        }
    }
}

