package com.quickbuy;

import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.serialization.StringSerializer;

import java.util.Properties;

@Slf4j
public class ProducerDemo {
    static void main() {
        log.info("Producer demo started.");
        var properties = new Properties();
        properties.setProperty("bootstrap.servers", "localhost:9092");
        properties.setProperty("key.serializer", StringSerializer.class.getName());
        properties.setProperty("value.serializer", StringSerializer.class.getName());

        KafkaProducer<String, String > producer = new KafkaProducer<>(properties);

        ProducerRecord<String, String> record = new ProducerRecord<>("payments", "key1", "hello world");
        producer.send(record);
        producer.flush();
        producer.close();
    }
}
