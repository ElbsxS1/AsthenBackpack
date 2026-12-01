package br.asthen.backpack.bukkit;

import br.asthen.backpack.core.Backpacks;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.nio.file.Path;
import java.util.List;
import java.util.UUID;

/** Mochila permanente: um item fixo por jogador, a mochila nas costas e o pacote de texturas. */
public final class AsthenBackpack extends JavaPlugin implements CommandExecutor, TabCompleter {
    private BackpackItem backpackItem;
    private BackpackService backpacks;
    private BackpackBack backpackBack;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        Path data = getDataFolder().toPath();
        backpackItem = new BackpackItem(this);
        backpacks = new BackpackService(this, new Backpacks(data.resolve("backpacks.json")));
        backpackBack = new BackpackBack(this);
        getServer().getPluginManager().registerEvents(backpacks, this);
        getServer().getPluginManager().registerEvents(new BackpackItemListener(this, backpackItem), this);
        getServer().getPluginManager().registerEvents(backpackBack, this);
        backpackBack.start();
        var cmd = getCommand("mochila");
        if (cmd != null) {
            cmd.setExecutor(this);
            cmd.setTabCompleter(this);
        }
        getLogger().info("AsthenBackpack ativo. Pacote de texturas: " + (backpackBack.packEnabled() ? "ligado" : "desligado"));
    }

    @Override
    public void onDisable() {
        if (backpackBack != null) backpackBack.stop();
        if (backpacks != null) backpacks.shutdown();
    }

    BackpackItem backpackItem() {
        return backpackItem;
    }

    BackpackService backpacks() {
        return backpacks;
    }

    /** Admin API, called by AsthenEssentials's admin panel through reflection. */
    public java.util.List<UUID> owners() {
        return backpacks.owners();
    }

    /** The live backpack of this account (created from disk when nobody has it open), or null if it has none. */
    public org.bukkit.inventory.Inventory liveInventory(UUID id) {
        return backpacks.live(id);
    }

    /** Saves what is in the live backpack of this account right now. */
    public void saveNow(UUID id) {
        backpacks.persist(id);
    }

    /** Used by DiscordKitBridge (through reflection): grants the backpack. Returns "GRANTED" or "ALREADY_OWNED". */
    public String grantBackpack(UUID id) {
        return backpacks.grant(id).name();
    }

    @Override
    public boolean onCommand(CommandSender s, Command c, String label, String[] a) {
        if (a.length > 0 && a[0].equalsIgnoreCase("conceder")) {
            if (!s.hasPermission("asthenbackpack.admin")) {
                Msg.err(s, "Sem permissão.");
                return true;
            }
            if (a.length < 2) {
                Msg.err(s, "Use: /mochila conceder <jogador>");
                return true;
            }
            OfflinePlayer op = Bukkit.getOfflinePlayer(a[1]);
            if (!op.hasPlayedBefore() && !op.isOnline()) {
                Msg.err(s, "Jogador '" + a[1] + "' nunca entrou no servidor.");
                return true;
            }
            switch (backpacks.grant(op.getUniqueId())) {
                case GRANTED -> Msg.ok(s, "Mochila concedida a " + a[1] + ".");
                case ALREADY_OWNED -> Msg.err(s, a[1] + " já tem uma mochila.");
            }
            return true;
        }
        if (!(s instanceof Player p)) {
            Msg.err(s, "Só jogadores podem abrir a mochila.");
            return true;
        }
        if (backpacks.owns(p) && !backpackItem.ensure(p, true)) {
            Msg.err(p, "Libere um espaço no inventário para receber o item da Mochila.");
        }
        backpacks.open(p);
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender s, Command c, String label, String[] a) {
        if (a.length == 1 && s.hasPermission("asthenbackpack.admin")) return List.of("conceder");
        return List.of();
    }
}
