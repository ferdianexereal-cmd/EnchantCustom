
package me.vampire;

import java.util.Random;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Enemy;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.inventory.PrepareAnvilEvent;
import org.bukkit.event.player.PlayerFishEvent;
import org.bukkit.inventory.AnvilInventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Arrays;

public class EnchantCustom extends JavaPlugin implements Listener {

    private NamespacedKey bookKey;
    private NamespacedKey swordKey;
    private final Random random = new Random();

    @Override
    public void onEnable() {
        bookKey = new NamespacedKey(this, "vampire_book");
        swordKey = new NamespacedKey(this, "vampire_sword");

        getServer().getPluginManager().registerEvents(this, this);
        getLogger().info("Vampire Enchant aktif!");
    }

    private ItemStack createBook() {
        ItemStack book = new ItemStack(Material.ENCHANTED_BOOK);
        ItemMeta meta = book.getItemMeta();

        meta.setDisplayName("§5§lVampire I");
        meta.setLore(Arrays.asList(
            "§7Custom Enchantment",
            "§c50% chance mencuri darah",
            "§cMengambil 2 HP dari monster"
        ));

        meta.getPersistentDataContainer().set(
            bookKey, PersistentDataType.BYTE, (byte) 1
        );

        book.setItemMeta(meta);
        return book;
    }

    private boolean isVampireBook(ItemStack item) {
        if (item == null || item.getType() != Material.ENCHANTED_BOOK) {
            return false;
        }

        ItemMeta meta = item.getItemMeta();
        return meta != null && meta.getPersistentDataContainer()
            .has(bookKey, PersistentDataType.BYTE);
    }

    private boolean hasVampire(ItemStack item) {
        if (item == null) return false;

        ItemMeta meta = item.getItemMeta();
        return meta != null && meta.getPersistentDataContainer()
            .has(swordKey, PersistentDataType.BYTE);
    }

    @EventHandler
    public void onFish(PlayerFishEvent event) {
        if (event.getState() != PlayerFishEvent.State.CAUGHT_ENTITY) {
            return;
        }

        Entity caught = event.getCaught();

        if (!(caught instanceof Item item)) return;

        if (random.nextDouble() < 0.01) {
            item.setItemStack(createBook());
            event.getPlayer().sendMessage(
                "§5§lVAMPIRE! §dKamu mendapatkan Vampire Enchanted Book!"
            );
        }
    }

    @EventHandler
    public void onAnvil(PrepareAnvilEvent event) {
        AnvilInventory inv = event.getInventory();

        ItemStack sword = inv.getItem(0);
        ItemStack book = inv.getItem(1);

        if (sword == null || book == null) return;
        if (!sword.getType().name().endsWith("_SWORD")) return;
        if (!isVampireBook(book)) return;
        if (hasVampire(sword)) return;

        ItemStack result = sword.clone();
        ItemMeta meta = result.getItemMeta();

        meta.getPersistentDataContainer().set(
            swordKey, PersistentDataType.BYTE, (byte) 1
        );

        java.util.List<String> lore = meta.hasLore()
            ? new java.util.ArrayList<>(meta.getLore())
            : new java.util.ArrayList<>();

        lore.add("§5Vampire I");
        meta.setLore(lore);

        result.setItemMeta(meta);
        event.setResult(result);
    }

    @EventHandler
    public void onAttack(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player player)) return;
        if (!(event.getEntity() instanceof Enemy monster)) return;

        ItemStack weapon = player.getInventory().getItemInMainHand();

        if (!hasVampire(weapon)) return;
        if (random.nextDouble() >= 0.50) return;

        if (monster.isDead()) return;

        double stolen = Math.min(2.0, monster.getHealth());
        monster.setHealth(Math.max(0.0, monster.getHealth() - 2.0));

        double maxHealth = player.getAttribute(
            Attribute.MAX_HEALTH
        ).getValue();

        player.setHealth(Math.min(maxHealth, player.getHealth() + stolen));

        player.sendMessage("§5§lVAMPIRE! §cKamu mencuri 2 HP!");
    }

    @Override
    public boolean onCommand(
        CommandSender sender,
        Command command,
        String label,
        String[] args
    ) {
        if (!command.getName().equalsIgnoreCase("vampirebook")) {
            return false;
        }

        if (!(sender instanceof Player player)) {
            sender.sendMessage("Command ini hanya untuk pemain.");
            return true;
        }

        if (!player.hasPermission("vampire.admin")) {
            player.sendMessage("§cKamu tidak punya izin!");
            return true;
        }

        player.getInventory().addItem(createBook());
        player.sendMessage("§5Kamu mendapatkan Vampire Enchanted Book!");
        return true;
    }
}

