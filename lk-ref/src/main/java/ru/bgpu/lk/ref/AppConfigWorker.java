package ru.bgpu.lk.ref;

import java.io.*;
import java.lang.reflect.Field;
import java.lang.reflect.ParameterizedType;
import java.util.*;
import java.util.logging.Logger;

public class AppConfigWorker {
    private static final Logger logger = Logger.getLogger(AppConfigWorker.class.getName());
    private Properties properties;
    
    public AppConfigWorker() {
        properties = new Properties();
        try (InputStream input = getClass().getClassLoader()
                .getResourceAsStream("config.properties")) {
            if (input != null) {
                properties.load(input);
                logger.info("Конфигурация загружена успешно");
            } else {
                logger.warning("Файл config.properties не найден");
            }
        } catch (IOException e) {
            logger.severe("Ошибка загрузки config.properties: " + e.getMessage());
        }
    }
    
    public void init(Object object) {
        Class<?> clazz = object.getClass();
        logger.info("Инициализация объекта класса: " + clazz.getSimpleName());
        
        for (Field field : clazz.getDeclaredFields()) {
            if (field.isAnnotationPresent(AppConfig.class)) {
                AppConfig config = field.getAnnotation(AppConfig.class);
                String propertyName = config.value();
                String stringValue = properties.getProperty(propertyName);
                
                if (stringValue == null) {
                    logger.fine("Свойство не найдено: " + propertyName + " для поля " + field.getName());
                    continue;
                }
                
                field.setAccessible(true);
                try {
                    Object convertedValue = convertValue(stringValue, field.getType(), field);
                    field.set(object, convertedValue);
                    logger.info("Установлено поле " + field.getName() + " = " + convertedValue);
                } catch (IllegalAccessException e) {
                    logger.severe("Ошибка установки поля " + field.getName() + ": " + e.getMessage());
                }
            }
        }
    }
    
    private Object convertValue(String stringValue, Class<?> targetType, Field field) {
        
        if (stringValue == null || stringValue.trim().isEmpty()) {
            logger.fine("Пустое значение для поля " + field.getName() + ", используется значение по умолчанию");
            return getDefaultValue(targetType);
        }
        
        String trimmedValue = stringValue.trim();
        
        try {
            
            if (targetType == String.class) {
                return trimmedValue;
            }
            
            
            if (targetType == int.class || targetType == Integer.class) {
                return Integer.parseInt(trimmedValue);
            }
            if (targetType == long.class || targetType == Long.class) {
                return Long.parseLong(trimmedValue);
            }
            if (targetType == short.class || targetType == Short.class) {
                return Short.parseShort(trimmedValue);
            }
            if (targetType == byte.class || targetType == Byte.class) {
                return Byte.parseByte(trimmedValue);
            }
            
            
            if (targetType == double.class || targetType == Double.class) {
                return Double.parseDouble(trimmedValue);
            }
            if (targetType == float.class || targetType == Float.class) {
                return Float.parseFloat(trimmedValue);
            }
            
            
            if (targetType == boolean.class || targetType == Boolean.class) {
                return Boolean.parseBoolean(trimmedValue);
            }
            
            
            if (targetType.isArray()) {
                return parseArray(trimmedValue, targetType.getComponentType(), field);
            }
            
            
            if (List.class.isAssignableFrom(targetType)) {
                return parseList(trimmedValue, field);
            }
            
            
            if (Set.class.isAssignableFrom(targetType)) {
                return parseSet(trimmedValue, field);
            }
            
            logger.warning("Неподдерживаемый тип для поля " + field.getName() + ": " + targetType);
            return trimmedValue;
            
        } catch (NumberFormatException e) {
            logger.warning("Ошибка парсинга числа для поля " + field.getName() + 
                          ": значение '" + trimmedValue + "' не может быть преобразовано в " + targetType.getSimpleName());
            return getDefaultValue(targetType);
        } catch (Exception e) {
            logger.warning("Ошибка конвертации поля " + field.getName() + ": " + e.getMessage());
            return getDefaultValue(targetType);
        }
    }
    
    private Object parseArray(String value, Class<?> componentType, Field field) {
        
        String[] parts = splitValue(value);
        Object array = java.lang.reflect.Array.newInstance(componentType, parts.length);
        
        for (int i = 0; i < parts.length; i++) {
            try {
                Object element = convertElement(parts[i].trim(), componentType);
                java.lang.reflect.Array.set(array, i, element);
            } catch (Exception e) {
                logger.warning("Ошибка парсинга элемента массива [" + i + "] для поля " + field.getName() + 
                              ": " + parts[i]);
                java.lang.reflect.Array.set(array, i, getDefaultValue(componentType));
            }
        }
        return array;
    }
    
    private List<?> parseList(String value, Field field) {
        String[] parts = splitValue(value);
        
        try {
            ParameterizedType listType = (ParameterizedType) field.getGenericType();
            Class<?> elementType = (Class<?>) listType.getActualTypeArguments()[0];
            
            List<Object> list = new ArrayList<>();
            for (String part : parts) {
                try {
                    list.add(convertElement(part.trim(), elementType));
                } catch (Exception e) {
                    logger.warning("Ошибка парсинга элемента списка для поля " + field.getName() + 
                                  ": " + part);
                    list.add(getDefaultValue(elementType));
                }
            }
            return list;
        } catch (ClassCastException e) {
            logger.warning("Не удалось определить тип элементов списка для поля " + field.getName() + 
                          ", используется String");
            return Arrays.asList(parts);
        }
    }
    
    private Set<?> parseSet(String value, Field field) {
        String[] parts = splitValue(value);
        
        try {
            ParameterizedType setType = (ParameterizedType) field.getGenericType();
            Class<?> elementType = (Class<?>) setType.getActualTypeArguments()[0];
            
            Set<Object> set = new HashSet<>();
            for (String part : parts) {
                try {
                    set.add(convertElement(part.trim(), elementType));
                } catch (Exception e) {
                    logger.warning("Ошибка парсинга элемента множества для поля " + field.getName() + 
                                  ": " + part);
                    set.add(getDefaultValue(elementType));
                }
            }
            return set;
        } catch (ClassCastException e) {
            logger.warning("Не удалось определить тип элементов множества для поля " + field.getName());
            return new HashSet<>(Arrays.asList(parts));
        }
    }
    
    private String[] splitValue(String value) {
        
        if (value.contains(";")) {
            return value.split(";");
        } else if (value.contains("|")) {
            return value.split("\\|");
        } else {
            return value.split(",");
        }
    }
    
    private Object convertElement(String value, Class<?> type) {
        if (type == String.class) return value;
        if (type == int.class || type == Integer.class) return Integer.parseInt(value);
        if (type == long.class || type == Long.class) return Long.parseLong(value);
        if (type == double.class || type == Double.class) return Double.parseDouble(value);
        if (type == float.class || type == Float.class) return Float.parseFloat(value);
        if (type == boolean.class || type == Boolean.class) return Boolean.parseBoolean(value);
        if (type == short.class || type == Short.class) return Short.parseShort(value);
        if (type == byte.class || type == Byte.class) return Byte.parseByte(value);
        return value;
    }
    
    private Object getDefaultValue(Class<?> type) {
        if (type == int.class || type == Integer.class) return 0;
        if (type == long.class || type == Long.class) return 0L;
        if (type == short.class || type == Short.class) return (short) 0;
        if (type == byte.class || type == Byte.class) return (byte) 0;
        if (type == double.class || type == Double.class) return 0.0;
        if (type == float.class || type == Float.class) return 0.0f;
        if (type == boolean.class || type == Boolean.class) return false;
        if (type == String.class) return "";
        return null;
    }
}