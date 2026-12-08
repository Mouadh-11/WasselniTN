package tn.wasselni.tracking.repository;

import tn.wasselni.tracking.model.TrackingState;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

import java.time.Duration;
import java.util.Optional;

/** Acces Redis : un hash par trajet suivi, expire automatiquement apres 24h. */
@Repository
@RequiredArgsConstructor
public class TrackingRepository {

    private static final Duration TTL = Duration.ofHours(24);

    private final StringRedisTemplate redis;

    public void save(TrackingState state) {
        String key = key(state.getTripId());
        redis.opsForHash().putAll(key, state.toMap());
        redis.expire(key, TTL);
    }

    public Optional<TrackingState> find(long tripId) {
        return TrackingState.fromMap(redis.opsForHash().entries(key(tripId)));
    }

    public void delete(long tripId) {
        redis.delete(key(tripId));
    }

    private String key(long tripId) {
        return "tracking:trip:" + tripId;
    }
}
