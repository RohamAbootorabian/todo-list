package ir.aut.todo.diagrams;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.RecordComponent;
import java.lang.reflect.Type;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Writes the members of a class the way the class diagrams do.
 *
 * <p>Left out are private methods, constants, constructors, and what every record has
 * without saying so. Run as a program, it prints the text for the classes named as
 * arguments, ready to paste into a diagram.
 */
final class ClassText {

    private static final Set<String> FROM_OBJECT = Set.of("equals", "hashCode", "toString");

    private ClassText() {
    }

    public static void main(String[] args) throws ClassNotFoundException {
        for (String name : args) {
            System.out.println(name);
            membersOf(Class.forName(name)).forEach(line -> System.out.println("  " + line));
        }
    }

    static Set<String> membersOf(Class<?> type) {
        Set<String> lines = new TreeSet<>(Comparator.naturalOrder());
        for (Field field : type.getDeclaredFields()) {
            if (field.isEnumConstant()) {
                lines.add(field.getName());
            } else if (!Modifier.isStatic(field.getModifiers()) && !field.isSynthetic()) {
                lines.add(visibility(field.getModifiers()) + field.getName() + ": "
                        + write(field.getGenericType()));
            }
        }
        for (Method method : type.getDeclaredMethods()) {
            if (isDrawn(type, method)) {
                lines.add(visibility(method.getModifiers())
                        + (Modifier.isStatic(method.getModifiers()) ? "{static} " : "")
                        + method.getName() + "("
                        + Arrays.stream(method.getGenericParameterTypes())
                                .map(ClassText::write).collect(Collectors.joining(", "))
                        + "): " + write(method.getGenericReturnType()));
            }
        }
        return lines;
    }

    /** The project's own types that the constructors of a class ask for. */
    static Set<String> dependenciesOf(Class<?> type) {
        return Arrays.stream(type.getDeclaredConstructors())
                .filter(constructor -> !Modifier.isPrivate(constructor.getModifiers()))
                .map(Constructor::getGenericParameterTypes)
                .flatMap(Arrays::stream)
                .flatMap(ClassText::parts)
                .filter(part -> part.getName().startsWith("ir.aut.todo"))
                .map(Class::getSimpleName)
                .collect(Collectors.toCollection(TreeSet::new));
    }

    private static Stream<Class<?>> parts(Type type) {
        if (type instanceof ParameterizedType generic) {
            return Arrays.stream(generic.getActualTypeArguments()).flatMap(ClassText::parts);
        }
        return Stream.of((Class<?>) type);
    }

    private static boolean isDrawn(Class<?> type, Method method) {
        boolean enumBuiltIn = type.isEnum()
                && Set.of("values", "valueOf").contains(method.getName());
        boolean accessor = type.isRecord() && Arrays.stream(type.getRecordComponents())
                .map(RecordComponent::getName).anyMatch(method.getName()::equals);
        return !Modifier.isPrivate(method.getModifiers()) && !method.isSynthetic()
                && !FROM_OBJECT.contains(method.getName()) && !enumBuiltIn && !accessor;
    }

    private static String visibility(int modifiers) {
        if (Modifier.isPublic(modifiers)) {
            return "+ ";
        }
        return Modifier.isPrivate(modifiers) ? "- " : "~ ";
    }

    private static String write(Type type) {
        if (type instanceof ParameterizedType generic) {
            return ((Class<?>) generic.getRawType()).getSimpleName() + "<"
                    + Arrays.stream(generic.getActualTypeArguments())
                            .map(ClassText::write).collect(Collectors.joining(", ")) + ">";
        }
        return ((Class<?>) type).getSimpleName();
    }
}
