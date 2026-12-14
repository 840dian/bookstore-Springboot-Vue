# 智慧书城 · WEB 书籍商城

基于 Spring Boot + Vue 3 实现的在线图书交易平台，内置**混合推荐引擎**与**中文情感分析**，覆盖浏览、下单、评论、推荐、管理的完整交易闭环。

## 技术栈

| 分类 | 技术 |
|------|------|
| 后端 | Spring Boot 2.6.4 / Spring Data JPA / MySQL 8 / Redis 6 |
| 算法 | IKAnalyzer 中文分词 / 自研情感分析 / User-Based CF 协同过滤 |
| 前端 | Vue 3 / Vue Router 4 / Pinia / Element Plus / ECharts 5 / Vite |
| 工具 | Lombok / Maven / Axios |

## 核心功能

- **用户端**：书籍浏览、分类筛选、关键词搜索、多维度排序、分页、收藏、下单、评论、个人中心
- **管理后台**：Dashboard 数据可视化、用户管理、书籍管理、订单管理、评论管理、操作日志
- **推荐系统**：个性化推荐、协同过滤推荐、热销榜兜底
- **情感分析**：评论自动情感极性判断，结果写入数据库并参与推荐加权

## 技术亮点

### 1. 自研混合推荐引擎
- **规则推荐（权重 70%）**：构建用户画像，从购买记录、评论评分、情感得分、时间衰减四维度计算分类偏好，仅推荐评分 ≥ 4.0 且积极评论 ≥ 60% 的书籍
- **User-Based CF 协同过滤（权重 30%）**：构建用户-书籍评分矩阵，用余弦相似度计算用户相似性，召回相似用户购买过的书籍
- **动态权重**：新用户侧重规则推荐（0.8 : 0.2），活跃用户提升协同过滤权重（0.6 : 0.4）；冷启动时返回热销榜兜底

### 2. 中文情感分析引擎
- 基于 IKAnalyzer 智能分词，构建**书籍领域专用情感词典**（积极/消极词各 100+）
- 实现**程度副词 + 否定词**组合处理：程度副词权重映射（非常=2.0 / 很=1.5 / 稍微=0.8），否定词奇次翻转情感，特殊句式（"一点都不"）强化否定
- 得分归一化到 [-100, 100] 区间，自动判别 positive / neutral / negative

### 3. Redis 多场景应用
| 场景 | 数据结构 | 说明 |
|------|---------|------|
| Token 会话 | String + TTL | 用户 2h / 管理员 8h 过期，支持主动注销 |
| 书籍收藏 | Set | `SISMEMBER` O(1) 判断收藏状态 |
- 自定义 RedisTemplate，使用 StringRedisSerializer + GenericJackson2JsonRedisSerializer 解决序列化问题

### 4. 订单事务与库存联动
- `@Transactional` 保证「扣库存 + 创建订单」原子性
- 订单取消 → 自动恢复库存 + 回滚销量；库存归零自动切换「待补货」状态，补货后自动恢复「上架」

## 项目结构

```
毕设-WEB书籍商城/
├── mini-mall-monolith/   # Spring Boot 后端
│   └── src/main/java/com/imooc/mall/
│       ├── controller/   # REST API 控制层
│       ├── service/      # 业务逻辑层（含 RecommendationEngine）
│       ├── repository/   # JPA 数据访问层
│       ├── model/        # 实体类（Product / Order / Review 等）
│       ├── config/       # RedisConfig 等配置类
│       └── utils/        # SentimentAnalyzer 情感分析工具
└── mini-mall-web/        # Vue 3 前端
    └── src/
        ├── views/user/   # 用户端页面
        ├── views/admin/  # 管理后台页面
        ├── api/          # Axios 请求封装
        └── store/        # Pinia 状态管理
```

## 数据库（8 张表）

`user` · `admin` · `product` · `category` · `order` · `order_item` · `review` · `operation_log`

## 启动说明

**后端**
```bash
cd mini-mall-monolith
mvn spring-boot:run
# 前置：MySQL 创建 mini_mall 库，Redis 启动（默认 6379）
```

**前端**
```bash
cd mini-mall-web
npm install
npm run dev   # http://localhost:5173
```