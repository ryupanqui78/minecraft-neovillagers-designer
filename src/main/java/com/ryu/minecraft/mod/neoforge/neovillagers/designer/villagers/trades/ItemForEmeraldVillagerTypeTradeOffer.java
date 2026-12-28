package com.ryu.minecraft.mod.neoforge.neovillagers.designer.villagers.trades;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import javax.annotation.Nullable;

import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.villager.VillagerDataHolder;
import net.minecraft.world.entity.npc.villager.VillagerTrades;
import net.minecraft.world.entity.npc.villager.VillagerType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;

public class ItemForEmeraldVillagerTypeTradeOffer implements VillagerTrades.ItemListing {
    
    private final Map<ResourceKey<VillagerType>, Item> trades;
    private final Item fallback;
    private final int cost;
    private final int count;
    private final int maxUses;
    private final int villagerXp;
    
    public ItemForEmeraldVillagerTypeTradeOffer(int emeraldCost, int count, int pMaxUses, int pVillagerXp, Map<ResourceKey<VillagerType>, Item> pTrades) {
        // Villager types added by other mods have no entry, so they get the plains item.
        this.fallback = Objects.requireNonNull(pTrades.get(VillagerType.PLAINS), "Missing plains trade");
        this.trades = pTrades;
        this.count = count;
        this.cost = emeraldCost;
        this.maxUses = pMaxUses;
        this.villagerXp = pVillagerXp;
    }
    
    @Override
    public @Nullable MerchantOffer getOffer(ServerLevel level, Entity entity, RandomSource random) {
        if (entity instanceof final VillagerDataHolder villagerdataholder) {
            final Optional<ResourceKey<VillagerType>> resourcekey = villagerdataholder.getVillagerData().type()
                    .unwrapKey();
            final Item item = resourcekey.map(key -> this.trades.getOrDefault(key, this.fallback))
                    .orElse(this.fallback);
            return new MerchantOffer(new ItemCost(Items.EMERALD, this.cost), new ItemStack(item, this.count),
                    this.maxUses, this.villagerXp, 0.05F);
        }
        return null;
    }
    
}
