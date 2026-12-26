package mate.academy;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Main {
    public static void main(String[] args) {
        ExecutorService executor = Executors.newFixedThreadPool(4);
        AsyncRequestProcessor asyncRequestProcessor = new AsyncRequestProcessor(executor);

        String[] userIds = {"user1", "user2", "user3", "user1"}; // Note: "user1" is repeated
        List<CompletableFuture<UserData>> futures = new ArrayList<>();

        for (String userId : userIds) {
            futures.add(asyncRequestProcessor.processRequest(userId));
        }

        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();

        // Print results in the order the requests were submitted
        for (CompletableFuture<UserData> future : futures) {
            System.out.println("Processed: " + future.join());
        }

        executor.shutdown();
    }
}
