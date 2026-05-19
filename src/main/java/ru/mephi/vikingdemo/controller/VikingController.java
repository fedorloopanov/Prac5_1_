package ru.mephi.vikingdemo.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.mephi.vikingdemo.model.Viking;
import ru.mephi.vikingdemo.service.VikingService;

import java.util.List;

@RestController
@RequestMapping("/api/vikings")
@Tag(name = "Vikings", description = "Операции с викингами")
public class VikingController {

    private final VikingService vikingService;
    private final VikingListener vikingListener;

    @Autowired
    public VikingController(VikingService vikingService, VikingListener vikingListener) {
        this.vikingService = vikingService;
        this.vikingListener = vikingListener;
    }

    @GetMapping
    @Operation(summary = "Получить список созданных викингов", operationId = "getAllVikings")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Список успешно получен")
    })
    public List<Viking> getAllVikings() {
        return vikingService.findAll();
    }

    @GetMapping("/test")
    @Operation(summary = "Получить список тестовых викингов", operationId = "getTest")
    public List<String> test() {
        return List.of("Ragnar", "Bjorn");
    }

    @PostMapping
    @Operation(summary = "Добавить конкретного викинга", operationId = "createViking")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Викинг успешно добавлен"),
            @ApiResponse(responseCode = "400", description = "Некорректные данные")
    })
    public ResponseEntity<Viking> createViking(@Valid @RequestBody Viking request) {
        Viking created = vikingService.createViking(request);
        vikingListener.addViking(created);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PostMapping("/generate/{count}")
    @Operation(
            summary = "Массово сгенерировать случайных викингов",
            description = "Метод вызывается пользователем и создаёт count случайных викингов через фабрику и лямбда-операции",
            operationId = "generateRandomVikings"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Викинги успешно сгенерированы"),
            @ApiResponse(responseCode = "400", description = "Некорректное количество")
    })
    public ResponseEntity<List<Viking>> generateRandomVikings(@PathVariable int count) {
        List<Viking> created = vikingService.generateRandomVikings(count);
        vikingListener.addVikings(created);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Полностью перезаписать параметры конкретного викинга", operationId = "updateViking")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Викинг успешно обновлен"),
            @ApiResponse(responseCode = "400", description = "Некорректные данные"),
            @ApiResponse(responseCode = "404", description = "Викинг не найден")
    })
    public ResponseEntity<Viking> updateViking(@PathVariable Integer id, @Valid @RequestBody Viking request) {
        return vikingService.updateViking(id, request)
                .map(updated -> {
                    vikingListener.updateViking(updated);
                    return ResponseEntity.ok(updated);
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Удалить конкретного викинга", operationId = "deleteViking")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Викинг успешно удален"),
            @ApiResponse(responseCode = "404", description = "Викинг не найден")
    })
    public ResponseEntity<Void> deleteViking(@PathVariable Integer id) {
        boolean deleted = vikingService.deleteViking(id);
        if (!deleted) {
            return ResponseEntity.notFound().build();
        }
        vikingListener.removeViking(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/post")
    @Operation(summary = "Добавить случайного викинга", operationId = "addNewViking")
    public ResponseEntity<Viking> addViking() {
        Viking created = vikingService.createRandomViking();
        vikingListener.addViking(created);
        return ResponseEntity.ok(created);
    }
}
