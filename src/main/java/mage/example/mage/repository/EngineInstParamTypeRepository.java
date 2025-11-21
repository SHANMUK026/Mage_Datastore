package mage.example.mage.repository;

import mage.example.mage.entity.EngineInstParamType;
import mage.example.mage.entity.EngineInstParamTypeId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EngineInstParamTypeRepository extends JpaRepository<EngineInstParamType, EngineInstParamTypeId> {
    List<EngineInstParamType> findByProductId(Integer productId);
    Optional<EngineInstParamType> findByProductIdAndParamCode(Integer productId, String paramCode);
    
    // Check for duplicate mv_db_name (lookup code) for a product_id
    Optional<EngineInstParamType> findByProductIdAndMvDbName(Integer productId, String mvDbName);
    
    // Find by param_code only (for lookup)
    @Query("SELECT e FROM EngineInstParamType e WHERE e.paramCode = :paramCode")
    List<EngineInstParamType> findByParamCode(@Param("paramCode") String paramCode);
    
    Optional<EngineInstParamType> findFirstByParamCode(String paramCode);
    
    // Get distinct descriptions by product_id
    @Query("SELECT DISTINCT e.paramDesc FROM EngineInstParamType e WHERE e.productId = :productId ORDER BY e.paramDesc")
    List<String> findDistinctParamDescByProductId(@Param("productId") Integer productId);
    
    // Get distinct descriptions by product_id and mv_db_name
    @Query("SELECT DISTINCT e.paramDesc FROM EngineInstParamType e WHERE e.productId = :productId AND e.mvDbName = :mvDbName ORDER BY e.paramDesc")
    List<String> findDistinctParamDescByProductIdAndMvDbName(@Param("productId") Integer productId, @Param("mvDbName") String mvDbName);
    
    // Get distinct descriptions for ALL products (0,1,2,14,3) where mv_db_name = 'O'
    @Query("SELECT DISTINCT e.paramDesc FROM EngineInstParamType e WHERE e.productId IN (0, 1, 2, 14, 3) AND e.mvDbName = :mvDbName ORDER BY e.paramDesc")
    List<String> findDistinctParamDescForAllProductsByMvDbName(@Param("mvDbName") String mvDbName);
    
    // Get param_name and instance_type by description and product_id (get first match)
    @Query("SELECT e FROM EngineInstParamType e WHERE e.productId = :productId AND e.paramDesc = :paramDesc")
    List<EngineInstParamType> findByProductIdAndParamDesc(@Param("productId") Integer productId, @Param("paramDesc") String paramDesc);
    
    // Get all fields by description, product_id, and mv_db_name (get first match)
    // Using native query to avoid entity mapping issues - exact match
    // Returns: param_name, instance_type, mv_db_name, param_code, default_value, enabled_flag
    @Query(value = "SELECT param_name, instance_type, mv_db_name, param_code, default_value, enabled_flag FROM new_inst_param_types WHERE product_id = :productId AND param_desc = :paramDesc AND mv_db_name = :mvDbName LIMIT 1", nativeQuery = true)
    List<Object[]> findByProductIdAndParamDescAndMvDbNameNative(@Param("productId") Integer productId, @Param("paramDesc") String paramDesc, @Param("mvDbName") String mvDbName);
    
    // Case-insensitive version as fallback
    @Query(value = "SELECT param_name, instance_type, mv_db_name, param_code, default_value, enabled_flag FROM new_inst_param_types WHERE product_id = :productId AND LOWER(TRIM(param_desc)) = LOWER(TRIM(:paramDesc)) AND mv_db_name = :mvDbName LIMIT 1", nativeQuery = true)
    List<Object[]> findByProductIdAndParamDescAndMvDbNameNativeCaseInsensitive(@Param("productId") Integer productId, @Param("paramDesc") String paramDesc, @Param("mvDbName") String mvDbName);
    
    // Fallback: Get full entity
    @Query("SELECT e FROM EngineInstParamType e WHERE e.productId = :productId AND e.paramDesc = :paramDesc AND e.mvDbName = :mvDbName")
    List<EngineInstParamType> findByProductIdAndParamDescAndMvDbName(@Param("productId") Integer productId, @Param("paramDesc") String paramDesc, @Param("mvDbName") String mvDbName);
    
    // Get param_name and instance_type by description for ALL products (0,1,2,14,3) where mv_db_name = 'O' (get first match)
    @Query("SELECT e FROM EngineInstParamType e WHERE e.productId IN (0, 1, 2, 14, 3) AND e.paramDesc = :paramDesc AND e.mvDbName = :mvDbName")
    List<EngineInstParamType> findByAllProductsAndParamDescAndMvDbName(@Param("paramDesc") String paramDesc, @Param("mvDbName") String mvDbName);
}

