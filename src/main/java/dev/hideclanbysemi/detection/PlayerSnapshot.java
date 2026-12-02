package dev.hideclanbysemi.detection;

import java.util.UUID;

public record PlayerSnapshot(
    UUID uuid,
    String name,
    String team,
    String prefix,
    String suffix,
    String tab,
    String nametag) {}
