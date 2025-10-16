package uao.edu.co.scouts_project.badge.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum ProgressStatus {
    PENDIENTE,
    VALIDADA,
    RECHAZADA;

    @JsonCreator
    public static ProgressStatus fromString(String value) {
        if (value == null) return null;
        try {
            return ProgressStatus.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return null; // o lanzar excepción si prefieres fail-fast
        }
    }

    @JsonValue
    public String toValue() {
        return this.name();
    }
}
