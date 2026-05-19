package ru.mephi.vikingdemo.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ru.mephi.vikingdemo.model.BeardStyle;
import ru.mephi.vikingdemo.model.HairColor;
import ru.mephi.vikingdemo.model.LambdaReport;
import ru.mephi.vikingdemo.model.Viking;
import ru.mephi.vikingdemo.service.VikingLambdaService;

import java.util.List;

@RestController
@RequestMapping("/api/vikings/lambda")
@Tag(name = "Lambda operations", description = "Операции над выборкой викингов, реализованные через лямбда-функции")
public class VikingLambdaController {

    private final VikingLambdaService lambdaService;

    @Autowired
    public VikingLambdaController(VikingLambdaService lambdaService) {
        this.lambdaService = lambdaService;
    }

    @GetMapping("/report")
    @Operation(summary = "Получить полный отчёт по лямбда-операциям")
    public LambdaReport report() {
        return lambdaService.buildReport();
    }

    @GetMapping("/count/age-greater-than")
    @Operation(summary = "Посчитать викингов старше указанного возраста")
    public long countAgeGreaterThan(@RequestParam int age) {
        return lambdaService.countAgeGreaterThan(age);
    }

    @GetMapping("/count/age-less-than")
    @Operation(summary = "Посчитать викингов младше указанного возраста")
    public long countAgeLessThan(@RequestParam int age) {
        return lambdaService.countAgeLessThan(age);
    }

    @GetMapping("/count/age-in-range")
    @Operation(summary = "Посчитать викингов в заданном возрастном диапазоне")
    public long countAgeInRange(@RequestParam int minAge, @RequestParam int maxAge) {
        return lambdaService.countAgeInRange(minAge, maxAge);
    }

    @GetMapping("/count/age-outside-range")
    @Operation(summary = "Посчитать викингов вне заданного возрастного диапазона")
    public long countAgeOutsideRange(@RequestParam int minAge, @RequestParam int maxAge) {
        return lambdaService.countAgeOutsideRange(minAge, maxAge);
    }

    @GetMapping("/count/appearance")
    @Operation(summary = "Посчитать викингов по форме бороды и цвету волос одновременно")
    public long countByAppearance(@RequestParam String beardStyle, @RequestParam String hairColor) {
        return lambdaService.countByAppearance(BeardStyle.fromValue(beardStyle), HairColor.fromValue(hairColor));
    }

    @GetMapping("/count/axes")
    @Operation(summary = "Посчитать викингов, имеющих один или два топора")
    public long countWithOneOrTwoAxes() {
        return lambdaService.countWithOneOrTwoAxes();
    }

    @GetMapping("/screen/random-taller-than")
    @Operation(summary = "Получить случайного викинга выше указанного роста")
    public ResponseEntity<Viking> randomTallerThan(@RequestParam(defaultValue = "180") int minHeight) {
        return lambdaService.findRandomTallerThan(minHeight)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/screen/legendary-equipment")
    @Operation(summary = "Получить всех викингов с легендарным снаряжением")
    public List<Viking> legendaryEquipment() {
        return lambdaService.findWithLegendaryEquipment();
    }

    @GetMapping("/screen/red-bearded-sorted")
    @Operation(summary = "Получить отсортированный по возрасту список рыжебородых викингов")
    public List<Viking> redBeardedSorted() {
        return lambdaService.findRedBeardedSortedByAge();
    }

    @GetMapping("/ids")
    @Operation(summary = "Получить массив Integer с ID созданных викингов")
    public Integer[] vikingIds() {
        return lambdaService.getVikingIdsArray();
    }

    @GetMapping("/ids/max")
    @Operation(summary = "Найти максимальный ID в массиве Integer с ID созданных викингов")
    public ResponseEntity<Integer> maxId() {
        return lambdaService.findMaxVikingId()
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.noContent().<Integer>build());
    }

    @GetMapping("/ids/even")
    @Operation(summary = "Получить все чётные ID из массива Integer с ID созданных викингов")
    public List<Integer> evenIds() {
        return lambdaService.findEvenVikingIds();
    }
}
