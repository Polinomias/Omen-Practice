package com.hysteria.practice.player.profile.visibility;

import com.hysteria.practice.HyPractice;
import com.hysteria.practice.game.event.game.EventGame;
import com.hysteria.practice.player.nametags.GxNameTag;
import com.hysteria.practice.player.party.Party;
import com.hysteria.practice.utilities.TaskUtil;
import com.hysteria.practice.game.event.impl.tnttag.TNTTagGameLogic;
import com.hysteria.practice.match.participant.MatchGamePlayer;
import com.hysteria.practice.player.profile.Profile;
import com.hysteria.practice.player.profile.ProfileState;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

public class VisibilityLogic {

	public static void handle(Player viewer) {
		for (Player target : Bukkit.getOnlinePlayers()) handle(viewer, target);
	}

	public static void refreshAll() {
		for (Player viewer : Bukkit.getOnlinePlayers()) handle(viewer);
	}

	public static void handle(Player viewer, Player target) {
		if (viewer == null || target == null) return;

		Profile viewerProfile = Profile.get(viewer.getUniqueId());
		Profile targetProfile = Profile.get(target.getUniqueId());

		if (viewerProfile.getState() == ProfileState.FFA) {
			viewer.showPlayer(target);
			target.showPlayer(viewer);

			if (targetProfile.getState() == ProfileState.STAFF_MODE) {
				viewer.hidePlayer(target);
				return;
			}
			if (targetProfile.getState() == ProfileState.QUEUEING) {
				viewer.hidePlayer(target);
				return;
			}
			if (targetProfile.getState() == ProfileState.LOBBY) {
				viewer.hidePlayer(target);
				//return;
			}
		}
		else if (viewerProfile.getState() == ProfileState.LOBBY || viewerProfile.getState() == ProfileState.QUEUEING) {
			if (viewer.equals(target)) {
				TaskUtil.run(() -> GxNameTag.reloadPlayer(target, viewer));
				return;
			}

			if (targetProfile.getState() == ProfileState.FFA) {
				viewer.hidePlayer(target);
				return;
			}

			if (targetProfile.getState() == ProfileState.STAFF_MODE) {
				viewer.hidePlayer(target);
				return;
			}

			if (HyPractice.get().getEssentials().isAtPartySpawn(viewer)) {
				// Party spawn: only members of the same party are visible to each other
				Party viewerParty = viewerProfile.getParty();
				if (viewerParty == null || !viewerParty.containsPlayer(target.getUniqueId())) {
					viewer.hidePlayer(target);
					target.hidePlayer(viewer);
					TaskUtil.run(() -> GxNameTag.reloadPlayer(target, viewer));
					return;
				}
				viewer.showPlayer(target);
				if (targetProfile.getState() == ProfileState.LOBBY || targetProfile.getState() == ProfileState.QUEUEING) {
					target.showPlayer(viewer);
				}
				TaskUtil.run(() -> GxNameTag.reloadPlayer(target, viewer));
				return;
			}

			viewer.showPlayer(target);
			// Mutual show — 1.8 world change / raw tab REMOVE_PLAYER can leave one-sided hides
			if (targetProfile.getState() == ProfileState.LOBBY || targetProfile.getState() == ProfileState.QUEUEING) {
				target.showPlayer(viewer);
			}
			TaskUtil.run(() -> GxNameTag.reloadPlayer(target, viewer));
		}
		else if (viewerProfile.getState() == ProfileState.FIGHTING) {
			if (viewer.equals(target)) {
				TaskUtil.run(() -> GxNameTag.reloadPlayer(target, viewer));
				return;
			}

			if (targetProfile.getState() == ProfileState.STAFF_MODE) {
				viewer.hidePlayer(target);
				return;
			}

			if (viewerProfile.getMatch() == null) {
				viewer.hidePlayer(target);
				return;
			}

			MatchGamePlayer targetGamePlayer = viewerProfile.getMatch().getGamePlayer(target);

			if (targetGamePlayer != null) {
				if (!targetGamePlayer.isDead()) {
					viewer.showPlayer(target);
					// Mutual show — world change / tab REMOVE_PLAYER can leave one-sided hide
					if (targetProfile.getState() == ProfileState.FIGHTING
							&& targetProfile.getMatch() == viewerProfile.getMatch()) {
						target.showPlayer(viewer);
					}
				} else {
					viewer.hidePlayer(target);
				}
			} else {
				viewer.hidePlayer(target);
			}
			TaskUtil.run(() -> GxNameTag.reloadPlayer(target, viewer));
		}
		else if (viewerProfile.getState() == ProfileState.EVENT) {
			if (targetProfile.getState() == ProfileState.STAFF_MODE) {
				viewer.hidePlayer(target);
				return;
			}

			EventGame game = EventGame.getActiveGame();
			if (targetProfile.getState() == ProfileState.EVENT && game.getGameLogic().isPlaying(target)) viewer.showPlayer(target);
			else if (targetProfile.getState() == ProfileState.EVENT && !game.getGameLogic().isPlaying(target))
				viewer.showPlayer(target);
			else if (targetProfile.getState() == ProfileState.EVENT && game.getGameLogic() instanceof TNTTagGameLogic &&
					!game.getGameLogic().isPlaying(target)) viewer.hidePlayer(target);
			else viewer.hidePlayer(target);
			TaskUtil.run(() -> GxNameTag.reloadPlayer(target, viewer));
		}
		else if (viewerProfile.getState() == ProfileState.SPECTATING) {
			if (targetProfile.getState() == ProfileState.STAFF_MODE) {
				viewer.hidePlayer(target);
				return;
			}

			MatchGamePlayer targetGamePlayer = viewerProfile.getMatch().getGamePlayer(target);

			if (targetGamePlayer != null) {
				if (!targetGamePlayer.isDead() && !targetGamePlayer.isDisconnected()) viewer.showPlayer(target);
				else viewer.hidePlayer(target);
			} else viewer.hidePlayer(target);
			TaskUtil.run(() -> GxNameTag.reloadPlayer(target, viewer));
		}
		else if (viewerProfile.getState() == ProfileState.STAFF_MODE) {
			if (targetProfile.getState() == ProfileState.STAFF_MODE) {
				viewer.showPlayer(target);
				return;
			}
			if (viewerProfile.getMatch() == null) {
				viewer.showPlayer(target);
				TaskUtil.run(() -> GxNameTag.reloadPlayer(target, viewer));
			} else {
				// Staff spectating: always show living fighters in the watched match
				MatchGamePlayer targetGamePlayer = viewerProfile.getMatch().getGamePlayer(target);
				if (targetGamePlayer != null) {
					if (!targetGamePlayer.isDead() && !targetGamePlayer.isDisconnected()) {
						viewer.showPlayer(target);
					} else {
						viewer.hidePlayer(target);
					}
				} else if (targetProfile.getState() == ProfileState.SPECTATING
						&& targetProfile.getMatch() == viewerProfile.getMatch()) {
					viewer.showPlayer(target);
				} else {
					viewer.hidePlayer(target);
				}
				TaskUtil.run(() -> GxNameTag.reloadPlayer(target, viewer));
			}
		}
	}
}