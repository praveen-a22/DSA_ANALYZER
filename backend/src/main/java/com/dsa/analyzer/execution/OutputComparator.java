package com.dsa.analyzer.execution;

import java.util.Arrays;
import java.util.stream.Collectors;

public final class OutputComparator {

    private OutputComparator() {
    }

    public static String normalize(String output) {
        if (output == null) {
            return "";
        }

        // 1. Normalize carriage returns to standard line feeds
        String unified = output.replace("\r\n", "\n").replace("\r", "\n");

        // 2. Trim trailing spaces on every line
        String trimmedLines = Arrays.stream(unified.split("\n", -1))
                .map(line -> line.replaceAll("\\s+$", ""))
                .collect(Collectors.joining("\n"));

        // 3. Strip trailing newlines from the entire text
        return trimmedLines.replaceAll("\n+$", "").stripTrailing();
    }

    public static boolean match(String expectedOutput, String actualOutput) {
        String normExpected = normalize(expectedOutput);
        String normActual = normalize(actualOutput);
        return normExpected.equals(normActual);
    }
}
