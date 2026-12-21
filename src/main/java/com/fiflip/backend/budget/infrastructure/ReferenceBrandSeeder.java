package com.fiflip.backend.budget.infrastructure;

import com.fiflip.backend.budget.application.ReferenceBrandRepository;
import com.fiflip.backend.budget.domain.ReferenceBrand;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Crea los tipos de material que faltan (sin marcas, salvo la aclaración de aberturas) en cada arranque, sin tocar las marcas que un
 * admin ya cargó. Las claves son las que usa el frontend para saber qué tarea lleva qué marcas.
 */
@Component
public class ReferenceBrandSeeder implements CommandLineRunner {

    private static final List<ReferenceBrand> CATALOG = List.of(
            new ReferenceBrand("CERAMICOS", "Cerámicos y porcelanatos", 10, ""),
            new ReferenceBrand("GRIFERIAS", "Griferías", 20, ""),
            new ReferenceBrand("SANITARIOS", "Sanitarios", 30, ""),
            new ReferenceBrand("VANITORY", "Vanitory", 40, ""),
            new ReferenceBrand("MESADAS", "Mesadas", 50, ""),
            new ReferenceBrand("PVC", "Pisos PVC tipo clic", 60, ""),
            new ReferenceBrand("PARQUET", "Plastificado de parquet", 70, ""),
            new ReferenceBrand("PINTURA", "Pintura", 80, ""),
            new ReferenceBrand("ELECTRICIDAD", "Material eléctrico (cables, tablero, tapas de enchufes)", 90, ""),
            new ReferenceBrand("PPR", "Cañerías PPR", 100, ""),
            new ReferenceBrand("AIRE", "Aire acondicionado", 110, ""),
            new ReferenceBrand("HORNO_ANAFE", "Horno y anafe", 115, ""),
            // No es una marca sino la línea de aberturas: el frontend la muestra sin "marcas de referencia:".
            new ReferenceBrand("ABERTURAS", "Aberturas (aclaración de línea y vidrio)", 120,
                    "línea Módena con vidrio reforzado, color blanco o negro"));

    private final ReferenceBrandRepository repository;

    public ReferenceBrandSeeder(ReferenceBrandRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) {
        for (ReferenceBrand brand : CATALOG) {
            if (!repository.existsByKey(brand.key())) {
                repository.save(brand);
            }
        }
    }
}
