package ru.bgpu.lk.ref;

public class Main {
    public static void main(String[] args) {
        System.out.println("=== Демонстрация работы Reflection Config ===\n");
        
        AppConfigWorker worker = new AppConfigWorker();
        
        
        System.out.println("--- Тест класса A ---");
        A a = new A();
        System.out.println("До инициализации: " + a);
        worker.init(a);
        System.out.println("После инициализации: " + a);
        
        System.out.println();
        
        
        System.out.println("--- Тест класса B (разные типы данных) ---");
        B b = new B();
        System.out.println("До инициализации: " + b);
        worker.init(b);
        System.out.println("\nПосле инициализации: " + b);
        
        System.out.println("\n=== Инициализация завершена ===");
    }
}