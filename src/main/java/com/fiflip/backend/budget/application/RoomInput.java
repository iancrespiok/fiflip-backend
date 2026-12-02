package com.fiflip.backend.budget.application;

import com.fiflip.backend.budget.domain.FloorType;
import com.fiflip.backend.budget.domain.RoomType;

import java.util.Set;

public record RoomInput(RoomType type, double largo, double ancho, double altura, Set<String> itemKeys, FloorType floorType) {

    public RoomInput {
        itemKeys = itemKeys == null ? Set.of() : Set.copyOf(itemKeys);
        floorType = floorType == null ? FloorType.CERAMICO : floorType;
    }

    public RoomInput(RoomType type, double largo, double ancho, double altura, Set<String> itemKeys) {
        this(type, largo, ancho, altura, itemKeys, FloorType.CERAMICO);
    }
}
