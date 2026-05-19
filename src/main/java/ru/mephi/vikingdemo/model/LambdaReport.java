package ru.mephi.vikingdemo.model;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "Отчёт по лямбда-операциям")
public record LambdaReport(
        long olderThan30,
        long youngerThan30,
        long ageFrom25To40,
        long ageOutside25To40,
        long redLongBeard,
        long oneOrTwoAxes,
        Viking randomTallerThan180,
        List<Viking> vikingsWithLegendaryEquipment,
        List<Viking> redBeardedSortedByAge,
        Integer[] vikingIds,
        Integer maxVikingId,
        List<Integer> evenVikingIds
) {
}
