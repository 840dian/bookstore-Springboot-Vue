package com.imooc.mall.utils;

import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Random;

/**
 * 测试数据生成器
 */
public class DataGenerator {

    private static final Random random = new Random();
    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    // 书籍数据
    private static final String[][] BOOKS = {
            // 计算机类 (category_id = 1)
            {"Java核心技术", "Java经典教程，深入浅出讲解Java核心知识", "89.00", "1", "https://img3m7.ddimg.cn/13/35/23857547-1_u_3.jpg"},
            {"Python编程从入门到实践", "适合零基础学习Python的经典教材", "79.00", "1", "https://img3m7.ddimg.cn/48/8/25071307-1_u_3.jpg"},
            {"深入理解计算机系统", "计算机科学经典著作，程序员必读", "139.00", "1", "https://img3m7.ddimg.cn/96/25/26913180-1_u_3.jpg"},
            {"算法导论", "算法领域的权威教材", "128.00", "1", "https://img3m7.ddimg.cn/12/21/22927209-1_u_3.jpg"},
            {"代码整洁之道", "编写高质量代码的实用指南", "69.00", "1", "https://img3m7.ddimg.cn/70/14/20333701-1_u_3.jpg"},
            {"设计模式", "软件设计模式的经典之作", "59.00", "1", "https://img3m7.ddimg.cn/96/8/9317290-1_u_3.jpg"},
            {"重构：改善既有代码的设计", "代码重构的权威指南", "99.00", "1", "https://img3m7.ddimg.cn/31/34/25172703-1_u_3.jpg"},
            {"JavaScript高级程序设计", "前端开发必读经典", "109.00", "1", "https://img3m7.ddimg.cn/70/21/27924810-1_u_3.jpg"},
            {"Vue.js设计与实现", "深入理解Vue.js框架原理", "89.00", "1", "https://img3m7.ddimg.cn/96/25/29120430-1_u_3.jpg"},
            {"MySQL必知必会", "数据库入门经典教程", "49.00", "1", "https://img3m7.ddimg.cn/31/34/22857974-1_u_3.jpg"},

            // 文学类 (category_id = 2)
            {"活着", "余华代表作，讲述生命的韧性", "29.00", "2", "https://img3m7.ddimg.cn/96/8/23561688-1_u_3.jpg"},
            {"百年孤独", "魔幻现实主义文学代表作", "45.00", "2", "https://img3m7.ddimg.cn/70/14/25078482-1_u_3.jpg"},
            {"三体", "刘慈欣科幻巨著", "69.00", "2", "https://img3m7.ddimg.cn/31/34/23579654-1_u_3.jpg"},
            {"平凡的世界", "路遥经典长篇小说", "99.00", "2", "https://img3m7.ddimg.cn/96/25/23561699-1_u_3.jpg"},
            {"围城", "钱钟书代表作", "39.00", "2", "https://img3m7.ddimg.cn/70/21/1077791-1_u_3.jpg"},
            {"红楼梦", "中国古典四大名著之首", "59.00", "2", "https://img3m7.ddimg.cn/31/34/23579655-1_u_3.jpg"},
            {"人间失格", "太宰治经典作品", "35.00", "2", "https://img3m7.ddimg.cn/96/8/25218357-1_u_3.jpg"},
            {"小王子", "温暖治愈的童话故事", "29.00", "2", "https://img3m7.ddimg.cn/70/14/23561690-1_u_3.jpg"},
            {"追风筝的人", "关于救赎与成长的故事", "39.00", "2", "https://img3m7.ddimg.cn/31/34/23561691-1_u_3.jpg"},
            {"解忧杂货店", "东野圭吾温情之作", "45.00", "2", "https://img3m7.ddimg.cn/96/25/25218358-1_u_3.jpg"},

            // 经济管理类 (category_id = 3)
            {"经济学原理", "曼昆经济学经典教材", "119.00", "3", "https://img3m7.ddimg.cn/70/21/23579656-1_u_3.jpg"},
            {"富爸爸穷爸爸", "财商教育启蒙读物", "49.00", "3", "https://img3m7.ddimg.cn/31/34/23561692-1_u_3.jpg"},
            {"原则", "桥水基金创始人的人生智慧", "89.00", "3", "https://img3m7.ddimg.cn/96/8/25218359-1_u_3.jpg"},
            {"从0到1", "创业与创新的秘密", "59.00", "3", "https://img3m7.ddimg.cn/70/14/25218360-1_u_3.jpg"},
            {"思考，快与慢", "诺贝尔奖得主的思维方式", "79.00", "3", "https://img3m7.ddimg.cn/31/34/23579657-1_u_3.jpg"},
            {"影响力", "说服心理学经典", "69.00", "3", "https://img3m7.ddimg.cn/96/25/23561693-1_u_3.jpg"},
            {"定位", "营销战略经典", "55.00", "3", "https://img3m7.ddimg.cn/70/21/25218361-1_u_3.jpg"},
            {"金字塔原理", "思考、表达和解决问题的逻辑", "69.00", "3", "https://img3m7.ddimg.cn/31/34/23579658-1_u_3.jpg"},
            {"高效能人士的七个习惯", "个人管理经典", "59.00", "3", "https://img3m7.ddimg.cn/96/8/23561694-1_u_3.jpg"},
            {"人性的弱点", "卡耐基人际关系学", "39.00", "3", "https://img3m7.ddimg.cn/70/14/25218362-1_u_3.jpg"},

            // 生活类 (category_id = 4)
            {"断舍离", "整理生活的艺术", "39.00", "4", "https://img3m7.ddimg.cn/31/34/23579659-1_u_3.jpg"},
            {"我们仨", "杨绛温情回忆录", "29.00", "4", "https://img3m7.ddimg.cn/96/25/23561695-1_u_3.jpg"},
            {"瓦尔登湖", "回归自然的生活哲学", "35.00", "4", "https://img3m7.ddimg.cn/70/21/25218363-1_u_3.jpg"},
            {"人生海海", "麦家最新长篇小说", "49.00", "4", "https://img3m7.ddimg.cn/31/34/28515654-1_u_3.jpg"},
            {"蛤蟆先生去看心理医生", "心理咨询入门读物", "39.00", "4", "https://img3m7.ddimg.cn/96/8/28515655-1_u_3.jpg"},
            {"被讨厌的勇气", "阿德勒心理学", "45.00", "4", "https://img3m7.ddimg.cn/70/14/25218364-1_u_3.jpg"},
            {"非暴力沟通", "沟通技巧经典", "49.00", "4", "https://img3m7.ddimg.cn/31/34/23579660-1_u_3.jpg"},
            {"自控力", "斯坦福大学最受欢迎的心理学课程", "55.00", "4", "https://img3m7.ddimg.cn/96/25/23561696-1_u_3.jpg"},
            {"正念的奇迹", "一行禅师经典作品", "39.00", "4", "https://img3m7.ddimg.cn/70/21/25218365-1_u_3.jpg"},
            {"当下的力量", "心灵成长经典", "45.00", "4", "https://img3m7.ddimg.cn/31/34/23579661-1_u_3.jpg"},
    };

    private static final String[] USER_PREFIXES = {"读书", "爱书", "书虫", "阅读", "文艺", "知识", "学习", "智慧", "思考", "探索"};
    private static final String[] USER_SUFFIXES = {"达人", "爱好者", "青年", "少年", "先生", "女士", "小姐", "同学", "老师", "博士"};

    private static final String[] POSITIVE_REVIEWS = {
            "非常好的一本书，内容丰富，值得推荐！",
            "书的质量很好，印刷清晰，物流也很快。",
            "经典之作，读完收获很大，强烈推荐！",
            "内容深入浅出，适合入门学习，很实用。",
            "包装精美，正版书籍，非常满意！",
            "这本书写得很好，让我受益匪浅。",
            "物超所值，内容精彩，爱不释手。",
            "书籍质量上乘，内容充实，五星好评！",
            "读完这本书，感觉打开了新世界的大门。",
            "非常棒的书，已经推荐给朋友了。"
    };

    private static final String[] NEUTRAL_REVIEWS = {
            "书还可以，内容一般般。",
            "还行吧，没有想象中那么好。",
            "普通的一本书，看看还行。",
            "内容比较基础，适合初学者。",
            "书是正版的，内容中规中矩。"
    };

    private static final String[] NEGATIVE_REVIEWS = {
            "垃圾书，一点都不好看，浪费钱。",
            "内容太浅显了，没什么营养。",
            "书的质量不好，印刷模糊。",
            "不推荐购买，内容枯燥乏味。",
            "失望，和描述不符，后悔买了。",
            "太贵了，不值这个价格。",
            "内容空洞，没有实际价值。",
            "看不下去，太无聊了。"
    };

    public static void main(String[] args) {
        try {
            generateAllData();
            System.out.println("数据生成完成！");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static void generateAllData() throws IOException {
        FileWriter writer = new FileWriter("init_data_full.sql");

        writer.write("-- 图书售卖网站完整测试数据\n");
        writer.write("-- 生成时间: " + LocalDateTime.now().format(formatter) + "\n\n");
        writer.write("USE mini_mall;\n\n");
        writer.write("SET FOREIGN_KEY_CHECKS = 0;\n\n");

        // 生成用户数据
        generateUsers(writer, 200);

        // 生成书籍数据
        generateProducts(writer, 100);

        // 生成订单数据
        generateOrders(writer, 500);

        // 生成评论数据
        generateReviews(writer, 300);

        writer.write("SET FOREIGN_KEY_CHECKS = 1;\n");
        writer.close();
    }

    private static void generateUsers(FileWriter writer, int count) throws IOException {
        writer.write("-- ============================================\n");
        writer.write("-- 用户数据 (" + count + "条)\n");
        writer.write("-- ============================================\n");
        writer.write("INSERT INTO users (username, password, mobile, avatar, email, status, role, create_time, update_time) VALUES\n");

        for (int i = 1; i <= count; i++) {
            String username = USER_PREFIXES[random.nextInt(USER_PREFIXES.length)] +
                    USER_SUFFIXES[random.nextInt(USER_SUFFIXES.length)] +
                    String.format("%03d", i);
            String mobile = "1" + (3 + random.nextInt(7)) + String.format("%09d", random.nextInt(1000000000));
            String avatar = "https://api.dicebear.com/7.x/avataaars/svg?seed=" + i;
            String email = "user" + i + "@example.com";
            LocalDateTime createTime = LocalDateTime.now().minusDays(random.nextInt(365));

            writer.write(String.format("('%s', '123456', '%s', '%s', '%s', 1, 0, '%s', '%s')",
                    username, mobile, avatar, email,
                    createTime.format(formatter), createTime.format(formatter)));

            if (i < count) {
                writer.write(",\n");
            } else {
                writer.write(";\n\n");
            }
        }
    }

    private static void generateProducts(FileWriter writer, int count) throws IOException {
        writer.write("-- ============================================\n");
        writer.write("-- 书籍数据 (" + count + "条)\n");
        writer.write("-- ============================================\n");
        writer.write("INSERT INTO products (name, description, price, stock, category_id, category_name, image, status, sales, create_time, update_time) VALUES\n");

        String[] categoryNames = {"", "计算机", "文学", "经济管理", "生活"};

        for (int i = 1; i <= count; i++) {
            String[] book = BOOKS[(i - 1) % BOOKS.length];
            String name = book[0];
            if (i > BOOKS.length) {
                name += "（第" + (i / BOOKS.length + 1) + "版）";
            }
            String description = book[1];
            double price = Double.parseDouble(book[2]) + (random.nextDouble() * 20 - 10);
            int stock = 50 + random.nextInt(450);
            int categoryId = Integer.parseInt(book[3]);
            String categoryName = categoryNames[categoryId];
            String image = book[4];
            int sales = random.nextInt(1000);
            LocalDateTime createTime = LocalDateTime.now().minusDays(random.nextInt(180));

            writer.write(String.format("('%s', '%s', %.2f, %d, %d, '%s', '%s', 1, %d, '%s', '%s')",
                    name, description, price, stock, categoryId, categoryName, image, sales,
                    createTime.format(formatter), createTime.format(formatter)));

            if (i < count) {
                writer.write(",\n");
            } else {
                writer.write(";\n\n");
            }
        }
    }

    private static void generateOrders(FileWriter writer, int count) throws IOException {
        writer.write("-- ============================================\n");
        writer.write("-- 订单数据 (" + count + "条)\n");
        writer.write("-- ============================================\n");
        writer.write("INSERT INTO orders (order_no, user_id, user_name, total_amount, status, order_type, payment_method, items, create_time, update_time, pay_time) VALUES\n");

        for (int i = 1; i <= count; i++) {
            String orderNo = "ORD" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + String.format("%06d", i);
            int userId = 1 + random.nextInt(200);
            String userName = "用户" + userId;
            double totalAmount = 30 + random.nextDouble() * 470;
            int status = randomChoice(new int[]{0, 1, 2, 3, 4}, new int[]{5, 10, 15, 60, 10});
            int orderType = 0;
            int paymentMethod = random.nextInt(2);
            int productId = 1 + random.nextInt(100);
            int quantity = 1 + random.nextInt(3);
            String items = String.format("[{\"productId\":%d,\"quantity\":%d,\"price\":%.2f}]",
                    productId, quantity, totalAmount / quantity);
            LocalDateTime createTime = LocalDateTime.now().minusDays(random.nextInt(90));
            LocalDateTime payTime = status >= 1 ? createTime.plusMinutes(random.nextInt(60)) : null;

            String payTimeStr = payTime != null ? "'" + payTime.format(formatter) + "'" : "NULL";

            writer.write(String.format("('%s', %d, '%s', %.2f, %d, %d, %d, '%s', '%s', '%s', %s)",
                    orderNo, userId, userName, totalAmount, status, orderType, paymentMethod, items,
                    createTime.format(formatter), createTime.format(formatter), payTimeStr));

            if (i < count) {
                writer.write(",\n");
            } else {
                writer.write(";\n\n");
            }
        }
    }

    private static void generateReviews(FileWriter writer, int count) throws IOException {
        writer.write("-- ============================================\n");
        writer.write("-- 评论数据 (" + count + "条)\n");
        writer.write("-- ============================================\n");
        writer.write("INSERT INTO reviews (order_id, user_id, user_name, product_id, product_name, product_image, rating, content, sentiment, sentiment_score, status, create_time, update_time) VALUES\n");

        for (int i = 1; i <= count; i++) {
            int orderId = 1 + random.nextInt(500);
            int userId = 1 + random.nextInt(200);
            String userName = "用户" + userId;
            int productId = 1 + random.nextInt(100);
            String[] book = BOOKS[(productId - 1) % BOOKS.length];
            String productName = book[0];
            String productImage = book[4];

            int rating = randomChoice(new int[]{1, 2, 3, 4, 5}, new int[]{5, 10, 15, 30, 40});
            String content;
            String sentiment;
            double sentimentScore;

            if (rating >= 4) {
                content = POSITIVE_REVIEWS[random.nextInt(POSITIVE_REVIEWS.length)];
                sentiment = "positive";
                sentimentScore = 10 + random.nextDouble() * 40;
            } else if (rating == 3) {
                content = NEUTRAL_REVIEWS[random.nextInt(NEUTRAL_REVIEWS.length)];
                sentiment = "neutral";
                sentimentScore = -5 + random.nextDouble() * 10;
            } else {
                content = NEGATIVE_REVIEWS[random.nextInt(NEGATIVE_REVIEWS.length)];
                sentiment = "negative";
                sentimentScore = -50 + random.nextDouble() * 40;
            }

            LocalDateTime createTime = LocalDateTime.now().minusDays(random.nextInt(60));

            writer.write(String.format("(%d, %d, '%s', %d, '%s', '%s', %d, '%s', '%s', %.2f, 1, '%s', '%s')",
                    orderId, userId, userName, productId, productName, productImage, rating, content,
                    sentiment, sentimentScore, createTime.format(formatter), createTime.format(formatter)));

            if (i < count) {
                writer.write(",\n");
            } else {
                writer.write(";\n\n");
            }
        }
    }

    private static int randomChoice(int[] values, int[] weights) {
        int totalWeight = 0;
        for (int weight : weights) {
            totalWeight += weight;
        }

        int randomValue = random.nextInt(totalWeight);
        int currentWeight = 0;

        for (int i = 0; i < values.length; i++) {
            currentWeight += weights[i];
            if (randomValue < currentWeight) {
                return values[i];
            }
        }

        return values[values.length - 1];
    }
}

