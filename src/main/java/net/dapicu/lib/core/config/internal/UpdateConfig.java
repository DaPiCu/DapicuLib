package net.dapicu.lib.core.config.internal;

import net.dapicu.lib.core.DaPiCuLib;
import net.dapicu.lib.api.config.Config;
import net.dapicu.lib.api.config.option.AvailabilityMode;
import net.dapicu.lib.api.config.option.Category;
import net.dapicu.lib.api.config.option.OptionDescription;
import net.dapicu.lib.api.config.option.OptionGroup;
import net.dapicu.lib.api.config.option.Options;
import net.dapicu.lib.core.mods.remote.ModUpdate;
import net.dapicu.lib.api.config.PathUtils;
import net.dapicu.lib.core.platform.DLClient;

public final class UpdateConfig {
    public static final String CATEGORY = "Update";
    private Config config;

    public Config config() {
        if (this.config == null) {
            final ModUpdate update = DaPiCuLib.getInstance().getModUpdates().library();
            final String blocked = update.blockedReason();
            this.config = Config.builder()
                .path(PathUtils.ofLibraryDir("dapiculib"))
                .sharedFile()
                .category(Category.builder(CATEGORY)
                    .library()
                    .group(OptionGroup.builder("DaPiCuLib " + update.latestVersion() + " is out")
                        .option(Options.ofButton("Install " + update.latestVersion(), update::installLatest)
                            .availability(() -> this.canInstall(update), blocked == null ? "Already installed" : blocked, AvailabilityMode.GRAY_OUT)
                            .description(OptionDescription.ofText(() -> this.installDescription(update)))
                            .build())
                        .option(Options.ofButton("View On Modrinth", () -> DLClient.openUri(update.pageUrl()))
                            .description(OptionDescription.ofText(() -> "Opens " + update.pageUrl() + " in your browser, to read the" + " full changelog or download it yourself."))
                            .build())
                        .build())
                    .build())
                .build();
        }
        return this.config;
    }

    boolean canInstall(final ModUpdate update) {
        return update.blockedReason() == null && update.installState() != ModUpdate.Install.DOWNLOADING && update.installState() != ModUpdate.Install.DONE;
    }

    String statusText(final ModUpdate update) {
        return switch (update.installState()) {
            case DOWNLOADING -> "Downloading...";
            case DONE -> "";
            case FAILED -> "That did not work: " + update.installError();
            case NONE -> "";
        };
    }

    String installDescription(final ModUpdate update) {
        final String status = this.statusText(update);
        if (!status.isEmpty()) {
            return status;
        }
        final String blocked = update.blockedReason();
        if (blocked != null) {
            return blocked;
        }
        final StringBuilder text = new StringBuilder("You are running ").append(update.currentVersion()).append('.');
        if (!update.changelog().isEmpty()) {
            text.append(' ').append(update.changelog());
        }
        text.append(" Downloads it into your mods folder; it loads the next time you start the game.");
        return text.toString();
    }
}
