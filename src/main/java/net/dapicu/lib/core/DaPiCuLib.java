package net.dapicu.lib.core;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.core.Holder;
import net.dapicu.lib.core.sound.SoundAttributors;
import net.dapicu.lib.core.input.DLMouseHandler;
import net.dapicu.lib.core.config.internal.AppearanceConfig;
import net.dapicu.lib.core.commands.DaPiCuLibCommands;
import net.dapicu.lib.core.config.TickableOptions;
import net.dapicu.lib.core.config.internal.PerformanceConfig;
import net.dapicu.lib.core.hud.HudSpaces;
import net.dapicu.lib.core.keybinds.KeyBinds;
import net.dapicu.lib.core.mods.Mod;
import net.dapicu.lib.core.mods.ModEntryPointList;
import net.dapicu.lib.core.mods.data.ShieldStateDataTracker;
import net.dapicu.lib.core.mods.remote.ModUpdate;
import net.dapicu.lib.core.mods.remote.Changelog;
import net.dapicu.lib.core.mods.remote.ModUpdates;
import net.dapicu.lib.core.mods.remote.SupersededJars;
import net.dapicu.lib.core.network.ServerControlNetworking;
import net.dapicu.lib.core.network.ServerOptOuts;
import net.dapicu.lib.api.config.value.DLKeyMapping;
import net.dapicu.lib.core.gui.widget.options.types.CroppedTextureOptionWidget;
import net.dapicu.lib.core.gui.widget.options.types.TextureOptionWidget;
import net.dapicu.lib.core.gui.DLScreen;
import net.dapicu.lib.core.render.font.Fonts;
import net.dapicu.lib.core.render.texture.Icons;
import net.dapicu.lib.core.teams.GlobalTeams;
import net.dapicu.lib.core.toast.DLToast;
import net.dapicu.lib.core.utils.log.DLLogger;
import net.dapicu.lib.core.toast.DLToastManager;
import net.dapicu.lib.api.config.option.OptionChangeLogger;
import net.dapicu.lib.api.config.value.OfflineRegistries;
import net.dapicu.lib.core.config.serialization.FavoriteColors;
import net.dapicu.lib.api.render.PreviewEntities;
import net.dapicu.lib.core.render.perf.PanelWarmup;
import net.dapicu.lib.core.mods.remote.SuggestedMods;
import net.dapicu.lib.core.config.internal.ChangelogConfig;
import net.dapicu.lib.core.config.internal.LogsConfig;
import net.dapicu.lib.core.config.internal.UpdateConfig;
import net.fabricmc.loader.api.ModContainer;
import net.minecraft.client.Minecraft;
import org.jetbrains.annotations.Nullable;

import java.nio.file.Path;
import java.util.List;

public final class DaPiCuLib {
    private static final DLLogger LOGGER = new DLLogger();
    private static final float LAUNCH_NOTICE_SECONDS = 10f;
    private static final float INSTALL_NOTICE_SECONDS = 12f;
    private static volatile DaPiCuLib instance;
    private final SoundAttributors soundAttributors;
    private final OptionChangeLogger optionChangeLogger;
    private final OfflineRegistries offlineRegistries;
    private final FavoriteColors favoriteColors;
    private final PreviewEntities previewEntities;
    private final PanelWarmup panelWarmup;
    private final Changelog changelog;
    private final SuggestedMods suggestedMods;
    private final ChangelogConfig changelogPage;
    private final LogsConfig logsPage;
    private final UpdateConfig updatePage;
    private final ShieldStateDataTracker shieldStateData;
    private final ModEntryPointList modEntryPointList;
    private final TickableOptions tickableOptions;
    private final DLToastManager toastManager;
    private final GlobalTeams globalTeams;
    private final AppearanceConfig appearancePage;
    private final PerformanceConfig performancePage;
    private final KeyBinds keyBinds;
    private final HudSpaces hudSpaces;
    private final ModUpdates modUpdates;
    private final ServerOptOuts serverOptOuts;
    private final ServerControlNetworking serverControl;
    private final DLMouseHandler mouseHandler;
    private boolean updateChecksRegistered;

    private DaPiCuLib() {
        instance = this;
        this.soundAttributors = new SoundAttributors();
        this.optionChangeLogger = new OptionChangeLogger();
        this.offlineRegistries = new OfflineRegistries();
        this.favoriteColors = new FavoriteColors();
        this.previewEntities = new PreviewEntities();
        this.panelWarmup = new PanelWarmup();
        this.changelog = new Changelog();
        this.suggestedMods = new SuggestedMods();
        this.changelogPage = new ChangelogConfig();
        this.logsPage = new LogsConfig();
        this.updatePage = new UpdateConfig();
        this.shieldStateData = new ShieldStateDataTracker();
        this.modEntryPointList = new ModEntryPointList();
        this.tickableOptions = new TickableOptions();
        this.toastManager = new DLToastManager();
        this.globalTeams = new GlobalTeams();
        this.appearancePage = new AppearanceConfig();
        this.performancePage = new PerformanceConfig();
        this.keyBinds = new KeyBinds();
        this.hudSpaces = new HudSpaces();
        this.modUpdates = new ModUpdates();
        this.serverOptOuts = new ServerOptOuts();
        this.serverControl = new ServerControlNetworking(this.serverOptOuts);
        this.mouseHandler = new DLMouseHandler();
    }

    public void onInitializeClient() {
        this.loadConfigs();
        this.registerHudSpaces();
        this.tickableOptions.collect(this.modEntryPointList);
        this.tickableOptions.add(this.appearancePage::config);
        this.registerServerControl();
        this.registerUpdateChecks();
    }

    public void onClientReady() {
        Fonts.load();
        Fonts.warm(DLScreen.uiScaleFactor());
    }

    public void onClientTickEnd(final Minecraft minecraft) {
        this.tickableOptions.tick();
        this.serverControl.tick();
    }

    public void onClientStopping() {
        this.globalTeams.save();
        this.appearancePage.save();
        this.keyBinds.save();
        this.hudSpaces.save();
        this.modEntryPointList.saveModConfigs();
    }

    public void onKeyInput(final int code, final int action, final int scancode) {
        DLKeyMapping.handleLocalKey(code, action, scancode);
    }

    public void onFileDrop(final List<Path> files) {
        TextureOptionWidget.handleFileDrop(files);
        CroppedTextureOptionWidget.handleFileDrop(files);
    }

    public void onJoinedServer() {
        this.serverControl.onJoinedServer();
    }

    public void onLeftServer() {
        this.serverControl.onLeftServer();
        this.shieldStateData.clear();
        this.soundAttributors.clear();
    }

    public void onSoundEvent(final Holder<SoundEvent> sound, final double x, final double y, final double z) {
        if (Minecraft.getInstance().isSameThread()) {
            this.soundAttributors.onSound(sound, x, y, z);
        }
    }

    public void onLocalPlayerTick() {
        this.soundAttributors.tick();
        this.shieldStateData.tick();
    }

    private void loadConfigs() {
        DLKeyMapping.attachPending();
        this.modEntryPointList.retrieve();
        this.globalTeams.config();
        this.appearancePage.config();
        if (DaPiCuLibConstants.DEV_BUILD) {
            this.performancePage.config();
        }
        this.modEntryPointList.loadModConfigs();
        this.keyBinds.config();
        DaPiCuLibCommands.register();
    }

    private void registerHudSpaces() {
        for (final Mod mod : this.modEntryPointList.getMods()) {
            final ModContainer container = mod.getContainer();
            if (mod.hasConfig() && container != null) {
                this.hudSpaces.registerFrom(container.getMetadata().getId(), mod.getConfig());
            }
        }
        this.hudSpaces.warnUnregistered();
    }

    private void registerServerControl() {
        for (final Mod mod : this.modEntryPointList.getMods()) {
            this.serverOptOuts.register(mod);
        }
        this.serverControl.register();
    }

    private void registerUpdateChecks() {
        this.modUpdates.library();
        for (final Mod mod : this.modEntryPointList.getMods()) {
            final ModContainer container = mod.getContainer();
            if (container != null && (!mod.hasConfig() || mod.getConfig().checksForUpdates())) {
                this.modUpdates.registerIfPublished(container.getMetadata().getId());
            }
        }
        SupersededJars.sweepAsync(this.modUpdates.trackedIds());
        this.modUpdates.onInstallFinished(this::notifyInstalled);
        this.updateChecksRegistered = true;
        this.applyUpdateChecks();
    }

    public void applyUpdateChecks() {
        if (!this.updateChecksRegistered) {
            return;
        }
        if (this.appearancePage.checksForUpdates()) {
            this.modUpdates.checkAll(this::notifyOutdated);
            this.changelog.ensureLoaded();
        } else {
            this.modUpdates.stopChecking();
        }
    }

    private void notifyInstalled(final ModUpdate update) {
        if (update.installState() == ModUpdate.Install.FAILED) {
            this.toastManager.submit(DLToast.of(update.displayName() + " could not be updated", update.installError().isBlank() ? "The download or the file swap did not go through." : update.installError())
                .icon(Icons.UPDATE)
                .id("dapiculib:update-install:" + update.modId())
                .seconds(INSTALL_NOTICE_SECONDS)
                .error());
            return;
        }
        if (update.installState() != ModUpdate.Install.DONE) {
            return;
        }
        this.toastManager.submit(DLToast.of("Restart to finish updating " + update.displayName(), update.displayName() + " " + update.latestVersion() + " is ready and loads the next time you launch the game.")
            .icon(Icons.UPDATE)
            .id("dapiculib:update-install:" + update.modId())
            .seconds(INSTALL_NOTICE_SECONDS)
            .success());
    }

    private void notifyOutdated(final ModUpdate update) {
        this.toastManager.submit(DLToast.of(update.displayName() + " " + update.latestVersion() + " is out", "You have " + update.currentVersion() + ". Open the DaPiCuLib panel to install it.")
            .icon(Icons.UPDATE)
            .id("dapiculib:update:" + update.modId())
            .seconds(LAUNCH_NOTICE_SECONDS)
            .info());
    }

    public static DLLogger getLogger() {
        return LOGGER;
    }

    public static DaPiCuLib getInstance() {
        final DaPiCuLib existing = instance;
        if (existing != null) {
            return existing;
        }
        synchronized (DaPiCuLib.class) {
            if (instance == null) {
                new DaPiCuLib();
            }
            return instance;
        }
    }

    public static @Nullable DaPiCuLib getInstanceOrNull() {
        return instance;
    }

    public SoundAttributors getSoundAttributors() {
        return this.soundAttributors;
    }

    public OptionChangeLogger getOptionChangeLogger() {
        return this.optionChangeLogger;
    }

    public OfflineRegistries getOfflineRegistries() {
        return this.offlineRegistries;
    }

    public FavoriteColors getFavoriteColors() {
        return this.favoriteColors;
    }

    public PreviewEntities getPreviewEntities() {
        return this.previewEntities;
    }

    public PanelWarmup getPanelWarmup() {
        return this.panelWarmup;
    }

    public Changelog getChangelog() {
        return this.changelog;
    }

    public SuggestedMods getSuggestedMods() {
        return this.suggestedMods;
    }

    public ChangelogConfig getChangelogPage() {
        return this.changelogPage;
    }

    public LogsConfig getLogsPage() {
        return this.logsPage;
    }

    public UpdateConfig getUpdatePage() {
        return this.updatePage;
    }

    public DLToastManager getToastManager() {
        return this.toastManager;
    }

    public DLMouseHandler getMouseHandler() {
        return this.mouseHandler;
    }

    public ShieldStateDataTracker getShieldStateData() {
        return this.shieldStateData;
    }

    public ModEntryPointList getModEntryPointList() {
        return this.modEntryPointList;
    }

    public GlobalTeams getGlobalTeams() {
        return this.globalTeams;
    }

    public AppearanceConfig getAppearancePage() {
        return this.appearancePage;
    }

    public PerformanceConfig getPerformancePage() {
        return this.performancePage;
    }

    public KeyBinds getKeyBinds() {
        return this.keyBinds;
    }

    public HudSpaces getHudSpaces() {
        return this.hudSpaces;
    }

    public ModUpdates getModUpdates() {
        return this.modUpdates;
    }

    public ServerOptOuts getServerOptOuts() {
        return this.serverOptOuts;
    }
}
