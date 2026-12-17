package com.wolfdrache.customggbg.managers;

import com.wolfdrache.serverapi.ApiService;
import com.wolfdrache.serverapi.coins.CoinService;
import org.bukkit.entity.Player;

public class CoinManager {

    public boolean hasEnoughCoins(Player player, int price) {
        return ApiService.getCoinService().hasEnoughCoins(player, price);
    }

    public boolean withdrawPlayer(Player player, int price) {
        return ApiService.getCoinService().spentCoins(player, price);
    }
}
