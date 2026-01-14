package com.ahold.technl.backend.application.common;

public interface QueryHandler<Q, R> {
    R handle(Q query);
}
