package dev.adenvt.sharediscount;

import com.destroystokyo.paper.entity.villager.Reputation;
import com.destroystokyo.paper.entity.villager.ReputationType;
import org.bukkit.entity.Villager;

import java.util.UUID;

final class VillagerDiscounts {

    private VillagerDiscounts() {
    }

    static boolean shareWith(Villager villager, UUID target) {
        int bestMajor = 0;
        int bestMinor = 0;
        for (Reputation reputation : villager.getReputations().values()) {
            bestMajor = Math.max(bestMajor, valueOf(reputation, ReputationType.MAJOR_POSITIVE));
            bestMinor = Math.max(bestMinor, valueOf(reputation, ReputationType.MINOR_POSITIVE));
        }
        if (bestMajor == 0 && bestMinor == 0) {
            return false;
        }

        Reputation current = villager.getReputation(target);
        int currentMajor = valueOf(current, ReputationType.MAJOR_POSITIVE);
        int currentMinor = valueOf(current, ReputationType.MINOR_POSITIVE);
        if (currentMajor >= bestMajor && currentMinor >= bestMinor) {
            return false;
        }

        Reputation merged = new Reputation();
        for (ReputationType type : current.getReputationsSet()) {
            merged.setReputation(type, current.getReputation(type));
        }
        if (bestMajor > currentMajor) {
            merged.setReputation(ReputationType.MAJOR_POSITIVE, bestMajor);
        }
        if (bestMinor > currentMinor) {
            merged.setReputation(ReputationType.MINOR_POSITIVE, bestMinor);
        }
        villager.setReputation(target, merged);
        return true;
    }

    private static int valueOf(Reputation reputation, ReputationType type) {
        return reputation.hasReputationSet(type) ? reputation.getReputation(type) : 0;
    }
}
