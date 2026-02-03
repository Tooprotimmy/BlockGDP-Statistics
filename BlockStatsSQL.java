package org_example.blockStatsSQL;

//BUKKIT IMPORTS
import com.google.gson.JsonObject;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.Server;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.scheduler.BukkitScheduler;

//JAVA IMPORTS
import java.awt.print.Paper;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.chrono.ChronoLocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

//GOOGLE IMPORTS
import com.google.gson.JsonObject;

public final class BlockStatsSQL extends JavaPlugin implements Listener{

    private int blocksBrokenToWrite;
    private int blocksPlacedToWrite;
    private HashMap<UUID, Integer> blocksBrokenPlayerRegistry = new HashMap<>();
    private HashMap<UUID, Integer> blocksPlacedPlayerRegistry = new HashMap<>();

    private PointsDatabase pointsDatabase;
    private HashMap<String,Player > playerRegistry = new HashMap<>();
    private HashMap<UUID, Boolean> scoreRender = new HashMap<>();
    private chatListener chatListener_class = new chatListener(this);
    private Leaderboard leaderboardObject = new Leaderboard(this);
    private HashMap<UUID, String> stringPlayers;

    @Override

    public void onEnable() {
        // Plugin startup logic
        this.blocksBrokenToWrite = 0;
        this.blocksPlacedToWrite = 0;
        this.getServer().getPluginManager().registerEvents(this, this);
        this.getServer().getPluginManager().registerEvents(chatListener_class, this);
        try{
            if (!getDataFolder().exists()){
                getDataFolder().mkdirs();
            }
            //because we defined exception handling in class constructor, we need to deal with it here
            pointsDatabase = new PointsDatabase(getDataFolder().getAbsolutePath() + "/BlockStatsSQL.db");
            this.stringPlayers = getPointsDatabase().getAllPlayers();

            for (UUID s : stringPlayers.keySet()){
                System.out.println(stringPlayers.get(s));
            }

        } catch (SQLException ex){
            ex.printStackTrace();
            System.out.println("Failed to connect to database");
            Bukkit.getPluginManager().disablePlugin(this);
        }

        getLeaderboardObject().createLeaderBoard();


        getCommand("gdptotal").setExecutor(new GDP(this));
        getCommand("leaderboard").setExecutor(leaderboardObject);
        getCommand("disablechatscore").setExecutor(new DisableChatScore(this));
        getCommand("enablechatscore").setExecutor(new EnableChatScore(this));
        getCommand("gdp").setExecutor(new GdpSummary(this));

        // Checks if it is close to midnight so we can write today's data over before switching to new day.
        BukkitScheduler midnightScheduler = this.getServer().getScheduler();
        midnightScheduler.runTaskTimer(this, new tickUpdate(this), 40L, 40L);

        // Executes every 30 seconds. See TickUpdateDB.java for list of commands executed
        BukkitScheduler updateDataScheduler = this.getServer().getScheduler();
        updateDataScheduler.runTaskTimer(this, new TickUpdateDB(this), 0L, 300L);



    }
    @Override
    public void onDisable() {
        try {
            pointsDatabase.closeConnection();
        } catch (SQLException ex){
            ex.printStackTrace();
            System.out.println("Failed to close database");
        }
        try {
            updateDB();
        } catch(SQLException e){
            e.printStackTrace();
            System.out.println("Failed to update database.");
        }
    }

    public HashMap<UUID, Boolean> getEnabledScore(){
        return this.scoreRender;
    }

    public PointsDatabase getPointsDatabase(){
        return this.pointsDatabase;
    }

    public HashMap<UUID, String> getStringPlayers(){
        return this.stringPlayers;
    }

    public HashMap<String, Player> getPlayerRegistry(){
        return this.playerRegistry;
    }

    public chatListener getChatListener(){
        return this.chatListener_class;
    }

    public TreeMap<Float, String> getPlayerScores(){
        return this.leaderboardObject.getLeaderBoard();
    }

    public Leaderboard getLeaderboardObject(){
        return this.leaderboardObject;
    }


    public void midnightUpdateDb(){
        if (LocalTime.of(23, 59, 55).isBefore(LocalTime.now())){
            try {
                updateDB();
            } catch(SQLException e){
                e.printStackTrace();
                System.out.println("Failed to update database.");
            }
        }
    }

    @EventHandler
    public void playerJoins(PlayerJoinEvent event){
        try {
            if (!pointsDatabase.playerExists(event.getPlayer())) {
                pointsDatabase.addPlayer(event.getPlayer());
            }
            if (!pointsDatabase.playerTableExists(event.getPlayer().getUniqueId())){
                pointsDatabase.addPlayerTable(event.getPlayer().getUniqueId());
            }
            playerRegistry.putIfAbsent(event.getPlayer().getName(), event.getPlayer());

        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("Failed to add player to database");
        }
        // Add player to point chat config database if they aren't in there.
        UUID id = event.getPlayer().getUniqueId();
        this.scoreRender.putIfAbsent(id, true);
        this.blocksPlacedPlayerRegistry.putIfAbsent(id, 0);
        this.blocksBrokenPlayerRegistry.putIfAbsent(id, 0);
        this.stringPlayers.remove(event.getPlayer().getUniqueId());

        try {
            updateDB();
        } catch(SQLException e){
            e.printStackTrace();
            System.out.println("Failed to update database.");
        }

        float playerScore = computePlayerScore(event.getPlayer());
        getLeaderboardObject().getLeaderBoard().put(playerScore, event.getPlayer().getName());
        int playerPosition = computePlayerLeaderBoardPosition(event.getPlayer());
        Component text = leaderboardObject.getPositionColorLeaderBoard(playerPosition, playerScore);
        event.joinMessage(Component.text(event.getPlayer().getName()).color(text.color()).append(text).append(Component.text(" joined the game")).color(text.color()));

    }


    @EventHandler
    public void playerQuits(PlayerQuitEvent event){
        try {
            updateDB();
        } catch(SQLException e){
            e.printStackTrace();
            System.out.println("Failed to update database.");
        }
        blocksBrokenPlayerRegistry.remove(event.getPlayer().getUniqueId());
        blocksPlacedPlayerRegistry.remove(event.getPlayer().getUniqueId());
        this.stringPlayers.put(event.getPlayer().getUniqueId(), event.getPlayer().getName());
    }

    @EventHandler
    public void playerBreaksBlock(BlockBreakEvent event) {
        blocksBrokenToWrite++;
        UUID id = event.getPlayer().getUniqueId();
        blocksBrokenPlayerRegistry.put(id, blocksBrokenPlayerRegistry.get(id) + 1);
    }

    @EventHandler
    public void playerPlacesBlock(BlockPlaceEvent event){
        blocksPlacedToWrite++;
        UUID id = event.getPlayer().getUniqueId();
        blocksPlacedPlayerRegistry.put(id, blocksPlacedPlayerRegistry.get(id) + 1);
    }

    public void updateDB() throws SQLException{

        if (this.blocksBrokenToWrite == 0 && this.blocksPlacedToWrite == 0) return;
        getPointsDatabase().updateServerBlocksMined(this.blocksBrokenToWrite);
        getPointsDatabase().updateServerBlocksPlaced(this.blocksPlacedToWrite);
        for (UUID id : blocksPlacedPlayerRegistry.keySet()){
            int incrementValuePlaced = blocksPlacedPlayerRegistry.get(id);
            int incrementValueBroken = blocksBrokenPlayerRegistry.get(id);
            getPointsDatabase().updatePlayerBlocksMined(id, incrementValueBroken);
            getPointsDatabase().updateDatePlayerBlocksMined(id, incrementValueBroken);
            getPointsDatabase().updatePlayerBlocksPlaced(id, incrementValuePlaced);
            getPointsDatabase().updateDatePlayerBlocksPlaced(id, incrementValuePlaced);
            blocksPlacedPlayerRegistry.put(id, 0);
            blocksBrokenPlayerRegistry.put(id, 0);
        }
        this.blocksPlacedToWrite = 0;
        this.blocksBrokenToWrite = 0;
    }


    //@EventHandler
    //public void playerBreaksBlock(BlockBreakEvent event) throws SQLException{
    //    getPointsDatabase().updatePlayerBlocksMined(event.getPlayer());
    //    getPointsDatabase().updateServerBlocksMined();
    //    getPointsDatabase().updateDatePlayerBlocksMined(event.getPlayer());
    //}

    //@EventHandler
    //public void playerPlacesBlock(BlockPlaceEvent event) throws SQLException{
    //    getPointsDatabase().updatePlayerBlocksPlaced(event.getPlayer());
    //    getPointsDatabase().updateServerBlocksPlaced();
    //    getPointsDatabase().updateDatePlayerBlocksPlaced(event.getPlayer());
    //}


    public float computePlayerScore(Player p){
        try {
            float grossServerBlocksMined = getPointsDatabase().getTotalServerMined();
            float grossServerBlocksPlaced = getPointsDatabase().getTotalServerPlaced();
            float weekServerBlocksMined = getPointsDatabase().getWeeklyServerMined();
            float weekServerBlocksPlaced = getPointsDatabase().getWeeklyServerPlaced();

            float grossPlayerBlocksMined, grossPlayerBlocksPlaced, weekPlayerBlocksMined, weekPlayerBlocksPlaced;

            grossPlayerBlocksMined = getPointsDatabase().getPlayerBlocksMined(getPlayerRegistry().get(p.getName()));
            grossPlayerBlocksPlaced = getPointsDatabase().getPlayerBlocksPlaced(getPlayerRegistry().get(p.getName()));
            weekPlayerBlocksMined = getPointsDatabase().getWeeklyPlayerMined(getPlayerRegistry().get(p.getName()));
            weekPlayerBlocksPlaced = getPointsDatabase().getWeeklyPlayerPlaced(getPlayerRegistry().get(p.getName()));
            float score =
                    (float) (((grossPlayerBlocksMined / grossServerBlocksMined) * 0.10) +
                            ((grossPlayerBlocksPlaced / grossServerBlocksPlaced) * 0.30) +
                            ((weekPlayerBlocksMined / weekServerBlocksMined) * 0.20) +
                            ((weekPlayerBlocksPlaced / weekServerBlocksPlaced) * 0.40)) * 1000F;
            return score;
        }
        catch (SQLException ex){
            ex.printStackTrace();
        }
        return -1F;
    }

    public float computePlayerScore(UUID s){
        try {
            float grossServerBlocksMined = getPointsDatabase().getTotalServerMined();
            float grossServerBlocksPlaced = getPointsDatabase().getTotalServerPlaced();
            float weekServerBlocksMined = getPointsDatabase().getWeeklyServerMined();
            float weekServerBlocksPlaced = getPointsDatabase().getWeeklyServerPlaced();

            float grossPlayerBlocksMined, grossPlayerBlocksPlaced, weekPlayerBlocksMined, weekPlayerBlocksPlaced;

            grossPlayerBlocksMined = getPointsDatabase().getPlayerBlocksMined(s);
            grossPlayerBlocksPlaced = getPointsDatabase().getPlayerBlocksPlaced(s);
            weekPlayerBlocksMined = getPointsDatabase().getWeeklyPlayerMined(s);
            weekPlayerBlocksPlaced = getPointsDatabase().getWeeklyPlayerPlaced(s);
            float score =
                    (float) (((grossPlayerBlocksMined / grossServerBlocksMined) * 0.10) +
                            ((grossPlayerBlocksPlaced / grossServerBlocksPlaced) * 0.30) +
                            ((weekPlayerBlocksMined / weekServerBlocksMined) * 0.20) +
                            ((weekPlayerBlocksPlaced / weekServerBlocksPlaced) * 0.40)) * 1000F;
            return score;
        }
        catch (SQLException ex){
            ex.printStackTrace();
        }
        return -1F;
    }

    public int computePlayerLeaderBoardPosition(Player p){
        String playerName = p.getName();
        float score = computePlayerScore(p);
        if (getPlayerScores().isEmpty()){
            leaderboardObject.createLeaderBoard();
        }
        int i = 1;
        for (Float key : getPlayerScores().descendingKeySet()){
            String value = getPlayerScores().get(key);
            if (value.equals(playerName)){
                return i;
            }
            i++;
        }
        return -1;
    }

    public int computePlayerLeaderBoardPosition(Player p, float score){
        String playerName = p.getName();
        if (getPlayerScores().isEmpty()){
            leaderboardObject.createLeaderBoard();
        }
        int i = 1;
        for (Float key : getPlayerScores().descendingKeySet()){
            if (getPlayerScores().get(key).equals(playerName)){
                return i;
            }
            i++;
        }
        return -1;
    }

    public void updateMostGoated(){
        try {
            String oldGoat = getLeaderboardObject().getPreviousGoat();
            String newGoat = getLeaderboardObject().getCurrentGoat();
            System.out.println("newGoat = " + newGoat);
            System.out.println("oldGoat = " + ((oldGoat.isEmpty())? "EMPTY" : oldGoat));
            if (newGoat.isEmpty()) {
                System.out.println("The process is aborting updateMostGoated");
                return;
            }
            if (!oldGoat.equals(newGoat)){
                getPointsDatabase().deThrownOldGoat(newGoat, oldGoat);
                getPointsDatabase().incrementNumOfTimesGoat(newGoat, oldGoat);
            }
            getPointsDatabase().updateMostGoatedStreak(newGoat, oldGoat);

        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("Could not update Most Goated");
        }
    }
}
