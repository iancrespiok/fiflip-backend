package com.fiflip.backend.budget;

import com.fiflip.backend.budget.application.ReferenceBrandUseCases;
import com.fiflip.backend.budget.domain.ReferenceBrand;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:brands;MODE=PostgreSQL",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class ReferenceBrandTests {

    @Autowired
    private ReferenceBrandUseCases brands;

    @Test
    void seedsTheMaterialTypesAndUpdatesOnlyKnownKeys() {
        assertEquals("CERAMICOS", brands.listBrands().getFirst().key());
        assertEquals("línea Módena con vidrio reforzado, color blanco o negro", brandsOf("ABERTURAS"));

        brands.updateBrands(Map.of("SANITARIOS", "  Ferrum, Roca ", "NO_EXISTE", "x"));

        assertEquals("Ferrum, Roca", brandsOf("SANITARIOS"));
        assertEquals(12, brands.listBrands().size());
    }

    private String brandsOf(String key) {
        return brands.listBrands().stream().filter(b -> b.key().equals(key)).findFirst().map(ReferenceBrand::brands).orElseThrow();
    }
}
