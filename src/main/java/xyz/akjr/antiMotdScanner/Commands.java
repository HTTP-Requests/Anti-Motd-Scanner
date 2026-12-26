package xyz.akjr.antiMotdScanner;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

public class Commands implements CommandExecutor {
    private final Config config;
    private final Network network;

    public Commands(Config config, Network network) {
        this.config = config;
        this.network = network;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.isOp()) {
            sender.sendMessage(ChatColor.DARK_RED + "Bad Command. Operator status is required.");
            return true;
        }
        //Fancy new switch statement no longer if else :o
        switch (command.getName().toLowerCase()) {
            case "ams-reload" -> {
                config.reload();
                sender.sendMessage(ChatColor.GREEN + "Reloaded AntiMotdScanner config.");
            }
            case "ams-purge-cache" -> sender.sendMessage(network.purge()
                    ? ChatColor.GREEN + "Purged all IP cache."
                    : ChatColor.RED + "Purge failed, check the console.");
            case "ams" -> sender.sendMessage(ChatColor.GRAY
                    + "AntiMOTD Scanner, by Akjr. Hides server list info from IPs that have never joined. "
                    + "It does not stop bots that join with an real account, keep whitelist on.");
            default -> {
                return false;
            }
        }
        return true;
    }
}