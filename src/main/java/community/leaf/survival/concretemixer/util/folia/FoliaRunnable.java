/*
 * Copyright © 2022-2025, RezzedUp and Contributors <https://github.com/LeafCommunity/ConcreteMixer>
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/.
 */
package community.leaf.survival.concretemixer.util.folia;

import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import org.bukkit.scheduler.BukkitRunnable;

public class FoliaRunnable extends BukkitRunnable {

    private ScheduledTask foliaTask;

    @Override
    public synchronized void cancel() throws IllegalStateException {
        if(foliaTask != null) foliaTask.cancel();
    }

    @Override
    public void run() {
    }

    public void setScheduledTask(ScheduledTask task) {
        this.foliaTask = task;
    }
}
