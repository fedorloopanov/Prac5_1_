package ru.mephi.vikingdemo.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.Arrays;

@Schema(description = "Форма бороды викинга")
public enum BeardStyle {
    SHORT("Short"),
    LONG("Long"),
    BRAIDED("Braided"),
    FORKED("Forked"),
    NONE("None");

    private final String value;

    BeardStyle(String value) {
        this.value = value;
    }

    @JsonValue
    public String getValue() {
        return value;
    }

    @JsonCreator
    public static BeardStyle fromValue(String value) {
        return Arrays.stream(values())
                .filter(item -> item.value.equalsIgnoreCase(value))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown beard style: " + value));
    }

    @Override
    public String toString() {
        return value;
    }
}
