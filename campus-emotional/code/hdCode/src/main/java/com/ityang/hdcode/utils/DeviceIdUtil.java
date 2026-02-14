package com.ityang.hdcode.utils;

import java.util.UUID;

public class DeviceIdUtil {

    public static String generateDeviceId() {
        return "DEV_" + System.currentTimeMillis() + "_" +
                UUID.randomUUID().toString().substring(0, 8);
    }

    public static boolean isValidDeviceId(String deviceId) {
        if (deviceId == null || deviceId.trim().isEmpty()) {
            return false;
        }

        // 简单验证：检查格式
        return deviceId.startsWith("DEV_") && deviceId.length() > 20;
    }
}