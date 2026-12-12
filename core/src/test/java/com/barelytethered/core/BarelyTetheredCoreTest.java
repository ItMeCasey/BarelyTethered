package com.barelytethered.core;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class BarelyTetheredCoreTest {

    @Test
    void sameDimensionRespectsRangeUnlessDimensionalUpgradeInstalled() {
        BarelyTetheredConfigValues cfg = new BarelyTetheredConfigValues();
        cfg.setMaxRangeSameDimension(32);

        TetherNode a = new TetherNode("minecraft:overworld", 0, 64, 0, "net-1", "p1");
        TetherNode b = new TetherNode("minecraft:overworld", 100, 64, 0, "net-1", "p1");

        assertFalse(TetherLogic.canConnect(a, b, cfg));
        a.addUpgrade(TetherUpgradeType.DIMENSIONAL);
        assertTrue(TetherLogic.canConnect(a, b, cfg));
    }

    @Test
    void crossDimensionRequiresDimensionalUpgrade() {
        BarelyTetheredConfigValues cfg = new BarelyTetheredConfigValues();
        TetherNode a = new TetherNode("minecraft:overworld", 0, 64, 0, "net-1", "p1");
        TetherNode b = new TetherNode("minecraft:the_nether", 0, 64, 0, "net-1", "p1");

        assertFalse(TetherLogic.canConnect(a, b, cfg));
        b.addUpgrade(TetherUpgradeType.DIMENSIONAL);
        assertTrue(TetherLogic.canConnect(a, b, cfg));
    }

    @Test
    void filterSupportsWhitelistBlacklistAndTags() {
        TetherNode node = new TetherNode("minecraft:overworld", 0, 64, 0, "net-1", "p1");
        // Without filter upgrade, everything passes
        assertTrue(TetherLogic.matchesFilter(node, "minecraft:dirt", Set.of()));

        node.addUpgrade(TetherUpgradeType.FILTER);
        node.setFilter(new TetherFilterConfig(true, false, List.of("minecraft:iron_ingot", "#c:gems")));
        assertTrue(TetherLogic.matchesFilter(node, "minecraft:iron_ingot", Set.of()));
        assertTrue(TetherLogic.matchesFilter(node, "minecraft:diamond", Set.of("c:gems")));
        assertFalse(TetherLogic.matchesFilter(node, "minecraft:dirt", Set.of()));

        node.filter().setWhitelist(false);
        assertFalse(TetherLogic.matchesFilter(node, "minecraft:iron_ingot", Set.of()));
        assertTrue(TetherLogic.matchesFilter(node, "minecraft:dirt", Set.of()));
    }

    @Test
    void speedUpgradeScalesRatesAndInterval() {
        BarelyTetheredConfigValues cfg = new BarelyTetheredConfigValues();
        TetherNode a = new TetherNode("minecraft:overworld", 0, 64, 0, "net-1", "p1");
        TetherNode b = new TetherNode("minecraft:overworld", 4, 64, 0, "net-1", "p1");

        assertEquals(10, TetherLogic.effectiveInterval(a, b, cfg));
        assertEquals(8, TetherLogic.effectiveItemRate(a, b, cfg));
        a.addUpgrade(TetherUpgradeType.SPEED);
        assertEquals(2, TetherLogic.effectiveInterval(a, b, cfg));
        assertEquals(32, TetherLogic.effectiveItemRate(a, b, cfg));
        assertEquals(4000, TetherLogic.effectiveFluidRate(a, b, cfg));
        assertEquals(8192, TetherLogic.effectiveEnergyRate(a, b, cfg));
    }

    @Test
    void networkAccessControlChecksVisibilityAndTeam() {
        TetherNetwork net = new TetherNetwork("net-1", "Base", "owner-1", "Casey", NetworkVisibility.PRIVATE, 0x38BDF8);
        assertTrue(TetherLogic.canAccess(net, "owner-1"));
        assertFalse(TetherLogic.canAccess(net, "friend-2"));

        net.setVisibility(NetworkVisibility.TEAM);
        assertFalse(TetherLogic.canAccess(net, "friend-2"));
        net.addTeamMember("friend-2");
        assertTrue(TetherLogic.canAccess(net, "friend-2"));

        net.setVisibility(NetworkVisibility.PUBLIC);
        assertTrue(TetherLogic.canAccess(net, "stranger-3"));
    }

    @Test
    void redstoneConditionsEvaluateCorrectly() {
        assertTrue(TetherLogic.shouldOperateRedstone(RedstoneCondition.ALWAYS, 0, 0, false));
        assertFalse(TetherLogic.shouldOperateRedstone(RedstoneCondition.HIGH, 0, 0, false));
        assertTrue(TetherLogic.shouldOperateRedstone(RedstoneCondition.HIGH, 0, 15, false));
        assertTrue(TetherLogic.shouldOperateRedstone(RedstoneCondition.LOW, 0, 0, false));
        assertFalse(TetherLogic.shouldOperateRedstone(RedstoneCondition.LOW, 1, 0, false));
        assertTrue(TetherLogic.shouldOperateRedstone(RedstoneCondition.PULSE, 15, 0, true));
        assertFalse(TetherLogic.shouldOperateRedstone(RedstoneCondition.PULSE, 15, 0, false));
    }
}
