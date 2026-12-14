package com.imooc.mall.utils;

import org.wltea.analyzer.core.IKSegmenter;
import org.wltea.analyzer.core.Lexeme;

import java.io.StringReader;
import java.util.*;

/**
 * 基于词典和IKAnalyzer的中文情感分析工具
 */
public class SentimentAnalyzer {
    
    // 积极词汇词典（书籍评价相关）
    private static final Set<String> POSITIVE_WORDS = new HashSet<>(Arrays.asList(
        // 基础好评词
        "好", "很好", "非常好", "挺好", "不错", "优秀", "棒", "赞", "喜欢", "满意", "完美",
        
        // 内容质量相关
        "精彩", "经典", "杰作", "佳作", "名著", "精品", "优质", "深刻", "深入", "透彻",
        "全面", "详细", "丰富", "充实", "实用", "有用", "有价值", "有意义", "有深度",
        
        // 阅读体验相关
        "好看", "好读", "易懂", "易读", "流畅", "通俗", "生动", "有趣", "引人入胜", "扣人心弦",
        "爱不释手", "百看不厌", "一气呵成", "欲罢不能", "手不释卷", "看完", "读完", "读了",
        
        // 启发收获相关
        "启发", "启迪", "受益", "收获", "学到", "学习", "进步", "成长", "提升", "开阔",
        "感悟", "感动", "共鸣", "触动", "震撼", "醍醐灌顶", "茅塞顿开",
        
        // 推荐相关
        "推荐", "值得", "必读", "必看", "必买", "强烈推荐", "五星", "五星好评", "超赞",
        "给力", "靠谱", "良心", "物超所值", "超值", "划算", "实惠",
        
        // 印刷装帧相关
        "正版", "正品", "新", "清晰", "精美", "精致", "漂亮", "装帧精美", "印刷清晰",
        "纸质好", "包装好", "品相好",
        
        // 物流服务相关
        "快", "及时", "准时", "快速", "包装好", "完整", "满意", "贴心", "周到"
    ));
    
    // 消极词汇词典（书籍评价相关）
    private static final Set<String> NEGATIVE_WORDS = new HashSet<>(Arrays.asList(
        // 基础差评词
        "差", "很差", "不好", "糟糕", "烂", "垃圾", "失望", "后悔", "不满意", "不喜欢",
        
        // 内容质量相关
        "无聊", "枯燥", "乏味", "无趣", "平淡", "平庸", "肤浅", "空洞", "空泛", "啰嗦",
        "拖沓", "冗长", "重复", "凑字数", "水", "注水", "没内容", "没营养", "没价值",
        "没意义", "没深度", "浅薄", "粗制滥造", "敷衍", "糊弄",
        
        // 阅读体验相关
        "难看", "不好看", "难读", "难懂", "看不懂", "看不下去", "读不下去", "晦涩", "生硬",
        "混乱", "逻辑混乱", "不知所云", "莫名其妙", "浪费时间", "浪费生命",
        
        // 失望相关
        "失望", "大失所望", "不值得", "不推荐", "不建议", "别买", "慎买", "后悔", "上当",
        "受骗", "被骗", "坑", "坑人", "欺骗", "虚假宣传", "夸大", "名不副实", "徒有虚名",
        
        // 价格相关
        "贵", "太贵", "不值", "不划算", "不实惠", "浪费钱", "白花钱", "冤枉钱", "亏", "浪费", "费钱",
        
        // 盗版质量相关
        "盗版", "假", "假货", "假书", "盗印", "翻印", "次品", "残次", "破损", "缺页",
        "漏页", "错字", "错误", "印刷差", "印刷模糊", "纸质差", "纸张差", "掉页", "散页",
        "旧", "旧书", "二手", "脏", "破", "烂", "发黄", "有味", "臭",
        
        // 综合差评
        "垃圾书", "烂书", "差评", "一星", "最差", "最烂", "退货", "退款", "投诉",
        "不靠谱", "不专业", "不负责", "讨厌", "恶心", "反感", "厌烦", "糟透了"
    ));
    
    // 程度副词及其权重
    private static final Map<String, Double> DEGREE_WORDS = new HashMap<String, Double>() {{
        put("非常", 2.0);
        put("特别", 2.0);
        put("十分", 2.0);
        put("极其", 2.0);
        put("超级", 2.0);
        put("超", 1.8);
        put("很", 1.5);
        put("挺", 1.3);
        put("比较", 1.2);
        put("较", 1.2);
        put("太", 1.8);
        put("真", 1.5);
        put("实在", 1.5);
        put("稍微", 0.8);
        put("稍", 0.8);
        put("略", 0.8);
        put("有点", 0.9);
        put("一点", 0.9);
        put("些许", 0.7);
    }};
    
    // 否定词
    private static final Set<String> NEGATION_WORDS = new HashSet<>(Arrays.asList(
        "不", "没", "无", "非", "未", "否", "别", "莫", "勿", "毋", "都不", "也不", "并不", "从不"
    ));
    
    /**
     * 使用IKAnalyzer进行中文分词
     * @param text 待分词文本
     * @return 分词结果列表
     */
    private static List<String> segment(String text) {
        List<String> words = new ArrayList<>();
        if (text == null || text.trim().isEmpty()) {
            return words;
        }
        
        try {
            // 使用IKAnalyzer进行分词，使用智能分词模式
            StringReader reader = new StringReader(text);
            IKSegmenter segmenter = new IKSegmenter(reader, true);
            
            Lexeme lexeme;
            while ((lexeme = segmenter.next()) != null) {
                String word = lexeme.getLexemeText();
                words.add(word);
            }
        } catch (Exception e) {
            // 如果分词失败，使用简单的字符分割
            System.err.println("IKAnalyzer分词失败: " + e.getMessage());
            for (char c : text.toCharArray()) {
                words.add(String.valueOf(c));
            }
        }
        
        return words;
    }
    
    /**
     * 情感分析结果类
     */
    public static class SentimentResult {
        private String sentiment; // positive, neutral, negative
        private double score; // 情感得分
        
        public SentimentResult(String sentiment, double score) {
            this.sentiment = sentiment;
            this.score = score;
        }
        
        public String getSentiment() {
            return sentiment;
        }
        
        public double getScore() {
            return score;
        }
    }
    
    /**
     * 分析文本情感
     * @param text 待分析文本
     * @return 情感分析结果
     */
    public static SentimentResult analyze(String text) {
        if (text == null || text.trim().isEmpty()) {
            return new SentimentResult("neutral", 0.0);
        }
        
        // 使用IKAnalyzer进行中文分词
        List<String> words = segment(text);
        
        // 打印分词结果（用于调试）
        System.out.println("分词结果: " + words);
        
        double score = 0.0;
        
        // 遍历分词结果，计算情感得分
        for (int i = 0; i < words.size(); i++) {
            String word = words.get(i);
            
            // 检查是否为情感词（包括组合词如"挺好"、"很好"等）
            if (POSITIVE_WORDS.contains(word) || NEGATIVE_WORDS.contains(word)) {
                double wordScore = POSITIVE_WORDS.contains(word) ? 1.0 : -1.0;
                double degreeWeight = 1.0;
                int negationCount = 0;
                boolean hasNegation = false;
                
                // 如果情感词本身已经包含程度（如"挺好"、"很好"），给予更高权重
                if (word.length() > 1 && (word.contains("很") || word.contains("挺") || word.contains("非常") || word.contains("特别"))) {
                    degreeWeight = 1.5;
                } else {
                    // 否则向前查找最多3个词，寻找程度副词和否定词
                    for (int j = i - 1; j >= Math.max(0, i - 3); j--) {
                        String prevWord = words.get(j);
                        
                        // 检查否定词（优先处理）
                        if (NEGATION_WORDS.contains(prevWord)) {
                            negationCount++;
                            hasNegation = true;
                        }
                        
                        // 检查程度副词
                        if (DEGREE_WORDS.containsKey(prevWord)) {
                            // 如果有否定词，程度副词的作用不同
                            // "一点都不"、"一点也不" 这种结构应该强化否定
                            if (hasNegation && (prevWord.equals("一点") || prevWord.equals("有点"))) {
                                degreeWeight = 1.5; // 强化否定
                            } else if (!hasNegation) {
                                // 没有否定词时，正常应用程度副词
                                degreeWeight = DEGREE_WORDS.get(prevWord);
                            }
                        }
                        
                        // 特殊处理：检查是否包含"都"、"也"等强化词
                        if (prevWord.equals("都") || prevWord.equals("也") || prevWord.equals("真")) {
                            if (hasNegation) {
                                degreeWeight = Math.max(degreeWeight, 1.5); // 强化否定
                            }
                        }
                    }
                }
                
                // 应用程度权重
                wordScore *= degreeWeight;
                
                // 应用否定词（奇数次否定反转情感，偶数次不变）
                if (negationCount % 2 == 1) {
                    wordScore = -wordScore;
                }
                
                score += wordScore;
                System.out.println("情感词: " + word + ", 基础分: " + (POSITIVE_WORDS.contains(word) ? 1.0 : -1.0) + 
                                 ", 程度权重: " + degreeWeight + ", 否定次数: " + negationCount + 
                                 ", 最终得分: " + wordScore + ", 累计: " + score);
            }
        }
        
        // 归一化得分到 -100 到 100 之间
        double normalizedScore = Math.max(-100, Math.min(100, score * 10));
        
        // 判断情感倾向
        String sentiment;
        if (normalizedScore > 5) {
            sentiment = "positive";
        } else if (normalizedScore < -5) {
            sentiment = "negative";
        } else {
            sentiment = "neutral";
        }
        
        // 保留两位小数
        normalizedScore = Math.round(normalizedScore * 100.0) / 100.0;
        
        System.out.println("最终得分: " + normalizedScore + ", 情感: " + sentiment);
        
        return new SentimentResult(sentiment, normalizedScore);
    }
    
    /**
     * 获取情感倾向的中文描述
     * @param sentiment 情感倾向
     * @return 中文描述
     */
    public static String getSentimentText(String sentiment) {
        if (sentiment == null) {
            return "未知";
        }
        switch (sentiment) {
            case "positive":
                return "积极";
            case "negative":
                return "消极";
            case "neutral":
                return "中性";
            default:
                return "未知";
        }
    }
}
