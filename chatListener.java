package org_example.blockStatsSQL;

import io.papermc.paper.chat.ChatRenderer;
import io.papermc.paper.event.player.AsyncChatEvent;
import io.papermc.paper.event.player.ChatEvent;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.util.noise.PerlinNoiseGenerator;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.TreeMap;
import java.util.UUID;

public class chatListener implements Listener, ChatRenderer {


    private final BlockStatsSQL blockStatsSQL;
    public chatListener(BlockStatsSQL blockStatsSQL){
        this.blockStatsSQL = blockStatsSQL;
    }

    public void setEnabled(Player p){
        this.blockStatsSQL.getEnabledScore().put(p.getUniqueId(), true);
    }


    public void setDisable(Player p){
        this.blockStatsSQL.getEnabledScore().put(p.getUniqueId(), false);
    }

    @EventHandler
    public void onChat(AsyncChatEvent eventEnabled){
        //try {
        //    blockStatsSQL.updateDB();
        //} catch(SQLException e){
        //    e.printStackTrace();
        //    System.out.println("Failed to update database.");
        //}
        eventEnabled.renderer(this);

    }

    @Override
    public Component render(Player source, Component sourceDisplayName, Component message, Audience viewer){

        if (viewer instanceof Player p && this.blockStatsSQL.getEnabledScore().get(p.getUniqueId()) == true) {
            float score = this.blockStatsSQL.computePlayerScore(source);
            int position = this.blockStatsSQL.computePlayerLeaderBoardPosition(source);
            Component colorPosition = this.blockStatsSQL.getLeaderboardObject().getPositionColorLeaderBoard(position, score);
            return Component.text("<").append(sourceDisplayName).append(colorPosition).append(Component.text("> ")).append(message);
        }
        else{
            return Component.text("<").append(sourceDisplayName).append(Component.text("> ")).append(message);
        }
        //else{
        //    return;
        //}
        // return sourceDisplayName.append(Component.text((int) score)).append(Component.text(": ")).append(message);
        // sourceDisplayName = Component.text("<Major__Nigga>");
        // return sourceDisplayName.append(Component.text(" ").append(message));
    }


}
