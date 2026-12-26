package xyz.akjr.antiMotdScanner;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.events.ListenerPriority;
import com.comphenix.protocol.events.PacketAdapter;
import com.comphenix.protocol.events.PacketEvent;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.server.ServerListPingEvent;
import org.bukkit.scheduler.BukkitTask;
import java.io.File;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;
import java.util.logging.Level;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class Network implements Listener {

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private final Config config;
    private final AntiMotdScanner plugin;
    private final File dir;
    private long loadedModified = -1;
    private long loadedLength = -1;
    private final File cacheFile;
    private final Map<UUID, BukkitTask> pending = new HashMap<>();
    private final Set<String> cachedIPs = new HashSet<>();

    public Network(Config config, AntiMotdScanner plugin) {
        this.config = config;
        this.plugin = plugin;
        this.dir = new File(plugin.getDataFolder(), "ip-data");
        this.cacheFile = new File(dir, "ipcache.txt");
        dropUnknownStatusPackets();
    }

    // For modern list pings: eats the packet for lunch so the scanner gets silence and times out (they assume no server is on that ip/port)
    private void dropUnknownStatusPackets() {
        ProtocolLibrary.getProtocolManager().addPacketListener(new PacketAdapter(plugin,
                ListenerPriority.HIGHEST,
                PacketType.Status.Client.START,
                PacketType.Status.Client.PING) {
            @Override
            public void onPacketReceiving(PacketEvent event) {
                if (!flag("block-unknown-pings", true)) return;

                InetSocketAddress address = event.getPlayer().getAddress();
                String ip = address == null ? "unknown" : address.getAddress().getHostAddress();
                if (isKnown(ip)) return;

                event.setCancelled(true);

                if (event.getPacketType() != PacketType.Status.Client.START) return;
                if (flag("log-all-motd-pings", true)) write("motd-ping-logs.txt", "IP: " + ip);
                if (flag("log-blocked-motd-pings", true)) write("blocked-motd-logs.txt", "- Blocked ping from " + ip);
            }
        });
    }

    //Sorry legacy pings, you get nothing.
    // Ill add a legacy blocker, im assuming scanners don't use 1.7 to ping however i may be wrong.
    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPing(ServerListPingEvent event) {
        String ip = event.getAddress().getHostAddress();

        if (flag("log-all-motd-pings", true)) write("motd-ping-logs.txt", "IP: " + ip);

        if (flag("block-unknown-pings", true) && !isKnown(ip)) {
            event.setMotd("");
            event.setMaxPlayers(0);
            if (flag("log-blocked-motd-pings", true)) write("blocked-motd-logs.txt", "- Blanked legacy ping from " + ip);
        }
    }


    // runs before the ban whitelist and server-full checks
    @EventHandler(priority = EventPriority.MONITOR)
    public void onPreLogin(AsyncPlayerPreLoginEvent event) {
        if (flag("accept-failed-joins", false)) add(event.getAddress().getHostAddress());
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        InetSocketAddress address = player.getAddress();
        if (address == null) return;
        String ip = address.getAddress().getHostAddress();

        if (flag("log-join-ips", true)) {
            write("ip-join-logs.txt", "- " + player.getName() + " - " + player.getUniqueId() + " - [" + ip + "]");
        }

        // Save the IP only if their still in after the delay
        UUID id = player.getUniqueId();
        long stayTicks = Math.max(0, config.getConfig().getInt("join-stay-seconds", 5)) * 20L;
        pending.put(id, plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
            pending.remove(id);
            add(ip);
        }, stayTicks));
    }

    // Also fires for kicks, how sad poor kicked players
    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        BukkitTask task = pending.remove(event.getPlayer().getUniqueId());
        if (task != null) task.cancel();
    }

    // ################# CACHE ################
    private synchronized boolean isKnown(String ip) {
        refresh();
        return cachedIPs.contains(ip);
    }

    private synchronized void add(String ip) {
        if (!flag("enable-ipcache", true)) return;
        refresh();
        if (!cachedIPs.add(ip)) return;
        try {
            String existing = cacheFile.exists() ? Files.readString(cacheFile.toPath()) : "";
            String separator = existing.isEmpty() || existing.endsWith("\n") ? "" : "\n";
            Files.writeString(cacheFile.toPath(), separator + ip + "\n",
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            plugin.getLogger().log(Level.SEVERE, "Could not save to ipcache.txt", e);
        }
    }

    public synchronized boolean purge() {
        try {
            Files.writeString(cacheFile.toPath(), "");
            cachedIPs.clear();
            return true;
        } catch (IOException e) {
            plugin.getLogger().log(Level.SEVERE, "Could not purge ipcache.txt", e);
            return false;
        }
    }

    // reads the file only when it has changed, so manual edits still apply
    private void refresh() {
        long modified = cacheFile.lastModified();
        long length = cacheFile.length();
        if (modified == loadedModified && length == loadedLength) return;
        try {
            cachedIPs.clear();
            if (cacheFile.exists()) {
                for (String line : Files.readAllLines(cacheFile.toPath())) {
                    if (!line.isBlank()) cachedIPs.add(line.trim());
                }
            }
            loadedModified = modified;
            loadedLength = length;
        } catch (IOException e) {
            plugin.getLogger().log(Level.SEVERE, "Could not load ipcache.txt", e);
        }
    }

    // ################# HELPERS ################
    private boolean flag(String key, boolean fallback) {
        return config.getConfig().getBoolean(key, fallback);
    }

    private synchronized void write(String file, String message) {
        String line = "[" + LocalDateTime.now().format(TIME) + "] " + message + "\n";
        try {
            Files.writeString(new File(dir, file).toPath(), line, StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            plugin.getLogger().log(Level.WARNING, "Could not write " + file, e);
        }
    }
}