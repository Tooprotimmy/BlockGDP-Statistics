package org_example.blockStatsSQL;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.util.HSVLike;
import net.kyori.adventure.util.RGBLike;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.CommandExecutor;
import org.bukkit.entity.Player;
import org.bukkit.Bukkit;

import java.sql.SQLException;

public class SetStats implements CommandExecutor {

    private final BlockStatsSQL blockStatsPlugin;

    public SetStats(BlockStatsSQL blockStatsPlugin) {
        this.blockStatsPlugin = blockStatsPlugin;
    }


    @Override
    public boolean onCommand(CommandSender sender, Command command, String s, String[] args){
        if (args.length != 1){
            sender.sendMessage(Component.text("Run it like /incrementBlocks <player> ").color(TextColor.color(255, 223, 32)));
        }
        //get player name
        String playerName = args[0];
        Player target = Bukkit.getPlayer(playerName);
        if (target == null){
            sender.sendMessage(Component.text("Player Not Found ").color(TextColor.color(251, 44, 54)));
        }
        //get the blocks placed
        //try{
        //    amount = Integer.parseInt(args[1]);
        //} catch (NumberFormatException e){
        //    sender.sendMessage(NamedTextColor.RED + "An invalid amount was provided. Make sure amount is of type integer");
        //}
        try {
            this.blockStatsPlugin.getPointsDatabase().updatePlayerBlocksPlaced(target.getUniqueId(), 5);
            sender.sendMessage(Component.text(target.getPlayer().getName() + "'s block's were incremented.").color(TextColor.color(49, 201, 80)));
        } catch (SQLException ex){
            ex.printStackTrace();
            sender.sendMessage(Component.text("Unable to send command.").color(TextColor.color(251, 44, 54)));
        }
        return true;
    }


}
