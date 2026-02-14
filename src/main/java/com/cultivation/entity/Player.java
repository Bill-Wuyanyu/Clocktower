package com.cultivation.entity;

import java.util.HashMap;
import java.util.Map;

/**
 * 玩家角色实体
 * 记录玩家的基本属性、修为、状态等
 */
public class Player {
    
    /** 玩家ID */
    private String id;
    
    /** 玩家名称 */
    private String name;
    
    /** 当前境界 */
    private Realm realm;
    
    /** 当前修为值 */
    private long cultivationBase;
    
    /** 生命值 */
    private int health;
    
    /** 生命上限 */
    private int maxHealth;
    
    /** 攻击力 */
    private int attack;
    
    /** 防御力 */
    private int defense;
    
    /** 幸运值 */
    private int luck;
    
    /** 灵石（货币） */
    private long spiritStones;
    
    /** 当前所在场景 */
    private String currentScene;
    
    /** 已解锁的事件ID列表 */
    private java.util.List<String> unlockedEvents;
    
    /** 已完成的事件ID列表 */
    private java.util.List<String> completedEvents;
    
    /** 当前拥有的物品 */
    private java.util.Map<String, Integer> inventory;
    
    /** 当前状态效果 */
    private Map<String, Integer> statusEffects;
    
    /** 玩家年龄（年） */
    private int age;
    
    /** 游戏天数 */
    private int day;
    
    /** 死亡原因（死亡时记录） */
    private String deathCause;
    
    /** 是否已死亡 */
    private boolean alive;
    
    /** 羽化时间戳 */
    private long ascensionTime;
    
    // ==================== 构造方法 ====================
    
    public Player() {
        this.realm = Realm.MORTAL;
        this.cultivationBase = 0;
        this.health = 100;
        this.maxHealth = 100;
        this.attack = 10;
        this.defense = 5;
        this.luck = 50;
        this.spiritStones = 0;
        this.currentScene = "village";
        this.unlockedEvents = new java.util.ArrayList<>();
        this.completedEvents = new java.util.ArrayList<>();
        this.inventory = new HashMap<>();
        this.statusEffects = new HashMap<>();
        this.age = 0;
        this.day = 1;
        this.alive = true;
    }
    
    public Player(String id, String name) {
        this();
        this.id = id;
        this.name = name;
    }
    
    // ==================== 境界枚举 ====================
    
    /**
     * 修炼境界枚举
     * 从凡人到仙人的完整境界体系
     */
    public enum Realm {
        MORTAL("凡人", 0, 0, 10, 5, 50),
        QI_REFINING("练气", 100, 100, 15, 8, 60),
        FOUNDATION("筑基", 1000, 500, 25, 15, 70),
        CORE_FORMATION("金丹", 5000, 2000, 40, 25, 80),
        NASCENT_SOUL("元婴", 20000, 8000, 60, 40, 85),
        SPIRIT_TRANSFORMATION("化神", 100000, 30000, 80, 60, 90),
        GREAT_COMPLETION("大乘", 500000, 100000, 100, 80, 95),
        TRIBULATION("渡劫", 2000000, 500000, 120, 100, 100),
        IMMORTAL("羽化飞升", Long.MAX_VALUE, 1000000, 200, 150, 100);
        
        private final String displayName;
        private final long requiredBase;
        private final int maxHealth;
        private final int attack;
        private final int luck;
        
        Realm(String displayName, long requiredBase, int maxHealth, int attack, int defense, int luck) {
            this.displayName = displayName;
            this.requiredBase = requiredBase;
            this.maxHealth = maxHealth;
            this.attack = attack;
            this.luck = luck;
        }
        
        public String getDisplayName() {
            return displayName;
        }
        
        public long getRequiredBase() {
            return requiredBase;
        }
        
        public int getMaxHealth() {
            return maxHealth;
        }
        
        public int getAttack() {
            return attack;
        }
        
        public int getLuck() {
            return luck;
        }
        
        /**
         * 根据修为值获取当前境界
         */
        public static Realm getRealmByBase(long cultivationBase) {
            Realm current = MORTAL;
            for (Realm realm : values()) {
                if (cultivationBase >= realm.requiredBase) {
                    current = realm;
                } else {
                    break;
                }
            }
            return current;
        }
    }
    
    // ==================== 基础属性方法 ====================
    
    /**
     * 获取当前境界显示名称
     */
    public String getRealmName() {
        return realm.getDisplayName();
    }
    
    /**
     * 检查是否可以突破到下一境界
     */
    public boolean canBreakthrough() {
        if (realm == IMMORTAL) {
            return false;
        }
        Realm[] realms = Realm.values();
        int currentIndex = realm.ordinal();
        if (currentIndex < realms.length - 1) {
            Realm nextRealm = realms[currentIndex + 1];
            return cultivationBase >= nextRealm.getRequiredBase();
        }
        return false;
    }
    
    /**
     * 突破到下一境界
     */
    public boolean breakthrough() {
        if (!canBreakthrough()) {
            return false;
        }
        Realm[] realms = Realm.values();
        int currentIndex = realm.ordinal();
        this.realm = realms[currentIndex + 1];
        this.maxHealth = realm.getMaxHealth();
        this.health = maxHealth;
        this.attack = realm.getAttack();
        this.luck = realm.getLuck();
        return true;
    }
    
    /**
     * 增加修为值
     */
    public void addCultivation(long amount) {
        this.cultivationBase += amount;
        // 检查是否需要突破境界
        while (canBreakthrough()) {
            breakthrough();
        }
    }
    
    /**
     * 消耗修为值
     */
    public boolean consumeCultivation(long amount) {
        if (this.cultivationBase >= amount) {
            this.cultivationBase -= amount;
            return true;
        }
        return false;
    }
    
    /**
     * 受到伤害
     */
    public int takeDamage(int damage) {
        int actualDamage = Math.max(1, damage - this.defense);
        this.health -= actualDamage;
        if (this.health <= 0) {
            this.health = 0;
            this.alive = false;
        }
        return actualDamage;
    }
    
    /**
     * 恢复生命值
     */
    public void heal(int amount) {
        this.health = Math.min(this.maxHealth, this.health + amount);
    }
    
    /**
     * 检查是否死亡
     */
    public boolean isAlive() {
        return alive && health > 0;
    }
    
    /**
     * 添加物品到背包
     */
    public void addItem(String itemId, int quantity) {
        this.inventory.merge(itemId, quantity, Integer::sum);
    }
    
    /**
     * 消耗物品
     */
    public boolean consumeItem(String itemId, int quantity) {
        Integer current = this.inventory.get(itemId);
        if (current != null && current >= quantity) {
            if (current == quantity) {
                this.inventory.remove(itemId);
            } else {
                this.inventory.put(itemId, current - quantity);
            }
            return true;
        }
        return false;
    }
    
    /**
     * 检查是否拥有物品
     */
    public boolean hasItem(String itemId) {
        return this.inventory.getOrDefault(itemId, 0) > 0;
    }
    
    /**
     * 添加灵石
     */
    public void addSpiritStones(long amount) {
        this.spiritStones += amount;
    }
    
    /**
     * 消耗灵石
     */
    public boolean consumeSpiritStones(long amount) {
        if (this.spiritStones >= amount) {
            this.spiritStones -= amount;
            return true;
        }
        return false;
    }
    
    /**
     * 添加状态效果
     */
    public void addStatusEffect(String effectId, int duration) {
        this.statusEffects.put(effectId, duration);
    }
    
    /**
     * 移除状态效果
     */
    public void removeStatusEffect(String effectId) {
        this.statusEffects.remove(effectId);
    }
    
    /**
     * 检查是否有状态效果
     */
    public boolean hasStatusEffect(String effectId) {
        return this.statusEffects.containsKey(effectId);
    }
    
    /**
     * 更新状态效果（减少持续时间）
     */
    public void updateStatusEffects() {
        java.util.List<String> toRemove = new java.util.ArrayList<>();
        for (Map.Entry<String, Integer> entry : this.statusEffects.entrySet()) {
            int remaining = entry.getValue() - 1;
            if (remaining <= 0) {
                toRemove.add(entry.getKey());
            } else {
                this.statusEffects.put(entry.getKey(), remaining);
            }
        }
        for (String effect : toRemove) {
            this.statusEffects.remove(effect);
        }
    }
    
    /**
     * 解锁事件
     */
    public void unlockEvent(String eventId) {
        if (!this.unlockedEvents.contains(eventId)) {
            this.unlockedEvents.add(eventId);
        }
    }
    
    /**
     * 完成事件
     */
    public void completeEvent(String eventId) {
        if (!this.completedEvents.contains(eventId)) {
            this.completedEvents.add(eventId);
        }
    }
    
    /**
     * 检查事件是否已完成
     */
    public boolean isEventCompleted(String eventId) {
        return this.completedEvents.contains(eventId);
    }
    
    /**
     * 玩家年龄增长
     */
    public void ageUp(int years) {
        this.age += years;
        this.day += years * 365;
    }
    
    /**
     * 跳过一天
     */
    public void nextDay() {
        this.day++;
        this.age = (int) Math.floor(this.day / 365.0);
        // 每天恢复少量生命
        this.health = Math.min(this.maxHealth, this.health + 10);
        // 更新状态效果
        updateStatusEffects();
    }
    
    /**
     * 改变所在场景
     */
    public void changeScene(String sceneId) {
        this.currentScene = sceneId;
    }
    
    /**
     * 检查是否可以执行某操作（基于当前属性）
     */
    public boolean canPerform(String action, int requiredLevel) {
        return this.realm.ordinal() >= requiredLevel;
    }
    
    // ==================== Getter/Setter ====================
    
    public String getId() {
        return id;
    }
    
    public void setId(String id) {
        this.id = id;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public Realm getRealm() {
        return realm;
    }
    
    public void setRealm(Realm realm) {
        this.realm = realm;
    }
    
    public long getCultivationBase() {
        return cultivationBase;
    }
    
    public void setCultivationBase(long cultivationBase) {
        this.cultivationBase = cultivationBase;
    }
    
    public int getHealth() {
        return health;
    }
    
    public void setHealth(int health) {
        this.health = health;
    }
    
    public int getMaxHealth() {
        return maxHealth;
    }
    
    public void setMaxHealth(int maxHealth) {
        this.maxHealth = maxHealth;
    }
    
    public int getAttack() {
        return attack;
    }
    
    public void setAttack(int attack) {
        this.attack = attack;
    }
    
    public int getDefense() {
        return defense;
    }
    
    public void setDefense(int defense) {
        this.defense = defense;
    }
    
    public int getLuck() {
        return luck;
    }
    
    public void setLuck(int luck) {
        this.luck = luck;
    }
    
    public long getSpiritStones() {
        return spiritStones;
    }
    
    public void setSpiritStones(long spiritStones) {
        this.spiritStones = spiritStones;
    }
    
    public String getCurrentScene() {
        return currentScene;
    }
    
    public void setCurrentScene(String currentScene) {
        this.currentScene = currentScene;
    }
    
    public java.util.List<String> getUnlockedEvents() {
        return unlockedEvents;
    }
    
    public void setUnlockedEvents(java.util.List<String> unlockedEvents) {
        this.unlockedEvents = unlockedEvents;
    }
    
    public java.util.List<String> getCompletedEvents() {
        return completedEvents;
    }
    
    public void setCompletedEvents(java.util.List<String> completedEvents) {
        this.completedEvents = completedEvents;
    }
    
    public java.util.Map<String, Integer> getInventory() {
        return inventory;
    }
    
    public void setInventory(java.util.Map<String, Integer> inventory) {
        this.inventory = inventory;
    }
    
    public Map<String, Integer> getStatusEffects() {
        return statusEffects;
    }
    
    public void setStatusEffects(Map<String, Integer> statusEffects) {
        this.statusEffects = statusEffects;
    }
    
    public int getAge() {
        return age;
    }
    
    public void setAge(int age) {
        this.age = age;
    }
    
    public int getDay() {
        return day;
    }
    
    public void setDay(int day) {
        this.day = day;
    }
    
    public String getDeathCause() {
        return deathCause;
    }
    
    public void setDeathCause(String deathCause) {
        this.deathCause = deathCause;
    }
    
    public boolean isAlive() {
        return alive;
    }
    
    public void setAlive(boolean alive) {
        this.alive = alive;
    }
    
    public long getAscensionTime() {
        return ascensionTime;
    }
    
    public void setAscensionTime(long ascensionTime) {
        this.ascensionTime = ascensionTime;
    }
    
    // ==================== 工具方法 ====================
    
    /**
     * 获取玩家状态概览
     */
    public String getStatusSummary() {
        return String.format(
            "【%s】%s\n境界: %s (%d)\n生命: %d/%d\n攻击: %d\n防御: %d\n幸运: %d\n灵石: %d\n所在: %s\n天数: %d天",
            id, name, realm.getDisplayName(), cultivationBase,
            health, maxHealth, attack, defense, luck,
            spiritStones, currentScene, day
        );
    }
    
    /**
     * 转换为JSON（用于API返回）
     */
    public java.util.Map<String, Object> toMap() {
        java.util.Map<String, Object> map = new HashMap<>();
        map.put("id", id);
        map.put("name", name);
        map.put("realm", realm.getDisplayName());
        map.put("realmKey", realm.name());
        map.put("cultivationBase", cultivationBase);
        map.put("health", health);
        map.put("maxHealth", maxHealth);
        map.put("attack", attack);
        map.put("defense", defense);
        map.put("luck", luck);
        map.put("spiritStones", spiritStones);
        map.put("currentScene", currentScene);
        map.put("age", age);
        map.put("day", day);
        map.put("alive", alive);
        map.put("inventory", inventory);
        map.put("statusEffects", statusEffects);
        return map;
    }
}
