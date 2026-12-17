package com.hysteria.practice.game.kit.menu;

import com.hysteria.practice.player.queue.menus.QueueSelectKitMenu;

/**
 * Kit editor entry menu. It reuses the same category/pagination layout as the
 * unranked queue menu, but opens the kit management screen when a kit is
 * clicked.
 */
public class KitEditorSelectKitMenu extends QueueSelectKitMenu {

	public KitEditorSelectKitMenu() {
		super(false, true);
	}
}
