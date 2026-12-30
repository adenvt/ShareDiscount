package dev.adenvt.sharediscount;

import com.destroystokyo.paper.entity.villager.Reputation;
import com.destroystokyo.paper.entity.villager.ReputationType;
import org.bukkit.entity.Villager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class VillagerDiscountsTest {

    private final Map<UUID, Reputation> store = new HashMap<>();
    private Villager villager;

    @BeforeEach
    void setUp() {
        villager = mock(Villager.class);
        when(villager.getReputations()).thenAnswer(invocation -> {
            Map<UUID, Reputation> copy = new HashMap<>();
            store.forEach((id, reputation) -> copy.put(id, copyOf(reputation)));
            return copy;
        });
        when(villager.getReputation(any(UUID.class))).thenAnswer(invocation -> {
            UUID id = invocation.getArgument(0);
            return copyOf(store.getOrDefault(id, new Reputation()));
        });
        doAnswer(invocation -> {
            UUID id = invocation.getArgument(0);
            store.put(id, copyOf(invocation.getArgument(1)));
            return null;
        }).when(villager).setReputation(any(UUID.class), any(Reputation.class));
    }

    @Test
    void sharesCureDiscountWithPlayerWhoHasNoReputation() {
        UUID curer = UUID.randomUUID();
        UUID trader = UUID.randomUUID();
        store.put(curer, reputation(ReputationType.MAJOR_POSITIVE, 20, ReputationType.MINOR_POSITIVE, 25));

        assertTrue(VillagerDiscounts.shareWith(villager, trader));

        Reputation shared = store.get(trader);
        assertEquals(20, shared.getReputation(ReputationType.MAJOR_POSITIVE));
        assertEquals(25, shared.getReputation(ReputationType.MINOR_POSITIVE));
    }

    @Test
    void doesNothingWhenVillagerHasNoCureGossip() {
        UUID resident = UUID.randomUUID();
        UUID trader = UUID.randomUUID();
        store.put(resident, reputation(ReputationType.TRADING, 50, ReputationType.MINOR_NEGATIVE, -10));

        assertFalse(VillagerDiscounts.shareWith(villager, trader));
        verify(villager, never()).setReputation(any(UUID.class), any(Reputation.class));
    }

    @Test
    void doesNothingWhenPlayerAlreadyHasAtLeastBestDiscount() {
        UUID curer = UUID.randomUUID();
        UUID trader = UUID.randomUUID();
        store.put(curer, reputation(ReputationType.MAJOR_POSITIVE, 20, ReputationType.MINOR_POSITIVE, 25));
        store.put(trader, reputation(ReputationType.MAJOR_POSITIVE, 20, ReputationType.MINOR_POSITIVE, 25));

        assertFalse(VillagerDiscounts.shareWith(villager, trader));
        verify(villager, never()).setReputation(any(UUID.class), any(Reputation.class));
    }

    @Test
    void preservesTargetPersonalGossipWhileRaisingCureDiscount() {
        UUID curer = UUID.randomUUID();
        UUID trader = UUID.randomUUID();
        store.put(curer, reputation(ReputationType.MAJOR_POSITIVE, 20, ReputationType.MINOR_POSITIVE, 25));
        store.put(trader, reputation(
                ReputationType.TRADING, 15,
                ReputationType.MINOR_NEGATIVE, -10,
                ReputationType.MAJOR_POSITIVE, 5));

        assertTrue(VillagerDiscounts.shareWith(villager, trader));

        Reputation shared = store.get(trader);
        assertEquals(20, shared.getReputation(ReputationType.MAJOR_POSITIVE));
        assertEquals(25, shared.getReputation(ReputationType.MINOR_POSITIVE));
        assertEquals(15, shared.getReputation(ReputationType.TRADING));
        assertEquals(-10, shared.getReputation(ReputationType.MINOR_NEGATIVE));
    }

    @Test
    void keepsTargetsOwnHigherDiscountForOneTypeWhileRaisingTheOther() {
        UUID curer = UUID.randomUUID();
        UUID trader = UUID.randomUUID();
        store.put(curer, reputation(ReputationType.MAJOR_POSITIVE, 20, ReputationType.MINOR_POSITIVE, 25));
        store.put(trader, reputation(ReputationType.MAJOR_POSITIVE, 40));

        assertTrue(VillagerDiscounts.shareWith(villager, trader));

        Reputation shared = store.get(trader);
        assertEquals(40, shared.getReputation(ReputationType.MAJOR_POSITIVE));
        assertEquals(25, shared.getReputation(ReputationType.MINOR_POSITIVE));
    }

    @Test
    void usesMaximumOfEachTypeAcrossAllPlayers() {
        UUID curerA = UUID.randomUUID();
        UUID curerB = UUID.randomUUID();
        UUID trader = UUID.randomUUID();
        store.put(curerA, reputation(ReputationType.MAJOR_POSITIVE, 20, ReputationType.MINOR_POSITIVE, 25));
        store.put(curerB, reputation(ReputationType.MAJOR_POSITIVE, 30, ReputationType.MINOR_POSITIVE, 15));

        assertTrue(VillagerDiscounts.shareWith(villager, trader));

        Reputation shared = store.get(trader);
        assertEquals(30, shared.getReputation(ReputationType.MAJOR_POSITIVE));
        assertEquals(25, shared.getReputation(ReputationType.MINOR_POSITIVE));
    }

    private static Reputation copyOf(Reputation source) {
        Reputation copy = new Reputation();
        for (ReputationType type : source.getReputationsSet()) {
            copy.setReputation(type, source.getReputation(type));
        }
        return copy;
    }

    private static Reputation reputation(Object... typeValuePairs) {
        Reputation reputation = new Reputation();
        for (int i = 0; i < typeValuePairs.length; i += 2) {
            reputation.setReputation((ReputationType) typeValuePairs[i], (Integer) typeValuePairs[i + 1]);
        }
        return reputation;
    }
}
