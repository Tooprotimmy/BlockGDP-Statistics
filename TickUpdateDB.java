package org_example.blockStatsSQL;
import java.lang.Runnable;
import java.sql.SQLException;

public class TickUpdateDB implements Runnable {
    private BlockStatsSQL plugin;

    //constructor
    public TickUpdateDB(BlockStatsSQL plugin) {
        this.plugin = plugin;
    }

    @Override
    public void run(){
        try {
            plugin.updateDB();
            //plugin.getLeaderboardObject().getLeaderBoard().clear();
            plugin.getLeaderboardObject().createLeaderBoard();
            plugin.updateMostGoated();
        } catch(SQLException e){
            e.printStackTrace();
            System.out.println("Failed to update db");
        }
    }
}

