package com.example.ds;

import com.hazelcast.client.HazelcastClient;
import com.hazelcast.client.config.ClientConfig;
import com.hazelcast.client.config.ClientNetworkConfig;
import com.hazelcast.core.HazelcastInstance;
import com.hazelcast.cp.IAtomicLong;
import com.hazelcast.map.IMap;
import java.util.stream.IntStream;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
public class SpringHazelcastConfiguration {

  @Bean
  public HazelcastInstance hazelcastInstance() {
    ClientConfig config = new ClientConfig();
    config.setClusterName("task3");
    ClientNetworkConfig networkConfig = config.getNetworkConfig();
    networkConfig.addAddress("localhost:5701", "localhost:5702", "localhost:5703");
//    networkConfig.setRedoOperation(true);
    return HazelcastClient.newHazelcastClient(config);
  }

  @Bean
  public IMap<Integer, Integer> distributedMap(HazelcastInstance instance) {
    IMap<Integer, Integer> map = instance.getMap("capitals-no-locking");
    IntStream.range(0, 100).forEach(i -> map.put(i, 0));
    return map;
  }

  @Bean
  public IMap<Integer, Integer> pessimisticLockDm(HazelcastInstance instance) {
    IMap<Integer, Integer> map = instance.getMap("capitals-pessimistic");
    IntStream.range(0, 100).forEach(i -> map.put(i, 0));
    return map;
  }

  @Bean
  public IMap<Integer, Integer> optimisticLockDm(HazelcastInstance instance) {
    IMap<Integer, Integer> map = instance.getMap("capitals-optimistic");
    IntStream.range(0, 100).forEach(i -> map.put(i, 0));
    return map;
  }

  @Bean
  public IAtomicLong atomicLong(HazelcastInstance instance) {
    return instance.getCPSubsystem().getAtomicLong("atomic-long-counter");
  }
}
