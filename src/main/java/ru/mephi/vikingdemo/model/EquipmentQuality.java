package ru.mephi.vikingdemo.model;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Качество предмета снаряжения")
public enum EquipmentQuality {
    Common,
    Uncommon,
    Rare,
    Legendary
}
