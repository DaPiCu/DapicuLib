package net.dapicu.lib.core.toast;

public final class ToastHandle {
    private final DLToastManager manager;
    private final DLToast toast;

    public ToastHandle(final DLToastManager manager, final DLToast toast) {
        this.manager = manager;
        this.toast = toast;
    }

    public void dismiss() {
        this.manager.dismissHandle(this.toast);
    }

    public boolean isShowing() {
        return this.manager.isHandleShowing(this.toast);
    }
}
