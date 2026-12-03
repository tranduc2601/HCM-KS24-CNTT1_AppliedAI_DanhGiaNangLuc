package vn.rikkei.jobmatch.ai;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;

@Component
public class AiMatchCache {

    private static final Duration TTL = Duration.ofMinutes(10);
    private static final int MAX_ENTRIES = 500;

    private record Entry(AiMatchResponse value, Instant expiresAt) {
    }

    private final ConcurrentHashMap<String, Entry> store = new ConcurrentHashMap<>();
    private final Object writeLock = new Object();
    private volatile Clock clock = Clock.systemUTC();

    public AiMatchResponse get(String key) {
        Entry entry = store.get(key);
        if (entry == null) {
            return null;
        }
        if (clock.instant().isAfter(entry.expiresAt())) {
            store.remove(key, entry);
            return null;
        }
        return entry.value();
    }

    public void put(String key, AiMatchResponse value) {
        Instant now = clock.instant();
        synchronized (writeLock) {
            if (!store.containsKey(key) && store.size() >= MAX_ENTRIES) {
                evictExpired(now);
                if (store.size() >= MAX_ENTRIES) {
                    // ponytail: bounded map first-key eviction under lock; replace with Caffeine/Redis if scale demands LRU
                    Iterator<String> it = store.keySet().iterator();
                    if (it.hasNext()) {
                        store.remove(it.next());
                    }
                }
            }
            store.put(key, new Entry(value, now.plus(TTL)));
        }
    }

    public void clear() {
        synchronized (writeLock) {
            store.clear();
        }
    }

    public void setClock(Clock clock) {
        this.clock = clock;
    }

    private void evictExpired(Instant now) {
        for (Map.Entry<String, Entry> e : store.entrySet()) {
            if (now.isAfter(e.getValue().expiresAt())) {
                store.remove(e.getKey(), e.getValue());
            }
        }
    }
}
