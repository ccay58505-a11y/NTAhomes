package vn.heopcmc.homegui;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Arrays;
import java.util.List;

public class HomeMenu implements Listener {
    private static final String TITLE = ChatColor.DARK_GRAY + "❖ " + ChatColor.GOLD + "" + ChatColor.BOLD + "QUẢN LÝ HOME" + ChatColor.DARK_GRAY + " ❖";
    private static final int TEAM_SLOT = 4;
    private static final int[] HOME_SLOTS = {19, 20, 21, 22, 23, 28, 29, 30, 31, 32};

    private final HomeGUI plugin;

    public HomeMenu(HomeGUI plugin) {
        this.plugin = plugin;
    }

    public void open(Player player) {
        Inventory inv = Bukkit.createInventory(null, 45, TITLE);

        ItemStack glass = createItem(Material.GRAY_STAINED_GLASS_PANE, " ", null);
        for (int i = 0; i < 45; i++) inv.setItem(i, glass);

        // 1. HOME TEAM (Ô 4)
        Location teamLoc = plugin.getHomeData().getHome(player.getUniqueId(), "team");
        if (teamLoc != null) {
            inv.setItem(TEAM_SLOT, createItem(
                Material.BEACON,
                ChatColor.AQUA + "" + ChatColor.BOLD + "★ HOME TEAM ★",
                Arrays.asList(
                    ChatColor.GRAY + "Vị trí: " + ChatColor.WHITE + formatLoc(teamLoc),
                    "",
                    ChatColor.GREEN + "▸ Chuột trái: Dịch chuyển về Home Team",
                    ChatColor.RED + "▸ Chuột phải: Xóa Home Team"
                )
            ));
        } else {
            inv.setItem(TEAM_SLOT, createItem(
                Material.LIGHT_BLUE_BED,
                ChatColor.AQUA + "" + ChatColor.BOLD + "★ HOME TEAM ★ (Chưa đặt)",
                Arrays.asList(
                    ChatColor.GRAY + "Dùng để đặt điểm tập kết của Team.",
                    "",
                    ChatColor.YELLOW + "▸ Chuột trái: Đặt Home Team tại đây"
                )
            ));
        }

        // 2. 10 HOMES CÁ NHÂN (Ô 19->23 và 28->32)
        for (int i = 0; i < 10; i++) {
            int homeNum = i + 1;
            int slot = HOME_SLOTS[i];
            boolean unlocked = (homeNum == 1) || player.hasPermission("homegui.slot." + homeNum);

            if (!unlocked) {
                inv.setItem(slot, createItem(
                    Material.RED_STAINED_GLASS_PANE,
                    ChatColor.RED + "" + ChatColor.BOLD + "🔒 HOME #" + homeNum + " (Đã khóa)",
                    Arrays.asList(
                        ChatColor.GRAY + "Bạn chưa mở khóa ô nhà này.",
                        ChatColor.YELLOW + "Yêu cầu quyền: " + ChatColor.WHITE + "homegui.slot." + homeNum,
                        ChatColor.GRAY + "Nâng cấp Rank để mở khóa thêm!"
                    )
                ));
                continue;
            }

            Location loc = plugin.getHomeData().getHome(player.getUniqueId(), "home_" + homeNum);
            if (loc != null) {
                inv.setItem(slot, createItem(
                    Material.LIME_BED,
                    ChatColor.GREEN + "" + ChatColor.BOLD + "HOME #" + homeNum,
                    Arrays.asList(
                        ChatColor.GRAY + "Vị trí: " + ChatColor.WHITE + formatLoc(loc),
                        "",
                        ChatColor.GREEN + "▸ Chuột trái: Dịch chuyển về nhà",
                        ChatColor.RED + "▸ Chuột phải: Xóa nhà này"
                    )
                ));
            } else {
                inv.setItem(slot, createItem(
                    Material.WHITE_BED,
                    ChatColor.YELLOW + "" + ChatColor.BOLD + "HOME #" + homeNum + " (Trống)",
                    Arrays.asList(
                        ChatColor.GRAY + "Chưa có tọa độ nào được lưu.",
                        "",
                        ChatColor.YELLOW + "▸ Chuột trái: Đặt Home tại vị trí đứng"
                    )
                ));
            }
        }

        player.openInventory(inv);
    }

    @EventHandler
    public void onClick(InventoryClickEvent e) {
        if (!e.getView().getTitle().equals(TITLE)) return;
        e.setCancelled(true);

        if (!(e.getWhoClicked() instanceof Player player)) return;
        int slot = e.getRawSlot();
        if (slot < 0 || slot >= 45) return;

        if (slot == TEAM_SLOT) {
            handleHomeAction(player, "team", "Home Team", e.isRightClick());
            return;
        }

        for (int i = 0; i < HOME_SLOTS.length; i++) {
            if (slot == HOME_SLOTS[i]) {
                int homeNum = i + 1;
                if (homeNum != 1 && !player.hasPermission("homegui.slot." + homeNum)) {
                    player.sendMessage(ChatColor.RED + "[HOME] Bạn cần nâng cấp Rank để mở khóa Home #" + homeNum + "!");
                    player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1f, 1f);
                    return;
                }
                handleHomeAction(player, "home_" + homeNum, "Home #" + homeNum, e.isRightClick());
                return;
            }
        }
    }

    private void handleHomeAction(Player player, String key, String displayName, boolean isRightClick) {
        Location loc = plugin.getHomeData().getHome(player.getUniqueId(), key);

        if (isRightClick) {
            if (loc != null) {
                plugin.getHomeData().deleteHome(player.getUniqueId(), key);
                player.sendMessage(ChatColor.RED + "[HOME] Đã xóa " + displayName + "!");
                player.playSound(player.getLocation(), Sound.ENTITY_ITEM_BREAK, 1f, 1f);
                open(player);
            }
            return;
        }

        if (loc != null) {
            player.closeInventory();
            player.teleport(loc);
            player.sendMessage(ChatColor.GREEN + "[HOME] Đã dịch chuyển về " + displayName + "!");
            player.playSound(player.getLocation(), Sound.ENTITY_ENDERMAN_TELEPORT, 1f, 1f);
        } else {
            plugin.getHomeData().setHome(player.getUniqueId(), key, player.getLocation());
            player.sendMessage(ChatColor.GREEN + "[HOME] Đã đặt " + displayName + " tại vị trí của bạn!");
            player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1f, 1f);
            open(player);
        }
    }

    private String formatLoc(Location loc) {
        return loc.getWorld().getName() + " (" + loc.getBlockX() + ", " + loc.getBlockY() + ", " + loc.getBlockZ() + ")";
    }

    private ItemStack createItem(Material mat, String name, List<String> lore) {
        ItemStack item = new ItemStack(mat);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(name);
            if (lore != null) meta.setLore(lore);
            item.setItemMeta(meta);
        }
        return item;
    }
}
