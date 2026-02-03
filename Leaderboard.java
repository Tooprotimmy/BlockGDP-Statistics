package org_example.blockStatsSQL;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.security.Key;
import java.sql.SQLException;
import java.util.*;

public class Leaderboard  implements CommandExecutor {
    private final BlockStatsSQL blockStatsPlugin;
    private TreeMap<Float, String> scores = new TreeMap<>();
    private Set<String> players = new HashSet<>();
    private String currentGoat;
    private String previousGoat;


    public Leaderboard(BlockStatsSQL blockStatsPlugin) {
        this.blockStatsPlugin = blockStatsPlugin;
        this.previousGoat = "";
        this.currentGoat = "";
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String s, String[] args){
        try {
            blockStatsPlugin.updateDB();
        } catch(SQLException e){
            e.printStackTrace();
            System.out.println("Failed to update database.");
        }
        createLeaderBoard();
        int i = 1;
        int r = 130;
        int g = 130;
        int b = 130;
        if (!scores.isEmpty()) {
            Component borderLeft = Component.text("=======:").color(TextColor.color(222, 161, 147)).decoration(TextDecoration.BOLD, true);
            Component borderRight = Component.text(":=======").color(TextColor.color(222, 161, 147)).decoration(TextDecoration.BOLD, true);
            Component borderBottom = Component.text("==========================").color(TextColor.color(222, 161, 147)).decoration(TextDecoration.BOLD, true);
            Component leaderboard = Component.text("LEADERBOARD").color(TextColor.color(194, 173, 154)).decoration(TextDecoration.BOLD, true).decoration(TextDecoration.ITALIC, true).decoration(TextDecoration.UNDERLINED, true);
            sender.sendMessage(borderLeft.append(leaderboard).append(borderRight));
            for (float key : scores.descendingKeySet()) {
                String playerName = scores.get(key);
                if (i == 1) {
                    //previousGoat = currentGoat;
                    //currentGoat = playerName;
                    sender.sendMessage(Component.text("#1: " + playerName + " [" + (int) key + "]").color(TextColor.color(239, 192, 4)).decoration(TextDecoration.BOLD, true));
                } else if (i == 2) {
                    sender.sendMessage(Component.text("#2: " + playerName + " [" + (int) key + "]").color(TextColor.color(196, 196, 196)).decoration(TextDecoration.BOLD, true));
                } else if (i == 3) {
                    sender.sendMessage(Component.text("#3: " + playerName + " [" + (int) key + "]").color(TextColor.color(206, 137, 70)).decoration(TextDecoration.BOLD, true));
                } else if (i > 3 && i <= 10){
                    sender.sendMessage(Component.text("#" + i + ": " + playerName + " [" + (int) key + "]").color(TextColor.color(r, g, b)));
                    r = (r > 35)? r - 35 : 0;
                    g = (g > 35)? g - 35 : 0;
                    b = (b > 35)? b - 35 : 0;
                }
                i = i + 1;
            }
            sender.sendMessage(borderBottom);
        }


        return true;
    }

    public TreeMap<Float, String> getLeaderBoard(){
        if (scores.isEmpty()) createLeaderBoard();
        return this.scores;
    }

    public Set<String> getPlayers(){
        return this.players;
    }

    public void createLeaderBoard(){
        //scores.put(1000F, "Sheepdog_lord");
        //scores.put(0F, "coochiel0rd");
        //scores.put(800F, "Major__Nigga");
        //scores.put(700F, "Leatherraper");
        this.scores.clear();
        this.players.clear();

        // Obtain from temp table.
        if (!blockStatsPlugin.getPlayerRegistry().isEmpty()){
            for (String playerName : this.blockStatsPlugin.getPlayerRegistry().keySet()){
                float score = this.blockStatsPlugin.computePlayerScore(this.blockStatsPlugin.getPlayerRegistry().get(playerName));
                this.players.add(playerName);
                this.scores.put(score, playerName);
            }
        }

        if (!blockStatsPlugin.getStringPlayers().isEmpty()) {
            for (UUID id : this.blockStatsPlugin.getStringPlayers().keySet()) {
                float score = this.blockStatsPlugin.computePlayerScore(id);
                if (!players.contains(this.blockStatsPlugin.getStringPlayers().get(id))) {
                    System.out.println("Im adding something");
                    this.players.add(this.blockStatsPlugin.getStringPlayers().get(id));
                    this.scores.put(score, this.blockStatsPlugin.getStringPlayers().get(id));
                }
            }
        }

        // Assign currentGoat and previousGoat names.
        // UUID conflicts exist here if a player changes their username.
        this.previousGoat = this.currentGoat;
        this.currentGoat = scores.get(scores.descendingKeySet().getFirst());

        //if (this.scores.isEmpty()){
        //    System.out.println("The treemap is empty shit is fucked");
        //}
        //else{
        //    System.out.println("The treemap is NOT empty. This must be server startup");
        //}
    }

    public Component getPositionColorLeaderBoard(int i, float score){
        Component text;
        if (i == 1) {
            text = Component.text(" [" + (int) score + "]").color(TextColor.color(239, 192, 4));
            return text;
        }
        if (i == 2) {
            text = Component.text(" [" + (int) score + "]").color(TextColor.color(196, 196, 196));
            return text;
        }
        if (i == 3){
            text = Component.text(" [" + (int) score + "]").color(TextColor.color(206, 137, 70));
            return text;
        }
        else{
            int multiplier = i - 3;
            int r = 130 - 35*multiplier;
            int g = 130 - 35*multiplier;
            int b = 130 - 35*multiplier;

            if ((r < 0) || (g < 0 ) || (b < 0)){
                text = Component.text(" [" + (int) score + "]").color(TextColor.color(0, 0, 0));
                return text;
            }
            else {
                text = Component.text(" [" + (int) score + "]").color(TextColor.color(r, g, b));
                return text;
            }
        }
    }

    public String getCurrentGoat(){
        return this.currentGoat;
    }
    public String getPreviousGoat(){ return this.previousGoat;}
}
