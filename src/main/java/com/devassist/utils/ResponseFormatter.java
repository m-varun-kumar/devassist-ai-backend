package com.devassist.utils;

public class ResponseFormatter {

    public static String clean(String response) {

        if (response == null) return "";

        return response
                .replace("\\n", "\n")
                .replace("```java", "")
                .replace("```", "")
                .trim();
    }
}