package ru.bgpu.lk.ref;

public class A {
    @AppConfig("name")
    private String name;
    
    @AppConfig("host")
    private String host;
    
    public A() {}
    
    @Override
    public String toString() {
        return String.format("A{name='%s', host='%s'}", name, host);
    }
}