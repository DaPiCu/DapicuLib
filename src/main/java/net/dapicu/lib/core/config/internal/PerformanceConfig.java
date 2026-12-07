package net.dapicu.lib.core.config.internal;

import net.dapicu.lib.api.config.Config;
import net.dapicu.lib.api.config.option.Category;
import net.dapicu.lib.api.config.option.OptionGroup;
import net.dapicu.lib.api.config.option.Options;
import net.dapicu.lib.core.render.perf.PerformanceMonitorWindow;
import net.dapicu.lib.api.config.PathUtils;

public final class PerformanceConfig {
    public static final String CATEGORY = "Performance";
    private Config config;

    public Config config() {
        if (this.config == null) {
            this.config = Config.builder()
                .path(PathUtils.ofLibraryDir("dapiculib"))
                .sharedFile()
                .category(Category.builder(CATEGORY)
                    .library()
                    .group(OptionGroup.builder("Profiling")
                        .option(Options.ofButton("Performance Monitor", () -> PerformanceMonitorWindow.get().toggle()).build())
                        .build())
                    .build())
                .build();
        }
        return this.config;
    }
}
