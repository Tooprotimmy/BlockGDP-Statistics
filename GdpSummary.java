package org_example.blockStatsSQL;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.Style;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.block.Block;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.sql.SQLException;
import java.text.DecimalFormat;

import static java.lang.Math.abs;

public class GdpSummary implements CommandExecutor {

    private final BlockStatsSQL blockStatsPlugin;
    public GdpSummary(BlockStatsSQL blockStatsPlugin){
        this.blockStatsPlugin = blockStatsPlugin;
    }

        @Override
        public boolean onCommand(CommandSender sender, Command command, String s, String[] args){
            try {
                int todayServerPlaced = blockStatsPlugin.getPointsDatabase().getTodayServerPlaced();
                int todayServerMined = blockStatsPlugin.getPointsDatabase().getTodayServerMined();
                int yesterdayServerPlaced = blockStatsPlugin.getPointsDatabase().getYesterdayServerPlaced();
                int yesterdayServerMined = blockStatsPlugin.getPointsDatabase().getYesterdayServerMined();

                int weekServerPlaced = blockStatsPlugin.getPointsDatabase().getWeeklyServerPlaced();
                int weekServerMined = blockStatsPlugin.getPointsDatabase().getWeeklyServerMined();
                int lastWeekServerPlaced = blockStatsPlugin.getPointsDatabase().getPrevWeeklyServerPlaced();
                int lastWeekServerMined = blockStatsPlugin.getPointsDatabase().getPrevWeeklyServerMined();


                int absPlaceDifferenceToday = todayServerPlaced - yesterdayServerPlaced;
                int absBreakDifferenceToday = todayServerMined - yesterdayServerMined;

                int absPlaceDifferenceWeek = weekServerPlaced - lastWeekServerPlaced;
                int absBreakDifferenceWeek = weekServerMined - lastWeekServerMined;

                float percentPlaceChangeDay;
                float percentBlockChangeDay;
                float percentPlaceChangeWeek;
                float percentBlockChangeWeek;

                DecimalFormat df = new DecimalFormat("0.00");
                if (yesterdayServerPlaced == 0) percentPlaceChangeDay = -1;
                else{
                    percentPlaceChangeDay = ((float) absPlaceDifferenceToday / yesterdayServerPlaced) * 100F;
                }

                if (yesterdayServerMined == 0) percentBlockChangeDay = -1;
                else {
                    percentBlockChangeDay = ((float) absBreakDifferenceToday / yesterdayServerMined) * 100F;
                }

                if (lastWeekServerPlaced == 0) percentPlaceChangeWeek = -1;
                else{
                    percentPlaceChangeWeek = ((float) absPlaceDifferenceWeek / lastWeekServerPlaced) * 100F;
                }

                if (lastWeekServerMined == 0) percentBlockChangeWeek = -1;
                else {
                    percentBlockChangeWeek = ((float) absBreakDifferenceWeek / lastWeekServerMined) * 100F;
                }

                Component todaysPlacement = Component.text("Today's Placement:").color(NamedTextColor.AQUA).decoration(TextDecoration.UNDERLINED, true).append(Component.text(" ")).decoration(TextDecoration.UNDERLINED,false).append(Component.text(todayServerPlaced).color(NamedTextColor.AQUA));
                Component todaysMined = Component.text("Today's Mined:").color(NamedTextColor.AQUA).decoration(TextDecoration.UNDERLINED, true).append(Component.text(" ")).decoration(TextDecoration.UNDERLINED,false).append(Component.text(todayServerMined).color(NamedTextColor.AQUA));

                Component weekPlacement = Component.text("Week's Placement:").color(NamedTextColor.AQUA).decoration(TextDecoration.UNDERLINED, true).append(Component.text(" ")).decoration(TextDecoration.UNDERLINED,false).append(Component.text(weekServerPlaced).color(NamedTextColor.AQUA));
                Component weekMined = Component.text("Week's Mined:").color(NamedTextColor.AQUA).decoration(TextDecoration.UNDERLINED, true).append(Component.text(" ")).decoration(TextDecoration.UNDERLINED,false).append(Component.text(weekServerMined).color(NamedTextColor.AQUA));

                if (percentPlaceChangeDay == -1) sender.sendMessage(todaysPlacement.append(Component.text("  (Yesterday's data is unavailable.)").color(NamedTextColor.WHITE).decoration(TextDecoration.UNDERLINED, false)));
                else if (percentPlaceChangeDay < 0) sender.sendMessage(todaysPlacement.append(Component.text("  (").color(NamedTextColor.RED).decoration(TextDecoration.UNDERLINED, false).append(Component.text(df.format(percentPlaceChangeDay))).color(NamedTextColor.RED).append(Component.text("%)")).color(NamedTextColor.RED)));
                else sender.sendMessage(todaysPlacement.append(Component.text("  (").color(NamedTextColor.GREEN).decoration(TextDecoration.UNDERLINED, false).append(Component.text(df.format(percentPlaceChangeDay))).color(NamedTextColor.GREEN).append(Component.text("%)")).color(NamedTextColor.GREEN)));

                if (percentBlockChangeDay == -1) sender.sendMessage(todaysMined.append(Component.text("  (Yesterday's data is unavailable.)").color(NamedTextColor.WHITE).decoration(TextDecoration.UNDERLINED, false)));
                else if (percentBlockChangeDay < 0) sender.sendMessage(todaysMined.append(Component.text("  (").color(NamedTextColor.RED).decoration(TextDecoration.UNDERLINED, false).append(Component.text(df.format(percentBlockChangeDay))).color(NamedTextColor.RED).append(Component.text("%)")).color(NamedTextColor.RED)));
                else sender.sendMessage(todaysMined.append(Component.text("  (").color(NamedTextColor.GREEN).decoration(TextDecoration.UNDERLINED, false).append(Component.text(df.format(percentBlockChangeDay))).color(NamedTextColor.GREEN).append(Component.text("%)")).color(NamedTextColor.GREEN)));

                if (percentPlaceChangeWeek == -1) sender.sendMessage(weekPlacement.append(Component.text("  (Last week's data is unavailable.)").color(NamedTextColor.WHITE).decoration(TextDecoration.UNDERLINED, false)));
                else if (percentPlaceChangeWeek < 0) sender.sendMessage(weekPlacement.append(Component.text("  (").color(NamedTextColor.RED).decoration(TextDecoration.UNDERLINED, false).append(Component.text(df.format(percentPlaceChangeWeek))).color(NamedTextColor.RED).append(Component.text("%)")).color(NamedTextColor.RED)));
                else sender.sendMessage(weekPlacement.append(Component.text("  (").color(NamedTextColor.GREEN).decoration(TextDecoration.UNDERLINED, false).append(Component.text(df.format(percentPlaceChangeWeek))).color(NamedTextColor.GREEN).append(Component.text("%)")).color(NamedTextColor.GREEN)));

                if (percentBlockChangeWeek == -1) sender.sendMessage(weekMined.append(Component.text("  (Last week's data is unavailable.)").color(NamedTextColor.WHITE).decoration(TextDecoration.UNDERLINED, false)));
                else if (percentBlockChangeWeek < 0) sender.sendMessage(weekMined.append(Component.text("  (").color(NamedTextColor.RED).decoration(TextDecoration.UNDERLINED, false).append(Component.text(df.format(percentBlockChangeWeek))).color(NamedTextColor.RED).append(Component.text("%)")).color(NamedTextColor.RED)));
                else sender.sendMessage(weekMined.append(Component.text("  (").color(NamedTextColor.GREEN).decoration(TextDecoration.UNDERLINED, false).append(Component.text(df.format(percentBlockChangeWeek))).color(NamedTextColor.GREEN).append(Component.text("%)")).color(NamedTextColor.GREEN)));



            } catch (SQLException e){
                e.printStackTrace();
                System.out.println("failed to retrieve server placed");
            }
        return true;
    }





}
