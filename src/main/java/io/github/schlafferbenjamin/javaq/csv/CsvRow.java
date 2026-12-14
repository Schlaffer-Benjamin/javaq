package io.github.schlafferbenjamin.javaq.csv;

import io.github.schlafferbenjamin.javaq.exception.CsvParseException;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.RecordComponent;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class CsvRow {
    private final List<String> values;
    private final Map<String, Integer> headerIndex;

    public CsvRow(List<String> values, Map<String, Integer> headerIndex) {
        this.values = List.copyOf(values);
        this.headerIndex = headerIndex == null ? Collections.emptyMap() : headerIndex;
    }

    public String get(int index) {
        return index >= 0 && index < values.size() ? values.get(index) : null;
    }

    public String get(String column) {
        Integer idx = headerIndex.get(column);
        if (idx == null) throw new CsvParseException("Unknown column: '" + column + "'");
        return get(idx);
    }

    public int getInt(String column) {
        return Integer.parseInt(get(column).trim());
    }

    public long getLong(String column) {
        return Long.parseLong(get(column).trim());
    }

    public double getDouble(String column) {
        return Double.parseDouble(get(column).trim());
    }

    public boolean getBoolean(String column) {
        return Boolean.parseBoolean(get(column).trim());
    }

    public List<String> values() {
        return values;
    }

    public Map<String, Integer> headers() {
        return headerIndex;
    }

    /**
     * Maps this row to an object of the requested type.
     *
     * <p>The target type can be a Java record or a class with a no-argument constructor.
     * CSV column names and Java member names are matched without case or punctuation,
     * for example {@code first_name} matches {@code firstName}.</p>
     *
     * @param <T> the target type
     * @param type the target class
     * @return the mapped object
     */
    public <T> T as(Class<T> type) {
        if (type == null) {
            throw new NullPointerException("Target type cannot be null");
        }

        if (isScalarType(type)) {
            Object value = convertValue(values.isEmpty() ? null : values.get(0), type);
            @SuppressWarnings("unchecked")
            T result = (T) value;
            return result;
        }

        try {
            if (type.isRecord()) {
                RecordComponent[] components = type.getRecordComponents();
                Class<?>[] parameterTypes = new Class<?>[components.length];
                Object[] arguments = new Object[components.length];

                for (int i = 0; i < components.length; i++) {
                    RecordComponent component = components[i];
                    parameterTypes[i] = component.getType();
                    arguments[i] = convertValue(findValue(component.getName(), i), parameterTypes[i]);
                }

                Constructor<T> constructor = type.getDeclaredConstructor(parameterTypes);
                constructor.setAccessible(true);
                return constructor.newInstance(arguments);
            }

            Constructor<T> constructor = type.getDeclaredConstructor();
            constructor.setAccessible(true);
            T instance = constructor.newInstance();
            mapFields(type, instance);
            mapSetters(type, instance);
            return instance;
        } catch (CsvParseException e) {
            throw e;
        } catch (ReflectiveOperationException e) {
            throw new CsvParseException("Failed to map CSV row to " + type.getName(), e);
        }
    }

    private String findValue(String name, int position) {
        if (!headerIndex.isEmpty()) {
            String normalizedName = normalize(name);
            for (Map.Entry<String, Integer> entry : headerIndex.entrySet()) {
                if (normalize(entry.getKey()).equals(normalizedName)) {
                    return get(entry.getValue());
                }
            }
        }
        return position >= 0 && position < values.size() ? values.get(position) : null;
    }

    private <T> void mapFields(Class<?> type, T instance) throws ReflectiveOperationException {
        int position = 0;
        for (Class<?> current = type; current != null && current != Object.class; current = current.getSuperclass()) {
            for (Field field : current.getDeclaredFields()) {
                if (java.lang.reflect.Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                String value = findValue(field.getName(), headerIndex.isEmpty() ? position : -1);
                if (value != null) {
                    field.setAccessible(true);
                    field.set(instance, convertValue(value, field.getType()));
                }
                position++;
            }
        }
    }

    private <T> void mapSetters(Class<?> type, T instance) throws ReflectiveOperationException {
        int position = 0;
        for (Method method : type.getMethods()) {
            if (!method.getName().startsWith("set") || method.getParameterCount() != 1
                    || method.getReturnType() != void.class) {
                continue;
            }
            String memberName = Character.toLowerCase(method.getName().charAt(3))
                    + method.getName().substring(4);
            String value = findValue(memberName, headerIndex.isEmpty() ? position : -1);
            if (value != null) {
                method.invoke(instance, convertValue(value, method.getParameterTypes()[0]));
            }
            position++;
        }
    }

    private static String normalize(String name) {
        if (name == null) {
            return "";
        }
        return name.replaceAll("[^A-Za-z0-9]", "").toLowerCase();
    }

    private Object convertValue(String value, Class<?> targetType) {
        if (targetType == String.class) {
            return value;
        }
        if (value == null || value.isBlank()) {
            if (targetType == boolean.class) return false;
            if (targetType == char.class) return '\0';
            if (targetType == byte.class) return (byte) 0;
            if (targetType == short.class) return (short) 0;
            if (targetType == int.class) return 0;
            if (targetType == long.class) return 0L;
            if (targetType == float.class) return 0f;
            if (targetType == double.class) return 0d;
            return null;
        }

        String trimmed = value.trim();
        try {
            if (targetType == int.class || targetType == Integer.class) return Integer.valueOf(trimmed);
            if (targetType == long.class || targetType == Long.class) return Long.valueOf(trimmed);
            if (targetType == double.class || targetType == Double.class) return Double.valueOf(trimmed);
            if (targetType == float.class || targetType == Float.class) return Float.valueOf(trimmed);
            if (targetType == short.class || targetType == Short.class) return Short.valueOf(trimmed);
            if (targetType == byte.class || targetType == Byte.class) return Byte.valueOf(trimmed);
            if (targetType == boolean.class || targetType == Boolean.class) {
                if (!trimmed.equalsIgnoreCase("true") && !trimmed.equalsIgnoreCase("false")) {
                    throw new IllegalArgumentException("Expected true or false");
                }
                return Boolean.valueOf(trimmed);
            }
            if (targetType == char.class || targetType == Character.class) {
                return trimmed.charAt(0);
            }
            if (targetType == UUID.class) return UUID.fromString(trimmed);
            if (targetType.isEnum()) {
                @SuppressWarnings({"rawtypes", "unchecked"})
                Object enumValue = Enum.valueOf((Class) targetType, trimmed);
                return enumValue;
            }
        } catch (RuntimeException e) {
            throw new CsvParseException("Cannot convert CSV value '" + value
                    + "' to " + targetType.getName(), e);
        }
        return value;
    }

    private static boolean isScalarType(Class<?> type) {
        return type == String.class
                || type.isPrimitive()
                || Number.class.isAssignableFrom(type)
                || type == Boolean.class
                || type == Character.class
                || type == UUID.class
                || type.isEnum();
    }
}
