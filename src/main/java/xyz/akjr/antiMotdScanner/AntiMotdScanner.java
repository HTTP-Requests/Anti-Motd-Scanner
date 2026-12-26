package xyz.akjr.antiMotdScanner;

import org.bukkit.plugin.java.JavaPlugin;
import java.io.File;
import java.util.Objects;

public final class AntiMotdScanner extends JavaPlugin {

    @Override
    public void onEnable() {
        // Kitty cat cat kitty cat cat
        Config config = new Config(this);
        config.createConfig();

        File ipData = new File(getDataFolder(), "ip-data");
        if (!ipData.exists() && !ipData.mkdirs()) {
            getLogger().severe("Cant create the ip-data folder, maybe check your file permissions?");
        }

        Network network = new Network(config, this);
        getServer().getPluginManager().registerEvents(network, this);

        Commands commands = new Commands(config, network);
        for (String name : new String[]{"ams", "ams-reload", "ams-purge-cache"}) {
            Objects.requireNonNull(getCommand(name)).setExecutor(commands);
        }

        getLogger().info("Server is now somewhat more protected by Anti-MOTD-Scanner (AMS) by Akjr.");
    }
}