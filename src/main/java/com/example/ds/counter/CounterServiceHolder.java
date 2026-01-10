package com.example.ds.counter;

import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

@Component
public class CounterServiceHolder implements ApplicationContextAware {
  private ApplicationContext appCtx;

  @Override
  public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
    this.appCtx = applicationContext;
  }

  public CounterService lookup(final String name) {
    return appCtx.getBean(name, CounterService.class);
  }
}
