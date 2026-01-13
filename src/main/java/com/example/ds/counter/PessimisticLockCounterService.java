package com.example.ds.counter;

import com.hazelcast.map.IMap;
import org.springframework.stereotype.Component;

@Component("pessimistic-lock")
public class PessimisticLockCounterService implements CounterService {
  private final IMap<Integer, Integer> pessimisticLockDm;

  public PessimisticLockCounterService(IMap<Integer, Integer> pessimisticLockDm) {
    this.pessimisticLockDm = pessimisticLockDm;
  }

  @Override
  public Integer increment(int capitalId) {
    pessimisticLockDm.lock(capitalId);
    try {
      Integer incremented = pessimisticLockDm.get(capitalId) + 1;
      pessimisticLockDm.put(capitalId, incremented);
      return incremented;
    } finally {
      pessimisticLockDm.unlock(capitalId);
    }
  }

  @Override
  public Integer counter(int capitalId) {
    return pessimisticLockDm.get(capitalId);
  }
}
