package com.fiflip.backend.budget.application;

import com.fiflip.backend.budget.domain.FloorType;
import com.fiflip.backend.budget.domain.ItemPricing;
import com.fiflip.backend.budget.domain.PricingItem;
import com.fiflip.backend.budget.domain.RoomItemCatalog;
import com.fiflip.backend.budget.domain.RoomType;
import com.fiflip.backend.budget.domain.Surface;
import com.fiflip.backend.budget.domain.Trade;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class BudgetCalculationService implements BudgetCalculationUseCases {

    private static final double PAINT_BUCKET_COVERAGE_M2 = 100;
    private static final double PUTTY_BUCKET_COVERAGE_M2 = 60;
    private static final double PRIMER_COVERAGE_M2 = 60;

    private final PricingCatalogRepository repository;

    public BudgetCalculationService(PricingCatalogRepository repository) {
        this.repository = repository;
    }

    @Override
    public BudgetResult calculate(List<RoomInput> rooms) {
        return calculate(rooms, true);
    }

    @Override
    public BudgetResult calculateCost(List<RoomInput> rooms) {
        return calculate(rooms, false);
    }

    @Override
    public BudgetBreakdown breakdown(List<RoomInput> rooms) {
        Map<String, Double> prices = loadPrices();
        List<List<ItemCost>> items = rooms.stream().map(room -> roomItems(room, prices)).toList();
        return new BudgetBreakdown(price(prices, "margin_percent"), items);
    }

    @Override
    public BudgetMethodology methodology() {
        List<BudgetMethodology.RoomMethodology> rooms = Arrays.stream(RoomType.values())
                .map(type -> new BudgetMethodology.RoomMethodology(type, RoomItemCatalog.itemsFor(type).entrySet().stream()
                        .sorted(Map.Entry.comparingByKey())
                        .map(entry -> BudgetMethodology.ItemMethodology.of(entry.getKey(), RoomItemCatalog.tradeOf(entry.getKey()), entry.getValue()))
                        .toList()))
                .toList();
        Map<FloorType, BudgetMethodology.ItemMethodology> floors = new EnumMap<>(FloorType.class);
        for (FloorType floorType : FloorType.values()) {
            floors.put(floorType, BudgetMethodology.ItemMethodology.of(RoomItemCatalog.FLOOR_ITEM,
                    RoomItemCatalog.tradeOf(RoomItemCatalog.FLOOR_ITEM), RoomItemCatalog.floorPricing(floorType)));
        }
        return new BudgetMethodology(rooms, floors, PAINT_BUCKET_COVERAGE_M2, PUTTY_BUCKET_COVERAGE_M2, PRIMER_COVERAGE_M2);
    }

    private Map<String, Double> loadPrices() {
        return repository.findAllOrderedByGroupThenKey().stream()
                .collect(Collectors.toMap(PricingItem::key, PricingItem::price));
    }

    private BudgetResult calculate(List<RoomInput> rooms, boolean applyMargin) {
        Map<String, Double> prices = loadPrices();

        double marginMultiplier = applyMargin ? 1 + price(prices, "margin_percent") / 100 : 1;
        List<Double> roomTotals = rooms.stream()
                .map(room -> (double) Math.round(roomSubtotal(room, prices) * marginMultiplier))
                .toList();
        return new BudgetResult(roomTotals.stream().mapToDouble(Double::doubleValue).sum(), roomTotals);
    }

    private double roomSubtotal(RoomInput room, Map<String, Double> prices) {
        return roomItems(room, prices).stream().mapToDouble(item -> item.material() + item.labor()).sum();
    }

    private List<ItemCost> roomItems(RoomInput room, Map<String, Double> prices) {
        Map<String, ItemPricing> catalog = RoomItemCatalog.itemsFor(room.type());
        List<ItemCost> items = new ArrayList<>();
        for (String key : room.itemKeys().stream().sorted().toList()) {
            ItemPricing pricing = catalog.get(key);
            if (pricing == null) {
                continue; // unknown item key for this room type: silently ignored
            }
            if (RoomItemCatalog.FLOOR_ITEM.equals(key)) {
                pricing = RoomItemCatalog.floorPricing(room.floorType());
            }
            Trade trade = RoomItemCatalog.tradeOf(key);
            items.add(itemCost(key, trade, pricing, room, prices));
        }
        return items;
    }

    private ItemCost itemCost(String key, Trade trade, ItemPricing pricing, RoomInput room, Map<String, Double> prices) {
        return switch (pricing) {
            case ItemPricing.FixedSplit(String materialKey, String laborKey) ->
                    new ItemCost(key, trade, price(prices, materialKey), price(prices, laborKey));
            case ItemPricing.AreaSplit(String materialKey, String laborKey, Surface surface) -> {
                double area = surface == Surface.WALL ? wallAreaM2(room) : roomFloorM2(room);
                yield new ItemCost(key, trade, price(prices, materialKey) * area, price(prices, laborKey) * area);
            }
            case ItemPricing.Paint(boolean includesCeiling) -> {
                double paintedM2 = wallAreaM2(room) + (includesCeiling ? roomFloorM2(room) : 0);
                yield new ItemCost(key, trade, paintMaterials(paintedM2, prices), price(prices, "paint_labor_m2") * paintedM2);
            }
        };
    }

    // Baldes de pintura y enduido y fijador que hacen falta para esos m²; la mano de obra va aparte.
    private double paintMaterials(double paintedM2, Map<String, Double> prices) {
        double paint = unitsNeeded(paintedM2, PAINT_BUCKET_COVERAGE_M2) * price(prices, "paint_bucket_price");
        double putty = unitsNeeded(paintedM2, PUTTY_BUCKET_COVERAGE_M2) * price(prices, "putty_bucket_price");
        double primer = unitsNeeded(paintedM2, PRIMER_COVERAGE_M2) * price(prices, "primer_price");
        return paint + putty + primer;
    }

    private static double roomFloorM2(RoomInput room) {
        return room.largo() * room.ancho();
    }

    private static double wallAreaM2(RoomInput room) {
        return 2 * (room.largo() + room.ancho()) * room.altura();
    }

    private static long unitsNeeded(double m2, double coverage) {
        return coverage > 0 ? (long) Math.ceil(m2 / coverage) : 0;
    }

    private static double price(Map<String, Double> prices, String key) {
        return prices.getOrDefault(key, 0.0);
    }
}
