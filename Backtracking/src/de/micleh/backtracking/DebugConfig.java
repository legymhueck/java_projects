package de.micleh.backtracking;

final class DebugConfig {
    private static volatile boolean flowEnabled = false;

    private DebugConfig() {
    }

    static boolean isFlowEnabled() {
        return flowEnabled;
    }

    static void setFlowEnabled(boolean pEnabled) {
        flowEnabled = pEnabled;
    }
}
