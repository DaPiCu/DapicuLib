package net.dapicu.lib.core.integration;

import net.fabricmc.loader.api.FabricLoader;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Set;

public final class DaPiCuLibMixinPlugin implements IMixinConfigPlugin {
    private static final String MODMENU_MIXINS = "net.dapicu.lib.core.mixin.modmenu.";
    private boolean modMenuLoaded;
    // WalksyLib restyles Mod Menu itself (glass icons + its own background). Two libs doing that
    // in the same frame crash with "Can only blur once per frame", so we step aside when it is present.
    private boolean walksyLibLoaded;

    @Override
    public void onLoad(final String mixinPackage) {
        this.modMenuLoaded = FabricLoader.getInstance().isModLoaded("modmenu");
        this.walksyLibLoaded = FabricLoader.getInstance().isModLoaded("walksylib");
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(final String targetClassName, final String mixinClassName) {
        if (mixinClassName.startsWith(MODMENU_MIXINS)) {
            return this.modMenuLoaded && !this.walksyLibLoaded;
        }
        return true;
    }

    @Override
    public void acceptTargets(final Set<String> myTargets, final Set<String> otherTargets) {
    }

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(final String targetClassName, final ClassNode targetClass, final String mixinClassName, final IMixinInfo mixinInfo) {
    }

    @Override
    public void postApply(final String targetClassName, final ClassNode targetClass, final String mixinClassName, final IMixinInfo mixinInfo) {
    }
}
