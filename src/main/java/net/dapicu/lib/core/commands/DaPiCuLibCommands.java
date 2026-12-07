package net.dapicu.lib.core.commands;

import net.dapicu.lib.core.platform.DLClient;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.CommandContext;
import net.dapicu.lib.core.DaPiCuLib;
import net.dapicu.lib.core.DaPiCuLibConstants;
import net.dapicu.lib.core.gui.DaPiCuLibPanelScreen;
import net.dapicu.lib.core.hud.HudEditScreen;
import net.dapicu.lib.core.network.ServerOptOut;
import net.dapicu.lib.core.network.ServerOptOuts;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;

import java.util.List;

public final class DaPiCuLibCommands {
    private static final String TITLE = "DaPiCuLib";
    private static final TextColor PASTEL_PINK = TextColor.fromRgb(0xFFB6C1);

    private DaPiCuLibCommands() {
    }

    public static void register() {
        DaPiCuLibClientCommands.register(DaPiCuLibConstants.NAMESPACE, root ->
                root.executes(DaPiCuLibCommands::openPanel)
                        .then(DaPiCuLibClientCommands.literal("server")
                                .executes(DaPiCuLibCommands::listServerOptOuts)
                        )
        );
    }

    private static int listServerOptOuts(final CommandContext<FabricClientCommandSource> context) {
        final List<ServerOptOuts.Row> rows = DaPiCuLib.getInstance().getServerOptOuts().all();
        if (rows.isEmpty()) {
            send(context, Component.literal("No installed mod lets servers switch it off").withStyle(ChatFormatting.WHITE));
            return Command.SINGLE_SUCCESS;
        }
        send(context, Component.literal("Servers can switch off:").withStyle(ChatFormatting.GRAY));
        for (final ServerOptOuts.Row row : rows) {
            final ServerOptOut optOut = row.optOut();
            final MutableComponent line = Component.literal("  " + row.displayName()).withStyle(ChatFormatting.WHITE);
            if (optOut.allowsWholeMod()) {
                line.append(Component.literal(" [whole mod: ").withStyle(ChatFormatting.DARK_GRAY))
                    .append(stateLabel(optOut.isModDisabled()))
                    .append(Component.literal("]").withStyle(ChatFormatting.DARK_GRAY))
                    .append(reasonLabel(optOut.modReason()));
            }
            send(context, line);
            for (final String feature : optOut.features()) {
                send(context, Component.literal("    " + feature + " ").withStyle(ChatFormatting.GRAY).append(stateLabel(optOut.isFeatureDisabled(feature))).append(reasonLabel(optOut.featureReason(feature))));
            }
        }
        return Command.SINGLE_SUCCESS;
    }

    private static Component reasonLabel(final String reason) {
        return reason.isBlank() ? Component.empty() : Component.literal(" - " + reason).withStyle(ChatFormatting.DARK_GRAY);
    }

    private static Component stateLabel(final boolean disabled) {
        return disabled ? Component.literal("off (server)")
            .withStyle(ChatFormatting.RED) : Component.literal("on")
            .withStyle(ChatFormatting.GREEN);
    }

    private static int openPanel(final CommandContext<FabricClientCommandSource> context) {
        DLClient.schedule(() -> {
            final Screen parent = DLClient.screen();
            final DaPiCuLibPanelScreen panel = new DaPiCuLibPanelScreen(parent, TITLE);
            panel.openOnAllMods();
            DLClient.setScreen(panel);
        });
        return Command.SINGLE_SUCCESS;
    }

    private static int openHud(final CommandContext<FabricClientCommandSource> context) {
        if (!HudEditScreen.hasAnything()) {
            send(context, Component.literal("No mod has registered a HUD element to move.").withStyle(ChatFormatting.WHITE));
            return 0;
        }
        DLClient.schedule(() -> DLClient.setScreen(new HudEditScreen(DLClient.screen())));
        return Command.SINGLE_SUCCESS;
    }

    private static void send(final CommandContext<FabricClientCommandSource> context, final Component message) {
        context.getSource().sendFeedback(prefix().append(message));
    }

    private static MutableComponent prefix() {
        return Component.empty()
            .append(Component.literal(TITLE).withStyle(Style.EMPTY.withColor(PASTEL_PINK).withBold(true)))
            .append(Component.literal(" | ").withStyle(ChatFormatting.WHITE));
    }
}
