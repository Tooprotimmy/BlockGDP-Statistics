package org_example.blockStatsSQL;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

//public class GuiCommand implements CommandExecutor {
//
//
//    @Override
//    public boolean OnCommand(CommandSender sender, Command command, String s, String[] strings){
//        if (!(sender instanceof Player)){
//            sender.sendMessage("Only players can use this command!");
//            return true;
//        }
//
//        Player p = (Player) sender;
//
//        Inventory inventory = Bukkit.createInventory(p, 9, Component.text("Test GUI Chest"));
//
//        ItemStack serverWideGDPButton = new ItemStack(Material.GRASS_BLOCK);
//        ItemStack playersButton = new ItemStack(Material.PLAYER_HEAD);
//        ItemStack tasksButton = new ItemStack(Material.ENCHANTED_BOOK);
//
//        inventory.setItem(2, serverWideGDPButton);
//        inventory.setItem(4, playersButton);
//        inventory.setItem(6, tasksButton);
//
//        return true;
//
//
//    }
//
//
//}
