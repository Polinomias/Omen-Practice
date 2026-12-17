package com.hysteria.practice.game.kit;

import lombok.Data;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

@Data
public class KitLoadout {
	private String customName = "Default";
	private ItemStack[] armor;
	private ItemStack[] contents;

	public KitLoadout() {
		this.armor = new ItemStack[4];
		this.contents = new ItemStack[36];
	}

	public KitLoadout(String customName) {
		this.customName = customName;
		this.armor = new ItemStack[4];
		this.contents = new ItemStack[36];
	}

	public ItemStack[] getArmor() {
		return copyAndRepair(armor);
	}

	public void setArmor(ItemStack[] armor) {
		this.armor = copyAndRepair(armor);
	}

	public ItemStack[] getContents() {
		return copyAndRepair(contents);
	}

	public void setContents(ItemStack[] contents) {
		this.contents = copyAndRepair(contents);
	}

	private ItemStack[] copyAndRepair(ItemStack[] items) {
		if (items == null) return null;
		ItemStack[] copy = new ItemStack[items.length];
		for (int i = 0; i < items.length; i++) {
			ItemStack item = items[i];
			if (item == null) continue;
			copy[i] = item.clone();
			if (copy[i].getType() != Material.AIR && copy[i].getAmount() <= 0) {
				copy[i].setAmount(1);
			}
		}
		return copy;
	}
}
