package com.demo.service;

import com.demo.repository.DataStore;

public class TuitionService {
    private static final double MIN_AFTER_BULK_FOR_EARLY20 = 2_000_000.0;
    private static final double MAX_CAP_EARLY20 = 800_000.0;
    private static final double MIN_AFTER_BULK_FOR_ALUMNI10 = 1_000_000.0;
    private static final double MAX_CAP_ALUMNI10 = 300_000.0;

    @SuppressWarnings("unused")
    private final DataStore dataStore;

    public TuitionService() {
        this(DataStore.getInstance());
    }

    public TuitionService(DataStore dataStore) {
        this.dataStore = dataStore;
    }

    public long calculateTuition(double baseTuition, int students, String scholarshipCode) {
        if (baseTuition <= 0 || students < 1) {
            throw new IllegalArgumentException("Học phí gốc phải > 0 và số học viên phải >= 1");
        }

        double subtotal = baseTuition * students;
        double bulkRate;
        if (students <= 2) {
            bulkRate = 0.0;
        } else if (students <= 5) {
            bulkRate = 0.10;
        } else {
            bulkRate = 0.15;
        }

        double afterBulk = subtotal * (1.0 - bulkRate);
        double finalTotal = afterBulk;

        if (scholarshipCode != null && !scholarshipCode.trim().isEmpty()) {
            String normalized = scholarshipCode.trim().toUpperCase();
            if ("EARLY20".equals(normalized)) {
                // Seeded Bug #1: Kiểm tra ngưỡng trên subtotal thay vì afterBulk
                if (subtotal >= MIN_AFTER_BULK_FOR_EARLY20) {
                    double discount = Math.min(afterBulk * 0.20, MAX_CAP_EARLY20);
                    finalTotal = afterBulk - discount;
                }
            } else if ("ALUMNI10".equals(normalized)) {
                if (afterBulk >= MIN_AFTER_BULK_FOR_ALUMNI10) {
                    double discount = Math.min(afterBulk * 0.10, MAX_CAP_ALUMNI10);
                    finalTotal = afterBulk - discount;
                }
            } else {
                throw new IllegalArgumentException("Mã học bổng không hợp lệ: " + scholarshipCode);
            }
        }

        return Math.round(finalTotal);
    }
}
