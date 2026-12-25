package com.tomato.order.repository;

import com.tomato.order.entity.IdempotencyRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface IdempotencyRecordRepository extends JpaRepository<IdempotencyRecord, Long> {

        @Query(value = "SELECT * FROM idempotency_records WHERE user_id = :userId AND idempotency_key = :idempotencyKey", nativeQuery = true)
        public IdempotencyRecord findByUserIdAndIdempotencyKey(long userId, String idempotencyKey);
}
