package ru.bgpu.lk.ref;

import java.util.Arrays;
import java.util.List;
import java.util.Set;

public class B {
    
    @AppConfig("title")
    private final String title = "default title";
    
    
    @AppConfig("maxUsers")
    private final int maxUsers = 0;
    
    @AppConfig("port")
    private final Integer port = null;
    
    @AppConfig("count")
    private final long count = 0L;
    
    
    @AppConfig("temperature")
    private final double temperature = 0.0;
    
    @AppConfig("ratio")
    private final float ratio = 0.0f;
    
    @AppConfig("enabled")
    private final boolean enabled;
    
    
    @AppConfig("ports")
    private final int[] ports = {};
    
    @AppConfig("names")
    private final String[] names = {};
    
    @AppConfig("scores")
    private final double[] scores = {};
    
    
    @AppConfig("coefficients")
    private final List<Double> coefficients;
    
    @AppConfig("categories")
    private final List<String> categories;
    
    
    @AppConfig("tags")
    private final Set<String> tags;
    
    @AppConfig("uniqueIds")
    private final Set<Integer> uniqueIds;
    
    
    @AppConfig("notExist")
    private final String notExist = "default";
    
    @AppConfig("missingNumber")
    private final int missingNumber = 999;
    
    public B() {
        this.enabled = false;
        
        coefficients = new java.util.ArrayList<>();
        categories = new java.util.ArrayList<>();
        tags = new java.util.HashSet<>();
        uniqueIds = new java.util.HashSet<>();
    }
    
    @Override
    public String toString() {
        return String.format(
            "B {\n" +
            "  title='%s',\n" +
            "  maxUsers=%d,\n" +
            "  port=%d,\n" +
            "  count=%d,\n" +
            "  temperature=%.2f,\n" +
            "  ratio=%.2f,\n" +
            "  enabled=%s,\n" +
            "  ports=%s,\n" +
            "  names=%s,\n" +
            "  scores=%s,\n" +
            "  coefficients=%s,\n" +
            "  categories=%s,\n" +
            "  tags=%s,\n" +
            "  uniqueIds=%s,\n" +
            "  notExist='%s',\n" +
            "  missingNumber=%d\n" +
            "}",
            title, maxUsers, port, count, temperature, ratio, enabled,
            Arrays.toString(ports), Arrays.toString(names), Arrays.toString(scores),
            coefficients, categories, tags, uniqueIds, notExist, missingNumber
        );
    }
}