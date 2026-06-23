package com.scm.common.utils;

import cn.hutool.core.util.IdUtil;

public class OrderNoGenerator {

    private static final String PREFIX = "PO";

    /**
     * 使用 Hutool 的 ObjectId 生成订单编号
     * 格式: PO + 14位时间戳(精确到秒) + 4位随机数
     */
    public static String generate() {
        return PREFIX + IdUtil.getSnowflakeNextIdStr();
    }

    /**
     * 使用 Snowflake 生成分布式唯一ID
     */
    public static Long snowflakeId() {
        return IdUtil.getSnowflakeNextId();
    }
}
