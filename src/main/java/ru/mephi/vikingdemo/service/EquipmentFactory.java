package ru.mephi.vikingdemo.service;

import org.springframework.stereotype.Component;
import ru.mephi.vikingdemo.model.EquipmentItem;
import ru.mephi.vikingdemo.model.EquipmentQuality;

import java.util.List;
import java.util.Random;

@Component
public class EquipmentFactory {

    private static final List<String> EQUIPMENT_NAMES = List.of(
            "Axe",
            "Sword",
            "Shield",
            "Helmet",
            "Spear",
            "Chainmail",
            "Hammer",
            "Knife"
    );

    private final Random random = new Random();

    public EquipmentItem createItem() {
        String name = EQUIPMENT_NAMES.get(random.nextInt(EQUIPMENT_NAMES.size()));
        EquipmentQuality quality = generateQuality();
        return new EquipmentItem(name, quality);
    }

    private EquipmentQuality generateQuality() {
        int roll = random.nextInt(100);
        if (roll < 60) {
            return EquipmentQuality.Common;
        } else if (roll < 85) {
            return EquipmentQuality.Uncommon;
        } else if (roll < 97) {
            return EquipmentQuality.Rare;
        } else {
            return EquipmentQuality.Legendary;
        }
    }
}
