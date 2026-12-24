package com.sablednah.cityworldzoo;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import net.fabricmc.loader.api.FabricLoader;

/**
 * Server-owner dials, {@code config/cityworld_zoo-common.toml}: the file, sections and keys the NeoForge lines have.
 * Fabric has no config of its own, so this class reads and writes the file itself ({@link #load}): as the game
 * starts, and again each time a server or a single-player world starts. Spawning is applied when a world's biomes are
 * built, from what was last read (so a change to it wants a restart); behaviour is read from the latest load.
 *
 * <p>Natural spawns are per species: on or off, a weight against the biome's other creatures (a cow is 8,
 * a horse 5), a herd size, and the biomes as a list of biome ids or {@code #tags}. The defaults put each
 * animal where it lives: savanna for giraffe, zebra, lion and elephant; jungle for tiger and macaque;
 * forest and taiga for deer; taiga for the bear.</p>
 *
 * <p>The file is the small part of TOML this needs: {@code [section.subsection]} headers, and {@code key = value}
 * lines whose value is {@code true}/{@code false}, a whole number, or a list of quoted strings. A missing or unreadable
 * value takes its default, a number outside its range is brought into it, and the file is then written again whole.</p>
 */
public final class ZooConfig {

    /** Every value, in the order the file lists them. */
    private static final List<Value<?>> VALUES = new ArrayList<>();
    private static final Map<String, String> SECTION_COMMENTS = new LinkedHashMap<>();

    /** One setting: where it is in the file, its default, and what was last read. */
    public abstract static class Value<T> {
        final String section, key, comment;
        final T fallback;
        volatile T value;

        Value(String section, String key, T fallback, String comment) {
            this.section = section;
            this.key = key;
            this.fallback = fallback;
            this.comment = comment;
            this.value = fallback;
            VALUES.add(this);
        }

        public T get() {
            return this.value;
        }

        /** The value a file's text stands for, or null when it is not one. */
        abstract T parse(String text);

        String write(T value) {
            return String.valueOf(value);
        }

        void describe(StringBuilder out, String indent) {
        }
    }

    public static final class BooleanValue extends Value<Boolean> {
        BooleanValue(String section, String key, boolean fallback, String comment) {
            super(section, key, fallback, comment);
        }

        @Override
        Boolean parse(String text) {
            return text.equals("true") ? Boolean.TRUE : text.equals("false") ? Boolean.FALSE : null;
        }
    }

    public static final class IntValue extends Value<Integer> {
        final int min, max;

        IntValue(String section, String key, int fallback, int min, int max, String comment) {
            super(section, key, fallback, comment);
            this.min = min;
            this.max = max;
        }

        @Override
        Integer parse(String text) {
            try {
                return Math.max(this.min, Math.min(this.max, Integer.parseInt(text.replace("_", ""))));
            } catch (NumberFormatException e) {
                return null;
            }
        }

        @Override
        void describe(StringBuilder out, String indent) {
            out.append(indent).append("# Default: ").append(this.fallback).append('\n');
            out.append(indent).append("# Range: ").append(this.min).append(" ~ ").append(this.max).append('\n');
        }
    }

    public static final class ListValue extends Value<List<? extends String>> {
        ListValue(String section, String key, List<String> fallback, String comment) {
            super(section, key, fallback, comment);
        }

        @Override
        List<? extends String> parse(String text) {
            if (!text.startsWith("[") || !text.endsWith("]"))
                return null;
            List<String> out = new ArrayList<>();
            String body = text.substring(1, text.length() - 1);
            int i = 0;
            while (i < body.length()) {
                char c = body.charAt(i);
                if (c == '"' || c == '\'') {
                    int end = body.indexOf(c, i + 1);
                    if (end < 0)
                        return null;
                    out.add(body.substring(i + 1, end));
                    i = end + 1;
                } else if (c == ',' || Character.isWhitespace(c))
                    i++;
                else
                    return null; // a bare word: not a list of strings
            }
            return List.copyOf(out);
        }

        @Override
        String write(List<? extends String> value) {
            StringBuilder out = new StringBuilder("[");
            for (String s : value)
                out.append(out.length() > 1 ? ", " : "").append('"').append(s).append('"');
            return out.append(']').toString();
        }
    }

    public record Spawn(BooleanValue enabled, IntValue weight, IntValue minHerd, IntValue maxHerd, ListValue biomes) {}

    public static final BooleanValue NATURAL_SPAWNS;
    public static final Map<String, Spawn> SPAWNS;
    public static final BooleanValue HUNT;
    public static final IntValue HUNT_INTERVAL;
    public static final IntValue HUNT_REST;
    public static final BooleanValue PROTECT_YOUNG;
    public static final IntValue PROTECT_RANGE;

    static {
        SECTION_COMMENTS.put("spawns", "Natural spawning in ordinary worlds. CityWorld's zoos and a pack's own spawns are separate from this.");
        NATURAL_SPAWNS = new BooleanValue("spawns", "natural", true,
                "Spawn the animals naturally at all. Off, they only come from zoos, eggs and whatever spawns them on purpose.");
        Map<String, Spawn> spawns = new LinkedHashMap<>();
        spawn(spawns, "giraffe", 6, 2, 4, List.of("#minecraft:is_savanna"));
        spawn(spawns, "zebra", 8, 3, 6, List.of("#minecraft:is_savanna"));
        spawn(spawns, "lion", 2, 1, 3, List.of("#minecraft:is_savanna"));
        spawn(spawns, "elephant", 2, 1, 3, List.of("#minecraft:is_savanna"));
        spawn(spawns, "tiger", 3, 1, 2, List.of("#minecraft:is_jungle"));
        spawn(spawns, "rhesus_macaque", 6, 3, 6, List.of("#minecraft:is_jungle"));
        spawn(spawns, "deer", 8, 2, 5, List.of("#minecraft:is_forest", "#minecraft:is_taiga"));
        spawn(spawns, "brown_bear", 3, 1, 2, List.of("#minecraft:is_taiga"));
        SPAWNS = Map.copyOf(spawns);

        SECTION_COMMENTS.put("behaviour", "What the animals do to each other and to you.");
        HUNT = new BooleanValue("behaviour", "hunt", true, "Lions hunt zebras, deer and farm animals; tigers hunt deer, macaques and farm animals.");
        HUNT_INTERVAL = new IntValue("behaviour", "huntInterval", 1200, 20, 72000,
                "How keen a hunter is: on average one hunt starts per this many ticks of having prey in view (20 ticks a second).");
        HUNT_REST = new IntValue("behaviour", "huntRest", 6000, 0, 72000, "Ticks a predator rests after a kill before it hunts again.");
        PROTECT_YOUNG = new BooleanValue("behaviour", "protectYoung", true, "Lions, tigers and bears attack a player who comes near their cub, as a polar bear does.");
        PROTECT_RANGE = new IntValue("behaviour", "protectRange", 8, 1, 32, "How near to a cub (blocks) is too near.");
    }

    private static void spawn(Map<String, Spawn> into, String id, int weight, int min, int max, List<String> biomes) {
        String section = "spawns." + id;
        into.put(id, new Spawn(
                new BooleanValue(section, "enabled", true, null),
                new IntValue(section, "weight", weight, 0, 1000, "Spawn weight against the biome's other creatures."),
                new IntValue(section, "minHerd", min, 1, 32, "Herd size when a group spawns."),
                new IntValue(section, "maxHerd", max, 1, 32, null),
                new ListValue(section, "biomes", biomes, "Biome ids or #tags it spawns in.")));
    }

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve(ZooMod.MODID + "-common.toml");
    }

    /** Read the file; write it back whole when it was missing, or a value was missing, unreadable or out of range. */
    public static synchronized void load() {
        Path file = file();
        boolean rewrite = !Files.exists(file);
        try {
            Map<String, String> read = rewrite ? Map.of() : read(Files.readAllLines(file, StandardCharsets.UTF_8));
            for (Value<?> v : VALUES)
                rewrite |= !take(v, read.get(v.section + "." + v.key));
            if (rewrite) {
                Files.createDirectories(file.getParent());
                Files.writeString(file, write(), StandardCharsets.UTF_8);
            }
        } catch (IOException | RuntimeException e) {
            ZooMod.LOGGER.error("CityWorld: Zoo: could not read or write {}; using what was read so far", file, e);
        }
    }

    /** Set a value from the file's text. False when the text is missing, not a value, or was brought into range. */
    private static <T> boolean take(Value<T> v, String text) {
        if (text == null)
            return false;
        T parsed = v.parse(text);
        if (parsed == null) {
            ZooMod.LOGGER.warn("CityWorld: Zoo: {}.{} = {} is not understood; using {}", v.section, v.key, text, v.write(v.fallback));
            v.value = v.fallback;
            return false;
        }
        v.value = parsed;
        return v.write(parsed).equals(text) || !(v instanceof IntValue);
    }

    /** {@code section.key} to the value's text. A list may run over several lines. */
    private static Map<String, String> read(List<String> lines) {
        Map<String, String> out = new LinkedHashMap<>();
        String section = "";
        for (int n = 0; n < lines.size(); n++) {
            String line = lines.get(n).strip();
            if (line.isEmpty() || line.startsWith("#"))
                continue;
            if (line.startsWith("[") && line.endsWith("]") && !line.contains("=")) {
                section = line.substring(1, line.length() - 1).strip();
                continue;
            }
            int eq = line.indexOf('=');
            if (eq < 0)
                continue;
            StringBuilder value = new StringBuilder(line.substring(eq + 1).strip());
            while (value.length() > 0 && value.charAt(0) == '[' && value.charAt(value.length() - 1) != ']' && n + 1 < lines.size())
                value.append(' ').append(lines.get(++n).strip());
            out.put(section + "." + line.substring(0, eq).strip(), value.toString());
        }
        return out;
    }

    private static String write() {
        StringBuilder out = new StringBuilder();
        String section = "";
        for (Value<?> v : VALUES) {
            String indent = "\t".repeat(v.section.split("\\.").length);
            if (!v.section.equals(section)) {
                section = v.section;
                String headerIndent = indent.substring(1);
                if (out.length() > 0)
                    out.append('\n');
                String about = SECTION_COMMENTS.get(section);
                if (about != null)
                    out.append(headerIndent).append('#').append(about).append('\n');
                out.append(headerIndent).append('[').append(section).append("]\n");
            }
            line(out, v, indent);
        }
        return out.toString();
    }

    private static <T> void line(StringBuilder out, Value<T> v, String indent) {
        if (v.comment != null)
            out.append(indent).append('#').append(v.comment).append('\n');
        v.describe(out, indent);
        out.append(indent).append(v.key).append(" = ").append(v.write(v.value)).append('\n');
    }

    private ZooConfig() {}
}
