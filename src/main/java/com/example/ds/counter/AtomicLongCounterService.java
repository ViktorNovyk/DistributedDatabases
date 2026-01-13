package com.example.ds.counter;

import com.hazelcast.cp.IAtomicLong;
import org.springframework.stereotype.Component;

@Component("atomic-long")
public class AtomicLongCounterService implements CounterService {
  private final IAtomicLong atomicLong;

  public AtomicLongCounterService(IAtomicLong atomicLong) {
    this.atomicLong = atomicLong;
  }

  @Override
  public Integer increment(int capitalId) {
    return (int) atomicLong.incrementAndGet();
  }

  @Override
  public Integer counter(int capitalId) {
    return (int) atomicLong.get();
  }
}
