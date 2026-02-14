package com.cultivation.entity;

/**
 * 商城商品
 */
public class ShopItem {
    
    /** 商品ID */
    private String itemId;
    
    /** 商品名称 */
    private String name;
    
    /** 商品描述 */
    private String description;
    
    /** 商品类型 */
    private ItemType type;
    
    /** 货币类型 */
    private CurrencyType currencyType;
    
    /** 价格 */
    private long price;
    
    /** 效果描述 */
    private String effect;
    
    /** 是否可重复购买 */
    private boolean repeatable;
    
    /** 购买限制（每天） */
    private int dailyLimit;
    
    /** 已购买数量 */
    private int purchasedToday;
    
    /** 是否在售 */
    private boolean available;
    
    // ==================== 商品类型枚举 ====================
    
    public enum ItemType {
        /** 粮米（凡间） */
        FOOD,
        /** 衣物（凡间） */
        CLOTHING,
        /** 药材（凡间） */
        HERB,
        /** 武器（凡间） */
        WEAPON_MORTAL,
        /** 灵器（修仙） */
        SPIRIT_WEAPON,
        /** 符咒 */
        TALISMAN,
        /** 法宝 */
        TREASURE,
        /** 丹药 */
        PILLS,
        /** 功法 */
        TECHNIQUE,
        /** 材料 */
        MATERIAL,
        /** 宠物 */
        PET,
        /** 服务 */
        SERVICE
    }
    
    // ==================== 货币类型枚举 ====================
    
    public enum CurrencyType {
        /** 灵石（下品） */
        SPIRIT_STONE,
        /** 中品灵石 */
        MID_GRADE,
        /** 上品灵石 */
        HIGH_GRADE,
        /** 金币 */
        GOLD,
        /** 银币 */
        SILVER,
        /** 铜币 */
        COPPER,
        /** 混合支付 */
        MIXED
    }
    
    // ==================== 构造方法 ====================
    
    public ShopItem() {
        this.repeatable = true;
        this.dailyLimit = 0;
        this.purchasedToday = 0;
        this.available = true;
    }
    
    public ShopItem(String itemId, String name, String description, ItemType type, 
                    CurrencyType currencyType, long price) {
        this();
        this.itemId = itemId;
        this.name = name;
        this.description = description;
        this.type = type;
        this.currencyType = currencyType;
        this.price = price;
    }
    
    // ==================== 购买检查 ====================
    
    /**
     * 检查是否可以购买
     */
    public boolean canPurchase(int quantity) {
        if (!available) {
            return false;
        }
        if (!repeatable && purchasedToday > 0) {
            return false;
        }
        if (dailyLimit > 0 && purchasedToday + quantity > dailyLimit) {
            return false;
        }
        return true;
    }
    
    /**
     * 检查玩家是否能购买
     */
    public boolean canPlayerAfford(Currency currency, int quantity) {
        if (!canPurchase(quantity)) {
            return false;
        }
        
        long totalPrice = price * quantity;
        
        switch (currencyType) {
            case SPIRIT_STONE:
                return currency.hasSpiritStones(totalPrice);
            case MID_GRADE:
                return currency.getMidGradeStones() >= totalPrice;
            case HIGH_GRADE:
                return currency.getHighGradeStones() >= totalPrice;
            case GOLD:
                return currency.consumeGoldCoins(totalPrice);
            case SILVER:
                return currency.consumeSilverCoins(totalPrice);
            case COPPER:
                return currency.consumeCopperCoins(totalPrice);
            case MIXED:
                return true; // 混合支付需要特殊处理
            default:
                return false;
        }
    }
    
    /**
     * 执行购买（不检查，直接扣款）
     */
    public void executePurchase(Currency currency, int quantity) {
        long totalPrice = price * quantity;
        
        switch (currencyType) {
            case SPIRIT_STONE:
                currency.consumeSpiritStones(totalPrice);
                break;
            case MID_GRADE:
                currency.setMidGradeStones(currency.getMidGradeStones() - totalPrice);
                break;
            case HIGH_GRADE:
                currency.setHighGradeStones(currency.getHighGradeStones() - totalPrice);
                break;
            case GOLD:
                currency.consumeGoldCoins(totalPrice);
                break;
            case SILVER:
                currency.consumeSilverCoins(totalPrice);
                break;
            case COPPER:
                currency.consumeCopperCoins(totalPrice);
                break;
        }
        
        purchasedToday += quantity;
    }
    
    /**
     * 重置每日购买计数
     */
    public void resetDailyCount() {
        this.purchasedToday = 0;
    }
    
    // ==================== Getter/Setter ====================
    
    public String getItemId() {
        return itemId;
    }
    
    public void setItemId(String itemId) {
        this.itemId = itemId;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public ItemType getType() {
        return type;
    }
    
    public void setType(ItemType type) {
        this.type = type;
    }
    
    public CurrencyType getCurrencyType() {
        return currencyType;
    }
    
    public void setCurrencyType(CurrencyType currencyType) {
        this.currencyType = currencyType;
    }
    
    public long getPrice() {
        return price;
    }
    
    public void setPrice(long price) {
        this.price = price;
    }
    
    public String getEffect() {
        return effect;
    }
    
    public void setEffect(String effect) {
        this.effect = effect;
    }
    
    public boolean isRepeatable() {
        return repeatable;
    }
    
    public void setRepeatable(boolean repeatable) {
        this.repeatable = repeatable;
    }
    
    public int getDailyLimit() {
        return dailyLimit;
    }
    
    public void setDailyLimit(int dailyLimit) {
        this.dailyLimit = dailyLimit;
    }
    
    public int getPurchasedToday() {
        return purchasedToday;
    }
    
    public void setPurchasedToday(int purchasedToday) {
        this.purchasedToday = purchasedToday;
    }
    
    public boolean isAvailable() {
        return available;
    }
    
    public void setAvailable(boolean available) {
        this.available = available;
    }
    
    // ==================== 转换为Map ====================
    
    public java.util.Map<String, Object> toMap() {
        java.util.Map<String, Object> map = new java.util.HashMap<>();
        map.put("itemId", itemId);
        map.put("name", name);
        map.put("description", description);
        map.put("type", type.name());
        map.put("currencyType", currencyType.name());
        map.put("price", price);
        map.put("effect", effect);
        map.put("repeatable", repeatable);
        map.put("dailyLimit", dailyLimit);
        map.put("available", available);
        return map;
    }
}
