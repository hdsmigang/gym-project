package com.gym.common;

import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.Data;

import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

@Data
public class PageVO<T> {
    private long total;
    private long current;
    private long size;
    private List<T> records;

    public static <T> PageVO<T> of(IPage<T> page) {
        PageVO<T> vo = new PageVO<>();
        vo.total = page.getTotal();
        vo.current = page.getCurrent();
        vo.size = page.getSize();
        vo.records = page.getRecords();
        return vo;
    }

    public static <S, T> PageVO<T> of(IPage<S> page, Function<S, T> mapper) {
        PageVO<T> vo = new PageVO<>();
        vo.total = page.getTotal();
        vo.current = page.getCurrent();
        vo.size = page.getSize();
        vo.records = page.getRecords().stream().map(mapper).collect(Collectors.toList());
        return vo;
    }
}
