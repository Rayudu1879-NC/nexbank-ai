
package com.nexbank;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class ConcurrentTransferTest {

    public static void main(String[] args) throws Exception {

        HttpClient client = HttpClient.newHttpClient();

        String json = """
                {
                    "senderAccountId": 1,
                    "receiverAccountId": 2,
                    "amount": 25,
                    "idempotencyKey": "NEXBANK-TRUE-CONCURRENT-001"
                }
                """;

        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);

        ExecutorService executor = Executors.newFixedThreadPool(2);

        try {
            Future<HttpResponse<String>> request1 =
                    executor.submit(() -> sendRequest(client, json, ready, start));

            Future<HttpResponse<String>> request2 =
                    executor.submit(() -> sendRequest(client, json, ready, start));

            // Wait until both threads are ready.
            ready.await();

            // Release both threads together.
            start.countDown();

            HttpResponse<String> response1 = request1.get();
            HttpResponse<String> response2 = request2.get();

            System.out.println("Response 1: " + response1.statusCode());
            System.out.println(response1.body());

            System.out.println("Response 2: " + response2.statusCode());
            System.out.println(response2.body());

        } finally {
            executor.shutdown();
        }
    }

    private static HttpResponse<String> sendRequest(
            HttpClient client,
            String json,
            CountDownLatch ready,
            CountDownLatch start
    ) throws Exception {

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:8080/api/transfers"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

        ready.countDown();
        start.await();

        return client.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );
    }
}
