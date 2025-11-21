package mage.example.mage.repository;

import mage.example.mage.entity.EngineLookupValue;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface EngineLookupValueRepository extends JpaRepository<EngineLookupValue, Long> {
    Optional<EngineLookupValue> findByLookupCode(String lookupCode);
    boolean existsByLookupCode(String lookupCode);
    boolean existsByLookupType(String lookupType);
    
    // Get all lookup codes by lookup type
    java.util.List<EngineLookupValue> findByLookupTypeOrderByLookupCode(String lookupType);
    
    // Get max elv_id
    @org.springframework.data.jpa.repository.Query("SELECT MAX(e.elvId) FROM EngineLookupValue e")
    java.util.Optional<Long> findMaxElvId();
    
    // Get distinct descriptions by lookup type
    @org.springframework.data.jpa.repository.Query("SELECT DISTINCT e.description FROM EngineLookupValue e WHERE e.lookupType = ?1 ORDER BY e.description")
    java.util.List<String> findDistinctDescriptionsByLookupType(String lookupType);
    
    // Find by description and lookup type
    Optional<EngineLookupValue> findByDescriptionAndLookupType(String description, String lookupType);
}

