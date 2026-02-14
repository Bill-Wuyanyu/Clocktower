package com.cultivation.service;

import com.cultivation.entity.Currency;
import com.cultivation.entity.Player;
import com.cultivation.entity.ShopItem;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * 商城服务
 * 管理凡间商店和修仙商店
 */
@Service
public class ShopService {
    
    /** 凡间商店 */
    private Map<String, ShopItem> mortalShop;
    
    /** 修仙商店 */
    private Map<String, ShopItem> cultivationShop;
    
    /** 玩家购买记录（每日重置） */
    private Map<String, Map<String, Integer>> purchaseRecords;
    
    /** 商店状态 */
    private boolean initialized;
    
    public ShopService() {
        this.mortalShop = new ConcurrentHashMap<>();
        this.cultivationShop = new ConcurrentHashMap<>();
        this.purchaseRecords = new ConcurrentHashMap<>();
        this.initialized = false;
    }
    
    // ==================== 初始化方法 ====================
    
    /**
     * 初始化商店（注册默认商品）
     */
    public void initialize() {
        if (initialized) {
            return;
        }
        
        registerDefaultItems();
        initialized = true;
        System.out.println("商店初始化完成 - 凡间商店: " + mortalShop.size() + " 修仙商店: " + cultivationShop.size());
    }
    
    /**
     * 注册默认商品
     */
    private void registerDefaultItems() {
        // ==================== 凡间商店（粮米、衣物等） ====================
        
        // 粮米类
        registerMortalItem(new ShopItem(
            "food_rice", "大米", "一袋上等大米，够吃一个月",
            ShopItem.ItemType.FOOD, ShopItem.CurrencyType.COPPER, 100
        ));
        
        registerMortalItem(new ShopItem(
            "food_flour", "面粉", "精制面粉，可制作各种面食",
            ShopItem.ItemType.FOOD, ShopItem.CurrencyType.COPPER, 80
        ));
        
        registerMortalItem(new ShopItem(
            "food_vegetables", "新鲜蔬菜", "当日采摘的新鲜蔬菜",
            ShopItem.ItemType.FOOD, ShopItem.CurrencyType.COPPER, 30
        ));
        
        registerMortalItem(new ShopItem(
            "food_meat", "猪肉", "新鲜的猪肉，补充体力",
            ShopItem.ItemType.FOOD, ShopItem.CurrencyType.COPPER, 150
        ));
        
        // 衣物类
        registerMortalItem(new ShopItem(
            "clothing_cloth", "粗布衣", "普通百姓的日常衣物",
            ShopItem.ItemType.CLOTHING, ShopItem.CurrencyType.COPPER, 200
        ));
        
        registerMortalItem(new ShopItem(
            "clothing_cotton", "棉衣", "保暖的棉衣，适合冬天",
            ShopItem.ItemType.CLOTHING, ShopItem.CurrencyType.SILVER, 5
        ));
        
        registerMortalItem(new ShopItem(
            "clothing_silk", "丝绸袍", "华丽的丝绸衣服，提升气质",
            ShopItem.ItemType.CLOTHING, ShopItem.CurrencyType.GOLD, 1
        ));
        
        // 药材类（凡间可用）
        registerMortalItem(new ShopItem(
            "herb_ginger", "生姜", "驱寒暖胃的药材",
            ShopItem.ItemType.HERB, ShopItem.CurrencyType.COPPER, 50
        ));
        
        registerMortalItem(new ShopItem(
            "herb_licorice", "甘草", "调和诸药的常用药材",
            ShopItem.ItemType.HERB, ShopItem.CurrencyType.COPPER, 80
        ));
        
        // 武器类（凡间可用）
        registerMortalItem(new ShopItem(
            "weapon_knife", "菜刀", "普通厨房用刀",
            ShopItem.ItemType.WEAPON_MORTAL, ShopItem.CurrencyType.COPPER, 100
        ));
        
        registerMortalItem(new ShopItem(
            "weapon_sword_iron", "铁剑", "普通铁剑，防身之用",
            ShopItem.ItemType.WEAPON_MORTAL, ShopItem.CurrencyType.SILVER, 20
        ));
        
        registerMortalItem(new ShopItem(
            "weapon_sword_steel", "精钢剑", "百炼精钢剑，削铁如泥",
            ShopItem.ItemType.WEAPON_MORTAL, ShopItem.CurrencyType.GOLD, 5
        ));
        
        // ==================== 修仙商店（灵器、符咒、法宝等） ====================
        
        // 灵器类
        registerCultivationItem(new ShopItem(
            "spirit_sword_low", "下品灵剑", "最基础的灵器，可承载微弱灵力",
            ShopItem.ItemType.SPIRIT_WEAPON, ShopItem.CurrencyType.SPIRIT_STONE, 50
        ));
        
        registerCultivationItem(new ShopItem(
            "spirit_sword_mid", "中品灵剑", "品质不错的灵剑，攻击附带灵气伤害",
            ShopItem.ItemType.SPIRIT_WEAPON, ShopItem.CurrencyType.SPIRIT_STONE, 500
        ));
        
        registerCultivationItem(new ShopItem(
            "spirit_sword_high", "上品灵剑", "名匠打造的上品灵剑，威力惊人",
            ShopItem.ItemType.SPIRIT_WEAPON, ShopItem.CurrencyType.SPIRIT_STONE, 5000
        ));
        
        // 符咒类
        registerCultivationItem(new ShopItem(
            "talisman_fire", "火球符", "激发后可释放火球术（一次性）",
            ShopItem.ItemType.TALISMAN, ShopItem.CurrencyType.SPIRIT_STONE, 20
        ));
        
        registerCultivationItem(new ShopItem(
            "talisman_heal", "治愈符", "恢复50点生命值（一次性）",
            ShopItem.ItemType.TALISMAN, ShopItem.CurrencyType.SPIRIT_STONE, 30
        ));
        
        registerCultivationItem(new ShopItem(
            "talisman_teleport", "传送符", "危险时传送至安全地点（一次性）",
            ShopItem.ItemType.TALISMAN, ShopItem.CurrencyType.SPIRIT_STONE, 100
        ));
        
        registerCultivationItem(new ShopItem(
            "talisman_shield", "护盾符", "释放后可抵挡一次致命攻击",
            ShopItem.ItemType.TALISMAN, ShopItem.CurrencyType.SPIRIT_STONE, 200
        ));
        
        // 法宝类
        registerCultivationItem(new ShopItem(
            "treasure_ring", "储物戒", "内含10格储物空间",
            ShopItem.ItemType.TREASURE, ShopItem.CurrencyType.SPIRIT_STONE, 1000
        ));
        
        registerCultivationItem(new ShopItem(
            "treasure_pill_furnace", "炼丹炉", "可自行炼制丹药（需丹方）",
            ShopItem.ItemType.TREASURE, ShopItem.CurrencyType.SPIRIT_STONE, 3000
        ));
        
        // 丹药类
        registerCultivationItem(new ShopItem(
            "pill_cultivation", "练气丹", "增加修为100点",
            ShopItem.ItemType.PILLS, ShopItem.CurrencyType.SPIRIT_STONE, 20
        ));
        
        registerCultivationItem(new ShopItem(
            "pill_healing", "回春丹", "恢复生命200点",
            ShopItem.ItemType.PILLS, ShopItem.CurrencyType.SPIRIT_STONE, 15
        ));
        
        registerCultivationItem(new ShopItem(
            "pill_breakthrough", "破境丹", "增加突破成功率10%",
            ShopItem.ItemType.PILLS, ShopItem.CurrencyType.SPIRIT_STONE, 500
        ));
        
        registerCultivationItem(new ShopItem(
            "pill_enlightenment", "悟道丹", "大幅提升修炼效率（持续3天）",
            ShopItem.ItemType.PILLS, ShopItem.CurrencyType.SPIRIT_STONE, 800
        ));
        
        // 功法类
        registerCultivationItem(new ShopItem(
            "technique_fireball", "火球术", "学习后可释放火球术技能",
            ShopItem.ItemType.TECHNIQUE, ShopItem.CurrencyType.SPIRIT_STONE, 200
        ));
        
        registerCultivationItem(new ShopItem(
            "technique_healing", "治愈术", "学习后可自行恢复生命",
            ShopItem.ItemType.TECHNIQUE, ShopItem.CurrencyType.SPIRIT_STONE, 300
        ));
        
        // 材料类
        registerCultivationItem(new ShopItem(
            "material_iron", "玄铁", "炼制灵器的材料",
            ShopItem.ItemType.MATERIAL, ShopItem.CurrencyType.SPIRIT_STONE, 10
        ));
        
        registerCultivationItem(new ShopItem(
            "material_herb_cultivation", "灵草", "炼制丹药的灵草",
            ShopItem.ItemType.MATERIAL, ShopItem.CurrencyType.SPIRIT_STONE, 5
        ));
        
        registerCultivationItem(new ShopItem(
            "material_jade", "玉简", "用于记录功法和信息的载体",
            ShopItem.ItemType.MATERIAL, ShopItem.CurrencyType.SPIRIT_STONE, 15
        ));
    }
    
    // ==================== 注册方法 ====================
    
    /**
     * 注册凡间商品
     */
    public void registerMortalItem(ShopItem item) {
        mortalShop.put(item.getItemId(), item);
    }
    
    /**
     * 注册修仙商品
     */
    public void registerCultivationItem(ShopItem item) {
        cultivationShop.put(item.getItemId(), item);
    }
    
    /**
     * 批量注册商品
     */
    public void registerItems(Collection<ShopItem> items, boolean isMortal) {
        for (ShopItem item : items) {
            if (isMortal) {
                registerMortalItem(item);
            } else {
                registerCultivationItem(item);
            }
        }
    }
    
    // ==================== 购买方法 ====================
    
    /**
     * 购买商品
     * @param player 玩家
     * @param itemId 商品ID
     * @param quantity 数量
     * @param isMortalShop 是否凡间商店
     * @return 购买结果
     */
    public PurchaseResult purchaseItem(Player player, String itemId, int quantity, boolean isMortalShop) {
        Map<String, ShopItem> shop = isMortalShop ? mortalShop : cultivationShop;
        ShopItem item = shop.get(itemId);
        
        if (item == null) {
            return new PurchaseResult(false, "商品不存在");
        }
        
        // 检查是否可购买
        if (!item.canPurchase(quantity)) {
            return new PurchaseResult(false, "今日购买次数已用完或商品已下架");
        }
        
        // 检查是否能购买
        if (!item.canPlayerAfford(player.getCurrency(), quantity)) {
            return new PurchaseResult(false, "货币不足");
        }
        
        // 执行购买
        item.executePurchase(player.getCurrency(), quantity);
        
        // 添加物品到背包
        player.addItem(itemId, quantity);
        
        // 记录购买
        String recordKey = player.getId() + "_" + itemId;
        purchaseRecords.computeIfAbsent(recordKey, k -> new HashMap<>())
                       .merge("count", quantity, Integer::sum);
        
        return new PurchaseResult(true, "购买成功，获得 " + item.getName() + " x" + quantity);
    }
    
    /**
     * 购买凡间商品
     */
    public PurchaseResult purchaseMortalItem(Player player, String itemId, int quantity) {
        return purchaseItem(player, itemId, quantity, true);
    }
    
    /**
     * 购买修仙商品
     */
    public PurchaseResult purchaseCultivationItem(Player player, String itemId, int quantity) {
        return purchaseItem(player, itemId, quantity, false);
    }
    
    // ==================== 查询方法 ====================
    
    /**
     * 获取商店所有商品
     */
    public List<ShopItem> getAllItems(boolean isMortalShop) {
        Map<String, ShopItem> shop = isMortalShop ? mortalShop : cultivationShop;
        return shop.values().stream()
                  .filter(ShopItem::isAvailable)
                  .collect(Collectors.toList());
    }
    
    /**
     * 获取商品详情
     */
    public Optional<ShopItem> getItem(String itemId, boolean isMortalShop) {
        Map<String, ShopItem> shop = isMortalShop ? mortalShop : cultivationShop;
        return Optional.ofNullable(shop.get(itemId));
    }
    
    /**
     * 按类型查询商品
     */
    public List<ShopItem> getItemsByType(ShopItem.ItemType type, boolean isMortalShop) {
        Map<String, ShopItem> shop = isMortalShop ? mortalShop : cultivationShop;
        return shop.values().stream()
                  .filter(item -> item.getType() == type && item.isAvailable())
                  .collect(Collectors.toList());
    }
    
    /**
     * 获取凡间商店推荐商品（按货币类型过滤）
     */
    public List<ShopItem> getAffordableMortalItems(Currency currency) {
        return mortalShop.values().stream()
                       .filter(item -> {
                           switch (item.getCurrencyType()) {
                               case COPPER:
                                   return currency.getCopperCoins() >= item.getPrice();
                               case SILVER:
                                   return currency.getSilverCoins() >= item.getPrice();
                               case GOLD:
                                   return currency.getGoldCoins() >= item.getPrice();
                               default:
                                   return false;
                           }
                       })
                       .filter(ShopItem::isAvailable)
                       .collect(Collectors.toList());
    }
    
    /**
     * 获取修仙商店推荐商品（按灵石过滤）
     */
    public List<ShopItem> getAffordableCultivationItems(Currency currency) {
        return cultivationShop.values().stream()
                            .filter(item -> {
                                switch (item.getCurrencyType()) {
                                    case SPIRIT_STONE:
                                        return currency.hasSpiritStones(item.getPrice());
                                    case MID_GRADE:
                                        return currency.getMidGradeStones() >= item.getPrice();
                                    case HIGH_GRADE:
                                        return currency.getHighGradeStones() >= item.getPrice();
                                    default:
                                        return false;
                                }
                            })
                            .filter(ShopItem::isAvailable)
                            .collect(Collectors.toList());
    }
    
    // ==================== 商店管理 ====================
    
    /**
     * 重置每日购买计数
     */
    public void resetDailyCounts() {
        mortalShop.values().forEach(ShopItem::resetDailyCount);
        cultivationShop.values().forEach(ShopItem::resetDailyCount);
        purchaseRecords.clear();
    }
    
    /**
     * 下架商品
     */
    public void removeItem(String itemId, boolean isMortalShop) {
        Map<String, ShopItem> shop = isMortalShop ? mortalShop : cultivationShop;
        shop.remove(itemId);
    }
    
    /**
     * 更新商品价格
     */
    public void updateItemPrice(String itemId, long newPrice, boolean isMortalShop) {
        Map<String, ShopItem> shop = isMortalShop ? mortalShop : cultivationShop;
        ShopItem item = shop.get(itemId);
        if (item != null) {
            item.setPrice(newPrice);
        }
    }
    
    // ==================== Getter ====================
    
    public int getMortalShopSize() {
        return mortalShop.size();
    }
    
    public int getCultivationShopSize() {
        return cultivationShop.size();
    }
    
    public boolean isInitialized() {
        return initialized;
    }
    
    // ==================== 购买结果类 ====================
    
    public static class PurchaseResult {
        private final boolean success;
        private final String message;
        
        public PurchaseResult(boolean success, String message) {
            this.success = success;
            this.message = message;
        }
        
        public boolean isSuccess() {
            return success;
        }
        
        public String getMessage() {
            return message;
        }
    }
}
