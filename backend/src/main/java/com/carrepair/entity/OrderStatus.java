package com.carrepair.entity;

public class OrderStatus {
    public static final String WAITING_RECEIVE = "WAITING_RECEIVE";
    public static final String REPAIRING = "REPAIRING";
    public static final String PENDING_SETTLEMENT = "PENDING_SETTLEMENT";
    public static final String COMPLETED = "COMPLETED";

    private OrderStatus() {
    }
}
