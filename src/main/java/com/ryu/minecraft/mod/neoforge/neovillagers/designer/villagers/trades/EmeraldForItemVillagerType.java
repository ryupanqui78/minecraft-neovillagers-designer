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

public class EmeraldForItemVillagerType implements VillagerTrades.ItemListing {
    
    private final Map<VillagerType, Item> trades;
    private final Item fallback;
    private final int cost;
    private final int maxUses;
    private final int villagerXp;
    
    public EmeraldForItemVillagerType(int pCost, int pMaxUses, int pVillagerXp, Map<VillagerType, Item> pTrades) {
        // Villager types added by other mods have no entry, so they get the plains item.
        this.fallback = Objects.requireNonNull(pTrades.get(VillagerType.PLAINS), "Missing plains trade");
        this.trades = pTrades;
        this.cost = pCost;
        this.maxUses = pMaxUses;
        this.villagerXp = pVillagerXp;
    }
    
    @Nullable
    @Override
    public MerchantOffer getOffer(Entity pTrader, RandomSource pRandom) {
        if (pTrader instanceof final VillagerDataHolder villagerdataholder) {
            final ItemCost itemstack = new ItemCost(
                    this.trades.getOrDefault(villagerdataholder.getVillagerData().getType(), this.fallback), this.cost);
            return new MerchantOffer(itemstack, new ItemStack(Items.EMERALD), this.maxUses, this.villagerXp, 0.05F);
        } else {
            return null;
        }
    }
    
}
