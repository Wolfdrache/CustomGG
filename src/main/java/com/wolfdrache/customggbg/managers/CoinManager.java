package com.wolfdrache.customggbg.managers;

import org.bukkit.entity.Player;

import net.milkbowl.vault.economy.Economy;

public class CoinManager {
    private final Economy economy;

    public CoinManager(Economy economy) {
        this.economy = economy;
    }

    public boolean hasEnoughCoins(Player player, int price) {
        return economy.has(player, price);
    }

    public void withdrawPlayer(Player player, int price) {
        economy.withdrawPlayer(player, price);
    }
}
