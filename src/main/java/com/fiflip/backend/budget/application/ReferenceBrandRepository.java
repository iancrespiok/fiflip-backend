package com.fiflip.backend.budget.application;

import com.fiflip.backend.budget.domain.ReferenceBrand;

import java.util.List;
import java.util.Optional;

public interface ReferenceBrandRepository {

    List<ReferenceBrand> findAllOrdered();

    Optional<ReferenceBrand> findByKey(String key);

    ReferenceBrand save(ReferenceBrand brand);

    boolean existsByKey(String key);
}
