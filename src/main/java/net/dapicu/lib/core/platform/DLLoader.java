package net.dapicu.lib.core.platform;

public final class DLLoader {
    private static final boolean NEOFORGE = detectNeoForge();

    private DLLoader() {
    }

    private static boolean detectNeoForge() {
        try {
            Class.forName("net.neoforged.fml.ModList", false, DLLoader.class.getClassLoader());
            return true;
        } catch (final ClassNotFoundException | LinkageError e) {
            return false;
        }
    }

    public static boolean isNeoForge() {
        return NEOFORGE;
    }

    public static String modrinthLoader() {
        return NEOFORGE ? "neoforge" : "fabric";
    }
}
