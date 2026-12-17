package com.hysteria.practice.player.nametags;

import com.hysteria.practice.HyPractice;
import com.hysteria.practice.match.participant.MatchGamePlayer;
import com.hysteria.practice.player.profile.Profile;
import com.hysteria.practice.player.profile.ProfileState;
import me.clip.placeholderapi.PlaceholderAPI;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

public class HyPracticeTags extends NametagProvider {

    public HyPracticeTags() {
        super("HyPracticeTags", 1);
    }

    @Override
    public NametagInfo fetchNametag(Player target, Player viewer) {
        Profile targetProfile = Profile.get(target.getUniqueId());
        Profile viewerProfile = Profile.get(viewer.getUniqueId());
        if (viewerProfile.getState() == ProfileState.LOBBY || viewerProfile.getState() == ProfileState.QUEUEING) {
            if (viewerProfile.getParty() != null && viewerProfile.getParty().containsPlayer(target.getUniqueId())) {
                return createNametag(resolveColor(target, HyPractice.get().getMainConfig().getString("NAMETAGS.PARTY_COLOR"), targetProfile), "");
            }
        }
        else if (viewerProfile.getState() == ProfileState.FIGHTING) {
            MatchGamePlayer targetGamePlayer = viewerProfile.getMatch().getGamePlayer(target);
            if (targetGamePlayer != null) {
                if (!targetGamePlayer.isDead()) {
                    return createNametag(viewerProfile.getMatch().getRelationColor(viewer, target).toString(), "");
                }
            }
        }
        else if (viewerProfile.getState() == ProfileState.EVENT) {
            if (targetProfile.getState() == ProfileState.EVENT) {
                return createNametag(resolveColor(target, HyPractice.get().getMainConfig().getString("NAMETAGS.EVENT_COLOR"), targetProfile), "");
            }
        }
        else if (viewerProfile.getState() == ProfileState.SPECTATING) {
            MatchGamePlayer targetGamePlayer = viewerProfile.getMatch().getGamePlayer(target);

            if (targetGamePlayer != null) {
                if (!targetGamePlayer.isDead() && !targetGamePlayer.isDisconnected()) {
                    return createNametag(viewerProfile.getMatch().getRelationColor(viewer, target).toString(), "");
                }
            }
        }
        else if (targetProfile.getState() == ProfileState.STAFF_MODE) {
            return createNametag(HyPractice.get().getMainConfig().getString("NAMETAGS.STAFF_FORMAT")
                    .replace("%color%", targetProfile.getColor()), "");
        }

        if (targetProfile.getClan() != null) {
            return createNametag(
                    HyPractice.get().getMainConfig().getString("NAMETAGS.CLAN_FORMAT")
                    .replace("%color%", targetProfile.getClan().getColor().toString())
                    .replace("%clan%", targetProfile.getClan().getName())
                    , "");
        }

        String defaultColor = HyPractice.get().getMainConfig().getString("NAMETAGS.DEFAULT_COLOR");
        if (defaultColor.contains("%color%")) {
            return createNametag(targetProfile.getColor(), "");
        }
        return createNametag(resolveColor(target, defaultColor, targetProfile), "");
    }

    private static String resolveColor(Player player, String value, Profile profile) {
        if (value.contains("%color%") && profile != null) {
            return profile.getColor();
        }
        try {
            return ChatColor.valueOf(value).toString();
        } catch (IllegalArgumentException e) {
            String resolved = HyPractice.get().isRunningPlaceholderAPI() ? PlaceholderAPI.setPlaceholders(player, value) : value;
            if (resolved.equals(value) && resolved.contains("%")) {
                return profile == null ? ChatColor.RESET.toString() : profile.getColor();
            }
            return resolved;
        }
    }
}