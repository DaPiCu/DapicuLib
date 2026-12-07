package net.dapicu.lib.core.toast;

import net.dapicu.lib.api.hud.HudElement;
import net.dapicu.lib.core.render.texture.Icons;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.Nullable;

public final class DLToast {
    public static final float STICKY = 0f;
    static final float DEFAULT_SECONDS = 5f;
    private String title;
    private @Nullable String message;
    private @Nullable ToastIcon icon;
    private @Nullable ToastContent content;
    private ToastLevel level = ToastLevel.PLAIN;
    private @Nullable Integer accent;
    private float seconds = DEFAULT_SECONDS;
    private @Nullable Object id;
    private @Nullable Runnable onDismissed;
    private @Nullable ToastIcon resolvedIcon;
    private boolean iconResolved;

    private DLToast(final String title) {
        this.title = title == null ? "" : title;
    }

    public static DLToast of(final String title) {
        return new DLToast(title);
    }

    public static DLToast of(final String title, final String message) {
        return new DLToast(title).message(message);
    }

    public DLToast title(final String value) {
        this.title = value == null ? "" : value;
        return this;
    }

    public DLToast message(final @Nullable String value) {
        this.message = value == null || value.isBlank() ? null : value;
        return this;
    }

    public DLToast icon(final @Nullable ToastIcon value) {
        this.icon = value;
        this.iconResolved = false;
        return this;
    }

    public DLToast icon(final Icons.Icon value) {
        return this.icon(ToastIcon.glyph(value));
    }

    public DLToast icon(final Identifier texture, final int textureSize) {
        return this.icon(ToastIcon.texture(texture, textureSize));
    }

    public DLToast item(final String itemId) {
        return this.icon(ToastIcon.item(itemId));
    }

    public DLToast icon(final HudElement element) {
        return this.icon(ToastIcon.hud(element));
    }

    public DLToast content(final @Nullable ToastContent value) {
        this.content = value;
        return this;
    }

    public DLToast level(final ToastLevel value) {
        this.level = value == null ? ToastLevel.PLAIN : value;
        this.iconResolved = false;
        return this;
    }

    public DLToast info() {
        return this.level(ToastLevel.INFO);
    }

    public DLToast success() {
        return this.level(ToastLevel.SUCCESS);
    }

    public DLToast warning() {
        return this.level(ToastLevel.WARNING);
    }

    public DLToast error() {
        return this.level(ToastLevel.ERROR);
    }

    public DLToast accent(final @Nullable Integer argb) {
        this.accent = argb;
        return this;
    }

    public DLToast seconds(final float value) {
        this.seconds = Math.max(0f, value);
        return this;
    }

    public DLToast id(final @Nullable Object value) {
        this.id = value;
        return this;
    }

    public DLToast onDismissed(final @Nullable Runnable value) {
        this.onDismissed = value;
        return this;
    }

    public String getTitle() {
        return this.title;
    }

    public @Nullable String getMessage() {
        return this.message;
    }

    public @Nullable ToastIcon resolveIcon() {
        if (!this.iconResolved) {
            this.resolvedIcon = this.icon != null ? this.icon : this.level.icon();
            this.iconResolved = true;
        }
        return this.resolvedIcon;
    }

    public @Nullable ToastContent getContent() {
        return this.content;
    }

    public ToastLevel getLevel() {
        return this.level;
    }

    public int resolveAccent() {
        return this.accent != null ? this.accent : this.level.accent();
    }

    public float getSeconds() {
        return this.seconds;
    }

    public @Nullable Object getId() {
        return this.id;
    }

    public @Nullable Runnable getOnDismissed() {
        return this.onDismissed;
    }

    DLToast copy() {
        final DLToast copy = new DLToast(this.title);
        copy.message = this.message;
        copy.icon = this.icon;
        copy.content = this.content;
        copy.level = this.level;
        copy.accent = this.accent;
        copy.seconds = this.seconds;
        copy.id = this.id;
        copy.onDismissed = this.onDismissed;
        return copy;
    }
}
