package org.deryck.cloudchat.until;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.connection.RedisConnection;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.Cursor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ScanOptions;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * Redis工具
 */

@Component
public class RedisUtil {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    // 日志
    private final Logger logger = LoggerFactory.getLogger(RedisUtil.class);

    // 删除所有以“cloudchat”开头的键
    public void deleteKeysStartingWithWerewolfKill() {
        // 删除所有以“cloudchat”开头的键
        RedisConnectionFactory connectionFactory = redisTemplate.getConnectionFactory();
        if (connectionFactory != null) {
            RedisConnection connection = connectionFactory.getConnection();
            try (Cursor<byte[]> cursor = connection.scan(ScanOptions.scanOptions().match("cloudchat*").build())) {
                List<byte[]> keysToDelete = new ArrayList<>();
                while (cursor.hasNext()) {
                    keysToDelete.add(cursor.next());
                }
                while (cursor.hasNext()) {
                    keysToDelete.add(cursor.next());
                }

                if (!keysToDelete.isEmpty()) {
                    connection.del(keysToDelete.toArray(new byte[0][]));
                    logger.info("Deleted " + keysToDelete.size() + " keys.");
                } else {
                    // 可以在这里添加日志记录，表示没有需要删除的键
                    logger.info("no keys exit!");
                }
            }
        }
    }

    // 字符串操作
    public void setValue(String key, Object value) {
        redisTemplate.opsForValue().set(key, value);
    }

    public Object getValue(String key) {
        return redisTemplate.opsForValue().get(key);
    }

    public void setValueWithExpire(String key, Object value, long timeout, TimeUnit unit) {
        redisTemplate.opsForValue().set(key, value, timeout, unit);
    }

    // 哈希操作
    public void setHash(String key, Map<String, Object> map) {
        redisTemplate.opsForHash().putAll(key, map);
    }

    public Object getHashValue(String key, String hashKey) {
        return redisTemplate.opsForHash().get(key, hashKey);
    }

    public Map<Object, Object> getHash(String key) {
        return redisTemplate.opsForHash().entries(key);
    }

    // 列表操作
    public void pushToList(String key, Object... values) {
        redisTemplate.opsForList().rightPushAll(key, values);
    }

    // 列表出栈
    public Object popFromList(String key) {
        return redisTemplate.opsForList().leftPop(key);
    }

    // 列表获取指定范围的元素
    public List<Object> getListRange(String key, long start, long end) {
        return redisTemplate.opsForList().range(key, start, end);
    }

    // 集合操作
    // 创建并添加元素
    public void addToSet(String key, Object... values) {
        redisTemplate.opsForSet().add(key, values);
    }

    // 移除元素
    public void removeFromSet(String key, Object value) {
        redisTemplate.opsForSet().remove(key, value);
    }

    // 获取集合元素
    public Set<Object> getSetMembers(String key) {
        return redisTemplate.opsForSet().members(key);
    }

    // 判断元素是否在集合中
    public boolean isSetMember(String key, Object value) {
        return Boolean.TRUE.equals(redisTemplate.opsForSet().isMember(key, value));
    }

    // 有序集合操作
    // 创建并添加元素
    public void addToSortedSet(String key, Object value, double score) {
        redisTemplate.opsForZSet().add(key, value, score);
    }
    // 有序集合根据分数获取元素
    public Set<Object> getSortedSetByScore(String key, double min, double max) {
        return redisTemplate.opsForZSet().rangeByScore(key, min, max);
    }

    // 有序集合根据索引范围获取元素
    public Set<Object> getSortedSetRange(String key, long start, long end) {
        return redisTemplate.opsForZSet().range(key, start, end);
    }

    // 有序集合获取元素总数
    public Long getSortedSetSize(String key) {
        return redisTemplate.opsForZSet().size(key);
    }

    // 有序集合根据分数范围获取元素
    public Set<Object> getSortedSetRangeByScore(String key, double min, double max) {
        return redisTemplate.opsForZSet().rangeByScore(key, min, max);
    }

    // 有序集合删除一个元素
    public void removeFromSortedSet(String key, Object value) {
        redisTemplate.opsForZSet().remove(key, value);
    }

    // 判断元素是否在有序集合中
    public boolean isSortedSetMember(String key, Object value) {
        return Boolean.TRUE.equals(redisTemplate.opsForZSet().score(key, value));// 判断元素是否在有序集合中
    }


    // 通用操作
    public void deleteKey(String key) {
        redisTemplate.delete(key);
    }

    // 键是否存在
    public boolean hasKey(String key) {
        return redisTemplate.hasKey(key);
    }

    // 设置过期时间
    public void expireKey(String key, long timeout, TimeUnit unit) {
        redisTemplate.expire(key, timeout, unit);
    }


}
