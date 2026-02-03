package org_example.blockStatsSQL;

import java.sql.*;
import java.time.LocalDate;
import java.util.*;
import java.util.Date;

import org.bukkit.Bukkit;
import org.bukkit.Server;
import org.bukkit.entity.Player;
//track points for a player...
//getters and setters for player data
public class PointsDatabase {

    //SELECT - extracts data from a database
    //UPDATE - updates data in a database
    //DELETE - deletes data from a database
    //INSERT INTO - inserts new data into a database
    //CREATE DATABASE - creates a new database
    //ALTER DATABASE - modifies a database
    //CREATE TABLE - creates a new table
    //ALTER TABLE - modifies a table
    //DROP TABLE - deletes a table
    //CREATE INDEX - creates an index (search key)
    //DROP INDEX - deletes an index

    private final Connection connection;

    //whoever calls constructor will have to handle exception
    public PointsDatabase(String path) throws SQLException { //represents path to database file
        //will throw exception if the path is not found...
        connection = DriverManager.getConnection("jdbc:sqlite:" + path); //how to connect database

        //creating tables necessary for plugin...
        //TRY with resources which will automatically deallocate resources...

        try (Statement statement = connection.createStatement()) {
            statement.execute("""
                    CREATE TABLE IF NOT EXISTS players (
                    uuid TEXT PRIMARY KEY,
                    username TEXT NOT NULL,
                    blocksPlaced INTEGER NOT NULL DEFAULT 0,
                    blocksMined INTEGER NOT NULL DEFAULT 0,
                    leaderStreak INTEGER NOT NULL DEFAULT 0,
                    numTimesLeader INTEGER NOT NULL DEFAULT 0,
                    longestStreak INTEGER NOT NULL DEFAULT 0,
                    streakStart TEXT NOT NULL,
                    startLongestStreak TEXT NOT NULL,
                    endLongestStreak TEXT NOT NULL)
                    """);
            statement.execute("""
                    CREATE TABLE IF NOT EXISTS server (
                    date TEXT PRIMARY KEY,
                    blocksPlaced INTEGER NOT NULL DEFAULT 0,
                    blocksMined INTEGER NOT NULL DEFAULT 0)
                    """);
        }


        //try (Statement statement = connection.createStatement()) {
        //    statement.execute("""
        //            CREATE TABLE IF NOT EXISTS server (
        //            date TEXT PRIMARY KEY,
        //            blocksPlaced INTEGER NOT NULL DEFAULT 0,
        //            blocksMined INTEGER NOT NULL DEFAULT 0)
        //            """);
        //}

         //end the query...
        //Statement statement = connection.createStatement();
        //statement.execute("""
        //      CREATE TABLE IF NOT EXISTS serverStats (
        //      blocksMined INTEGER NOT NULL DEFAULT 0,
        //      blocksPlaced INTEGER NOT NULL DEFAULT 0,
        //
        //
        //

    }

    public void closeConnection() throws SQLException{
        if (connection != null && !connection.isClosed()){
            connection.close();
        }
    }



    public boolean playerTableExists(UUID id) throws SQLException{
        try(PreparedStatement preparedStatement = connection.prepareStatement("SELECT name FROM sqlite_master WHERE type='table' AND name = ?")){
            preparedStatement.setString(1, id.toString());
            ResultSet resultSet = preparedStatement.executeQuery();
            return resultSet.next();
        }
    }

    public boolean dateExists() throws SQLException{
        try(PreparedStatement preparedStatement = connection.prepareStatement("SELECT * FROM server WHERE date = DATE('now','localtime')")){
            ResultSet resultSet = preparedStatement.executeQuery();
            return resultSet.next();
        }
    }

    public void addDate() throws SQLException{
        //type of statement to put values into sql query to prevent SQL injection and TRY WITH RESOURCES TECHNIQUE
        try (PreparedStatement preparedStatement = connection.prepareStatement("INSERT INTO server (date) VALUES (DATE('now','localtime'))")){ //?'s are the data we are injecting
            preparedStatement.executeUpdate();
        }
    }

    public boolean playerDateExists(UUID id) throws SQLException{
        try(PreparedStatement preparedStatement = connection.prepareStatement("""
                SELECT * FROM \"""" + id.toString() + "\" " + """
                WHERE date = DATE('now','localtime')
                """)){
            ResultSet resultSet = preparedStatement.executeQuery();
            return resultSet.next();
        }
    }

    public void addPlayerTable(UUID id) throws SQLException{
        //type of statement to put values into sql query to prevent SQL injection and TRY WITH RESOURCES TECHNIQUE
        String sql = "CREATE TABLE IF NOT EXISTS \"" + id.toString() + "\" (" +
                "date TEXT PRIMARY KEY, " +
                "blocksPlaced INTEGER NOT NULL DEFAULT 0, " +
                "blocksMined INTEGER NOT NULL DEFAULT 0" +
                ");";
        //System.out.println(sql);

        try (PreparedStatement preparedStatement = connection.prepareStatement(sql)){ //?'s are the data we are injecting
            preparedStatement.executeUpdate();
        }
    }

    public void addPlayerDate(UUID id) throws SQLException{
        //type of statement to put values into sql query to prevent SQL injection and TRY WITH RESOURCES TECHNIQUE
        try (PreparedStatement preparedStatement = connection.prepareStatement("""
                INSERT INTO \"""" + id.toString() + "\" " + """
                (date) VALUES (DATE('now','localtime'))
                """)){
            preparedStatement.executeUpdate();
        }
    }

    public void updateDatePlayerBlocksPlaced(UUID id, int incrementValue) throws SQLException{
        if (!playerTableExists(id)){
            addPlayerTable(id);
        }

        if (!playerDateExists(id) ){ //POSSIBLE BUG: player sync issues with "player"
            addPlayerDate(id);
        }
        try (PreparedStatement preparedStatement = connection.prepareStatement("""
                UPDATE \"""" + id + "\" " + """
                SET blocksPlaced = blocksPlaced + """ + incrementValue + " " + """ 
                WHERE date = DATE('now','localtime')
                """)){
            preparedStatement.executeUpdate();
        }
    }


    public void updateDatePlayerBlocksMined(UUID id, int incrementValue) throws SQLException{

        if (!playerTableExists(id)){
            addPlayerTable(id);
        }

        if (!playerDateExists(id) ){ //POSSIBLE BUG: player sync issues with "player"
            addPlayerDate(id);
        }

        try (PreparedStatement preparedStatement = connection.prepareStatement("""
                UPDATE \"""" + id + "\" " + """
                SET blocksMined = blocksMined + """ + incrementValue + " " + """ 
                WHERE date = DATE('now','localtime')
                """)){
            preparedStatement.executeUpdate();
        }
    }


    public void updatePlayerBlocksMined(UUID id, int incrementValue) throws SQLException{
        //if (!playerExists(p)){
        //    addPlayer(p);
        //}

        try (PreparedStatement preparedStatement = connection.prepareStatement("UPDATE players SET blocksMined = blocksMined + " + incrementValue + " WHERE uuid = ?")){
            preparedStatement.setString(1, id.toString());
            preparedStatement.executeUpdate();
        }
    }

    public void updatePlayerBlocksPlaced(UUID id, int incrementValue) throws SQLException{

        //if (!playerExists(p)){
        //    addPlayer(p);
        //}

        try (PreparedStatement preparedStatement = connection.prepareStatement("UPDATE players SET blocksPlaced = blocksPlaced + " + incrementValue +" WHERE uuid = ?")){
            preparedStatement.setString(1, id.toString());
            preparedStatement.executeUpdate();
        }
    }


    public void updateServerBlocksMined(int incrementValue) throws SQLException{
        if (!dateExists()){
            addDate();
        }
        try (PreparedStatement preparedStatement = connection.prepareStatement("UPDATE server SET blocksMined = blocksMined + " + incrementValue +" WHERE date = DATE('now','localtime')")){
            preparedStatement.executeUpdate();
        }
    }

    public void updateServerBlocksPlaced(int incrementValue) throws SQLException{
        if (!dateExists()){
            addDate();
        }
        try (PreparedStatement preparedStatement = connection.prepareStatement("UPDATE server SET blocksPlaced = blocksPlaced + " + incrementValue +" WHERE date = DATE('now','localtime')")){
            preparedStatement.executeUpdate();
        }
    }

    public int getServerBlocksMined(String date) throws SQLException{
        try (PreparedStatement preparedStatement = connection.prepareStatement("SELECT blocksMined FROM server WHERE date = ?")){
            preparedStatement.setString(1, date);
            ResultSet resultSet = preparedStatement.executeQuery();
            if (resultSet.next()){
                return resultSet.getInt("blocksMined");
            } else{
                return 0;
            }
        }
    }

    public int getServerBlocksPlaced(String date) throws SQLException{
        try (PreparedStatement preparedStatement = connection.prepareStatement("SELECT blocksPlaced FROM server WHERE date = ?")){
            preparedStatement.setString(1, date);
            ResultSet resultSet = preparedStatement.executeQuery();
            if (resultSet.next()){
                return resultSet.getInt("blocksPlaced");
            } else{
                return 0;
            }
        }
    }

    public int getPlayerBlocksMined(Player p) throws SQLException{
        try (PreparedStatement preparedStatement = connection.prepareStatement("SELECT blocksMined FROM players WHERE uuid = ?")){
            preparedStatement.setString(1, p.getUniqueId().toString());
            ResultSet resultSet = preparedStatement.executeQuery();
            if (resultSet.next()){
                return resultSet.getInt("blocksMined");
            } else{
                return 0;
            }
        }
    }

    public int getPlayerBlocksPlaced(Player p) throws SQLException{
        try (PreparedStatement preparedStatement = connection.prepareStatement("SELECT blocksPlaced FROM players WHERE uuid = ?")){
            preparedStatement.setString(1, p.getUniqueId().toString());
            ResultSet resultSet = preparedStatement.executeQuery();
            if (resultSet.next()){
                return resultSet.getInt("blocksPlaced");
            } else{
                return 0;
            }
        }
    }

    public int getPlayerBlocksMined(UUID id) throws SQLException{
        try (PreparedStatement preparedStatement = connection.prepareStatement("SELECT blocksMined FROM players WHERE uuid = ?")){
            preparedStatement.setString(1, id.toString());
            ResultSet resultSet = preparedStatement.executeQuery();
            if (resultSet.next()){
                return resultSet.getInt("blocksMined");
            } else{
                return 0;
            }
        }
    }

    public int getPlayerBlocksPlaced(UUID id) throws SQLException{
        try (PreparedStatement preparedStatement = connection.prepareStatement("SELECT blocksPlaced FROM players WHERE uuid = ?")){
            preparedStatement.setString(1, id.toString());
            ResultSet resultSet = preparedStatement.executeQuery();
            if (resultSet.next()){
                return resultSet.getInt("blocksPlaced");
            } else{
                return 0;
            }
        }
    }


    public HashMap<UUID, String> getAllPlayers() throws SQLException{
        HashMap<UUID, String> playerStrings = new HashMap<>();
        try (PreparedStatement preparedStatement = connection.prepareStatement("SELECT uuid, username FROM players")){
            ResultSet resultSet = preparedStatement.executeQuery();
            while (resultSet.next()){
                playerStrings.put(UUID.fromString(resultSet.getString(1)) ,resultSet.getString(2));
            }
        }
        return playerStrings;
    }


    //public int getPlayerPoints(Player player) throws SQLException{
    //    try (PreparedStatement preparedStatement = connection.prepareStatement("SELECT points FROM players WHERE uuid = ?")){
    //        preparedStatement.setString(1, player.getUniqueId().toString());
    //        ResultSet resultSet = preparedStatement.executeQuery();
    //        if (resultSet.next()){
    //            return resultSet.getInt("points");
    //        } else{
    //            return 0;
    //        }
    //    }
    //}


    public int getWeeklyServerMined() throws SQLException{
        int total = 0;
        String today = LocalDate.now().toString();
        String lastWeek = LocalDate.now().minusWeeks(1).toString();

        String sql = "SELECT COALESCE(SUM(blocksMined),0) FROM server WHERE date BETWEEN (\""+lastWeek + "\") AND (\""+today +"\")";
        try (PreparedStatement preparedStatement = connection.prepareStatement(sql)){
            ResultSet resultSet = preparedStatement.executeQuery();
            if (resultSet.next()){
                total += resultSet.getInt(1);
            }
        }
        return total;
    }

    public int getWeeklyServerPlaced() throws SQLException{
        int total = 0;
        String today = LocalDate.now().toString();
        String lastWeek = LocalDate.now().minusWeeks(1).toString();

        String sql = "SELECT COALESCE(SUM(blocksPlaced),0) FROM server WHERE date BETWEEN (\""+lastWeek + "\") AND (\""+today +"\")";
        try (PreparedStatement preparedStatement = connection.prepareStatement(sql)){
            ResultSet resultSet = preparedStatement.executeQuery();
            if (resultSet.next()){
                total += resultSet.getInt(1);
            }
        }
        return total;
    }

    public int getWeeklyPlayerMined(Player p) throws SQLException{
        int total = 0;
        String today = LocalDate.now().toString();
        String lastWeek = LocalDate.now().minusWeeks(1).toString();
        String ID = p.getUniqueId().toString();

        String sql = "SELECT COALESCE(SUM(blocksMined),0) FROM \"" + ID + "\" WHERE date BETWEEN (\""+lastWeek + "\") AND (\""+today +"\")";
        try (PreparedStatement preparedStatement = connection.prepareStatement(sql)){
            ResultSet resultSet = preparedStatement.executeQuery();
            if (resultSet.next()){
                total += resultSet.getInt(1);
            }
        }
        return total;
    }

    public int getWeeklyPlayerPlaced(Player p) throws SQLException{
        int total = 0;
        String today = LocalDate.now().toString();
        String lastWeek = LocalDate.now().minusWeeks(1).toString();
        String ID = p.getUniqueId().toString();

        String sql = "SELECT COALESCE(SUM(blocksPlaced),0) FROM \"" + ID + "\" WHERE date BETWEEN (\""+lastWeek + "\") AND (\""+today +"\")";
        try (PreparedStatement preparedStatement = connection.prepareStatement(sql)){
            ResultSet resultSet = preparedStatement.executeQuery();
            if (resultSet.next()){
                total += resultSet.getInt(1);
            }
        }
        return total;
    }

    public int getWeeklyPlayerMined(UUID id) throws SQLException{
        int total = 0;
        String today = LocalDate.now().toString();
        String lastWeek = LocalDate.now().minusWeeks(1).toString();
        String ID = id.toString();

        String sql = "SELECT COALESCE(SUM(blocksMined),0) FROM \"" + ID + "\" WHERE date BETWEEN (\""+lastWeek + "\") AND (\""+today +"\")";
        try (PreparedStatement preparedStatement = connection.prepareStatement(sql)){
            ResultSet resultSet = preparedStatement.executeQuery();
            if (resultSet.next()){
                total += resultSet.getInt(1);
            }
        }
        return total;
    }

    public int getWeeklyPlayerPlaced(UUID id) throws SQLException{
        int total = 0;
        String today = LocalDate.now().toString();
        String lastWeek = LocalDate.now().minusWeeks(1).toString();
        String ID = id.toString();

        String sql = "SELECT COALESCE(SUM(blocksPlaced),0) FROM \"" + ID + "\" WHERE date BETWEEN (\""+lastWeek + "\") AND (\""+today +"\")";
        try (PreparedStatement preparedStatement = connection.prepareStatement(sql)){
            ResultSet resultSet = preparedStatement.executeQuery();
            if (resultSet.next()){
                total += resultSet.getInt(1);
            }
        }
        return total;
    }

    public int getPrevWeeklyServerMined() throws SQLException{
        int total = 0;
        String lastLastWeek = LocalDate.now().minusWeeks(2).toString();
        String lastWeek = LocalDate.now().minusWeeks(1).toString();

        String sql = "SELECT COALESCE(SUM(blocksMined),0) FROM server WHERE date BETWEEN (\""+lastLastWeek + "\") AND (\""+lastWeek +"\")";
        try (PreparedStatement preparedStatement = connection.prepareStatement(sql)){
            ResultSet resultSet = preparedStatement.executeQuery();
            if (resultSet.next()){
                total += resultSet.getInt(1);
            }
        }
        return total;
    }

    public int getPrevWeeklyServerPlaced() throws SQLException{
        int total = 0;
        String lastLastWeek = LocalDate.now().minusWeeks(2).toString();
        String lastWeek = LocalDate.now().minusWeeks(1).toString();

        String sql = "SELECT COALESCE(SUM(blocksPlaced),0) FROM server WHERE date BETWEEN (\""+lastLastWeek + "\") AND (\""+lastWeek +"\")";
        try (PreparedStatement preparedStatement = connection.prepareStatement(sql)){
            ResultSet resultSet = preparedStatement.executeQuery();
            if (resultSet.next()){
                total += resultSet.getInt(1);
            }
        }
        return total;
    }

    public int getPrevWeeklyPlayerMined(Player p) throws SQLException{
        int total = 0;
        String lastLastWeek = LocalDate.now().minusWeeks(2).toString();
        String lastWeek = LocalDate.now().minusWeeks(1).toString();
        String ID = p.getUniqueId().toString();

        String sql = "SELECT COALESCE(SUM(blocksMined),0) FROM \"" + ID + "\" WHERE date BETWEEN (\""+lastLastWeek + "\") AND (\""+lastWeek +"\")";
        try (PreparedStatement preparedStatement = connection.prepareStatement(sql)){
            ResultSet resultSet = preparedStatement.executeQuery();
            if (resultSet.next()){
                total += resultSet.getInt(1);
            }
        }
        return total;
    }

    public int getPrevWeeklyPlayerPlaced(Player p) throws SQLException{
        int total = 0;
        String lastLastWeek = LocalDate.now().minusWeeks(2).toString();
        String lastWeek = LocalDate.now().minusWeeks(1).toString();
        String ID = p.getUniqueId().toString();

        String sql = "SELECT COALESCE(SUM(blocksPlaced),0) FROM \"" + ID + "\" WHERE date BETWEEN (\""+lastLastWeek + "\") AND (\""+lastWeek +"\")";
        try (PreparedStatement preparedStatement = connection.prepareStatement(sql)){
            ResultSet resultSet = preparedStatement.executeQuery();
            if (resultSet.next()){
                total += resultSet.getInt(1);
            }
        }
        return total;
    }



    public int getTodayPlayerPlaced(Player p) throws SQLException{
        int total = 0;
        String today = LocalDate.now().toString();
        String ID = p.getUniqueId().toString();

        String sql = "SELECT blocksPlaced FROM \"" + ID + "\" WHERE date = \""+today + "\"";
        try (PreparedStatement preparedStatement = connection.prepareStatement(sql)){
            ResultSet resultSet = preparedStatement.executeQuery();
            if (resultSet.next()){
                total = resultSet.getInt(1);
            }
        }
        return total;
    }

    public int getTodayPlayerMined(Player p) throws SQLException{
        int total = 0;
        String today = LocalDate.now().toString();
        String ID = p.getUniqueId().toString();

        String sql = "SELECT blocksMined FROM \"" + ID + "\" WHERE date = \""+today + "\"";
        try (PreparedStatement preparedStatement = connection.prepareStatement(sql)){
            ResultSet resultSet = preparedStatement.executeQuery();
            if (resultSet.next()){
                total = resultSet.getInt(1);
            }
        }
        return total;
    }

    public int getYesterdayPlayerPlaced(Player p) throws SQLException{
        int total = 0;
        String yesterday = LocalDate.now().minusDays(1).toString();
        String ID = p.getUniqueId().toString();

        String sql = "SELECT blocksPlaced FROM \"" + ID + "\" WHERE date = \""+yesterday + "\"";
        try (PreparedStatement preparedStatement = connection.prepareStatement(sql)){
            ResultSet resultSet = preparedStatement.executeQuery();
            if (resultSet.next()){
                total = resultSet.getInt(1);
            }
        }
        return total;
    }

    public int getYesterdayPlayerMined(Player p) throws SQLException{
        int total = 0;
        String yesterday = LocalDate.now().minusDays(1).toString();
        String ID = p.getUniqueId().toString();

        String sql = "SELECT blocksMined FROM \"" + ID + "\" WHERE date = \""+yesterday + "\"";
        try (PreparedStatement preparedStatement = connection.prepareStatement(sql)){
            ResultSet resultSet = preparedStatement.executeQuery();
            if (resultSet.next()){
                total = resultSet.getInt(1);
            }
        }
        return total;
    }



    //SERVER PLACED
    public int getTodayServerPlaced() throws SQLException{
        int total = 0;
        String today = LocalDate.now().toString();
        String sql = "SELECT blocksPlaced FROM server WHERE date = \""+today + "\"";
        try (PreparedStatement preparedStatement = connection.prepareStatement(sql)){
            ResultSet resultSet = preparedStatement.executeQuery();
            if (resultSet.next()){
                total = resultSet.getInt(1);
            }
        }
        return total;
    }

    public int getTodayServerMined() throws SQLException{
        int total = 0;
        String today = LocalDate.now().toString();


        String sql = "SELECT blocksMined FROM server WHERE date = \""+today + "\"";
        try (PreparedStatement preparedStatement = connection.prepareStatement(sql)){
            ResultSet resultSet = preparedStatement.executeQuery();
            if (resultSet.next()){
                total = resultSet.getInt(1);
            }
        }
        return total;
    }

    public int getYesterdayServerPlaced() throws SQLException{
        int total = 0;
        String yesterday = LocalDate.now().minusDays(1).toString();

        String sql = "SELECT blocksPlaced FROM server WHERE date = \""+yesterday + "\"";
        try (PreparedStatement preparedStatement = connection.prepareStatement(sql)){
            ResultSet resultSet = preparedStatement.executeQuery();
            if (resultSet.next()){
                total = resultSet.getInt(1);
            }
        }
        return total;
    }

    public int getYesterdayServerMined() throws SQLException{
        int total = 0;
        String yesterday = LocalDate.now().minusDays(1).toString();

        String sql = "SELECT blocksMined FROM server WHERE date = \""+yesterday + "\"";
        try (PreparedStatement preparedStatement = connection.prepareStatement(sql)){
            ResultSet resultSet = preparedStatement.executeQuery();
            if (resultSet.next()){
                total = resultSet.getInt(1);
            }
        }
        return total;
    }





    public int getTotalServerMined() throws SQLException {
        int total = 0;
        try (PreparedStatement preparedStatement = connection.prepareStatement("SELECT SUM(blocksMined) FROM players")){
            ResultSet resultSet = preparedStatement.executeQuery();
            if (resultSet.next()){
                total += resultSet.getInt(1);
            }
        }
        return total;
    }

    public int getTotalServerPlaced() throws SQLException {
        int total = 0;
        try (PreparedStatement preparedStatement = connection.prepareStatement("SELECT SUM(blocksPlaced) FROM players")){
            ResultSet resultSet = preparedStatement.executeQuery();

            if (resultSet.next()){
                total += resultSet.getInt(1);
            }
        }
        return total;
    }

    //public void updateServerBlocksMined(Player p) throws SQLException{
    //    try (PreparedStatement preparedStatement = connection.prepareStatement("UPDATE server SET blocksPlaced = blocksPlaced + 1 WHERE uuid = ?")){
    //        preparedStatement.setString(1, p.getUniqueId().toString());
    //        preparedStatement.executeUpdate();
    //    }
    //}

    public void addPlayer(Player p) throws SQLException{
        //type of statement to put values into sql query to prevent SQL injection and TRY WITH RESOURCES TECHNIQUE
        try (PreparedStatement preparedStatement = connection.prepareStatement("INSERT INTO players (uuid, username) VALUES (?, ?)")){ //?'s are the data we are injecting
            preparedStatement.setString(1, p.getUniqueId().toString());
            preparedStatement.setString(2, p.getName());
            preparedStatement.executeUpdate();
        }
    }

    public boolean playerExists(Player p) throws SQLException{
        try(PreparedStatement preparedStatement = connection.prepareStatement("SELECT * FROM players WHERE uuid = ?")){
            preparedStatement.setString(1, p.getUniqueId().toString());
            ResultSet resultSet = preparedStatement.executeQuery();
            return resultSet.next();
        }
    }

    // Incremented in seconds
    public void updateMostGoatedStreak(String newGoat, String oldGoat) throws SQLException{
        ///System.out.println("newGoat = " + newGoat);
        ///System.out.println("oldGoat = " + ((oldGoat.isEmpty())? "EMPTY" : oldGoat));
        //if (!newGoat.equals(oldGoat)) {
            try (PreparedStatement preparedStatement = connection.prepareStatement("UPDATE players SET leaderStreak = leaderStreak + 30 WHERE username = ?")) {
                preparedStatement.setString(1, newGoat);
                preparedStatement.executeUpdate();
            }
        //}

        newRecordStreakNewGoat(newGoat);
    }

    public void deThrownOldGoat(String newGoat, String oldGoat) throws SQLException{
        if (!oldGoat.isEmpty()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement("UPDATE players SET leaderStreak = 0 WHERE username = ?")) {
                preparedStatement.setString(1, oldGoat);
                preparedStatement.executeUpdate();
            }
        }

        try(PreparedStatement preparedStatement = connection.prepareStatement("UPDATE players SET streakStart = DATE('now','localtime') WHERE username = ?")){
            preparedStatement.setString(1, newGoat);
            preparedStatement.executeUpdate();
        }
        newRecordStreakOldGoat(oldGoat);
    }

    public void incrementNumOfTimesGoat(String newGoat, String oldGoat) throws SQLException{
        try(PreparedStatement preparedStatement = connection.prepareStatement("UPDATE players SET numTimesLeader = numTimesLeader + 1 WHERE username = ?")){
            preparedStatement.setString(1, newGoat);
            preparedStatement.executeUpdate();
        }
    }


    // WARNING: could  be expensive to write to disk every 30 seconds...
    // The current goat is still the goat and his current streak is his best (updated every 30 seconds)
    public void newRecordStreakNewGoat(String newGoat) throws SQLException{
        int currStreak = 0;
        int longestStreak = 0;
        String streakStart = "";
        try(PreparedStatement preparedStatement = connection.prepareStatement("SELECT leaderStreak, longestStreak, streakStart FROM players WHERE username = ?")){
            preparedStatement.setString(1, newGoat);
            ResultSet resultSet = preparedStatement.executeQuery();
            while (resultSet.next()){
                currStreak = resultSet.getInt(1);
                longestStreak = resultSet.getInt(2);
                streakStart = resultSet.getString(3);
            }
        }

        if (currStreak > longestStreak){

            try(PreparedStatement preparedStatement = connection.prepareStatement(  "UPDATE players SET longestStreak = "  + currStreak + " WHERE username = ?")){
                preparedStatement.setString(1, newGoat);
                preparedStatement.executeUpdate();
            }

            try(PreparedStatement preparedStatement = connection.prepareStatement(  "UPDATE players SET startLongestStreak = \"" + streakStart + "\" WHERE username = ?")){
                preparedStatement.setString(1, newGoat);
                preparedStatement.executeUpdate();
            }

            try(PreparedStatement preparedStatement = connection.prepareStatement(  "UPDATE players SET endLongestStreak = DATE('now','localtime') WHERE username = ?")){
                preparedStatement.setString(1, newGoat);
                preparedStatement.executeUpdate();
            }
        }
    }


    // The old goat is dethrowned and his streak is a personal best.
    public void newRecordStreakOldGoat(String oldGoat) throws SQLException{
        if (oldGoat.isEmpty()) return;
        int currStreak = 0;
        int longestStreak = 0;
        String streakStart = "";
        try(PreparedStatement preparedStatement = connection.prepareStatement("SELECT leaderStreak, longestStreak, streakStart FROM players WHERE username = ?")){
            preparedStatement.setString(1, oldGoat);
            ResultSet resultSet = preparedStatement.executeQuery();
            while (resultSet.next()){
                currStreak = resultSet.getInt(1);
                longestStreak = resultSet.getInt(2);
                streakStart = resultSet.getString(3);
            }
        }

        if (currStreak > longestStreak){
            // Update raw time count of the historical streak length in seconds
            try(PreparedStatement preparedStatement = connection.prepareStatement(  "UPDATE players SET longestStreak = "  + currStreak + " WHERE username = ?")){
                preparedStatement.setString(1, oldGoat);
                preparedStatement.executeUpdate();
            }

            // Set start of the historic streak
            try(PreparedStatement preparedStatement = connection.prepareStatement(  "UPDATE players SET startLongestStreak = \"" + streakStart + "\" WHERE username = ?")){
                preparedStatement.setString(1, oldGoat);
                preparedStatement.executeUpdate();
            }
            // Set end of the historic streak
            try(PreparedStatement preparedStatement = connection.prepareStatement(  "UPDATE players SET endLongestStreak = DATE('now','localtime') WHERE username = ?")){
                preparedStatement.setString(1, oldGoat);
                preparedStatement.executeUpdate();
            }
        }
    }


    //increment numTimesGoat
    //deThrown = 0



}
