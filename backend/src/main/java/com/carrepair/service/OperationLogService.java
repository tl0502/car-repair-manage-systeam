package com.carrepair.service;

public interface OperationLogService {

    void log(Long orderId, Long operatorId, String action, String detail);
}
