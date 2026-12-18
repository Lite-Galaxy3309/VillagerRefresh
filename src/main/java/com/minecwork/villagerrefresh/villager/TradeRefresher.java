package com.minecwork.villagerrefresh.villager;

import org.bukkit.entity.Villager;
import org.bukkit.inventory.MerchantRecipe;

import java.util.List;

/**
 * 刷新村民交易的核心逻辑。
 *
 * <p>原理：切换职业时，服务端会把村民的交易表置空（EntityVillager#setVillagerData），
 * 之后第一次读取交易（打开交易界面 / 调用 getRecipes）时会按当前职业与等级重新生成
 * 全新的一批交易。因此把职业切到 NONE 再切回原职业，就等价于"挖掉职业方块再放回去"，
 * 但不会让村民真的失业、也不会影响他的职业与经验外的任何数据。</p>
 */
public final class TradeRefresher {

    /** 刷新结果。 */
    public enum Result {
        /** 刷新成功。 */
        SUCCESS,
        /** 没有职业（或职业是傻子）。 */
        NO_PROFESSION,
        /** 已经被交易过，交易已经锁定。 */
        ALREADY_TRADED,
        /** 正在与其他玩家交易。 */
        TRADING,
        /** 该职业无法生成交易。 */
        NO_TRADES
    }

    private TradeRefresher() {
    }

    /**
     * 尝试刷新村民交易。
     *
     * @param villager 目标村民
     * @return 结果，调用方据此提示玩家
     */
    public static Result refresh(Villager villager) {
        if (villager.getTrader() != null) {
            return Result.TRADING;
        }

        Villager.Profession profession = villager.getProfession();
        if (profession == null
                || profession == Villager.Profession.NONE
                || profession == Villager.Profession.NITWIT) {
            return Result.NO_PROFESSION;
        }

        List<MerchantRecipe> current = villager.getRecipes();
        if (hasTraded(villager, current)) {
            return Result.ALREADY_TRADED;
        }
        if (current.isEmpty()) {
            return Result.NO_TRADES;
        }

        // 与"挖掉职业方块再放回去"等效：职业先变回无业，再恢复原职业。
        // 职业变化会清空交易表，下次读取时按等级 1 生成全新交易。
        villager.setVillagerExperience(0);
        villager.setProfession(Villager.Profession.NONE);
        villager.setVillagerLevel(1);
        villager.setProfession(profession);

        // 立刻触发一次交易生成（等价于玩家随后打开一次交易界面），
        // 这样即使其他插件紧接着读取交易，拿到的也是新交易。
        if (villager.getRecipes().isEmpty()) {
            return Result.NO_TRADES;
        }
        return Result.SUCCESS;
    }

    /** 是否已经被交易过（交易次数被消耗，或获得了村民经验）。 */
    private static boolean hasTraded(Villager villager, List<MerchantRecipe> recipes) {
        if (villager.getVillagerExperience() > 0) {
            return true;
        }
        for (MerchantRecipe recipe : recipes) {
            if (recipe.getUses() > 0) {
                return true;
            }
        }
        return false;
    }
}
