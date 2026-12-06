package p455w0rd.danknull.integration;

import java.util.function.Predicate;

import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.ModContainer;
import cpw.mods.fml.common.versioning.ArtifactVersion;
import cpw.mods.fml.common.versioning.VersionParser;
import cpw.mods.fml.common.versioning.VersionRange;

public enum Mods {

    WAILA("Waila"),
    NEI("NotEnoughItems"),

    ;

    public final String modid;
    private final Predicate<ModContainer> modPredicate;
    private Boolean loaded;

    Mods(String modid) {
        this(modid, mod -> true);
    }

    Mods(String modid, Predicate<ModContainer> predicate) {
        this.modid = modid;
        this.modPredicate = predicate;
    }

    public boolean isLoaded() {
        if (loaded != null) return loaded;
        ModContainer mod = Loader.instance()
            .getIndexedModList()
            .get(modid);
        if (mod == null) return loaded = false;
        return loaded = Loader.isModLoaded(modid) && modPredicate.test(mod);
    }

    public static Predicate<ModContainer> versionMatches(String range) {
        VersionRange versionRange = VersionParser.parseRange(range);
        return mod -> {
            ArtifactVersion modVersion = mod.getProcessedVersion();
            return versionRange.containsVersion(modVersion);
        };
    }
}
