package ru.mephi.vikingdemo.service;

import net.datafaker.Faker;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import ru.mephi.vikingdemo.model.BeardStyle;
import ru.mephi.vikingdemo.model.HairColor;
import ru.mephi.vikingdemo.model.Viking;

import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.function.Supplier;

@Component
public class VikingFactory {

    private final Faker faker = new Faker(Locale.of("nor"));
    private final Random random = new Random();
    private final EquipmentFactory equipmentFactory;

    @Autowired
    public VikingFactory(EquipmentFactory equipmentFactory) {
        this.equipmentFactory = equipmentFactory;
    }

    public Viking createRandomViking() {
        Supplier<Integer> ageSupplier = () -> 18 + random.nextInt(43);
        Supplier<Integer> heightSupplier = () -> 160 + random.nextInt(51);
        Supplier<HairColor> hairSupplier = () -> HairColor.values()[random.nextInt(HairColor.values().length)];
        Supplier<BeardStyle> beardSupplier = () -> BeardStyle.values()[random.nextInt(BeardStyle.values().length)];

        return new Viking(
                null,
                faker.name().firstName(),
                ageSupplier.get(),
                heightSupplier.get(),
                hairSupplier.get(),
                beardSupplier.get(),
                List.of(equipmentFactory.createItem(), equipmentFactory.createItem())
        );
    }
}
