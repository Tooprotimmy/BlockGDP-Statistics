package org_example.blockStatsSQL;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class EnableChatScore implements CommandExecutor {

    private final BlockStatsSQL blockStatsPlugin;


    public EnableChatScore(BlockStatsSQL blockStatsPlugin){
        this.blockStatsPlugin = blockStatsPlugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String s, String[] args){
        this.blockStatsPlugin.getChatListener().setEnabled((Player) sender);
        return true;
    }
}
