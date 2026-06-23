package com.scm.purchaseorder.handler;

import com.scm.common.exception.BusinessException;
import com.scm.common.result.ErrorCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

@Slf4j
@Component
@RequiredArgsConstructor
public class DistributedLockHandler {

    private final RedissonClient redissonClient;

    public <T> T executeWithLock(String key, long waitTime, long leaseTime, Supplier<T> supplier) {
        RLock lock = redissonClient.getLock(key);
        try {
            if (!lock.tryLock(waitTime, leaseTime, TimeUnit.SECONDS)) {
                throw new BusinessException(ErrorCode.ORDER_LOCK_FAIL);
            }
            return supplier.get();
        } catch (BusinessException e) {
            throw e;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new BusinessException(ErrorCode.ORDER_LOCK_FAIL);
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    public void executeWithLock(String key, long waitTime, long leaseTime, Runnable runnable) {
        executeWithLock(key, waitTime, leaseTime, () -> {
            runnable.run();
            return null;
        });
    }
}
