package com.quickbuy;

import com.launchdarkly.eventsource.EventHandler;
import com.launchdarkly.eventsource.EventSource;
import okhttp3.Headers;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.record.CompressionType;

import java.net.URI;
import java.util.Locale;
import java.util.Properties;
import java.util.concurrent.TimeUnit;

public class WikiMediaProducer {

    static void main(String[] args) throws InterruptedException {
        var properties = new Properties();
        properties.setProperty(org.apache.kafka.clients.producer.ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, "localhost:9092");
        properties.setProperty(org.apache.kafka.clients.producer.ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, org.apache.kafka.common.serialization.StringSerializer.class.getName());
        properties.setProperty(org.apache.kafka.clients.producer.ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, org.apache.kafka.common.serialization.StringSerializer.class.getName());
        properties.setProperty(ProducerConfig.COMPRESSION_TYPE_CONFIG, CompressionType.SNAPPY.name().toLowerCase(Locale.ROOT));
        properties.setProperty(ProducerConfig.LINGER_MS_CONFIG, "20");
        properties.setProperty(ProducerConfig.BATCH_SIZE_CONFIG, Integer.toString(32 * 1024)); // 32 KB batch size
        var producer = new KafkaProducer<String, String>(properties);
        String topic = "wikimedia.recentchange";

        EventHandler eh = new WikimediaChangeHandler(producer, topic);
        String url = "https://stream.wikimedia.org/v2/stream/recentchange";
        String userAgent = System.getenv().getOrDefault(
                "WIKIMEDIA_USER_AGENT",
                "quickBuy/0.0.1 (https://github.com/ankur11121994/quickBuy)"
        );
        var eventSource = new EventSource.Builder(eh, URI.create(url))
                .headers(new Headers.Builder().add("User-Agent", userAgent).build())
                .build();
        eventSource.start();

        TimeUnit.MINUTES.sleep(10);
    }

}
