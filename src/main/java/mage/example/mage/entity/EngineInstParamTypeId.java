package mage.example.mage.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Objects;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EngineInstParamTypeId implements Serializable {
    private Integer productId;
    private String paramCode;
    private String mvDbName;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        EngineInstParamTypeId that = (EngineInstParamTypeId) o;
        return Objects.equals(productId, that.productId) &&
               Objects.equals(paramCode, that.paramCode) &&
               Objects.equals(mvDbName, that.mvDbName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(productId, paramCode, mvDbName);
    }
}

