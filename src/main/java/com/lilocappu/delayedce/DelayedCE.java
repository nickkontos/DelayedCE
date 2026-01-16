package com.lilocappu.delayedce;

import ce.ajneb97.api.ConditionalEventsCallEvent;
import ce.ajneb97.model.StoredVariable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerAdvancementDoneEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Plugin: DelayedCE
 * Purpose: Delays ConditionalEvents triggers so vanilla broadcasts happen first.
 * Notes: Built for Paper 1.21.x (Java 21).
 */

public final class DelayedCE extends JavaPlugin implements Listener {
    // Compile with Java 21 target (class file version 65) for Paper 1.21.x.
    private List<String> advancementEvents = Collections.emptyList();
    private List<String> deathEvents = Collections.emptyList();
    private List<String> deathSkipWorlds = Collections.emptyList();
    private List<String> joinEvents = Collections.emptyList();
    private List<String> quitEvents = Collections.emptyList();
    private long delayTicks = 1L;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        loadConfigValues();
        Bukkit.getPluginManager().registerEvents(this, this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!command.getName().equalsIgnoreCase("cedelay")) {
            return false;
        }
        if (args.length == 1 && args[0].equalsIgnoreCase("reload")) {
            reloadConfig();
            loadConfigValues();
            sender.sendMessage("[DelayedCE] Config reloaded.");
            return true;
        }
        sender.sendMessage("[DelayedCE] Usage: /cedelay reload");
        return true;
    }

    private void loadConfigValues() {
        advancementEvents = getConfig().getStringList("advancement_events");
        deathEvents = getConfig().getStringList("death_events");
        deathSkipWorlds = getConfig().getStringList("death_skip_worlds");
        joinEvents = getConfig().getStringList("join_events");
        quitEvents = getConfig().getStringList("quit_events");
        delayTicks = Math.max(0L, getConfig().getLong("delay_ticks", 1L));
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onAdvancement(PlayerAdvancementDoneEvent event) {
        if (advancementEvents.isEmpty()) {
            return;
        }
        String advancementKey = event.getAdvancement().getKey().toString();
        Player player = event.getPlayer();
        Bukkit.getScheduler().runTaskLater(this, () -> {
            ArrayList<StoredVariable> vars = new ArrayList<>();
            vars.add(new StoredVariable("advancement_key", advancementKey));
            callEvents(player, advancementEvents, vars);
        }, delayTicks);
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onDeath(PlayerDeathEvent event) {
        if (deathEvents.isEmpty()) {
            return;
        }
        Player player = event.getEntity();
        if (deathSkipWorlds.contains(player.getWorld().getName())) {
            return;
        }
        String cause = "UNKNOWN";
        if (player.getLastDamageCause() != null && player.getLastDamageCause().getCause() != null) {
            cause = player.getLastDamageCause().getCause().toString();
        }
        String finalCause = cause;
        Bukkit.getScheduler().runTaskLater(this, () -> {
            ArrayList<StoredVariable> vars = new ArrayList<>();
            vars.add(new StoredVariable("cause", finalCause));
            callEvents(player, deathEvents, vars);
        }, delayTicks);
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onJoin(PlayerJoinEvent event) {
        if (joinEvents.isEmpty()) {
            return;
        }
        Player player = event.getPlayer();
        Bukkit.getScheduler().runTaskLater(this, () -> {
            callEvents(player, joinEvents, new ArrayList<>());
        }, delayTicks);
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onQuit(PlayerQuitEvent event) {
        if (quitEvents.isEmpty()) {
            return;
        }
        Player player = event.getPlayer();
        Bukkit.getScheduler().runTaskLater(this, () -> {
            callEvents(player, quitEvents, new ArrayList<>());
        }, delayTicks);
    }

    private void callEvents(Player player, List<String> events, ArrayList<StoredVariable> vars) {
        for (String eventName : events) {
            Bukkit.getPluginManager().callEvent(new ConditionalEventsCallEvent(player, vars, eventName));
        }
    }
}
