# Movie Recommendation System based on Hadoop

基于Hadoop生态系统的电影推荐系统，采用物品协同过滤算法实现个性化推荐。

## 技术栈

| 组件 | 版本 | 用途 |
|------|------|------|
| Hadoop | 3.3.6 | 分布式存储与计算 |
| MapReduce | 3.3.6 | 数据处理与推荐计算 |
| HDFS | 3.3.6 | 分布式文件存储 |
| Flume | 1.11.0 | 日志数据采集 |
| Hive | 3.1.3 | 数据仓库与查询 |
| Spring Boot | 2.7.18 | REST API服务 |
| Vue | 3 | 前端展示 |
| JDK | 11 | Java运行环境 |

## 系统架构

```
┌─────────────────────────────────────────────────────────────────┐
│                         结果展示层                                 │
│  ┌──────────────┐      ┌──────────────┐      ┌──────────────┐ │
│  │  Vue 3 前端  │ ───► │ Spring Boot  │ ───► │    Hive      │ │
│  │  (index.html)│      │  REST API    │      │ 数据查询      │ │
│  └──────────────┘      └──────────────┘      └──────────────┘ │
└─────────────────────────────────────────────────────────────────┘
                                 ▲
                                 │
┌─────────────────────────────────────────────────────────────────┐
│                         推荐核心层                                 │
│  ┌──────────────┐      ┌──────────────┐      ┌──────────────┐ │
│  │  推荐分数计算  │ ◄─── │  同现矩阵计算  │ ◄─── │  数据清洗    │ │
│  │  MapReduce   │      │  MapReduce   │      │  MapReduce   │ │
│  └──────────────┘      └──────────────┘      └──────────────┘ │
│       (Top10输出)           (物品相似度)         (Parquet输出)  │
└─────────────────────────────────────────────────────────────────┘
                                 ▲
                                 │
┌─────────────────────────────────────────────────────────────────┐
│                         数据采集层                                 │
│  ┌──────────────┐      ┌──────────────┐      ┌──────────────┐ │
│  │  本地日志文件  │ ───► │    Flume     │ ───► │    HDFS      │ │
│  │ (CSV格式)    │      │ 数据采集      │      │ SequenceFile │ │
│  └──────────────┘      └──────────────┘      └──────────────┘ │
└─────────────────────────────────────────────────────────────────┘
```

## 项目结构

```
Movie-recommendation-system-based-on-Hadoop/
├── data/                          # 示例数据
│   └── sample_ratings.csv         # 示例评分数据
├── flume/                         # Flume配置
│   └── flume-conf.properties      # Flume Agent配置
├── frontend/                      # 前端页面
│   └── index.html                 # Vue 3单页应用
├── hive/                          # Hive脚本
│   └── create_tables.hql          # 建表语句
├── mapreduce/                     # MapReduce模块
│   ├── pom.xml                    # Maven配置
│   └── src/
│       └── main/
│           └── java/
│               └── com/
│                   └── movierecommender/
│                       ├── preprocessing/     # 数据预处理
│                       │   ├── DataPreprocessingDriver.java
│                       │   ├── DataPreprocessingMapper.java
│                       │   └── DataPreprocessingReducer.java
│                       ├── recommendation/    # 推荐算法
│                       │   ├── RecommendationScoreDriver.java
│                       │   ├── CooccurrenceMatrixDriver.java
│                       │   ├── CooccurrenceMatrixMapper.java
│                       │   ├── CooccurrenceMatrixReducer.java
│                       │   ├── CooccurrenceMatrixSumReducer.java
│                       │   ├── JoinAndScoreDriver.java
│                       │   ├── RatingsJoinMapper.java
│                       │   ├── CooccurrenceJoinMapper.java
│                       │   ├── JoinAndScoreReducer.java
│                       │   ├── Top10RecommendationDriver.java
│                       │   ├── Top10RecommendationMapper.java
│                       │   └── Top10RecommendationReducer.java
│                       └── writable/            # 自定义Writable类型
│                           ├── RatingWritable.java
│                           ├── MoviePairWritable.java
│                           └── RecommendationWritable.java
├── scripts/                       # 运行脚本
│   ├── run_flume.sh              # 启动Flume (Linux/Mac)
│   ├── run_mapreduce.sh          # 运行MapReduce流水线 (Linux/Mac)
│   └── run_springboot.bat        # 启动Spring Boot (Windows)
├── springboot/                    # Spring Boot模块
│   ├── pom.xml                    # Maven配置
│   └── src/
│       └── main/
│           ├── java/
│           │   └── com/
│           │       └── movierecommender/
│           │           ├── MovieRecommendationApplication.java
│           │           ├── config/
│           │           │   ├── HiveConfig.java
│           │           │   └── CorsConfig.java
│           │           ├── controller/
│           │           │   └── RecommendationController.java
│           │           ├── model/
│           │           │   ├── ApiResponse.java
│           │           │   ├── Movie.java
│           │           │   └── Recommendation.java
│           │           └── service/
│           │               └── RecommendationService.java
│           └── resources/
│               └── application.properties
├── pom.xml                        # 父项目Maven配置
└── README.md                      # 项目说明文档
```

## HDFS路径规划

| 路径 | 数据类型 | 格式 | 说明 |
|------|----------|------|------|
| `/user/hadoop/movie_ratings/raw` | 原始评分数据 | SequenceFile | Flume采集的原始数据 |
| `/user/hadoop/movie_ratings/cleaned` | 清洗后评分数据 | Parquet | 预处理后的数据 |
| `/user/hadoop/movie_ratings/cooccurrence` | 同现矩阵 | Text | 电影共现次数 |
| `/user/hadoop/movie_ratings/recommendations` | 推荐结果 | Text | 每个用户Top10推荐 |

## 运行步骤

### 前置条件

确保以下服务已启动：
- Hadoop HDFS (NameNode, DataNode)
- Hadoop YARN (ResourceManager, NodeManager)
- Hive Metastore
- HiveServer2

### 步骤1：编译项目

```bash
# 在项目根目录执行
mvn clean package -DskipTests
```

### 步骤2：准备数据目录

```bash
# 在HDFS上创建目录
hdfs dfs -mkdir -p /user/hadoop/movie_ratings/raw
hdfs dfs -mkdir -p /user/hadoop/movie_ratings/cleaned
hdfs dfs -mkdir -p /user/hadoop/movie_ratings/cooccurrence
hdfs dfs -mkdir -p /user/hadoop/movie_ratings/recommendations

# 创建Flume采集目录
mkdir -p /data/flume/spooldir
```

### 步骤3：启动Flume采集数据

```bash
# Linux/Mac
./scripts/run_flume.sh

# 或者手动执行
flume-ng agent --conf conf \
    --conf-file flume/flume-conf.properties \
    --name movieAgent

# 上传示例数据到Flume采集目录
cp data/sample_ratings.csv /data/flume/spooldir/
```

### 步骤4：运行MapReduce流水线

```bash
# Linux/Mac
./scripts/run_mapreduce.sh

# 或者分步骤执行

# 步骤4.1: 数据预处理
hadoop jar mapreduce/target/mapreduce-1.0.0.jar \
    com.movierecommender.preprocessing.DataPreprocessingDriver \
    hdfs://localhost:9000/user/hadoop/movie_ratings/raw \
    hdfs://localhost:9000/user/hadoop/movie_ratings/cleaned

# 步骤4.2: 计算同现矩阵
hadoop jar mapreduce/target/mapreduce-1.0.0.jar \
    com.movierecommender.recommendation.CooccurrenceMatrixDriver \
    hdfs://localhost:9000/user/hadoop/movie_ratings/cleaned \
    hdfs://localhost:9000/user/hadoop/movie_ratings/cooccurrence

# 步骤4.3: 计算推荐分数
hadoop jar mapreduce/target/mapreduce-1.0.0.jar \
    com.movierecommender.recommendation.RecommendationScoreDriver \
    hdfs://localhost:9000/user/hadoop/movie_ratings/cleaned \
    hdfs://localhost:9000/user/hadoop/movie_ratings/cooccurrence \
    hdfs://localhost:9000/user/hadoop/movie_ratings/temp \
    hdfs://localhost:9000/user/hadoop/movie_ratings/recommendations
```

### 步骤5：创建Hive表

```bash
# 进入Hive命令行
hive

# 执行建表脚本
hive -f hive/create_tables.hql

# 或者手动执行
hive> CREATE DATABASE IF NOT EXISTS movie_recommender;
hive> USE movie_recommender;
hive> -- 执行建表语句...
```

### 步骤6：启动Spring Boot API

```bash
# Windows
scripts\run_springboot.bat

# 或者手动执行
cd springboot
mvn spring-boot:run
```

API将在 `http://localhost:8080/api` 启动。

### 步骤7：访问前端页面

直接在浏览器中打开 `frontend/index.html` 文件。

## API接口说明

### 获取用户推荐

```
GET /api/recommendations/user/{userId}?limit=10
```

**参数：**
- `userId`: 用户ID (必填)
- `limit`: 返回数量 (可选，默认10)

**响应示例：**
```json
{
    "success": true,
    "message": "Success",
    "data": [
        {
            "user_id": 1,
            "movie_id": 50,
            "score": 25.0,
            "rank": 1
        }
    ],
    "count": 10,
    "timestamp": 1713849600000
}
```

### 获取高评分电影

```
GET /api/recommendations/top-rated?limit=10
```

### 获取热门电影

```
GET /api/recommendations/popular?limit=10
```

### 获取所有用户ID

```
GET /api/recommendations/users
```

### 获取系统统计

```
GET /api/recommendations/stats
```

### 健康检查

```
GET /api/recommendations/health
```

## 推荐算法说明

本系统采用**基于物品的协同过滤(Item-based Collaborative Filtering)**算法，流程如下：

### 1. 同现矩阵计算

- **输入**：清洗后的用户-电影-评分三元组
- **处理**：
  - 按用户分组，获取每个用户评分过的所有电影
  - 对每个用户的电影列表，生成所有两两组合的电影对
  - 统计每对电影共同出现的次数（即有多少用户同时评分了这两部电影）
- **输出**：同现矩阵 `(movieId1, movieId2) -> count`

### 2. 推荐分数计算

- **输入**：用户评分数据 + 同现矩阵
- **处理**：
  - 对每个用户已评分的电影，查找同现矩阵中与其相关的其他电影
  - 计算加权推荐分：`推荐分 = 用户评分 × 同现次数`
  - 对同一目标电影的多个评分来源进行分数累加
- **输出**：用户对各电影的推荐分数

### 3. Top10选择

- **处理**：
  - 按用户分组
  - 对每个用户的所有推荐电影按分数降序排序
  - 选取前10个作为最终推荐结果
- **输出**：每个用户的Top10推荐电影

## 数据格式说明

### 原始评分数据 (CSV)

```
userId,movieId,rating,timestamp
1,1,4.0,964982703
1,3,4.0,964981247
```

### 同现矩阵输出

```
movieId1,movieId2    count
1,3                   5
1,6                   3
```

### 推荐结果输出

```
userId,movieId    score
1,50              25.0
1,110             20.0
```

## 注意事项

1. **Hadoop版本兼容性**：代码针对Hadoop 3.3.6开发，其他版本可能需要调整依赖
2. **Parquet格式**：预处理模块使用Parquet格式存储，确保Hadoop集群已配置Parquet支持
3. **Hive JDBC**：Spring Boot通过JDBC连接Hive，确保HiveServer2已启动并监听10000端口
4. **CORS配置**：前端页面通过AJAX访问API，已配置CORS允许跨域请求

## 开发环境

- JDK 11
- Maven 3.8+
- Hadoop 3.3.6 (伪分布式或完全分布式)
- Hive 3.1.3
- Flume 1.11.0

## 许可证

本项目仅供学习和研究使用。
