package org_example.blockStatsSQL;
import java.lang.Runnable;

public class tickUpdate implements Runnable {
    private BlockStatsSQL plugin;

    //constructor
    public tickUpdate(BlockStatsSQL plugin) {
        this.plugin = plugin;
    }

    @Override
    public void run(){
        plugin.midnightUpdateDb();
    }
}
