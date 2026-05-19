package ru.mephi.vikingdemo.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ru.mephi.vikingdemo.model.BeardStyle;
import ru.mephi.vikingdemo.model.EquipmentItem;
import ru.mephi.vikingdemo.model.EquipmentQuality;
import ru.mephi.vikingdemo.model.HairColor;
import ru.mephi.vikingdemo.model.LambdaReport;
import ru.mephi.vikingdemo.model.Viking;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Collectors;

@Service
public class VikingLambdaService {

    private final VikingService vikingService;
    private final Random random = new Random();

    @Autowired
    public VikingLambdaService(VikingService vikingService) {
        this.vikingService = vikingService;
    }

    public long countAgeGreaterThan(int age) {
        Predicate<Viking> condition = viking -> viking.age() > age;
        return countBy(condition);
    }

    public long countAgeLessThan(int age) {
        Predicate<Viking> condition = viking -> viking.age() < age;
        return countBy(condition);
    }

    public long countAgeInRange(int minAge, int maxAge) {
        Predicate<Viking> condition = viking -> viking.age() >= minAge && viking.age() <= maxAge;
        return countBy(condition);
    }

    public long countAgeOutsideRange(int minAge, int maxAge) {
        Predicate<Viking> condition = viking -> viking.age() < minAge || viking.age() > maxAge;
        return countBy(condition);
    }

    public long countByAppearance(BeardStyle beardStyle, HairColor hairColor) {
        Predicate<Viking> condition = viking -> viking.beardStyle() == beardStyle && viking.hairColor() == hairColor;
        return countBy(condition);
    }

    public long countWithOneOrTwoAxes() {
        Predicate<Viking> condition = viking -> {
            long axeAmount = countEquipment(viking, item -> isAxe(item));
            return axeAmount == 1 || axeAmount == 2;
        };
        return countBy(condition);
    }

    public Optional<Viking> findRandomTallerThan(int minHeight) {
        Predicate<Viking> tallerThanLimit = viking -> viking.heightCm() > minHeight;
        List<Viking> candidates = vikingService.findAll().stream()
                .filter(tallerThanLimit)
                .collect(Collectors.toList());

        if (candidates.isEmpty()) {
            return Optional.empty();
        }

        Supplier<Integer> randomIndex = () -> random.nextInt(candidates.size());
        return Optional.of(candidates.get(randomIndex.get()));
    }

    public List<Viking> findWithLegendaryEquipment() {
        Predicate<EquipmentItem> legendaryItem = item -> item.quality() == EquipmentQuality.Legendary;
        Predicate<Viking> hasLegendaryEquipment = viking -> viking.equipment().stream().anyMatch(legendaryItem);

        return vikingService.findAll().stream()
                .filter(hasLegendaryEquipment)
                .collect(Collectors.toList());
    }

    public List<Viking> findRedBeardedSortedByAge() {
        Predicate<Viking> redBearded = viking -> viking.hairColor() == HairColor.Red
                && viking.beardStyle() != BeardStyle.NONE;
        Comparator<Viking> byAge = Comparator.comparingInt(viking -> viking.age());

        return vikingService.findAll().stream()
                .filter(redBearded)
                .sorted(byAge)
                .collect(Collectors.toList());
    }

    public Integer[] getVikingIdsArray() {
        return vikingService.getVikingIdsArray();
    }

    public Optional<Integer> findMaxVikingId() {
        return findMaxId(vikingService.getVikingIdsArray());
    }

    public List<Integer> findEvenVikingIds() {
        return findEvenIds(vikingService.getVikingIdsArray());
    }

    public Optional<Integer> findMaxId(Integer[] ids) {
        if (ids == null) {
            return Optional.empty();
        }
        Function<Integer, Integer> identity = id -> id;
        return Arrays.stream(ids)
                .filter(id -> id != null)
                .map(identity)
                .max((firstId, secondId) -> firstId.compareTo(secondId));
    }

    public List<Integer> findEvenIds(Integer[] ids) {
        if (ids == null) {
            return List.of();
        }
        Predicate<Integer> even = id -> id != null && id % 2 == 0;
        return Arrays.stream(ids)
                .filter(even)
                .collect(Collectors.toList());
    }

    public LambdaReport buildReport() {
        return new LambdaReport(
                countAgeGreaterThan(30),
                countAgeLessThan(30),
                countAgeInRange(25, 40),
                countAgeOutsideRange(25, 40),
                countByAppearance(BeardStyle.LONG, HairColor.Red),
                countWithOneOrTwoAxes(),
                findRandomTallerThan(180).orElse(null),
                findWithLegendaryEquipment(),
                findRedBeardedSortedByAge(),
                getVikingIdsArray(),
                findMaxVikingId().orElse(null),
                findEvenVikingIds()
        );
    }

    private long countBy(Predicate<Viking> condition) {
        return vikingService.findAll().stream()
                .filter(condition)
                .count();
    }

    private long countEquipment(Viking viking, Predicate<EquipmentItem> condition) {
        return viking.equipment().stream()
                .filter(condition)
                .count();
    }

    private boolean isAxe(EquipmentItem item) {
        Predicate<String> axeName = name -> name != null
                && (name.equalsIgnoreCase("Axe") || name.equalsIgnoreCase("Топор"));
        return axeName.test(item.name());
    }
}
