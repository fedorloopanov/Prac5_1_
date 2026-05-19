package ru.mephi.vikingdemo.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Schema(description = "Предмет снаряжения")
public record EquipmentItem(
        @NotBlank
        @Schema(description = "Название предмета", example = "Axe")
        String name,

        @NotNull
        @Schema(description = "Редкость или качество", example = "Rare")
        EquipmentQuality quality
) {
    public EquipmentItem {
        if (name != null) {
            name = name.trim();
        }
    }
}
