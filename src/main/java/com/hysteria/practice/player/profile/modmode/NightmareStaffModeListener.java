package com.hysteria.practice.player.profile.modmode;

import com.hysteria.practice.player.profile.Profile;
import com.hysteria.practice.player.profile.ProfileState;
import me.activated.core.api.events.impl.StaffModeUpdateEvent;
import me.activated.core.api.player.PlayerData;
import me.activated.core.plugin.Nightmare;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

public class NightmareStaffModeListener implements Listener {

    @EventHandler
    public void onStaffModeToggle(StaffModeUpdateEvent event) {
        Player player = event.getPlayer();
        Profile profile = Profile.get(player.getUniqueId());
        PlayerData playerData = Nightmare.INSTANCE.getPlayerManagement().getPlayerData(player.getUniqueId());

        if (playerData != null && playerData.isInStaffMode()) {
            profile.setState(ProfileState.STAFF_MODE);
            Modmode.getStaffmode().add(player.getUniqueId());
        } else {
            profile.setState(ProfileState.LOBBY);
            Modmode.getStaffmode().remove(player.getUniqueId());
        }
    }
}
