package org.modgd;

import java.lang.reflect.Method;

final class BaritoneBridge {
    private BaritoneBridge() {
    }

    static boolean isAvailable() {
        try {
            ClassLoader classLoader = BaritoneBridge.class.getClassLoader();
            Class.forName("baritone.api.BaritoneAPI", false, classLoader);
            Class.forName("baritone.api.IBaritoneProvider", false, classLoader);
            Class.forName("baritone.api.IBaritone", false, classLoader);
            Class.forName("baritone.api.command.manager.ICommandManager", false, classLoader);
            return true;
        } catch (ClassNotFoundException | LinkageError error) {
            return false;
        }
    }

    static boolean execute(String command) {
        try {
            Class<?> apiClass = Class.forName("baritone.api.BaritoneAPI");
            Object provider = apiClass.getMethod("getProvider").invoke(null);
            Class<?> providerClass = Class.forName("baritone.api.IBaritoneProvider");
            Object baritone = providerClass.getMethod("getPrimaryBaritone").invoke(provider);
            if (baritone == null) {
                return false;
            }
            Class<?> baritoneClass = Class.forName("baritone.api.IBaritone");
            Object commandManager = baritoneClass.getMethod("getCommandManager").invoke(baritone);
            Class<?> commandManagerClass = Class.forName("baritone.api.command.manager.ICommandManager");
            Method execute = commandManagerClass.getMethod("execute", String.class);
            return Boolean.TRUE.equals(execute.invoke(commandManager, command));
        } catch (ClassNotFoundException error) {
            return false;
        } catch (ReflectiveOperationException | LinkageError error) {
            throw new IllegalStateException(error.getMessage() == null ? error.getClass().getSimpleName() : error.getMessage(), error);
        }
    }

    static void executeQuietly(String command) {
        if (!isAvailable()) {
            return;
        }
        try {
            execute(command);
        } catch (IllegalStateException ignored) {
        }
    }
}
