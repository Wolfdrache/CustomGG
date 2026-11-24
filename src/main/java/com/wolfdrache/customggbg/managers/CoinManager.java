package com.wolfdrache.customggbg.managers;

import com.wolfdrache.serverapi.coins.CoinService;
import org.bukkit.entity.Player;

public class CoinManager {
    private final CoinService coinService;

    public CoinManager(CoinService coinService) {
        this.coinService = coinService;
    }

    public boolean hasEnoughCoins(Player player, int price) {
        return coinService.hasEnoughCoins(player, price);
    }

    public boolean withdrawPlayer(Player player, int price) {
        return coinService.spentCoins(player, price);
    }
}
