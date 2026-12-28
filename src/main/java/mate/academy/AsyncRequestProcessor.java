package mate.academy;

import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executor;

public class AsyncRequestProcessor {
    private final Executor executor;
    private Map<String, UserData> cache = new ConcurrentHashMap<>();

    public AsyncRequestProcessor(Executor executor) {
        this.executor = executor;
    }

    public CompletableFuture<UserData> processRequest(String userId) {
        UserData cached = cache.get(userId);
        if (cached != null) {
            return CompletableFuture.completedFuture(cached);
        } else {
            return CompletableFuture.supplyAsync(() -> {
                try {
                    Thread.sleep(500);
                    UserData user = new UserData(userId, "Details for " + userId);
                    cache.put(userId, user);
                    return user;
                } catch (InterruptedException e) {
                    throw new RuntimeException("Can't get user's data from DB", e);
                }
            }, executor);
        }
    }
}
