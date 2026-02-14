package com.cultivation.service;

import com.cultivation.entity.Player;
import com.cultivation.entity.Player.Realm;
import com.cultivation.event.GameEvent;
import com.cultivation.event.GameEvent.ChoiceResult;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * 游戏主服务类
 * 管理游戏的核心流程：事件触发、选择执行、状态更新等
 */
@Service
public class GameService {
    
    /** 玩家存档 */
    private Map<String, Player> player存档;
    
    /** 事件列表 */
    private Map<String, GameEvent> events;
    
    /** 当前活跃事件 */
    private Map<String, GameEvent> activeEvents;
    
    /** 游戏日志 */
    private List<String> gameLogs;
    
    /** 初始化标志 */
    private boolean initialized;
    
    public GameService() {
        this.player存档 = new HashMap<>();
        this.events = new HashMap<>();
        this.activeEvents = new HashMap<>();
        this.gameLogs = new ArrayList<>();
        this.initialized = false;
    }
    
    // ==================== 初始化方法 ====================
    
    /**
     * 初始化游戏（注册所有事件）
     * 由子类或配置类调用
     */
    public void initialize() {
        if (initialized) {
            return;
        }
        
        // 注册默认事件
        registerDefaultEvents();
        
        initialized = true;
        log("游戏初始化完成，共注册 " + events.size() + " 个事件");
    }
    
    /**
     * 注册默认事件
     * 子类可以重写此方法添加自定义事件
     */
    protected void registerDefaultEvents() {
        // 基础事件在子类中实现
    }
    
    /**
     * 注册事件
     */
    public void registerEvent(GameEvent event) {
        this.events.put(event.getEventId(), event);
    }
    
    /**
     * 批量注册事件
     */
    public void registerEvents(Collection<GameEvent> eventList) {
        for (GameEvent event : eventList) {
            registerEvent(event);
        }
    }
    
    // ==================== 玩家管理 ====================
    
    /**
     * 创建新玩家
     */
    public Player createPlayer(String playerId, String playerName) {
        Player player = new Player(playerId, playerName);
        player存档.put(playerId, player);
        
        log("新玩家创建: " + playerName);
        
        // 触发出生事件
        triggerEvent("birth", player);
        
        return player;
    }
    
    /**
     * 获取玩家
     */
    public Optional<Player> getPlayer(String playerId) {
        return Optional.ofNullable(player存档.get(playerId));
    }
    
    /**
     * 保存玩家
     */
    public void savePlayer(String playerId) {
        // TODO: 实现持久化存储
        log("玩家[" + playerId + "]已保存");
    }
    
    /**
     * 删除玩家
     */
    public void deletePlayer(String playerId) {
        player存档.remove(playerId);
        activeEvents.remove(playerId);
        log("玩家[" + playerId + "]已删除");
    }
    
    // ==================== 事件触发 ====================
    
    /**
     * 触发指定事件
     */
    public GameEvent triggerEvent(String eventId, Player player) {
        GameEvent event = events.get(eventId);
        if (event == null) {
            log("事件不存在: " + eventId);
            return null;
        }
        
        // 检查条件
        if (!event.checkConditions(player)) {
            log("事件[" + eventId + "]条件不满足");
            return null;
        }
        
        // 检查冷却
        if (event.isInCooldown(player.getDay())) {
            log("事件[" + eventId + "]在冷却中");
            return null;
        }
        
        // 标记为活跃
        event.markTriggered(player.getDay());
        activeEvents.put(player.getId(), event);
        
        log("事件触发: " + event.getTitle());
        
        return event;
    }
    
    /**
     * 检查并触发所有满足条件的事件
     */
    public List<GameEvent> checkAndTriggerEvents(Player player) {
        List<GameEvent> triggeredList = new ArrayList<>();
        
        // 按优先级排序
        List<GameEvent> sortedEvents = new ArrayList<>(events.values());
        sortedEvents.sort((a, b) -> Integer.compare(b.getPriority(), a.getPriority()));
        
        for (GameEvent event : sortedEvents) {
            // 检查是否已经完成（一次性事件）
            if (event.isOneTime() && player.isEventCompleted(event.getEventId())) {
                continue;
            }
            
            // 检查是否在冷却
            if (event.isInCooldown(player.getDay())) {
                continue;
            }
            
            // 尝试触发
            if (event.checkConditions(player)) {
                GameEvent triggered = triggerEvent(event.getEventId(), player);
                if (triggered != null) {
                    triggeredList.add(triggered);
                    // 每天最多触发3个事件
                    if (triggeredList.size() >= 3) {
                        break;
                    }
                }
            }
        }
        
        return triggeredList;
    }
    
    /**
     * 获取当前活跃事件
     */
    public Optional<GameEvent> getActiveEvent(String playerId) {
        return Optional.ofNullable(activeEvents.get(playerId));
    }
    
    /**
     * 清除活跃事件
     */
    public void clearActiveEvent(String playerId) {
        activeEvents.remove(playerId);
    }
    
    // ==================== 选择执行 ====================
    
    /**
     * 执行选择
     */
    public ChoiceResult makeChoice(String playerId, int choiceIndex) {
        Optional<Player> playerOpt = getPlayer(playerId);
        if (playerOpt.isEmpty()) {
            return ChoiceResult.simple("玩家不存在");
        }
        
        Player player = playerOpt.get();
        Optional<GameEvent> eventOpt = getActiveEvent(playerId);
        if (eventOpt.isEmpty()) {
            return ChoiceResult.simple("当前没有活跃事件");
        }
        
        GameEvent event = eventOpt.get();
        
        // 执行选择
        ChoiceResult result = event.executeChoice(player, choiceIndex);
        
        // 处理结果
        processChoiceResult(player, result);
        
        // 清除活跃事件
        clearActiveEvent(playerId);
        
        return result;
    }
    
    /**
     * 处理选择结果
     */
    private void processChoiceResult(Player player, ChoiceResult result) {
        // 修为变化
        if (result.getCultivationGain() != 0) {
            player.addCultivation(result.getCultivationGain());
            log(player.getName() + " 修为 +" + result.getCultivationGain());
        }
        
        // 生命值变化
        if (result.getHealthChange() != 0) {
            if (result.getHealthChange() < 0) {
                int actualDamage = player.takeDamage(-result.getHealthChange());
                log(player.getName() + " 受到 " + actualDamage + " 点伤害");
            } else {
                player.heal(result.getHealthChange());
                log(player.getName() + " 恢复 " + result.getHealthChange() + " 点生命");
            }
        }
        
        // 灵石变化
        if (result.getSpiritStoneChange() != 0) {
            player.addSpiritStones(result.getSpiritStoneChange());
            log(player.getName() + " 灵石 " + (result.getSpiritStoneChange() > 0 ? "+" : "") + result.getSpiritStoneChange());
        }
        
        // 物品变化
        if (result.getItemChanges() != null) {
            for (Map.Entry<String, Integer> entry : result.getItemChanges().entrySet()) {
                if (entry.getValue() > 0) {
                    player.addItem(entry.getKey(), entry.getValue());
                    log("获得物品: " + entry.getKey() + " x" + entry.getValue());
                } else if (entry.getValue() < 0) {
                    player.consumeItem(entry.getKey(), -entry.getValue());
                    log("消耗物品: " + entry.getKey() + " x" + (-entry.getValue()));
                }
            }
        }
        
        // 解锁新事件
        if (result.getUnlockEventIds() != null) {
            for (String eventId : result.getUnlockEventIds()) {
                player.unlockEvent(eventId);
                log("解锁新事件: " + eventId);
            }
        }
        
        // 检查游戏结束
        if (result.isGameOver()) {
            if (result.isAscension()) {
                log("🎉 " + player.getName() + " 羽化飞升！");
                player.setAscensionTime(System.currentTimeMillis());
            } else {
                log("💀 " + player.getName() + " " + result.getGameOverReason());
                player.setDeathCause(result.getGameOverReason());
            }
        }
        
        // 玩家消息
        if (result.getMessage() != null) {
            log(result.getMessage());
        }
    }
    
    // ==================== 时间系统 ====================
    
    /**
     * 推进一天
     */
    public boolean nextDay(String playerId) {
        Optional<Player> playerOpt = getPlayer(playerId);
        if (playerOpt.isEmpty()) {
            return false;
        }
        
        Player player = playerOpt.get();
        
        // 玩家状态更新
        player.nextDay();
        
        // 每日恢复
        int dailyHeal = 10 + player.getRealm().getMaxHealth() / 10;
        player.heal(dailyHeal);
        
        log("第 " + player.getDay() + " 天 - " + player.getName() + " (" + player.getRealmName() + ")");
        
        // 检查死亡
        if (!player.isAlive()) {
            log("游戏结束: " + player.getDeathCause());
            savePlayer(playerId);
            return true;
        }
        
        // 检查事件
        List<GameEvent> triggered = checkAndTriggerEvents(player);
        if (!triggered.isEmpty()) {
            log("触发 " + triggered.size() + " 个新事件");
        }
        
        // 自动存档
        savePlayer(playerId);
        
        return true;
    }
    
    /**
     * 推进指定天数
     */
    public void advanceDays(String playerId, int days) {
        for (int i = 0; i < days; i++) {
            nextDay(playerId);
        }
    }
    
    // ==================== 游戏日志 ====================
    
    /**
     * 记录日志
     */
    public void log(String message) {
        String logEntry = "[" + System.currentTimeMillis() + "] " + message;
        gameLogs.add(logEntry);
        
        // 限制日志大小
        if (gameLogs.size() > 1000) {
            gameLogs = gameLogs.subList(gameLogs.size() - 500, gameLogs.size());
        }
    }
    
    /**
     * 获取玩家日志
     */
    public List<String> getPlayerLogs(String playerId) {
        List<String> playerLogs = new ArrayList<>();
        String prefix = "[" + playerId + "]";
        for (String log : gameLogs) {
            if (log.contains(playerId) || log.contains("第")) {
                playerLogs.add(log);
            }
        }
        return playerLogs;
    }
    
    /**
     * 获取最近日志
     */
    public List<String> getRecentLogs(int count) {
        int start = Math.max(0, gameLogs.size() - count);
        return new ArrayList<>(gameLogs.subList(start, gameLogs.size()));
    }
    
    /**
     * 清除日志
     */
    public void clearLogs() {
        gameLogs.clear();
    }
    
    // ==================== 游戏统计 ====================
    
    /**
     * 获取游戏统计
     */
    public Map<String, Object> getGameStats(String playerId) {
        Optional<Player> playerOpt = getPlayer(playerId);
        if (playerOpt.isEmpty()) {
            return Collections.emptyMap();
        }
        
        Player player = playerOpt.get();
        Map<String, Object> stats = new HashMap<>();
        
        stats.put("playerName", player.getName());
        stats.put("realm", player.getRealmName());
        stats.put("cultivationBase", player.getCultivationBase());
        stats.put("health", player.getHealth());
        stats.put("maxHealth", player.getMaxHealth());
        stats.put("day", player.getDay());
        stats.put("age", player.getAge());
        stats.put("alive", player.isAlive());
        stats.put("totalEvents", events.size());
        stats.put("completedEvents", player.getCompletedEvents().size());
        stats.put("unlockedEvents", player.getUnlockedEvents().size());
        
        return stats;
    }
    
    // ==================== Getter/Setter ====================
    
    public Map<String, Player> getPlayer存档() {
        return player存档;
    }
    
    public Map<String, GameEvent> getEvents() {
        return events;
    }
    
    public boolean isInitialized() {
        return initialized;
    }
}
