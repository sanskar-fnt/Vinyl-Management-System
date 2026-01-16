package controller;

import java.awt.AWTEvent;
import java.awt.Toolkit;
import java.awt.event.AWTEventListener;
import java.awt.event.WindowEvent;

/**
 * Controller-side binder that attaches listeners to generated views at runtime.
 * Keeps wiring inside controller package to respect MVC separation.
 */
public class ViewBinder {
    private static boolean started = false;

    public static void startBinder() {
        if (started) return;
        started = true;

        Toolkit.getDefaultToolkit().addAWTEventListener(new AWTEventListener() {
            @Override
            public void eventDispatched(AWTEvent event) {
                if (event instanceof WindowEvent) {
                    WindowEvent we = (WindowEvent) event;
                    if (we.getID() == WindowEvent.WINDOW_OPENED) {
                        Object src = we.getWindow();
                        // Attach bindings using reflection inside controller package
                        try {
                            if (src instanceof view.loginpage) {
                                controller.ViewBinderImpl.bindLogin((view.loginpage) src);
                            } else if (src instanceof view.homepage) {
                                controller.ViewBinderImpl.bindHomepage((view.homepage) src);
                            }
                        } catch (Throwable t) {
                            System.err.println("View binding failed: " + t);
                        }
                    }
                }
            }
        }, AWTEvent.WINDOW_EVENT_MASK);
    }
}

