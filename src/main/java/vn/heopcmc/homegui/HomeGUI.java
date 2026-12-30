package vn.heopcmc.homegui;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public class HomeGUI extends JavaPlugin {
    private HomeData homeData;
    private HomeMenu homeMenu;

    @Override
    public void onEnable() {
        this.homeData = new HomeData(this);
        this.homeMenu = new HomeMenu(this);
        getServer().getPluginManager().registerEvents(homeMenu, this);
        getLogger().info("HomeGUI da bat thanh cong!");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(ChatColor.RED + "Chi nguoi choi moi dung duoc lenh nay!");
            return true;
        }
        homeMenu.open(player);
        return true;
    }

    public HomeData getHomeData() {
        return homeData;
    }
}
