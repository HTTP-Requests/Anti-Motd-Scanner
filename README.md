# Anti MOTD Scanner (AMS)

**Please view the FAQ!**

This plugin is meant for smaller private servers that want to stay hidden from MOTD scanning, by anyone. It prevents the server form sending Server Ping events from IP's who have never joined the server before. It will hide your MOTD's from anyone or group who scans them. However, It can't prevent TCP scans (change your default port from 25565 maybe?) and it can't prevent more advanced scanners from joining with an account as this plugin does not interfere with the join process. This is a newer plugin, all suggestions are welcome! +Now compatible with LuckPerms.

<hr>

Requires:
https://www.spigotmc.org/resources/protocollib.1997/

**BUG REPORTS IN ISSUES PLEASE!**

## What this plugin CAN do:
It can stop automated scanners that don't join the server with a Minecraft account. Server list pings (what sends the MOTD, status, player count etc) from IPs that aren't in `/ip-data/ipcache.txt` are rejected. They don't get a blank/fake MOTD, they literally get nothing pack (timed out).

A player's IP is added once they join and stay for a few seconds (`join-stay-seconds`, default 5). If you also want to add IPs from rejected logins (whitelist, ban etc.), turn on `accept-failed-joins`. Be careful, as this can let bots in.

Scanners that use MC accounts can still get through, as this plugin doesn't block joins. Many ping first to see if there's a running server, so this may even put some of those off.

Instead of a blacklist, this plugin uses a whitelist and blocks everything else, since scanners can use new IPs that aren't in any database yet. If a blacklist suits you better, try [Anti Scan](https://modrinth.com/mod/antiscan) (great plugin btw!).

I tested an earlier version on a small server I host. Before it, many scanners constantly pinged the server and even tried to join. After I changed the server's IP and added this plugin, the rate dropped a lot! Once automated scanners find a server, they keep the IP in their database and keep checking it.

## What this plugin CAN'T DO:
It CAN'T prevent scanners that use a MC account from joining as theirs no real way to tell who's a scanner and a real player, if there is this plugin does not do this.
This plugin does not check if the IP is a VPN/PROXY, theres plenty of other plugins that do that.

**Why scanners are bad/why this matters:**
It may not matter for you, depends if you care.
Many scanners are used by malicious actors or just curious players. Ive used massscan & mcstatus to scan servers before (thankfully not for malicious reasons) and ive got 1000s of servers, its really easy. This plugin is meant to take out the lower level script kiddie type scanners and even automated campaigns. If your server can't use a whitelist for whatever reason or is cracked with no login plugin (for whatever reason) this may help. It may also help small servers hide their MOTD's from any invidious or group.


Many scanners will try and join your server, maybe to greif? explore? be nice? There is no way to know and it only takes 1 to ruin the day.

<hr>

**Commands**

`/ams` - Info command

`/ams-reload` - Reloads the config, requires OP/ams.reload

`/ams-purge-cache` - Deletes content of ipcache.txt (you can also just delete the files data manually)

**Testing**
Ive tested this using the methods real scanners use (mcstatus) and simple minecraft clients.

**Server scanner when AMS is enabled VS disabled*:**<br>
![Server scanner when AMS is enabled VS disabled.](https://cdn.modrinth.com/data/cached_images/238924445f31224b054063bd51ef4bda5b9f56a0_0.webp)

**What you see if your not in ipcache:**<br>
![What you see if your not in ipcache](https://cdn.modrinth.com/data/cached_images/c6574fd9e94e6f3905a10803ffe166b3a98bb7d0.png)<br>


**FAQ**
**Why does this matter? So what if scanners have my servers IP I have a whitelist and it isnt cracked!**
> Don't want it? Then dont install it. This is helpful for;
> - Servers that don't have a whitelist
> - Servers that have a whitelist but wish to hide their MOTD's
> - Cracked servers with no log-in plugin
> - Servers you host on your home IP (dangrous)
> - When you dont want your servers IP in a active mc server database.

**Can simple TCP/IP Scanners still ping the IP/PORT**
> Yes, the port isn't closed as this works at the plugin level not the network layer. Its suggested to change your default port (25565) to something random. Many server hosts already do this. 

**If joining the server adds there IP to cache (whitelist)... what about scanners that use MC accounts?**
> As said before, this plugin doesn't deal with the client join process. If your server isn't cracked turn on the whitelist if you can.

**Is this meant for big servers with 100+ players or public servers?**
> No, if your server is public and you block ServerListPings players who have never joined/has a new IP will not see your MOTD and you may want this. It is meant for private servers that wish to stay hidden.

**Can I use ipcache as a whitelist and turn updating off when players join?**
> Yes, set enable-ipcache to false

**What about players who have Dynamic IP's or join from VPNS?**
> They will not be able to see the server's status before joining.
> **NOTE**: Many scanners use VPN's to hide there IPs and the more VPN IP's that get added may slightly weaken this system, although there are many VPN IPs, Concider adding an Anti VPN/PROXY plugin.

**Should I occasionally clear ipcache.txt if many players use VPNS/Dynamic IP's?**
> There are 4 billion IP's chances are none of them will be eventually used by scanners. Although it cant hurt.

**Will there be a paper version? My server runs PaperMC/Purpur!**
> This plugin is compatible with Paper/Purpur. If it ever needs 2 versions then I will make it.

**What about versions below 1.21.8?**
> If it is requested enough I may support 1.20.x, thats as low as I will go. Newer versions will be updated fast.

**This is a dumb idea/I dont like how you did this**
> I can't wait to hear why.

**Why did you make this?**
> I operate a smaller private server and scanners kept pinging and trying to join the server, it is cracked with no login plugins (per requested by owners) so I did something about it and decided to make it public. Also, in light of recent events maybe some servers wish to hide their MOTDs for whatever reason.


## Known Issues:
This plugin will not allow players to use ViaFabricPlus's "Detect Version" and will have to automaticlly select a version.


## Config File.
Explanation on how to use the config is inside `config.yml` although heres a more in depth explanation;
```yml
# This is the config file template & default config for this plugin.
# If you make any changes to this file you must run /ams-reload

# This blocks all pings that don't come from IP's inside ipcache.txt
block-unknown-pings: true

# When a player joins the server there IP is stored into this file
# "block-unknown-pings" will block all IP's that are NOt inside this file.
# if disabled it will no longer add newer IP's, you can also manually add IP's
enable-ipcache: true

# Logs all instances of MOTD pings into motd-ping-logs.txt
log-all-motd-pings: true

# Logs all blocked MOTD pings into blocked-motd-logs.txt
log-blocked-motd-pings: true

# Logs all IP join logs to ip-join-logs.txt
log-join-ips: true

# false: save an IP only after the player loads in and stays for 5 seconds.
# true: also save IPs of login attempts that get rejected (whitelist, ban, full server etc).
accept-failed-joins: false

# How long a player must be logged in to count as a join and put their ip to ipcache.txt
# This only works if accept-failed-joins is false
join-stay-seconds: 5
```
