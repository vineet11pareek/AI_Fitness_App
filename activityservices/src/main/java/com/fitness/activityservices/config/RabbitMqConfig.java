package com.fitness.activityservices.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


@Configuration
public class RabbitMqConfig {
	
	@Value("${rabbitmq.exchange.name}")
	private String exchange;
	@Value(value = "${rabbitmq.routing.key}")
	private String routingKey;
	@Value(value = "${rabbitmq.queue.name}")
	private String queue;

	@Bean
	public Queue acitivityQueue() {
		return new Queue(queue, true);
	}
	
	@Bean
	public MessageConverter jsonMessageConverter() {
		return new Jackson2JsonMessageConverter();
	}
	
	@Bean
	public DirectExchange activityExchange() {
		return new DirectExchange(exchange);
	}
	
	@Bean
	public Binding binding(Queue acitivityQueue, DirectExchange activityExchange) {
	    // 2. This binding links the queue to the exchange with a specific key.
	    // The routing key from the sender must match this binding key.
	    return BindingBuilder.bind(acitivityQueue)
	           .to(activityExchange)
	           .with(routingKey);
	}
}
