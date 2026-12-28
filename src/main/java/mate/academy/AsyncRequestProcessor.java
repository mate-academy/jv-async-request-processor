package mate.academy;

import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executor;

public class AsyncRequestProcessor {
    private final Executor executor;
    private Map<String, CompletableFuture<UserData>> cache = new ConcurrentHashMap<>();

    public AsyncRequestProcessor(Executor executor) {
        this.executor = executor;
    }

    public CompletableFuture<UserData> processRequest(String userId) {
        return cache.computeIfAbsent(userId, id ->
            CompletableFuture.supplyAsync(() -> {
                try {
                    Thread.sleep(500);
                    return new UserData(userId, "Details for " + userId);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new RuntimeException("Can't get user's data from DB", e);
                }
            }, executor))
                .whenComplete((res, ex) -> {
                    if (ex != null) {
                        cache.remove(userId);
                    }
                });
    }
}
