package com.fiflip.backend.budget.infrastructure;

import com.fiflip.backend.budget.application.ReferenceBrandUseCases;
import com.fiflip.backend.budget.domain.ReferenceBrand;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// Marcas de referencia por tipo de material, que se editan en la pestaña "Precios".
@RestController
@RequestMapping("/api/admin/budget/brands")
public class AdminReferenceBrandController {

    private final ReferenceBrandUseCases useCases;

    public AdminReferenceBrandController(ReferenceBrandUseCases useCases) {
        this.useCases = useCases;
    }

    @GetMapping
    public List<ReferenceBrand> list() {
        return useCases.listBrands();
    }

    public record BrandUpdate(@NotBlank String key, @NotNull @Size(max = ReferenceBrand.MAX_BRANDS_LENGTH) String brands) {
    }

    public record BrandsUpdateRequest(@NotEmpty List<@Valid BrandUpdate> items) {
    }

    @PutMapping
    public List<ReferenceBrand> update(@Valid @RequestBody BrandsUpdateRequest request) {
        Map<String, String> byKey = new LinkedHashMap<>();
        request.items().forEach(item -> byKey.put(item.key(), item.brands()));
        return useCases.updateBrands(byKey);
    }
}
