import java.io.File;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class ReverseUml {
    public static void main(String[] args) throws Exception {
        System.setOut(new java.io.PrintStream(new java.io.FileOutputStream(java.io.FileDescriptor.out), true, "UTF-8"));
        File dir = new File(args[0], args[1].replace('.', '/'));
        String[] files = dir.list((d, n) -> n.endsWith(".class") && !n.contains("$"));
        Arrays.sort(files);
        List<Class<?>> classes = new ArrayList<>();
        for (String f : files) {
            classes.add(Class.forName(args[1] + "." + f.substring(0, f.length() - 6)));
        }
        Set<String> own = new LinkedHashSet<>();
        for (Class<?> c : classes) {
            own.add(c.getSimpleName());
        }
        StringBuilder body = new StringBuilder();
        StringBuilder links = new StringBuilder();
        for (Class<?> c : classes) {
            String kind = c.isEnum() ? "enum" : Modifier.isAbstract(c.getModifiers()) ? "abstract class" : "class";
            body.append(kind).append(' ').append(c.getSimpleName()).append(" {\n");
            if (c.isEnum()) {
                for (Object o : c.getEnumConstants()) {
                    body.append("  ").append(o).append('\n');
                }
                body.append("}\n\n");
                continue;
            }
            Field[] fields = c.getDeclaredFields();
            for (Field f : fields) {
                if (f.isSynthetic()) {
                    continue;
                }
                String target = target(f.getGenericType(), own);
                if (target != null) {
                    boolean many = Collection.class.isAssignableFrom(f.getType());
                    links.append(c.getSimpleName()).append(" --> \"").append(many ? "*" : "0..1").append("\" ")
                         .append(target).append(" : ").append(f.getName()).append('\n');
                } else {
                    body.append("  ").append(vis(f.getModifiers())).append(Modifier.isStatic(f.getModifiers()) ? "{static} " : "")
                        .append(f.getName()).append(" : ").append(name(f.getGenericType())).append('\n');
                }
            }
            Constructor<?>[] ctors = c.getDeclaredConstructors();
            for (Constructor<?> k : ctors) {
                body.append("  ").append(vis(k.getModifiers())).append(c.getSimpleName()).append('(').append(params(k.getGenericParameterTypes())).append(")\n");
            }
            Method[] methods = c.getDeclaredMethods();
            Arrays.sort(methods, Comparator.comparing(Method::getName));
            for (Method m : methods) {
                if (m.isSynthetic()) {
                    continue;
                }
                int mod = m.getModifiers();
                body.append("  ").append(vis(mod)).append(Modifier.isStatic(mod) ? "{static} " : "").append(Modifier.isAbstract(mod) ? "{abstract} " : "")
                    .append(m.getName()).append('(').append(params(m.getGenericParameterTypes())).append(") : ").append(name(m.getGenericReturnType())).append('\n');
            }
            body.append("}\n\n");
            Class<?> sup = c.getSuperclass();
            if (sup != null && own.contains(sup.getSimpleName())) {
                links.append(sup.getSimpleName()).append(" <|-- ").append(c.getSimpleName()).append('\n');
            }
        }
        System.out.println("@startuml");
        System.out.println("skinparam classAttributeIconSize 0");
        System.out.println("skinparam linetype ortho");
        System.out.println("hide empty members");
        System.out.println("title Диаграмма классов, полученная обратным инжинирингом из кода (пакет " + args[1] + ")");
        System.out.println();
        System.out.print(body);
        System.out.print(links);
        System.out.println("@enduml");
    }

    private static String vis(int mod) {
        return Modifier.isPublic(mod) ? "+" : Modifier.isProtected(mod) ? "#" : Modifier.isPrivate(mod) ? "-" : "~";
    }

    private static String params(Type[] types) {
        StringBuilder sb = new StringBuilder();
        for (Type t : types) {
            if (sb.length() > 0) {
                sb.append(", ");
            }
            sb.append(name(t));
        }
        return sb.toString();
    }

    private static String name(Type t) {
        if (t instanceof ParameterizedType) {
            ParameterizedType p = (ParameterizedType) t;
            return ((Class<?>) p.getRawType()).getSimpleName() + "<" + params(p.getActualTypeArguments()) + ">";
        }
        return t instanceof Class ? ((Class<?>) t).getSimpleName() : t.getTypeName();
    }

    private static String target(Type t, Set<String> own) {
        if (t instanceof ParameterizedType) {
            for (Type a : ((ParameterizedType) t).getActualTypeArguments()) {
                String r = target(a, own);
                if (r != null) {
                    return r;
                }
            }
            return null;
        }
        if (t instanceof Class) {
            Class<?> c = (Class<?>) t;
            return own.contains(c.getSimpleName()) && !c.isEnum() ? c.getSimpleName() : null;
        }
        return null;
    }
}
