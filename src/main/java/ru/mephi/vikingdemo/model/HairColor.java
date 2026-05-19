package ru.mephi.vikingdemo.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.Arrays;

@Schema(description = "Цвет волос викинга")
public enum HairColor {
    Blond("Blond"),
    Red("Red"),
    Brown("Brown"),
    Black("Black"),
    Gray("Gray");

    private final String value;

    HairColor(String value) {
        this.value = value;
    }

    @JsonValue
    public String getValue() {
        return value;
    }

    @JsonCreator
    public static HairColor fromValue(String value) {
        return Arrays.stream(values())
                .filter(item -> item.value.equalsIgnoreCase(value))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown hair color: " + value));
    }

    @Override
    public String toString() {
        return value;
    }
}
