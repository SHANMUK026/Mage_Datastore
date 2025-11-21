package mage.example.mage.config;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
public class ProductDescriptionConfig {
    
    private static final Map<Integer, String> PRODUCT_DESCRIPTIONS = new HashMap<>();
    
    static {
        PRODUCT_DESCRIPTIONS.put(0, "Framework");
        PRODUCT_DESCRIPTIONS.put(1, "iScramble");
        PRODUCT_DESCRIPTIONS.put(2, "iMonitor");
        PRODUCT_DESCRIPTIONS.put(3, "iMask for Databases");
        PRODUCT_DESCRIPTIONS.put(7, "iMask for Apps");
        PRODUCT_DESCRIPTIONS.put(14, "iDiscover");
    }
    
    public String getDescription(Integer productId) {
        return PRODUCT_DESCRIPTIONS.getOrDefault(productId, "Unknown Product");
    }
    
    public Map<Integer, String> getAllDescriptions() {
        return new HashMap<>(PRODUCT_DESCRIPTIONS);
    }
}

