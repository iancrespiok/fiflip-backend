package com.fiflip.backend.budget.application;

import com.fiflip.backend.budget.domain.ReferenceBrand;

import java.util.List;
import java.util.Map;

public interface ReferenceBrandUseCases {

    List<ReferenceBrand> listBrands();

    /** brandsByKey: clave del tipo de material → marcas. Las claves que no existen se ignoran. */
    List<ReferenceBrand> updateBrands(Map<String, String> brandsByKey);
}
