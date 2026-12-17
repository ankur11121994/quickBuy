package com.quickbuy;

import com.launchdarkly.eventsource.EventHandler;
import com.launchdarkly.eventsource.MessageEvent;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerRecord;

@Slf4j
public class WikimediaChangeHandler implements EventHandler {

    private KafkaProducer<String, String> producer;
    private String topic;

    public WikimediaChangeHandler(KafkaProducer<String, String> kafkaProducer,String topic) {
        this.producer = kafkaProducer;
        this.topic = topic;
    }
    @Override
    public void onOpen() throws Exception {
        //nothing
    }

    @Override
    public void onClosed() throws Exception {
        producer.close();
    }

    @Override
    public void onMessage(String event, MessageEvent messageEvent) throws Exception {
        log.info("Received message: {}", messageEvent.getData());
        // Process the message and send it to Kafka
        producer.send(new ProducerRecord<>(topic, messageEvent.getData()));
    }

    @Override
    public void onComment(String comment) throws Exception {
        //nothing
    }

    @Override
    public void onError(Throwable t) {
        log.error("Error in event source", t);

    }
}
