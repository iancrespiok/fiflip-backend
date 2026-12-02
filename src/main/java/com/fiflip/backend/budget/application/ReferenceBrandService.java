package com.fiflip.backend.budget.application;

import com.fiflip.backend.budget.domain.ReferenceBrand;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class ReferenceBrandService implements ReferenceBrandUseCases {

    private final ReferenceBrandRepository repository;

    public ReferenceBrandService(ReferenceBrandRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<ReferenceBrand> listBrands() {
        return repository.findAllOrdered();
    }

    @Override
    public List<ReferenceBrand> updateBrands(Map<String, String> brandsByKey) {
        brandsByKey.forEach((key, brands) -> repository.findByKey(key)
                .map(brand -> brand.withBrands(brands))
                .ifPresent(repository::save));
        return repository.findAllOrdered();
    }
}
