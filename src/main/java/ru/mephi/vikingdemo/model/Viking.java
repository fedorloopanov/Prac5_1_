package ru.mephi.vikingdemo.model;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

@Schema(description = "Модель викинга")
public record Viking(
        @Schema(
                description = "Уникальный целочисленный идентификатор викинга, случайно назначаемый в диапазоне от 1 до 1000",
                example = "347",
                accessMode = Schema.AccessMode.READ_ONLY
        )
        Integer id,

        @NotBlank
        @Schema(description = "Имя викинга", example = "Bjorn")
        String name,

        @Min(16)
        @Max(120)
        @Schema(description = "Возраст", example = "31")
        int age,

        @Min(100)
        @Max(250)
        @Schema(description = "Рост в сантиметрах", example = "184")
        int heightCm,

        @NotNull
        @Schema(description = "Цвет волос", example = "Blond")
        HairColor hairColor,

        @NotNull
        @Schema(description = "Форма бороды", example = "Braided")
        BeardStyle beardStyle,

        @NotNull
        @Size(min = 1)
        @ArraySchema(
                schema = @Schema(implementation = EquipmentItem.class),
                arraySchema = @Schema(description = "Снаряжение викинга")
        )
        List<@Valid EquipmentItem> equipment
) {
    public Viking {
        if (name != null) {
            name = name.trim();
        }
        if (equipment != null) {
            equipment = List.copyOf(equipment);
        }
    }
}
