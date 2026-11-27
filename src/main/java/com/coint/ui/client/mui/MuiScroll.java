package com.coint.ui.client.mui;

import icyllis.modernui.mc.MuiScreen;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.common.NeoForge;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * ModernUI 3.13 removed {@code MuiModApi.addOnScrollListener}. COINT screens only need a global
 * "wheel moved" callback for their custom scroll areas, so this re-implements it on top of
 * NeoForge's {@link ScreenEvent.MouseScrolled.Post} and filters to ModernUI screens.
 */
public final class MuiScroll {

    public interface Listener {
        void onScroll(double deltaX, double deltaY);
    }

    private static final List<Listener> LISTENERS = new CopyOnWriteArrayList<>();
    private static boolean installed;

    private MuiScroll() {}

    public static void add(Listener listener) {
        install();
        if (listener != null) {
            LISTENERS.add(listener);
        }
    }

    public static void remove(Listener listener) {
        LISTENERS.remove(listener);
    }

    private static synchronized void install() {
        if (installed) {
            return;
        }
        installed = true;
        NeoForge.EVENT_BUS.addListener(MuiScroll::onScreenScrolled);
    }

    private static void onScreenScrolled(ScreenEvent.MouseScrolled.Post event) {
        if (!(event.getScreen() instanceof MuiScreen) || LISTENERS.isEmpty()) {
            return;
        }
        double dx = event.getScrollDeltaX();
        double dy = event.getScrollDeltaY();
        for (Listener listener : LISTENERS) {
            listener.onScroll(dx, dy);
        }
    }
}
