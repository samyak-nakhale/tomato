package com.tomato.order.service;

import com.tomato.order.entity.IdempotencyRecord;
import com.tomato.order.repository.IdempotencyRecordRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class IdempotencyLookupService {
    private final IdempotencyRecordRepository idempotencyRecordRepository;

    public IdempotencyLookupService(IdempotencyRecordRepository idempotencyRecordRepository){
        this.idempotencyRecordRepository = idempotencyRecordRepository;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = true)
    public IdempotencyRecord findRecord(long userId, String idempotencyKey){
        return idempotencyRecordRepository.findByUserIdAndIdempotencyKey(userId, idempotencyKey);
    }
}
