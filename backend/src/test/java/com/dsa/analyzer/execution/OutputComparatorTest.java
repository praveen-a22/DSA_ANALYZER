package com.dsa.analyzer.execution;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class OutputComparatorTest {

    @Test
    void match_shouldReturnTrueForIdenticalOutputs() {
        assertThat(OutputComparator.match("42", "42")).isTrue();
    }

    @Test
    void match_shouldIgnoreTrailingSpacesOnLines() {
        String expected = "0 1";
        String actual = "0 1   ";
        assertThat(OutputComparator.match(expected, actual)).isTrue();
    }

    @Test
    void match_shouldNormalizeWindowsAndUnixLineEndings() {
        String expected = "line1\nline2\nline3";
        String actual = "line1\r\nline2\r\nline3";
        assertThat(OutputComparator.match(expected, actual)).isTrue();
    }

    @Test
    void match_shouldIgnoreTrailingNewlinesAtEndOfOutput() {
        String expected = "42\n";
        String actual = "42\n\n\n";
        assertThat(OutputComparator.match(expected, actual)).isTrue();
    }

    @Test
    void match_shouldReturnFalseForDifferentOutputs() {
        assertThat(OutputComparator.match("0 1", "0 2")).isFalse();
    }
}
