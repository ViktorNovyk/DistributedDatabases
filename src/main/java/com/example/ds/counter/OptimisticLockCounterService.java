package com.example.ds.counter;

import com.hazelcast.map.IMap;
import org.springframework.stereotype.Component;

@Component("optimistic-lock")
public class OptimisticLockCounterService implements CounterService {
  private final IMap<Integer, Integer> optimisticLockDm;

  public OptimisticLockCounterService(IMap<Integer, Integer> optimisticLockDm) {
    this.optimisticLockDm = optimisticLockDm;
  }

  @Override
  public Integer increment(int capitalId) {
    Integer result;
    for (; ; ) {
      final Integer curCounter = optimisticLockDm.get(capitalId);
      if (curCounter == null) {
        result = 1;
        if (optimisticLockDm.putIfAbsent(capitalId, result) == null) {
          break;
        }
      } else {
        result = curCounter + 1;
        final boolean isSuccess = optimisticLockDm.replace(capitalId, curCounter, result);
        if (isSuccess) {
          break;
        }
      }
    }

    return result;
  }

  @Override
  public Integer counter(int capitalId) {
    return optimisticLockDm.get(capitalId);
  }
}
