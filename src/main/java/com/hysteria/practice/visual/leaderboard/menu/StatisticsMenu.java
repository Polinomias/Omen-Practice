package com.hysteria.practice.visual.leaderboard.menu;

import com.hysteria.practice.player.queue.menus.QueueSelectKitMenu;
import org.bukkit.OfflinePlayer;

/**
 * Statistics menu. It reuses the same category/pagination layout as the
 * unranked queue menu, showing the target player's ranked statistics.
 */
public class StatisticsMenu extends QueueSelectKitMenu {

    public StatisticsMenu(OfflinePlayer target) {
        super(target);
    }
}
