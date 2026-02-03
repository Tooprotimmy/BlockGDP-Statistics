package org_example.blockStatsSQL;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.util.HSVLike;
import net.kyori.adventure.util.RGBLike;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.CommandExecutor;
import org.bukkit.entity.Player;
import org.bukkit.Bukkit;
import java.awt.Cursor;
import java.sql.SQLException;

public class GDP implements CommandExecutor {

    private final BlockStatsSQL blockStatsPlugin;
    public GDP(BlockStatsSQL blockStatsPlugin) {
        this.blockStatsPlugin = blockStatsPlugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String s, String[] args){
        try{
            blockStatsPlugin.updateDB();
            int blocksPlaced = this.blockStatsPlugin.getPointsDatabase().getTotalServerPlaced();
            int blocksMined = this.blockStatsPlugin.getPointsDatabase().getTotalServerMined();
            if (blocksPlaced == -1 || blocksMined == -1){
                sender.sendMessage(Component.text("No blocks have been mined on the server yet."));
            }
            sender.sendMessage(Component.text("Total Blocks Mined: " + blocksMined).color(NamedTextColor.AQUA).decoration(TextDecoration.UNDERLINED, true));
            sender.sendMessage(Component.text("Total Blocks Placed: " + blocksPlaced).color(NamedTextColor.AQUA).decoration(TextDecoration.UNDERLINED, true));
        } catch (SQLException ex){
            ex.printStackTrace();
            sender.sendMessage(Component.text("Unable to display GDP. ").color(NamedTextColor.RED));
        }
        return true;
    }

}
