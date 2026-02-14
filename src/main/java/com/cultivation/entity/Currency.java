package com.cultivation.entity;

import java.util.HashMap;
import java.util.Map;

/**
 * 货币系统
 * 支持灵石体系和凡间金银铜币体系
 */
public class Currency {
    
    /** 灵石（下品） */
    private long spiritStones;
    
    /** 中品灵石 */
    private long midGradeStones;
    
    /** 上品灵石 */
    private long highGradeStones;
    
    /** 凡间金币 */
    private long goldCoins;
    
    /** 凡间银币 */
    private long silverCoins;
    
    /** 凡间铜币 */
    private long copperCoins;
    
    // ==================== 兑换比例配置 ====================
    
    /** 兑换比例配置 */
    public static class ExchangeRate {
        /** 1中品灵石 = X 下品灵石 */
        public static final long MID_PER_LOW = 100;
        
        /** 1上品灵石 = X 下品灵石 */
        public static final long HIGH_PER_MID = 100;
        
        /** 1金币 = X 银币 */
        public static final long SILVER_PER_GOLD = 100;
        
        /** 1银币 = X 铜币 */
        public static final long COPPER_PER_SILVER = 100;
        
        /** 1灵石 = X 铜币（基础汇率） */
        public static final long COPPER_PER_SPIRIT_STONE_BASE = 1000;
        
        /** 汇率波动范围（上下浮动百分比） */
        public static final double FLUCTUATION_RANGE = 0.2;
        
        /** 最后更新时间 */
        private long lastUpdateTime;
        
        /** 当前灵石->铜币汇率 */
        private double currentCopperPerStone;
        
        public ExchangeRate() {
            this.lastUpdateTime = System.currentTimeMillis();
            this.currentCopperPerStone = COPPER_PER_SPIRIT_STONE_BASE;
        }
        
        /**
         * 更新汇率（每日随机波动）
         */
        public void updateRate() {
            long now = System.currentTimeMillis();
            // 每天更新一次
            if ((now - lastUpdateTime) < 24 * 60 * 60 * 1000) {
                return;
            }
            
            lastUpdateTime = now;
            
            // 随机波动 (-FLUCTUATION_RANGE ~ +FLUCTUATION_RANGE)
            double fluctuation = (Math.random() * 2 - 1) * FLUCTUATION_RANGE;
            currentCopperPerStone = COPPER_PER_SPIRIT_STONE_BASE * (1 + fluctuation);
            
            // 确保最小值为基础值的50%
            currentCopperPerStone = Math.max(
                COPPER_PER_SPIRIT_STONE_BASE * 0.5,
                currentCopperPerStone
            );
        }
        
        /**
         * 获取当前汇率
         */
        public double getCurrentCopperPerStone() {
            updateRate();
            return currentCopperPerStone;
        }
        
        /**
         * 灵石转铜币
         */
        public long spiritStonesToCopper(long spiritStones) {
            return (long) (spiritStones * getCurrentCopperPerStone());
        }
        
        /**
         * 铜币转灵石
         */
        public long copperToSpiritStones(long copperCoins) {
            return (long) (copperCoins / getCurrentCopperPerStone());
        }
        
        /**
         * 获取汇率描述
         */
        public String getRateDescription() {
            return String.format("1灵石 ≈ %.0f铜币", getCurrentCopperPerStone());
        }
    }
    
    // ==================== 构造方法 ====================
    
    public Currency() {
        this.spiritStones = 0;
        this.midGradeStones = 0;
        this.highGradeStones = 0;
        this.goldCoins = 0;
        this.silverCoins = 0;
        this.copperCoins = 0;
    }
    
    // ==================== 灵石操作 ====================
    
    /**
     * 添加灵石（下品）
     */
    public void addSpiritStones(long amount) {
        this.spiritStones += amount;
    }
    
    /**
     * 消耗灵石（下品）
     */
    public boolean consumeSpiritStones(long amount) {
        if (this.spiritStones >= amount) {
            this.spiritStones -= amount;
            return true;
        }
        return false;
    }
    
    /**
     * 检查灵石是否充足（下品）
     */
    public boolean hasSpiritStones(long amount) {
        return this.spiritStones >= amount;
    }
    
    /**
     * 添加中品灵石（自动折算为下品）
     */
    public void addMidGradeStones(long amount) {
        this.midGradeStones += amount;
        this.spiritStones += amount * ExchangeRate.MID_PER_LOW;
    }
    
    /**
     * 添加上品灵石（自动折算为下品）
     */
    public void addHighGradeStones(long amount) {
        this.highGradeStones += amount;
        this.spiritStones += amount * ExchangeRate.HIGH_PER_MID * ExchangeRate.MID_PER_LOW;
    }
    
    /**
     * 获取总灵石价值（下品）
     */
    public long getTotalSpiritStoneValue() {
        return spiritStones + 
               midGradeStones * ExchangeRate.MID_PER_LOW + 
               highGradeStones * ExchangeRate.HIGH_PER_MID * ExchangeRate.MID_PER_LOW;
    }
    
    // ==================== 凡间货币操作 ====================
    
    /**
     * 添加金币
     */
    public void addGoldCoins(long amount) {
        this.goldCoins += amount;
    }
    
    /**
     * 消耗金币
     */
    public boolean consumeGoldCoins(long amount) {
        if (this.goldCoins >= amount) {
            this.goldCoins -= amount;
            return true;
        }
        return false;
    }
    
    /**
     * 添加银币
     */
    public void addSilverCoins(long amount) {
        this.silverCoins += amount;
    }
    
    /**
     * 消耗银币
     */
    public boolean consumeSilverCoins(long amount) {
        if (this.silverCoins >= amount) {
            this.silverCoins -= amount;
            return true;
        }
        return false;
    }
    
    /**
     * 添加铜币
     */
    public void addCopperCoins(long amount) {
        this.copperCoins += amount;
    }
    
    /**
     * 消耗铜币
     */
    public boolean consumeCopperCoins(long amount) {
        if (this.copperCoins >= amount) {
            this.copperCoins -= amount;
            return true;
        }
        return false;
    }
    
    /**
     * 获取总财富（铜币价值）
     */
    public long getTotalCopperValue() {
        return copperCoins + 
               silverCoins * ExchangeRate.COPPER_PER_SILVER + 
               goldCoins * ExchangeRate.COPPER_PER_SILVER * ExchangeRate.COPPER_PER_SILVER;
    }
    
    // ==================== 货币转换 ====================
    
    /**
     * 灵石转凡间货币
     */
    public Map<String, Long> spiritStonesToMortalCurrency(long spiritStones, ExchangeRate rate) {
        long totalCopper = rate.spiritStonesToCopper(spiritStones);
        
        long gold = totalCopper / (ExchangeRate.COPPER_PER_SILVER * ExchangeRate.COPPER_PER_SILVER);
        totalCopper %= (ExchangeRate.COPPER_PER_SILVER * ExchangeRate.COPPER_PER_SILVER);
        
        long silver = totalCopper / ExchangeRate.COPPER_PER_SILVER;
        long copper = totalCopper % ExchangeRate.COPPER_PER_SILVER;
        
        Map<String, Long> result = new HashMap<>();
        result.put("gold", gold);
        result.put("silver", silver);
        result.put("copper", copper);
        return result;
    }
    
    // ==================== 显示方法 ====================
    
    /**
     * 获取灵石显示字符串
     */
    public String getSpiritStoneDisplay() {
        StringBuilder sb = new StringBuilder();
        if (highGradeStones > 0) {
            sb.append(highGradeStones).append("上品 ");
        }
        if (midGradeStones > 0) {
            sb.append(midGradeStones).append("中品 ");
        }
        sb.append(spiritStones).append("下品");
        return sb.toString();
    }
    
    /**
     * 获取凡间货币显示字符串
     */
    public String getMortalCurrencyDisplay() {
        StringBuilder sb = new StringBuilder();
        if (goldCoins > 0) {
            sb.append(goldCoins).append("金 ");
        }
        if (silverCoins > 0) {
            sb.append(silverCoins).append("银 ");
        }
        sb.append(copperCoins).append("铜");
        return sb.toString();
    }
    
    /**
     * 获取总财富显示
     */
    public String getTotalWealthDisplay() {
        return String.format("灵石: %s | 凡间: %s", 
            getSpiritStoneDisplay(), 
            getMortalCurrencyDisplay());
    }
    
    // ==================== Getter/Setter ====================
    
    public long getSpiritStones() {
        return spiritStones;
    }
    
    public void setSpiritStones(long spiritStones) {
        this.spiritStones = spiritStones;
    }
    
    public long getMidGradeStones() {
        return midGradeStones;
    }
    
    public void setMidGradeStones(long midGradeStones) {
        this.midGradeStones = midGradeStones;
    }
    
    public long getHighGradeStones() {
        return highGradeStones;
    }
    
    public void setHighGradeStones(long highGradeStones) {
        this.highGradeStones = highGradeStones;
    }
    
    public long getGoldCoins() {
        return goldCoins;
    }
    
    public void setGoldCoins(long goldCoins) {
        this.goldCoins = goldCoins;
    }
    
    public long getSilverCoins() {
        return silverCoins;
    }
    
    public void setSilverCoins(long silverCoins) {
        this.silverCoins = silverCoins;
    }
    
    public long getCopperCoins() {
        return copperCoins;
    }
    
    public void setCopperCoins(long copperCoins) {
        this.copperCoins = copperCoins;
    }
    
    // ==================== 转换为Map ====================
    
    public Map<String, Object> toMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("spiritStones", spiritStones);
        map.put("midGradeStones", midGradeStones);
        map.put("highGradeStones", highGradeStones);
        map.put("goldCoins", goldCoins);
        map.put("silverCoins", silverCoins);
        map.put("copperCoins", copperCoins);
        map.put("totalSpiritValue", getTotalSpiritStoneValue());
        map.put("totalCopperValue", getTotalCopperValue());
        return map;
    }
}
