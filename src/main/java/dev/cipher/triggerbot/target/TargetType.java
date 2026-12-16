// Java 21 | TargetType.java | port of ISHODNIK target/TargetType
package dev.cipher.triggerbot.target;

public enum TargetType {
    PLAYER("Игроки"),
    MOB("Мобы"),
    ANIMAL("Животные"),
    STAND("Стойки для брони");

    private final String target_name;

    TargetType(String target_name) {
        this.target_name = target_name;
    }

    public String target_name() {
        return target_name;
    }
}
