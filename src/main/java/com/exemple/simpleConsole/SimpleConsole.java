package com.exemple.simpleConsole;

import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.event.server.PluginEnableEvent;
import org.bukkit.event.server.PluginDisableEvent;
import org.bukkit.event.server.ServerLoadEvent;
import org.bukkit.event.world.WorldLoadEvent;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

public final class SimpleConsole extends JavaPlugin implements Listener {

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm:ss Z");

    private boolean enabledBehavior;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        enabledBehavior = getConfig().getBoolean("enabled", true);

        // register listener for lifecycle events
        getServer().getPluginManager().registerEvents(this, this);

        getLogger().info(formatInfo("SimpleConsole enabled. Behavior is " + (enabledBehavior ? "ON" : "OFF")));
        // catch uncaught exceptions and print a short formatted message (optional)
        if (getConfig().getBoolean("catch-uncaught-exceptions", false)) {
            Thread.setDefaultUncaughtExceptionHandler((t, e) -> {
                getLogger().severe(formatSevere("Uncaught exception in thread " + t.getName() + ": " + e.getClass().getSimpleName() + " - " + e.getMessage()));
                if (getConfig().getBoolean("print-exception-stack", false)) {
                    for (StackTraceElement st : e.getStackTrace()) {
                        getLogger().severe("  at " + st.toString());
                    }
                }
            });
        }

        // friendly startup message
        if (enabledBehavior) {
            getLogger().info(formatInfo("SimpleConsole: monitoring server lifecycle events..."));
        }
    }

    @Override
    public void onDisable() {
        getLogger().info(formatInfo("SimpleConsole disabled."));
    }

    // Command registration is done via plugin.yml; we just expose toggle methods here
    public boolean isBehaviorEnabled() {
        return enabledBehavior;
    }

    public void setBehaviorEnabled(boolean on) {
        this.enabledBehavior = on;
        getConfig().set("enabled", on);
        saveConfig();
    }

    /* ----------------------
       Event handlers
       ---------------------- */

    @EventHandler
    public void onPluginEnable(PluginEnableEvent e) {
        if (!enabledBehavior) return;
        String name = e.getPlugin().getName();
        getLogger().info(formatSuccess("Plugin enabled: " + name));
    }

    @EventHandler
    public void onPluginDisable(PluginDisableEvent e) {
        if (!enabledBehavior) return;
        String name = e.getPlugin().getName();
        getLogger().info(formatWarning("Plugin disabled: " + name));
    }

    @EventHandler
    public void onServerLoad(ServerLoadEvent e) {
        if (!enabledBehavior) return;
        getLogger().info(formatInfo("Server finished loading — version " + Bukkit.getVersion()));
    }



    @EventHandler
    public void onWorldLoad(WorldLoadEvent e) {
        if (!enabledBehavior) return;
        getLogger().info(formatInfo("World loaded: " + e.getWorld().getName()));
    }

    /* ----------------------
       Formatting helpers
       ---------------------- */

    private String timestamp() {
        return ZonedDateTime.now().format(TIME_FMT);
    }

    private String formatInfo(String message) {
        return String.format("[%s] [SimpleConsole] [INFO] %s", timestamp(), message);
    }

    private String formatSuccess(String message) {
        return String.format("[%s] [SimpleConsole] [OK] %s", timestamp(), message);
    }

    private String formatWarning(String message) {
        return String.format("[%s] [SimpleConsole] [WARN] %s", timestamp(), message);
    }

    private String formatSevere(String message) {
        return String.format("[%s] [SimpleConsole] [ERROR] %s", timestamp(), message);
    }
}
