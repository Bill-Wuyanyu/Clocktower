package com.cultivation.llm;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.cultivation.entity.Player;
import com.cultivation.event.GameEvent;
import com.cultivation.event.GameEvent.Choice;
import com.cultivation.event.GameEvent.ChoiceResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * LLM事件生成服务
 * 使用大模型动态生成游戏事件
 */
@Service
public class LlmEventGenerator {
    
    /** REST模板 */
    private RestTemplate restTemplate;
    
    /** API密钥配置（从环境变量读取） */
    private String apiEndpoint;
    
    /** 模型名称 */
    private String modelName;
    
    /** 事件缓存（防止重复生成） */
    private Map<String, List<GameEvent>> eventCache;
    
    /** 最后生成时间记录 */
    private Map<String, Long> lastGenerateTime;
    
    /** 生成冷却时间（毫秒） */
    private static final long COOLDOWN_MS = 60 * 1000; // 1分钟冷却
    
    // ==================== 事件类型配置 ====================
    
    /**
     * 事件类型及其提示词
     */
    public enum EventType {
        /** 奇遇 - 随机获得机缘 */
        ADVENTURE("奇遇", 
            "你是一个修仙世界的事件策划。生成一个奇遇事件，玩家在探索中遇到的神秘经历。\n" +
            "事件应该包含：神秘发现、选择机会、可能的收获或风险。\n" +
            "返回JSON格式：{\"eventId\":\"adv_xxx\",\"title\":\"事件标题\",\"description\":\"详细描述\",\"choices\":[{\"text\":\"选项1\",\"result\":\"结果1\"},{\"text\":\"选项2\",\"result\":\"结果2\"}],\"rarity\":\"common|rare|epic|legendary\"}"),
        
        /** 突破 - 境界突破相关 */
        BREAKTHROUGH("突破",
            "你是一个修仙世界的事件策划。生成一个境界突破事件。\n" +
            "描述突破过程中的心境、困难和选择。\n" +
            "返回JSON格式：{\"eventId\":\"break_xxx\",\"title\":\"事件标题\",\"description\":\"详细描述\",\"choices\":[{\"text\":\"选项1\",\"result\":\"结果1\"}],\"requiredRealm\":\"当前境界\"}"),
        
        /** 遭遇 - 战斗或危险 */
        ENCOUNTER("遭遇",
            "你是一个修仙世界的事件策划。生成一个遭遇事件，玩家遇到敌人或危险。\n" +
            "事件应该包含：敌人信息、战斗选择、奖励或惩罚。\n" +
            "返回JSON格式：{\"eventId\":\"enc_xxx\",\"title\":\"事件标题\",\"description\":\"详细描述\",\"enemyLevel\":5,\"choices\":[{\"text\":\"战斗\",\"result\":\"战斗结果\"},{\"text\":\"逃跑\",\"result\":\"逃跑结果\"}]}"),
        
        /** 宗门 - 门派相关 */
        SECT("宗门",
            "你是一个修仙世界的事件策划。生成一个宗门事件，玩家与门派的互动。\n" +
            "可能包括：拜师、入门、任务、叛派等。\n" +
            "返回JSON格式：{\"eventId\":\"sect_xxx\",\"title\":\"事件标题\",\"description\":\"详细描述\",\"sectName\":\"门派名称\",\"choices\":[{\"text\":\"加入\",\"result\":\"加入结果\"},{\"text\":\"拒绝\",\"result\":\"拒绝结果\"}]}"),
        
        /** 隐士 - 高人指点 */
        HERMIT("隐士",
            "你是一个修仙世界的事件策划。生成一个隐士事件，玩家遇到世外高人。\n" +
            "事件应该包含：高人身份、指点内容、可能的传承或试炼。\n" +
            "返回JSON格式：{\"eventId\":\"hermit_xxx\",\"title\":\"事件标题\",\"description\":\"详细描述\",\"masterName\":\"高人姓名\",\"wisdom\":\"指点内容\",\"choices\":[{\"text\":\"接受指点\",\"result\":\"结果\"}]}"),
        
        /** 日常 - 日常生活事件 */
        DAILY("日常",
            "你是一个修仙世界的事件策划。生成一个日常事件。\n" +
            "可以是：修炼心得、友谊发展、意外发现等。\n" +
            "返回JSON格式：{\"eventId\":\"daily_xxx\",\"title\":\"事件标题\",\"description\":\"详细描述\",\"choices\":[]}"),
        
        /** 任务 - 特定任务 */
        QUEST("任务",
            "你是一个修仙世界的事件策划。生成一个任务事件。\n" +
            "描述任务目标、奖励和惩罚。\n" +
            "返回JSON格式：{\"eventId\":\"quest_xxx\",\"title\":\"任务标题\",\"description\":\"详细描述\",\"questGiver\":\"发布者\",\"objectives\":[\"目标1\"],\"rewards\":[\"奖励1\"],\"choices\":[{\"text\":\"接受\",\"result\":\"接受结果\"},{\"text\":\"拒绝\",\"result\":\"拒绝结果\"}]}"),
        
        /** 传承 - 获得传承 */
        LEGACY("传承",
            "你是一个修仙世界的事件策划。生成一个传承事件，玩家获得前辈遗留的传承。\n" +
            "事件应该包含：传承来源、内容、获得条件和风险。\n" +
            "返回JSON格式：{\"eventId\":\"legacy_xxx\",\"title\":\"传承名称\",\"description\":\"详细描述\",\"legacyType\":\"功法|法宝|记忆\",\"difficulty\":\"easy|medium|hard\",\"choices\":[{\"text\":\"接受传承\",\"result\":\"结果\"}]}");
        
        private final String displayName;
        private final String systemPrompt;
        
        EventType(String displayName, String systemPrompt) {
            this.displayName = displayName;
            this.systemPrompt = systemPrompt;
        }
        
        public String getDisplayName() {
            return displayName;
        }
        
        public String getSystemPrompt() {
            return systemPrompt;
        }
    }
    
    // ==================== 构造方法 ====================
    
    public LlmEventGenerator() {
        this.restTemplate = new RestTemplate();
        this.eventCache = new ConcurrentHashMap<>();
        this.lastGenerateTime = new ConcurrentHashMap<>();
        
        // 从环境变量读取配置（如果没有则使用默认值）
        this.apiEndpoint = System.getenv().getOrDefault("OPENCLAW_API_ENDPOINT", 
            "http://localhost:8080/api/chat");
        this.modelName = System.getenv().getOrDefault("OPENCLAW_MODEL", 
            "minimax/MiniMax-M2.1");
    }
    
    /**
     * 手动配置API端点
     */
    public void configure(String endpoint, String model) {
        this.apiEndpoint = endpoint;
        this.modelName = model;
    }
    
    // ==================== 事件生成方法 ====================
    
    /**
     * 生成随机事件
     * @param player 玩家信息
     * @param eventType 事件类型
     * @return 生成的事件
     */
    public GameEvent generateEvent(Player player, EventType eventType) {
        String cacheKey = eventType.name() + "_" + player.getRealm().name();
        
        // 检查冷却
        if (!canGenerate(cacheKey)) {
            return null;
        }
        
        // 检查缓存
        List<GameEvent> cached = eventCache.get(cacheKey);
        if (cached != null && !cached.isEmpty()) {
            // 随机返回一个缓存的事件
            return cached.remove(0);
        }
        
        // 调用LLM生成事件
        try {
            GameEvent event = callLlmForEvent(player, eventType);
            if (event != null) {
                lastGenerateTime.put(cacheKey, System.currentTimeMillis());
                return event;
            }
        } catch (Exception e) {
            System.err.println("LLM事件生成失败: " + e.getMessage());
        }
        
        return null;
    }
    
    /**
     * 批量生成事件（预生成）
     */
    public List<GameEvent> batchGenerateEvents(Player player, EventType eventType, int count) {
        List<GameEvent> events = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            GameEvent event = generateEvent(player, eventType);
            if (event != null) {
                events.add(event);
            }
        }
        return events;
    }
    
    /**
     * 根据玩家状态智能选择事件类型
     */
    public EventType selectEventTypeByPlayerState(Player player) {
        List<EventType> candidates = new ArrayList<>();
        
        // 根据境界推荐事件
        if (player.getRealm() == Player.Realm.MORTAL) {
            candidates.add(EventType.DAILY);
            candidates.add(EventType.QUEST);
        } else if (player.getRealm() == Player.Realm.QI_REFINING) {
            candidates.add(EventType.BREAKTHROUGH);
            candidates.add(EventType.ADVENTURE);
        } else {
            candidates.add(EventType.ADVENTURE);
            candidates.add(EventType.ENCOUNTER);
            candidates.add(EventType.SECT);
            candidates.add(EventType.HERMIT);
            candidates.add(EventType.LEGACY);
        }
        
        // 随机选择一个
        return candidates.get((int) (Math.random() * candidates.size()));
    }
    
    // ==================== LLM调用 ====================
    
    /**
     * 调用LLM生成事件
     */
    private GameEvent callLlmForEvent(Player player, EventType eventType) {
        // 构建提示词
        String prompt = buildPrompt(player, eventType);
        
        // 调用API
        String response = callLlmApi(prompt);
        
        // 解析响应
        if (response == null || response.isEmpty()) {
            return null;
        }
        
        return parseEventResponse(response, eventType);
    }
    
    /**
     * 构建提示词
     */
    private String buildPrompt(Player player, EventType eventType) {
        StringBuilder sb = new StringBuilder();
        sb.append(eventType.getSystemPrompt());
        sb.append("\n\n=== 玩家当前状态 ===\n");
        sb.append("境界: ").append(player.getRealm().getDisplayName()).append("\n");
        sb.append("修为: ").append(player.getCultivationBase()).append("\n");
        sb.append("年龄: ").append(player.getAge()).append("岁\n");
        sb.append("生命: ").append(player.getHealth()).append("/").append(player.getMaxHealth()).append("\n");
        sb.append("所在场景: ").append(player.getCurrentScene()).append("\n");
        sb.append("背包物品: ").append(player.getInventory().keySet()).append("\n\n");
        
        sb.append("请生成一个符合当前状态的事件。\n");
        sb.append("确保事件的难度和奖励与玩家境界相匹配。\n");
        sb.append("只返回JSON，不要有其他内容。\n");
        sb.append("JSON必须是可以解析的格式。");
        
        return sb.toString();
    }
    
    /**
     * 调用LLM API
     * 注意：这里使用OpenClaw的模型接口
     */
    private String callLlmApi(String prompt) {
        try {
            // 构建请求体
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", modelName);
            requestBody.put("messages", Arrays.asList(
                Map.of("role", "user", "content", prompt)
            ));
            requestBody.put("max_tokens", 2000);
            requestBody.put("temperature", 0.8);
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);
            
            ResponseEntity<String> response = restTemplate.postForEntity(
                apiEndpoint,
                entity,
                String.class
            );
            
            if (response.getStatusCode() == HttpStatus.OK) {
                return response.getBody();
            }
        } catch (Exception e) {
            System.err.println("LLM API调用失败: " + e.getMessage());
        }
        
        return null;
    }
    
    /**
     * 解析LLM响应为GameEvent
     */
    private GameEvent parseEventResponse(String response, EventType eventType) {
        try {
            // 清理响应（提取JSON部分）
            String jsonStr = extractJson(response);
            
            // 解析JSON
            JSONObject json = JSON.parseObject(jsonStr);
            
            // 创建事件
            GameEvent event = new GameEvent() {
                @Override
                public boolean checkConditions(Player player) {
                    return true; // LLM生成的事件无条件触发
                }
                
                @Override
                public ChoiceResult executeChoice(Player player, int choiceIndex) {
                    // 由GameService处理
                    return ChoiceResult.simple("事件已完成");
                }
                
                @Override
                public List<Choice> getAvailableChoices(Player player) {
                    return Collections.emptyList();
                }
            };
            
            event.setEventId(json.getString("eventId"));
            event.setTitle(json.getString("title"));
            event.setDescription(json.getString("description"));
            event.setScene(player.getCurrentScene());
            
            // 解析选择
            JSONArray choicesArray = json.getJSONArray("choices");
            if (choicesArray != null) {
                List<Choice> choices = new ArrayList<>();
                for (int i = 0; i < choicesArray.size(); i++) {
                    JSONObject choiceJson = choicesArray.getJSONObject(i);
                    Choice choice = new Choice();
                    choice.setIndex(i);
                    choice.setText(choiceJson.getString("text"));
                    choices.add(choice);
                }
                event.setChoices(choices);
            }
            
            return event;
            
        } catch (Exception e) {
            System.err.println("解析LLM响应失败: " + e.getMessage());
            System.err.println("原始响应: " + response);
            return null;
        }
    }
    
    /**
     * 从响应中提取JSON
     */
    private String extractJson(String response) {
        // 尝试提取 ```json ``` 包裹的代码块
        Pattern pattern = Pattern.compile("```(?:json)?\\s*([\\s\\S]*?)\\s*```");
        Matcher matcher = pattern.matcher(response);
        if (matcher.find()) {
            return matcher.group(1).trim();
        }
        
        // 如果没有代码块，返回整个响应
        return response;
    }
    
    // ==================== 冷却管理 ====================
    
    /**
     * 检查是否可以生成
     */
    private boolean canGenerate(String key) {
        Long lastTime = lastGenerateTime.get(key);
        if (lastTime == null) {
            return true;
        }
        return System.currentTimeMillis() - lastTime > COOLDOWN_MS;
    }
    
    /**
     * 清除冷却
     */
    public void clearCooldown(String key) {
        lastGenerateTime.remove(key);
    }
    
    /**
     * 清除所有冷却
     */
    public void clearAllCooldowns() {
        lastGenerateTime.clear();
    }
    
    // ==================== 缓存管理 ====================
    
    /**
     * 添加事件到缓存
     */
    public void cacheEvents(String key, List<GameEvent> events) {
        eventCache.put(key, new ArrayList<>(events));
    }
    
    /**
     * 清除缓存
     */
    public void clearCache(String key) {
        eventCache.remove(key);
    }
    
    /**
     * 清除所有缓存
     */
    public void clearAllCache() {
        eventCache.clear();
    }
}
