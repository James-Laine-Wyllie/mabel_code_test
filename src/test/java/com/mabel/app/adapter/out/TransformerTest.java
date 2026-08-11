package com.mabel.app.adapter.out;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TransformerTest {

    private final Transformer subject = new Transformer();

    // Using in class defined records decouples Transformer test from any real models
    private record TestDto(String fieldOne, String fieldTwo) {}
    private record TestModel(String fieldOne, String fieldTwo) {}


    @Test
    void shouldTransformListOfDtosToListOfDomainModels() {

        List<TestDto> dtos = List.of(
                new TestDto("test", "test_two"),
                new TestDto("test", "test_two")
        );

        List<TestModel> result = subject.transformDtoToDomainModel(
                dtos, dto -> new TestModel(dto.fieldOne(), dto.fieldTwo())
        );

        assertThat(result).containsExactly(
                new TestModel("test", "test_two"),
                new TestModel("test", "test_two")
        );
    }

    @Test
    void shouldReturnEmptyList__whenSourceListIsEmpty() {

        List<TestModel> result = subject.transformDtoToDomainModel(
                List.of(), dto -> new TestModel("string", "string")
        );

        assertThat(result).isEmpty();
    }

    // Ordering is very important when processing transactions
    @Test
    void shouldPreserveOrderOfSourceList() {

        List<TestDto> dtos = List.of(
                new TestDto("c", "2"),
                new TestDto("a", "1"),
                new TestDto("z", "4"),
                new TestDto("j", "3")
        );

        List<TestModel> result = subject.transformDtoToDomainModel(
                dtos, dto -> new TestModel(dto.fieldOne(), dto.fieldTwo()));

        assertThat(result).containsExactly(
                new TestModel("c", "2"),
                new TestModel("a", "1"),
                new TestModel("z", "4"),
                new TestModel("j", "3")
        );
    }

    @Test
    void propagatesExceptionThrownByMapper() {

        List<TestDto> dtos = List.of(new TestDto("a", "b"));
        assertThatThrownBy(() ->
                subject.transformDtoToDomainModel(dtos, dto -> {
                    throw new IllegalStateException("mapping failed");
                })
        ).isInstanceOf(IllegalStateException.class)
         .hasMessageContaining("mapping failed");
    }

    // Map Transformer Tests

    @Test
    void shouldTransformListOfDtosToMap() {

        List<TestDto> dtos = List.of(
                new TestDto("a", "1"),
                new TestDto("b", "2")
        );

        Map<String, TestModel> result = subject.transformDtoToDomainModel(
                dtos, TestDto::fieldOne, dto -> new TestModel(dto.fieldOne(), dto.fieldTwo())
        );

        assertThat(result).containsExactly(
                Map.entry("a", new TestModel("a", "1")),
                Map.entry("b", new TestModel("b", "2"))
        );
    }

    @Test
    void shouldReturnEmptyMap__whenSourceListIsEmpty() {
        Map<String, String> result = subject.transformDtoToDomainModel(
                List.of(), TestModel::fieldOne, TestModel::fieldTwo
        );

        assertThat(result).isEmpty();
    }

    // TODO - mote in README, Don't expect duplicate keys - as assumption
    @Test
    void shouldThrowIllegalStateException__whenDuplicateKey() {
        List<TestDto> dtos = List.of(
                new TestDto("a", "1"),
                new TestDto("a", "2")
        );

        assertThatThrownBy(() ->
                subject.transformDtoToDomainModel(dtos, TestDto::fieldOne, TestDto::fieldTwo)
        ).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void shouldPropagateException__whenMapperThrowsException() {
        List<TestDto> dtos = List.of(
                new TestDto("a", "1")
        );

        assertThatThrownBy(() ->
                subject.transformDtoToDomainModel(
                        dtos,
                        TestDto::fieldOne,
                        dto -> {throw new IllegalStateException("value mapper failed"); }
                )
        ).isInstanceOf(IllegalStateException.class)
         .hasMessageContaining("value mapper failed");
    }

}