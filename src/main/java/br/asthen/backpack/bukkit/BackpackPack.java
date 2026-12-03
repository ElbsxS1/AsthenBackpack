package br.asthen.backpack.bukkit;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.geysermc.floodgate.api.FloodgateApi;

/** Sends the icon resource pack to Java players on join. Bedrock gets the icon from Geyser (see README). */
final class BackpackPack implements Listener {
    private final AsthenBackpack plugin;

    BackpackPack(AsthenBackpack plugin) {
        this.plugin = plugin;
    }

    boolean packEnabled() {
        return plugin.getConfig().getBoolean("backpack.pack.enabled", false);
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        Player p = e.getPlayer();
        String url = plugin.getConfig().getString("backpack.pack.url", "");
        if (!packEnabled() || url == null || url.isBlank() || isBedrock(p)) return;
        try {
            byte[] hash = hex(plugin.getConfig().getString("backpack.pack.sha1", ""));
            Component prompt = Component.text(plugin.getConfig().getString("backpack.pack.prompt",
                    "Pacote de texturas da Mochila (ícone)."));
            if (hash == null) p.setResourcePack(url);
            else p.setResourcePack(url, hash, prompt, plugin.getConfig().getBoolean("backpack.pack.force", false));
        } catch (RuntimeException ex) {
            plugin.getLogger().warning("Não consegui enviar o resource pack para " + p.getName() + ": " + ex);
        }
    }

    static boolean isBedrock(Player p) {
        if (Bukkit.getPluginManager().getPlugin("floodgate") == null) return false;
        try {
            return FloodgateApi.getInstance().isFloodgatePlayer(p.getUniqueId());
        } catch (Throwable t) {
            return false;
        }
    }

    private static byte[] hex(String s) {
        String h = s == null ? "" : s.strip();
        if (h.length() != 40) return null;
        byte[] out = new byte[20];
        for (int i = 0; i < 20; i++) out[i] = (byte) Integer.parseInt(h.substring(i * 2, i * 2 + 2), 16);
        return out;
    }
}
