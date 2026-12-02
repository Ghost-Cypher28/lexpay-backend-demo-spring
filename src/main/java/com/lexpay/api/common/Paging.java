package com.lexpay.api.common;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

public final class Paging {

    private Paging() {
    }

    public static PageRequest of(int page, int size, Sort sort) {
        int safePage = Math.max(page, 1);
        int safeSize = Math.min(Math.max(size, 1), 100);
        return PageRequest.of(safePage - 1, safeSize, sort);
    }
}
