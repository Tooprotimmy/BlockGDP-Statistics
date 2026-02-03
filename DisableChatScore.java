package org_example.blockStatsSQL;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class DisableChatScore implements CommandExecutor {

    private final BlockStatsSQL blockStatsPlugin;
    public DisableChatScore(BlockStatsSQL blockStatsPlugin) {
        this.blockStatsPlugin = blockStatsPlugin;
    }

    public boolean onCommand(CommandSender sender, Command command, String s, String[] args) {
        this.blockStatsPlugin.getChatListener().setDisable((Player) sender);
        return true;
    }
}
