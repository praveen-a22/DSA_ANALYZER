package com.dsa.analyzer.execution;

public enum SupportedLanguage {
    CPP("C++ (GCC 14.1.0 / 9.2.0)", 54, ".cpp"),
    JAVA("Java (OpenJDK 17 / 13)", 62, ".java"),
    PYTHON("Python (3.8.1 / 3.11)", 71, ".py");

    private final String displayName;
    private final int judge0Id;
    private final String fileExtension;

    SupportedLanguage(String displayName, int judge0Id, String fileExtension) {
        this.displayName = displayName;
        this.judge0Id = judge0Id;
        this.fileExtension = fileExtension;
    }

    public String getDisplayName() {
        return displayName;
    }

    public int getJudge0Id() {
        return judge0Id;
    }

    public String getFileExtension() {
        return fileExtension;
    }

    public static SupportedLanguage fromString(String lang) {
        if (lang == null || lang.isBlank()) {
            return CPP;
        }
        String clean = lang.trim().toUpperCase();
        if (clean.contains("CPP") || clean.contains("C++")) return CPP;
        if (clean.contains("JAVA")) return JAVA;
        if (clean.contains("PYTHON") || clean.contains("PY")) return PYTHON;
        try {
            return SupportedLanguage.valueOf(clean);
        } catch (IllegalArgumentException e) {
            return CPP;
        }
    }
}
