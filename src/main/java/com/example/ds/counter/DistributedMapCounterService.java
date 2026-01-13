package com.example.ds.counter;


import com.hazelcast.map.IMap;
import org.springframework.stereotype.Component;

@Component("distributed-map")
public class DistributedMapCounterService implements CounterService {
  private final IMap<Integer, Integer> distributedMap;

  public DistributedMapCounterService(IMap<Integer, Integer> distributedMap) {
    this.distributedMap = distributedMap;
  }

  @Override
  public Integer increment(int capitalId) {
    Integer incremented = distributedMap.get(capitalId) + 1;
    distributedMap.put(capitalId, incremented);
    return incremented;
  }

  @Override
  public Integer counter(int capitalId) {
    return distributedMap.get(capitalId);
  }
}
