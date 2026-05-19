package ru.mephi.vikingdemo.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ru.mephi.vikingdemo.model.Viking;

import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.Arrays;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
public class VikingService {

    private static final int MIN_ID = 1;
    private static final int MAX_ID = 1000;

    private final CopyOnWriteArrayList<Viking> vikings = new CopyOnWriteArrayList<>();
    private final Integer[] vikingIds = new Integer[MAX_ID];
    private int vikingIdCount = 0;
    private final Random random = new Random();
    private final VikingFactory vikingFactory;

    @Autowired
    public VikingService(VikingFactory vikingFactory) {
        this.vikingFactory = vikingFactory;
    }

    public List<Viking> findAll() {
        return List.copyOf(vikings);
    }

    public synchronized Integer[] getVikingIdsArray() {
        return Arrays.copyOf(vikingIds, vikingIdCount);
    }

    public Viking createRandomViking() {
        Viking viking = vikingFactory.createRandomViking();
        return createViking(viking);
    }

    public List<Viking> generateRandomVikings(int count) {
        if (count < 1) {
            throw new IllegalArgumentException("Количество викингов должно быть положительным");
        }
        if (getVikingIdsArray().length + count > MAX_ID) {
            throw new IllegalArgumentException("Нельзя создать больше 1000 викингов с уникальными ID от 1 до 1000");
        }

        Supplier<Viking> randomVikingSupplier = () -> vikingFactory.createRandomViking();

        return Stream.generate(randomVikingSupplier)
                .limit(count)
                .map(viking -> createViking(viking))
                .collect(Collectors.toList());
    }

    public synchronized Viking createViking(Viking request) {
        Integer id = generateRandomId();
        Viking created = copyWithId(id, request);
        vikings.add(created);
        addVikingId(id);
        return created;
    }

    public synchronized Optional<Viking> updateViking(Integer id, Viking request) {
        for (int i = 0; i < vikings.size(); i++) {
            Viking current = vikings.get(i);
            if (current.id().equals(id)) {
                Viking updated = copyWithId(id, request);
                vikings.set(i, updated);
                return Optional.of(updated);
            }
        }
        return Optional.empty();
    }

    public synchronized boolean deleteViking(Integer id) {
        for (Viking current : vikings) {
            if (current.id().equals(id)) {
                boolean removed = vikings.remove(current);
                if (removed) {
                    removeVikingId(id);
                }
                return removed;
            }
        }
        return false;
    }

    private Integer generateRandomId() {
        if (vikingIdCount >= MAX_ID) {
            throw new IllegalStateException("Все ID из диапазона 1..1000 уже заняты");
        }

        Supplier<Integer> randomIdSupplier = () -> MIN_ID + random.nextInt(MAX_ID);
        Integer id = randomIdSupplier.get();

        while (isIdAssigned(id)) {
            id = randomIdSupplier.get();
        }

        return id;
    }

    private void addVikingId(Integer id) {
        vikingIds[vikingIdCount] = id;
        vikingIdCount++;
    }

    private void removeVikingId(Integer id) {
        for (int i = 0; i < vikingIdCount; i++) {
            if (vikingIds[i].equals(id)) {
                for (int j = i; j < vikingIdCount - 1; j++) {
                    vikingIds[j] = vikingIds[j + 1];
                }
                vikingIds[vikingIdCount - 1] = null;
                vikingIdCount--;
                return;
            }
        }
    }

    private boolean isIdAssigned(Integer id) {
        for (int i = 0; i < vikingIdCount; i++) {
            if (vikingIds[i].equals(id)) {
                return true;
            }
        }
        return false;
    }

    private Viking copyWithId(Integer id, Viking source) {
        return new Viking(
                id,
                source.name(),
                source.age(),
                source.heightCm(),
                source.hairColor(),
                source.beardStyle(),
                source.equipment()
        );
    }
}
