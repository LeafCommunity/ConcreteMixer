/*
 * Copyright © 2022-2025, RezzedUp and Contributors <https://github.com/LeafCommunity/ConcreteMixer>
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/.
 */
package community.leaf.survival.concretemixer.util.folia;

import community.leaf.survival.concretemixer.ConcreteMixerPlugin;
import io.papermc.paper.threadedregions.scheduler.GlobalRegionScheduler;
import io.papermc.paper.threadedregions.scheduler.RegionScheduler;
import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import org.bukkit.Location;

import java.lang.reflect.Method;

/**
 * Utility class for scheduling tasks in a Paper/Folia server.
 */
public class SchedulerUtils {

		private final ConcreteMixerPlugin plugin;

		public SchedulerUtils(ConcreteMixerPlugin plugin) {
			this.plugin = plugin;
		}

    /**
     * Schedules a task to run later on the main server thread.
     * @param loc The location where the task should run, or null for the main thread.
     * @param task   The task to run.
     * @param delay  The delay in ticks before the task runs.
     */
    public void runTaskLater(Location loc, Runnable task, long delay) {
        if (plugin.isFolia()) {
            try {
                if (loc != null) {
                    Method getRegionScheduler = plugin.getServer().getClass().getMethod("getRegionScheduler");
                    RegionScheduler regionScheduler = (RegionScheduler) getRegionScheduler.invoke(plugin.getServer());
                    regionScheduler.runDelayed(
                            plugin,
                            loc,
                            (ScheduledTask scheduledTask) -> task.run(),
                            delay
                    );
                } else {
                    Method getGlobalScheduler = plugin.getServer().getClass().getMethod("getGlobalRegionScheduler");
                    GlobalRegionScheduler globalScheduler = (GlobalRegionScheduler) getGlobalScheduler.invoke(plugin.getServer());
                    globalScheduler.runDelayed(
                            plugin,
                            (ScheduledTask scheduledTask) -> task.run(),
                            delay
                    );
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            return;
        }
        plugin.getServer().getScheduler().runTaskLater(plugin, task, delay);
    }

    /**
		 * Schedules a task to run repeatedly on the main server thread.
		 *
		 * @param loc      The location where the task should run, or null for the main thread.
		 * @param runnable The BukkitRunnable to run.
		 * @param delay    The delay in ticks before the task runs.
		 * @param period   The period in ticks between subsequent runs of the task.
		 * @return
		 */
    public FoliaRunnable runTaskTimer(Location loc, FoliaRunnable runnable, long delay, long period) {
			if (plugin.isFolia()) {
            try {
                ScheduledTask task;
                if (loc != null) {
                    Method getRegionScheduler = plugin.getServer().getClass().getMethod("getRegionScheduler");
                    RegionScheduler regionScheduler = (RegionScheduler) getRegionScheduler.invoke(plugin.getServer());
                    task = regionScheduler.runAtFixedRate(
                            plugin,
                            loc,
                            (ScheduledTask t) -> runnable.run(),
                            delay,
                            period
                    );
                } else {
                    Method getGlobalScheduler = plugin.getServer().getClass().getMethod("getGlobalRegionScheduler");
                    GlobalRegionScheduler globalScheduler = (GlobalRegionScheduler) getGlobalScheduler.invoke(plugin.getServer());
                    task = globalScheduler.runAtFixedRate(
                            plugin,
                            (ScheduledTask t) -> runnable.run(),
                            delay,
                            period
                    );
                }
                runnable.setScheduledTask(task);
            } catch (Exception e) {
                e.printStackTrace();
            }
				return runnable;
        }
        runnable.runTaskTimer(plugin, delay, period);
			return runnable;
		}

    /**
		 * Schedules a task to run repeatedly on the main server thread asynchronously.
		 *
		 * @param runnable The FoliaRunnable to run.
		 * @param delay    The delay in ticks before the task runs.
		 * @param period   The period in ticks between subsequent runs of the task.
		 * @return
		 */
    public FoliaRunnable runTaskTimerAsynchronously(FoliaRunnable runnable, long delay, long period) {
			if (plugin.isFolia()) {
            try {
                Method getGlobalScheduler = plugin.getServer().getClass().getMethod("getGlobalRegionScheduler");
                GlobalRegionScheduler globalScheduler = (GlobalRegionScheduler) getGlobalScheduler.invoke(plugin.getServer());
                class AsyncRepeatingTask {
                    private ScheduledTask task;
                    void start(long initialDelay) {
                        task = globalScheduler.runDelayed(plugin, (ScheduledTask t) -> {
                            runnable.run();
                            start(period);
                        }, initialDelay);
                        runnable.setScheduledTask(task);
                    }
                }
                new AsyncRepeatingTask().start(delay);
            } catch (Exception e) {
                e.printStackTrace();
            }
				return runnable;
        }
        runnable.runTaskTimerAsynchronously(plugin, delay, period);
			return runnable;
		}

    /**
     * Runs a task asynchronously on the main server thread.
     * @param task The task to run.
     */
    public void runTaskAsynchronously(Runnable task) {
			if (plugin.isFolia()) {
            try {
                Method getGlobalScheduler = plugin.getServer().getClass().getMethod("getGlobalRegionScheduler");
                GlobalRegionScheduler globalScheduler = (GlobalRegionScheduler) getGlobalScheduler.invoke(plugin.getServer());
                globalScheduler.execute(plugin, task);
            } catch (Exception e) {
                e.printStackTrace();
            }
            return;
        }
        plugin.getServer().getScheduler().runTaskAsynchronously(plugin, task);
    }

    /**
     * Runs a task on the main server thread at a specific location or globally.
     * @param loc The location where the task should run, or null for the main thread.
     * @param task The task to run.
     */
    public void runTask(Location loc, Runnable task) {
			if (plugin.isFolia()) {
            try {
                if (loc != null) {
                    Method getRegionScheduler = plugin.getServer().getClass().getMethod("getRegionScheduler");
                    RegionScheduler regionScheduler = (RegionScheduler) getRegionScheduler.invoke(plugin.getServer());
                    regionScheduler.execute(plugin, loc, task);
                } else {
                    Method getGlobalScheduler = plugin.getServer().getClass().getMethod("getGlobalRegionScheduler");
                    GlobalRegionScheduler globalScheduler = (GlobalRegionScheduler) getGlobalScheduler.invoke(plugin.getServer());
                    globalScheduler.execute(plugin, task);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            return;
        }
        plugin.getServer().getScheduler().runTask(plugin, task);
    }
}
