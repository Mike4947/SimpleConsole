package com.exemple.simpleConsole.commands;

import com.exemple.simpleConsole.SimpleConsole;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

public class SconsoleCommand implements CommandExecutor {

    private final SimpleConsole plugin;

    public SconsoleCommand(SimpleConsole plugin) {
        this.plugin = plugin;
    }

    private void sendHelp(CommandSender s) {
        s.sendMessage("§6=== SimpleConsole Help ===");
        s.sendMessage("§e/sconsole help §7- show this");
        s.sendMessage("§e/sconsole status §7- show if SimpleConsole is currently enabled");
        s.sendMessage("§e/sconsole toggle §7- toggle SimpleConsole (permission: simpleconsole.toggle)");
        s.sendMessage("§6=========================");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            sendHelp(sender);
            return true;
        }

        String sub = args[0].toLowerCase();
        switch (sub) {
            case "help":
                sendHelp(sender);
                return true;

            case "status":
                sender.sendMessage("SimpleConsole is currently " + (plugin.isBehaviorEnabled() ? "§aENABLED" : "§cDISABLED"));
                return true;

            case "toggle":
                if (!sender.hasPermission("simpleconsole.toggle") && !sender.isOp()) {
                    sender.sendMessage("§cYou do not have permission to toggle SimpleConsole.");
                    return true;
                }
                boolean now = !plugin.isBehaviorEnabled();
                plugin.setBehaviorEnabled(now);
                sender.sendMessage("SimpleConsole behavior is now " + (now ? "§aENABLED" : "§cDISABLED"));
                plugin.getLogger().info("SimpleConsole toggled via command by " + sender.getName() + ". New state: " + now);
                return true;

            default:
                sendHelp(sender);
                return true;
        }
    }
}
