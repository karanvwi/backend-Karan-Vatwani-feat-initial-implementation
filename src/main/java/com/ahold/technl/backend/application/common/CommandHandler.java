package com.ahold.technl.backend.application.common;

public interface CommandHandler<C, R> {
    R handle(C command);
}
