package net.dapicu.lib.core.gui.widget.options.control;

import net.dapicu.lib.api.config.option.Option;

/**
 * Motion tuning for the liquid toggle switch (knob springs, stretch, lens look, track).
 * <p>
 * Reconstructed for DaPiCuLib: upstream WalksyLib 2.0.8 references this class but never
 * committed it. {@link #DEFAULT} reproduces the switch behaviour of the commit before
 * the refactor (WalksyLib 2.0.7 constants).
 */
public final class ToggleMotion {
    public static final ToggleMotion DEFAULT = new ToggleMotion();

    // Knob position spring
    public float dragStiffness = 300f;
    public float dragDamping = 34.6f;
    public float settleStiffness = 120f;
    public float settleDamping = 15f;

    // Glass material fade (solid knob <-> clear lens)
    public float materialIn = 40f;
    public float materialOut = 12f;

    // Knob size spring
    public float sizeStiffness = 400f;
    public float sizeDamping = 20f;
    public float sizeFollow = 40f;
    public boolean springRelease = false;
    public float releaseStiffness = 400f;
    public float releaseDamping = 20f;

    // Stretch while moving
    public float stretchStiffness = 150f;
    public float stretchDamping = 9f;
    public float stretchPerVelocity = 0.035f;
    public float maxStretch = 4f;
    public float minHeightScale = 0.8f;

    // Pressed shape (0 = use the knob's own width ratio)
    public float pressWidthRatio = 0f;
    public float pressShift = 0f;
    public float pressOutset = 3.5f;

    // Lens look multipliers (1 = unchanged)
    public float lensRefraction = 1f;
    public float lensRim = 1f;
    public float lensTint = 0f;
    public float releaseFrost = 0f;

    // Track
    public float trackFlip = 0.98f;
    public float trackColorSpeed = 14f;
    public float pressTrackDim = 0f;

    private ToggleMotion() {
    }

    /** Fresh, mutable copy of the defaults for custom tuning. */
    public static ToggleMotion create() {
        return new ToggleMotion();
    }

    /** Motion for a given option. Currently every option uses {@link #DEFAULT}. */
    public static ToggleMotion of(final Option<?> option) {
        return DEFAULT;
    }
}
