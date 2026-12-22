package com.ryu.minecraft.mod.neoforge.neovillagers.designer.villagers.trades;

import java.util.Map;
import java.util.Objects;

import javax.annotation.Nullable;

import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.VillagerDataHolder;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.entity.npc.VillagerType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;

public class ItemForEmeraldVillagerType implements VillagerTrades.ItemListing {
    
    private final Map<VillagerType, Item> trades;
    private final Item fallback;
    private final int cost;
    private final int count;
    private final int maxUses;
    private final int villagerXp;
    
    public ItemForEmeraldVillagerType(int emeraldCost, int count, int pMaxUses, int pVillagerXp, Map<VillagerType, Item> pTrades) {
        // Villager types added by other mods have no entry, so they get the plains item.
        this.fallback = Objects.requireNonNull(pTrades.get(VillagerType.PLAINS), "Missing plains trade");
        this.trades = pTrades;
        this.count = count;
        this.cost = emeraldCost;
        this.maxUses = pMaxUses;
        this.villagerXp = pVillagerXp;
    }
    
    @Nullable
    @Override
    public MerchantOffer getOffer(Entity pTrader, RandomSource pRandom) {
        if (pTrader instanceof final VillagerDataHolder villagerdataholder) {
            final ItemStack itemstack = new ItemStack(
                    this.trades.getOrDefault(villagerdataholder.getVillagerData().getType(), this.fallback),
                    this.count);
            return new MerchantOffer(new ItemCost(Items.EMERALD, this.cost), itemstack, this.maxUses, this.villagerXp,
                    0.05F);
        } else {
            return null;
        }
    }
    
}
