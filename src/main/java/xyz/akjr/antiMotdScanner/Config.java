package xyz.akjr.antiMotdScanner;

import org.bukkit.configuration.file.FileConfiguration;

public class Config {
    private final AntiMotdScanner plugin;

    public Config(AntiMotdScanner plugin) {
        this.plugin = plugin;
    }

    public void createConfig() {
        plugin.saveDefaultConfig();
        FileConfiguration config = plugin.getConfig();

        config.addDefault("block-unknown-pings", true);
        config.addDefault("enable-ipcache", true);
        config.addDefault("accept-failed-joins", false);
        config.addDefault("join-stay-seconds", 5);
        config.addDefault("log-all-motd-pings", true);
        config.addDefault("log-blocked-motd-pings", true);
        config.addDefault("log-join-ips", true);

        config.options().copyDefaults(true);

        plugin.saveConfig();
    }

    public FileConfiguration getConfig() {
        return plugin.getConfig();
    }

    public void reload() {
        plugin.reloadConfig();
    }
}