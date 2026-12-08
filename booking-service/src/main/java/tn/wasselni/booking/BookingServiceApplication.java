package tn.wasselni.booking;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class BookingServiceApplication {
    public static void main(String[] args) {
        // Delais pour les appels SOAP (HttpURLConnection) vers le Payment Service
        System.setProperty("sun.net.client.defaultConnectTimeout", "3000");
        System.setProperty("sun.net.client.defaultReadTimeout", "8000");
        SpringApplication.run(BookingServiceApplication.class, args);
    }
}
