package com.cultivation.event;

import java.util.List;
import java.util.Map;

/**
 * 游戏事件基类
 * 定义事件的基本属性和行为
 */
public abstract class GameEvent {
    
    /** 事件唯一ID */
    private String eventId;
    
    /** 事件标题 */
    private String title;
    
    /** 事件描述 */
    private String description;
    
    /** 事件类型 */
    private EventType eventType;
    
    /** 触发条件 */
    private List<Condition> conditions;
    
 /** 可选的选择列表 */
    private List<Choice> choices;
    
    /** 事件发生场景 */
    private String scene;
    
    /** 事件优先级（数值越大越优先） */
    private int priority;
    
    /** 是否只能触发一次 */
    private boolean oneTime;
    
    /** 是否已触发过 */
    private boolean triggered;
    
    /** 事件冷却时间（天） */
    private int cooldownDays;
    
    /** 上次触发时间（天） */
    private int lastTriggeredDay;
    
    // ==================== 构造方法 ====================
    
    public GameEvent() {
        this.priority = 0;
        this.oneTime = false;
        this.triggered = false;
        this.cooldownDays = 0;
        this.lastTriggeredDay = -1;
    }
    
    public GameEvent(String eventId, String title, String description, EventType eventType) {
        this();
        this.eventId = eventId;
        this.title = title;
        this.description = description;
        this.eventType = eventType;
    }
    
    // ==================== 事件类型枚举 ====================
    
    /**
     * 事件类型枚举
     */
    public enum EventType {
        /** 出生事件 */
        BIRTH,
        /** 日常事件 */
        DAILY,
        /** 修炼事件 */
        CULTIVATION,
        /** 战斗事件 */
        COMBAT,
        /** 机遇事件 */
        OPPORTUNITY,
        /** 危险事件 */
        DANGER,
        /** 任务事件 */
        QUEST,
        /** 突破事件 */
        BREAKTHROUGH,
        /** 死亡事件 */
        DEATH,
        /** 结局事件 */
        ENDING,
        /** 随机事件 */
        RANDOM,
        /** 剧情事件 */
        STORY
    }
    
    // ==================== 条件类 ====================
    
    /**
     * 事件触发条件
     */
    public static class Condition {
        private ConditionType type;
        private String target;
        private Object value;
        private Comparison comparison;
        
        public enum ConditionType {
            /** 境界要求 */
            REALM,
            /** 修为值要求 */
            CULTIVATION,
            /** 年龄要求 */
            AGE,
            /** 天数要求 */
            DAY,
            /** 生命值要求 */
            HEALTH,
            /** 灵石要求 */
            SPIRIT_STONES,
            /** 拥有物品 */
            HAS_ITEM,
            /** 所在场景 */
            SCENE,
            /** 事件已完成 */
            EVENT_COMPLETED,
            /** 事件未完成 */
            EVENT_NOT_COMPLETED,
            /** 随机概率 */
            RANDOM
        }
        
        public enum Comparison {
            GREATER_THAN,
            LESS_THAN,
            EQUAL,
            GREATER_OR_EQUAL,
            LESS_OR_EQUAL
        }
        
        public Condition() {}
        
        public Condition(ConditionType type, String target, Object value, Comparison comparison) {
            this.type = type;
            this.target = target;
            this.value = value;
            this.comparison = comparison;
        }
        
        // 静态工厂方法
        public static Condition realmAtLeast(String realm) {
            return new Condition(ConditionType.REALM, realm, null, Comparison.GREATER_OR_EQUAL);
        }
        
        public static Condition cultivationAtLeast(long base) {
            return new Condition(ConditionType.CULTIVATION, null, base, Comparison.GREATER_OR_EQUAL);
        }
        
        public static Condition ageAtLeast(int age) {
            return new Condition(ConditionType.AGE, null, age, Comparison.GREATER_OR_EQUAL);
        }
        
        public static Condition hasItem(String itemId) {
            return new Condition(ConditionType.HAS_ITEM, itemId, null, null);
        }
        
        public static Condition inScene(String sceneId) {
            return new Condition(ConditionType.SCENE, sceneId, null, null);
        }
        
        public static Condition random(int percent) {
            return new Condition(ConditionType.RANDOM, null, percent, null);
        }
    }
    
    // ==================== 选择结果类 ====================
    
    /**
     * 选择结果
     */
    public static class ChoiceResult {
        private String nextEventId;
        private long cultivationGain;
        private int healthChange;
        private long spiritStoneChange;
        private Map<String, Integer> itemChanges;
        private List<String> unlockEventIds;
        private String message;
        private boolean gameOver;
        private String gameOverReason;
        private boolean ascension;
        
        public ChoiceResult() {
            this.itemChanges = new java.util.HashMap<>();
            this.unlockEventIds = new java.util.ArrayList<>();
        }
        
        public static ChoiceResult simple(String message) {
            ChoiceResult result = new ChoiceResult();
            result.message = message;
            return result;
        }
        
        public static ChoiceResult cultivation(String message, long baseGain) {
            ChoiceResult result = new ChoiceResult();
            result.message = message;
            result.cultivationGain = baseGain;
            return result;
        }
        
        public static ChoiceResult combat(String message, int healthChange, long baseGain) {
            ChoiceResult result = new ChoiceResult();
            result.message = message;
            result.healthChange = healthChange;
            result.cultivationGain = baseGain;
            return result;
        }
        
        public static ChoiceResult gameOver(String reason) {
            ChoiceResult result = new ChoiceResult();
            result.message = "游戏结束";
            result.gameOver = true;
            result.gameOverReason = reason;
            return result;
        }
        
        public static ChoiceResult ascension() {
            ChoiceResult result = new ChoiceResult();
            result.message = "恭喜你羽化飞升！";
            result.ascension = true;
            result.gameOver = true;
            result.gameOverReason = "羽化飞升";
            return result;
        }
        
        // Getter/Setter
        public String getNextEventId() {
            return nextEventId;
        }
        
        public void setNextEventId(String nextEventId) {
            this.nextEventId = nextEventId;
        }
        
        public long getCultivationGain() {
            return cultivationGain;
        }
        
        public void setCultivationGain(long cultivationGain) {
            this.cultivationGain = cultivationGain;
        }
        
        public int getHealthChange() {
            return healthChange;
        }
        
        public void setHealthChange(int healthChange) {
            this.healthChange = healthChange;
        }
        
        public long getSpiritStoneChange() {
            return spiritStoneChange;
        }
        
        public void setSpiritStoneChange(long spiritStoneChange) {
            this.spiritStoneChange = spiritStoneChange;
        }
        
        public Map<String, Integer> getItemChanges() {
            return itemChanges;
        }
        
        public void setItemChanges(Map<String, Integer> itemChanges) {
            this.itemChanges = itemChanges;
        }
        
        public List<String> getUnlockEventIds() {
            return unlockEventIds;
        }
        
        public void setUnlockEventIds(List<String> unlockEventIds) {
            this.unlockEventIds = unlockEventIds;
        }
        
        public String getMessage() {
            return message;
        }
        
        public void setMessage(String message) {
            this.message = message;
        }
        
        public boolean isGameOver() {
            return gameOver;
        }
        
        public void setGameOver(boolean gameOver) {
            this.gameOver = gameOver;
        }
        
        public String getGameOverReason() {
            return gameOverReason;
        }
        
        public void setGameOverReason(String gameOverReason) {
            this.gameOverReason = gameOverReason;
        }
        
        public boolean isAscension() {
            return ascension;
        }
        
        public void setAscension(boolean ascension) {
            this.ascension = ascension;
        }
    }
    
    // ==================== 核心方法 ====================
    
    /**
     * 检查事件是否满足触发条件
     * @param player 玩家对象
     * @return 是否满足条件
     */
    public abstract boolean checkConditions(com.cultivation.entity.Player player);
    
    /**
     * 执行选择
     * @param player 玩家对象
     * @param choiceIndex 选择索引
     * @return 选择结果
     */
    public abstract ChoiceResult executeChoice(com.cultivation.entity.Player player, int choiceIndex);
    
    /**
     * 获取可执行的选择列表
     * @param player 玩家对象
     * @return 可用选择列表
     */
    public abstract List<Choice> getAvailableChoices(com.cultivation.entity.Player player);
    
    /**
     * 检查冷却时间
     */
    public boolean isInCooldown(int currentDay) {
        if (cooldownDays == 0) {
            return false;
        }
        return currentDay - lastTriggeredDay < cooldownDays;
    }
    
    /**
     * 标记事件已触发
     */
    public void markTriggered(int currentDay) {
        this.triggered = true;
        this.lastTriggeredDay = currentDay;
    }
    
    /**
     * 重置事件状态（用于多周目等）
     */
    public void reset() {
        this.triggered = false;
        this.lastTriggeredDay = -1;
    }
    
    // ==================== Getter/Setter ====================
    
    public String getEventId() {
        return eventId;
    }
    
    public void setEventId(String eventId) {
        this.eventId = eventId;
    }
    
    public String getTitle() {
        return title;
    }
    
    public void setTitle(String title) {
        this.title = title;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public EventType getEventType() {
        return eventType;
    }
    
    public void setEventType(EventType eventType) {
        this.eventType = eventType;
    }
    
    public List<Condition> getConditions() {
        return conditions;
    }
    
    public void setConditions(List<Condition> conditions) {
        this.conditions = conditions;
    }
    
    public List<Choice> getChoices() {
        return choices;
    }
    
    public void setChoices(List<Choice> choices) {
        this.choices = choices;
    }
    
    public String getScene() {
        return scene;
    }
    
    public void setScene(String scene) {
        this.scene = scene;
    }
    
    public int getPriority() {
        return priority;
    }
    
    public void setPriority(int priority) {
        this.priority = priority;
    }
    
    public boolean isOneTime() {
        return oneTime;
    }
    
    public void setOneTime(boolean oneTime) {
        this.oneTime = oneTime;
    }
    
    public boolean isTriggered() {
        return triggered;
    }
    
    public void setTriggered(boolean triggered) {
        this.triggered = triggered;
    }
    
    public int getCooldownDays() {
        return cooldownDays;
    }
    
    public void setCooldownDays(int cooldownDays) {
        this.cooldownDays = cooldownDays;
    }
    
    public int getLastTriggeredDay() {
        return lastTriggeredDay;
    }
    
    public void setLastTriggeredDay(int lastTriggeredDay) {
        this.lastTriggeredDay = lastTriggeredDay;
    }
    
    // ==================== 选择类 ====================
    
    /**
     * 选择项
     */
    public static class Choice {
        private int index;
        private String text;
        private String requirement;
        private boolean hidden;
        
        public Choice() {}
        
        public Choice(int index, String text) {
            this.index = index;
            this.text = text;
            this.hidden = false;
        }
        
        public Choice(int index, String text, String requirement) {
            this(index, text);
            this.requirement = requirement;
        }
        
        public int getIndex() {
            return index;
        }
        
        public void setIndex(int index) {
            this.index = index;
        }
        
        public String getText() {
            return text;
        }
        
        public void setText(String text) {
            this.text = text;
        }
        
        public String getRequirement() {
            return requirement;
        }
        
        public void setRequirement(String requirement) {
            this.requirement = requirement;
        }
        
        public boolean isHidden() {
            return hidden;
        }
        
        public void setHidden(boolean hidden) {
            this.hidden = hidden;
        }
        
        public java.util.Map<String, Object> toMap() {
            java.util.Map<String, Object> map = new java.util.HashMap<>();
            map.put("index", index);
            map.put("text", text);
            if (requirement != null) {
                map.put("requirement", requirement);
            }
            map.put("hidden", hidden);
            return map;
        }
    }
    
    // ==================== 工具方法 ====================
    
    /**
     * 转换为Map（用于JSON序列化）
     */
    public java.util.Map<String, Object> toMap() {
        java.util.Map<String, Object> map = new java.util.HashMap<>();
        map.put("eventId", eventId);
        map.put("title", title);
        map.put("description", description);
        map.put("eventType", eventType.name());
        map.put("scene", scene);
        map.put("priority", priority);
        
        if (choices != null) {
            map.put("choices", choices.stream()
                .map(Choice::toMap)
                .collect(java.util.stream.Collectors.toList()));
        }
        
        return map;
    }
}
