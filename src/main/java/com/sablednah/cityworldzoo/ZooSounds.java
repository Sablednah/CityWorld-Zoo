package com.sablednah.cityworldzoo;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;

/**
 * The animals' own sound events. Each is defined in {@code assets/cityworld_zoo/sounds.json}, where its takes
 * are either files under {@code assets/cityworld_zoo/sounds/} (credited in {@code sounds/credits.md}) or
 * vanilla sound events borrowed by reference. A species whose sounds are still vanilla stand-ins names the
 * vanilla events directly in its class; it moves here when it gets takes of its own.
 */
public final class ZooSounds {

    /** A registered event and its id, read as the NeoForge lines read their holder: {@code get()}, {@code getId()}. */
    public record Sound(ResourceLocation id, SoundEvent event) {
        public SoundEvent get() { return event; }
        public ResourceLocation getId() { return id; }
    }

    public static final Sound ZEBRA_AMBIENT = sound("entity.zebra.ambient");
    public static final Sound ZEBRA_HURT = sound("entity.zebra.hurt");
    public static final Sound ZEBRA_DEATH = sound("entity.zebra.death");
    public static final Sound ZEBRA_ANGRY = sound("entity.zebra.angry");
    public static final Sound RHESUS_MACAQUE_AMBIENT = sound("entity.rhesus_macaque.ambient");
    public static final Sound RHESUS_MACAQUE_HURT = sound("entity.rhesus_macaque.hurt");
    public static final Sound RHESUS_MACAQUE_DEATH = sound("entity.rhesus_macaque.death");
    public static final Sound LION_AMBIENT = sound("entity.lion.ambient");
    public static final Sound LION_ANGRY = sound("entity.lion.angry");
    public static final Sound LION_HURT = sound("entity.lion.hurt");
    public static final Sound LION_DEATH = sound("entity.lion.death");
    public static final Sound TIGER_AMBIENT = sound("entity.tiger.ambient");
    public static final Sound TIGER_ANGRY = sound("entity.tiger.angry");
    public static final Sound TIGER_HURT = sound("entity.tiger.hurt");
    public static final Sound TIGER_DEATH = sound("entity.tiger.death");
    public static final Sound BROWN_BEAR_AMBIENT = sound("entity.brown_bear.ambient");
    public static final Sound GIRAFFE_AMBIENT = sound("entity.giraffe.ambient");
    public static final Sound GIRAFFE_EAT = sound("entity.giraffe.eat");
    public static final Sound ELEPHANT_AMBIENT = sound("entity.elephant.ambient");
    public static final Sound ELEPHANT_ANGRY = sound("entity.elephant.angry");
    public static final Sound ELEPHANT_HURT = sound("entity.elephant.hurt");
    public static final Sound ELEPHANT_DEATH = sound("entity.elephant.death");
    public static final Sound DEER_AMBIENT = sound("entity.deer.ambient");
    public static final Sound DEER_AMBIENT_BABY = sound("entity.deer.ambient_baby");
    public static final Sound DEER_HURT = sound("entity.deer.hurt");
    public static final Sound DEER_DEATH = sound("entity.deer.death");

    /** Every event, for the self-test to check against sounds.json. */
    public static java.util.List<Sound> all() {
        return java.util.List.of(ZEBRA_AMBIENT, ZEBRA_HURT, ZEBRA_DEATH, ZEBRA_ANGRY, RHESUS_MACAQUE_AMBIENT, RHESUS_MACAQUE_HURT, RHESUS_MACAQUE_DEATH,
                LION_AMBIENT, LION_ANGRY, LION_HURT, LION_DEATH, TIGER_AMBIENT, TIGER_ANGRY, TIGER_HURT, TIGER_DEATH,
                BROWN_BEAR_AMBIENT, GIRAFFE_AMBIENT, GIRAFFE_EAT, ELEPHANT_AMBIENT, ELEPHANT_ANGRY, ELEPHANT_HURT, ELEPHANT_DEATH,
                DEER_AMBIENT, DEER_AMBIENT_BABY, DEER_HURT, DEER_DEATH);
    }

    private static Sound sound(String id) {
        ResourceLocation name = ZooEntities.id(id);
        return new Sound(name, Registry.register(BuiltInRegistries.SOUND_EVENT, name, SoundEvent.createVariableRangeEvent(name)));
    }

    /** The events registered as this class loaded; ZooMod calls this as the mod starts so that it has. */
    public static void register() {
    }

    private ZooSounds() {}
}
