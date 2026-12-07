package net.dapicu.lib.core.keybinds;

import net.dapicu.lib.api.config.Config;
import net.dapicu.lib.api.config.option.Category;
import net.dapicu.lib.api.config.option.OptionGroup;
import net.dapicu.lib.api.config.option.Options;
import net.dapicu.lib.api.config.value.DLKeyMapping;
import net.dapicu.lib.api.config.PathUtils;
import com.mojang.blaze3d.platform.InputConstants;
import net.dapicu.lib.core.platform.DLKeys;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public final class KeyBinds {
    public static final String CATEGORY = "Key Binds";
    private final List<DLKeyMapping> registry = new ArrayList<>();
    private Config config;
    private int revision;
    private int builtRevision = -1;
    private Language builtLanguage;

    public void register(final DLKeyMapping keymapping) {
        this.registry.add(keymapping);
        this.revision++;
    }

    public void unregister(final DLKeyMapping keymapping) {
        if (this.registry.remove(keymapping)) {
            this.revision++;
        }
    }

    public boolean hasAny() {
        return !this.registry.isEmpty();
    }

    public List<String> conflictsFor(final DLKeyMapping keymapping) {
        if (keymapping == null || keymapping.isUnbound()) {
            return List.of();
        }
        final InputConstants.Key key = keymapping.currentKey();
        if (key == null || key.equals(InputConstants.UNKNOWN)) {
            return List.of();
        }
        final Set<String> names = new LinkedHashSet<>();
        for (final DLKeyMapping other : this.registry) {
            if (other != keymapping && !other.isUnbound() && key.equals(other.currentKey())) {
                names.add(other.name());
            }
        }
        final Minecraft client = Minecraft.getInstance();
        if (client != null && client.options != null) {
            for (final KeyMapping mapping : client.options.keyMappings) {
                if (mapping == null || mapping.isUnbound() || !key.equals(DLKeys.boundKey(mapping)) || this.isOurs(mapping)) {
                    continue;
                }
                names.add(Component.translatable(mapping.getName()).getString());
            }
        }
        return List.copyOf(names);
    }

    private boolean isOurs(final KeyMapping mapping) {
        for (final DLKeyMapping keymapping : this.registry) {
            if (keymapping.wraps(mapping)) {
                return true;
            }
        }
        return false;
    }

    public Config config() {
        final Language language = Language.getInstance();
        if (this.config != null && this.builtRevision == this.revision && this.builtLanguage == language) {
            return this.config;
        }
        if (this.config != null) {
            this.config.save();
        }
        final Config rebuilt = this.build();
        rebuilt.load();
        this.config = rebuilt;
        this.builtRevision = this.revision;
        this.builtLanguage = language;
        return this.config;
    }

    public void save() {
        if (this.config != null) {
            this.config().save();
        }
    }

    private Config build() {
        final Category.Builder category = Category.builder(CATEGORY).library();
        final Set<String> categories = new LinkedHashSet<>();
        for (final DLKeyMapping keymapping : this.registry) {
            categories.add(keymapping.category());
        }
        for (final String groupName : categories) {
            final OptionGroup.Builder group = OptionGroup.builder(translated(groupName));
            for (final DLKeyMapping keymapping : this.registry) {
                if (keymapping.category().equals(groupName)) {
                    group.option(Options.ofKeybind(translated(keymapping.name()), keymapping).saveKey(keymapping.name()).build());
                }
            }
            category.group(group.build());
        }
        return Config.builder().path(PathUtils.ofLibraryDir("dapiculib")).sharedFile().category(category.build()).build();
    }

    private static String translated(final String key) {
        return Component.translatable(key).getString();
    }
}
