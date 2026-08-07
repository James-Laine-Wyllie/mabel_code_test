package com.mabel.app.transformer;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public class Transformer {

    // Does converting to a List preserve order?
    public <R, T> List<T> transformDtoToDomainModel(List<R> source, Function<R, T> mapper) {
        return source.stream()
                .map(mapper)
                .collect(Collectors.toList());
    }

    public <R, K, T> Map<K, T> transformDtoToDomainModel(List<R> source, Function<R, K> keyMapper, Function<R, T> valueMapper) {
        return source.stream()
                .collect(Collectors.toMap(
                        keyMapper, valueMapper
                ));
    }
}
