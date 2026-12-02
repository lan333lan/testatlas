package com.testatlas.common;

public final class TraceId {

    private static final ThreadLocal<String> HOLDER = new ThreadLocal<>();

    private TraceId() {
    }

    public static void set(String traceId) {
        HOLDER.set(traceId);
    }

    public static String current() {
        String value = HOLDER.get();
        return value == null ? "" : value;
    }

    public static void clear() {
        HOLDER.remove();
    }
}
