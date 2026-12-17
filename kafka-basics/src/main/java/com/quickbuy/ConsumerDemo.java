package com.quickbuy;

import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.StringDeserializer;

import java.util.List;
import java.util.Properties;

@Slf4j
public class ConsumerDemo {
    public static void main(String[] args) {
        log.info("Consumer demo started.");
        var properties = new Properties();
        properties.setProperty("bootstrap.servers", "localhost:9092");
        properties.setProperty("key.deserializer", StringDeserializer.class.getName());
        properties.setProperty("value.deserializer", StringDeserializer.class.getName());
        String value = "my-java-application";
        properties.setProperty("group.id", value);
        properties.setProperty("auto.offset.reset", "earliest");  //none/earliest/latest --from beginning of the topic
        var consumer = new KafkaConsumer<String, String>(properties);

        consumer.subscribe(List.of("payments"));

        while(true) {
            log.info("Pollng");
            var records = consumer.poll(java.time.Duration.ofMillis(1000)); //get the data from topic
            records.forEach(record -> {
                log.info("Key: " + record.key() + ", Value: " + record.value());
                log.info("Partition: " + record.partition() + ", Offset: " + record.offset());
            });
        }
    }
}
