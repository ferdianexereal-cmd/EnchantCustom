package me.vampire;

import java.util.Random;
import java.util.List;

import org.bukkit.Bukkit;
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

    NamespacedKey bookKey =
        new NamespacedKey(this, "vampire_book");

    meta.setLore(List.of("Vampire I"));

    meta.getPersistentDataContainer().set(
        bookKey,
        PersistentDataType.BYTE,
        (byte) 1
    );

    book.setItemMeta(meta);
    return book;
    }

    private boolean isVampireBook(ItemStack item) {
        if (item == null || item.getType() != Material.ENCHANTED_BOOK) {
            return false;
        }

        ItemMeta meta = item.getItemMeta();

        return meta != null &&
            meta.getPersistentDataContainer().has(
                bookKey,
                PersistentDataType.BYTE
            );
    }

    private boolean hasVampire(ItemStack item) {
        if (item == null) return false;

        ItemMeta meta = item.getItemMeta();

        return meta != null &&
            meta.getPersistentDataContainer().has(
                swordKey,
                PersistentDataType.BYTE
            );
    }

    // Chance mendapatkan buku dari memancing: 5%
    @EventHandler
    public void onFish(PlayerFishEvent event) {

        if (event.getState() != PlayerFishEvent.State.CAUGHT_ENTITY) {
            return;
        }

        Entity caught = event.getCaught();

        if (!(caught instanceof Item item)) {
            return;
        }

        if (random.nextDouble() < 0.05) {

            item.setItemStack(createBook());

            Bukkit.broadcastMessage(
                "§5[VAMPIRE] §f" +
                event.getPlayer().getName() +
                " mendapatkan Enchanted Book Vampire dari memancing!"
            );
        }
    }

    // Memasang Vampire melalui Anvil
    @EventHandler
    public void onAnvil(PrepareAnvilEvent event) {

        AnvilInventory inv = event.getInventory();

        ItemStack sword = inv.getItem(0);
        ItemStack book = inv.getItem(1);

        if (sword == null || book == null) return;

        if (!sword.getType().name().endsWith("_SWORD")) {
            return;
        }

        if (!isVampireBook(book)) return;
        if (hasVampire(sword)) return;

        ItemStack result = sword.clone();
        ItemMeta meta = result.getItemMeta();

        meta.getPersistentDataContainer().set(
            swordKey,
            PersistentDataType.BYTE,
            (byte) 1
        );

        result.setItemMeta(meta);

        event.setResult(result);
        inv.setRepairCost(1);
    }

    // Vampire aktif ketika menyerang monster
    @EventHandler
    public void onAttack(EntityDamageByEntityEvent event) {

        if (!(event.getDamager() instanceof Player player)) {
            return;
        }

        if (!(event.getEntity() instanceof Enemy monster)) {
            return;
        }

        ItemStack weapon =
            player.getInventory().getItemInMainHand();

        if (!hasVampire(weapon)) return;

        // Chance aktif 20%
        if (random.nextDouble() >= 0.20) {
            return;
        }

        if (monster.isDead()) return;

        // Mengambil maksimal 2 HP
        double stolen = Math.min(2.0, monster.getHealth());

        monster.setHealth(
            Math.max(0.0, monster.getHealth() - stolen)
        );

        // Memulihkan darah pemain
        double maxHealth = player.getAttribute(
            Attribute.MAX_HEALTH
        ).getValue();

        player.setHealth(
            Math.min(maxHealth, player.getHealth() + stolen)
        );

        // Tidak mengirim notifikasi chat
    }

    // Command /vampirebook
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

        player.sendMessage("§aKamu mendapatkan Enchanted Book Vampire!");

        return true;
    }
}
