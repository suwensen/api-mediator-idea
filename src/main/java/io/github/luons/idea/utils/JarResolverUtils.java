package io.github.luons.idea.utils;

import com.intellij.openapi.project.Project;
import com.intellij.openapi.module.Module;
import com.intellij.openapi.module.ModuleManager;
import com.intellij.openapi.roots.ModuleRootManager;
import com.intellij.openapi.roots.OrderEntry;
import com.intellij.openapi.roots.OrderRootType;
import com.intellij.openapi.vfs.VirtualFile;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.StringUtils;

import java.lang.reflect.Field;
import java.io.File;
import java.io.IOException;
import java.net.*;
import java.util.*;
import java.util.jar.JarFile;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * IDEA插件开发工具类：用于加载项目依赖JAR中的类并获取字段名
 */
public class JarResolverUtils {

    /**
     * pattern
     */
    private static final Pattern pattern = Pattern.compile("^(.*?\\.jar)");

    /**
     * 获取所有目标类的所有类
     *
     * @param jarFilePathMap 目标JAR文件路径和类名
     * @return Map
     */
    public static Map<String, Class<?>> getReflectClassMap(Map<String, List<String>> jarFilePathMap) {
        return getReflectClassMap(jarFilePathMap, null);
    }

    /**
     * 获取指定目标类的所有类
     *
     * @param targetClassName 目标类名
     * @param jarFilePathMap  目标JAR文件路径和类名
     * @return Map
     */
    public static Map<String, Class<?>> getReflectClassMap(Map<String, List<String>> jarFilePathMap, String targetClassName) {
        if (MapUtils.isEmpty(jarFilePathMap)) {
            return new HashMap<>();
        }
        Map<String, Class<?>> classMap = new HashMap<>();
        for (Map.Entry<String, List<String>> entry : jarFilePathMap.entrySet()) {
            File targetJarFile = new File(entry.getKey());
            if (targetJarFile.isFile() && targetJarFile.exists()) {
                try {
                    ClassLoader projectClassLoader = createProjectClassLoader(new URL[]{targetJarFile.toURI().toURL()}, null);
                    for (String className : entry.getValue()) {
                        try {
                            Class<?> clazz = Class.forName(className, true, projectClassLoader);
                            classMap.put(className, clazz);
                            String[] name = className.split("\\.");
                            classMap.put(name[name.length - 1], clazz);
                            /*List<String> fieldNames = new ArrayList<>();
                            Field[] fields = clazz.getDeclaredFields(); // 包含私有字段
                            for (Field field : fields) {
                                fieldNames.add(field.getName());
                            }
                            System.out.println("类名：" + className + "，字段名：" + fieldNames);*/
                            if (StringUtils.isNotBlank(targetClassName) && targetClassName.equals(className)) {
                                break;
                            }
                        } catch (ClassNotFoundException e) {
                            System.err.println("类未找到：" + className + "，请检查类路径或依赖项。");
                        } catch (NoClassDefFoundError e) {
                            System.err.println("类定义未找到：" + className + "，可能缺少依赖项。");
                        } catch (UnsupportedClassVersionError e) {
                            System.err.println("Java 版本不兼容：" + className + "，请升级运行时环境或使用兼容版本的依赖项。");
                        } catch (Exception e) {
                            System.err.println("加载类失败：" + className + "，原因：" + e.getMessage());
                        }
                    }
                } catch (Exception e) {
                    System.err.println("处理异常：" + e.getMessage());
                }
            }
        }
        return classMap;
    }

    /**
     * 获取目标类的所有字段名
     *
     * @param project         当前项目实例（不可为null）
     * @param targetClassName 目标类全限定名（如：com.example.TargetClass）
     * @return Map
     */
    public static Map<String, Class<?>> getReflectClassMap(Project project, String targetClassName) {
        if (project == null || targetClassName == null || targetClassName.trim().isEmpty()) {
            return new HashMap<>();
        }
        Map<String, Class<?>> classMap = new HashMap<>();
        try {
            // 1. 收集项目所有模块的类路径
            List<URL> classpathUrls = getAllModulesClasspathUrls(project);
            if (classpathUrls.isEmpty()) {
                return classMap;
            }
            // 2. 检查目标类是否存在于类路径的某个JAR中
            File targetJarFile = findJarContainingClass(classpathUrls, targetClassName);
            if (targetJarFile == null) {
                return classMap;
            }
            // 3. 构建类加载器（基于项目类路径，避免插件类加载器干扰）
            URL[] urls = classpathUrls.toArray(new URL[0]);
            ClassLoader projectClassLoader = createProjectClassLoader(urls, null);
            // 4. 加载类并反射获取字段
            Class<?> targetClass = Class.forName(targetClassName, true, projectClassLoader);
            classMap.put(targetClassName, targetClass);
            /*List<String> fieldNames = new ArrayList<>();
            Field[] fields = targetClass.getDeclaredFields(); // 包含私有字段
            for (Field field : fields) {
                fieldNames.add(field.getName());
            }*/
        } catch (Exception e) {
            System.err.println("处理异常：" + e.getMessage());
        }
        return classMap;
    }

    /**
     * 获取Jar文件路径
     *
     * @param jarFullPath jarFullPath
     * @return String
     */
    public static String findJarFilePath(String jarFullPath) {
        Matcher matcher = pattern.matcher(jarFullPath);
        if (matcher.find()) {
            return matcher.group(1);
        }
        return null;
    }

    /**
     * 收集项目所有模块的类路径URL
     *
     * @param project project
     * @return List
     * @throws MalformedURLException MalformedURLException
     */
    private static List<URL> getAllModulesClasspathUrls(Project project) throws MalformedURLException {
        List<URL> allUrls = new ArrayList<>();
        Module[] modules = ModuleManager.getInstance(project).getModules();
        for (Module module : modules) {
            allUrls.addAll(getModuleClasspathUrls(module));
        }
        return allUrls;
    }

    /**
     * 获取单个模块的类路径URL
     *
     * @param module module
     * @return List
     * @throws MalformedURLException MalformedURLException
     */
    private static List<URL> getModuleClasspathUrls(Module module) throws MalformedURLException {
        List<URL> urls = new ArrayList<>();
        ModuleRootManager rootManager = ModuleRootManager.getInstance(module);
        OrderEntry[] orderEntries = rootManager.getOrderEntries();
        for (OrderEntry entry : orderEntries) {
            for (VirtualFile file : entry.getFiles(OrderRootType.CLASSES)) {
                String filePath = findJarFilePath(file.getPath());
                if (StringUtils.isNotBlank(filePath)) {
                    urls.add(new File(filePath).toURI().toURL());
                }
            }
        }
        return urls;
    }

    /**
     * 查找包含目标类的JAR文件
     *
     * @param classpathUrls   类路径URL列表
     * @param targetClassName 目标类全限定名
     * @return 包含目标类的JAR文件（未找到返回null）
     */
    private static File findJarContainingClass(List<URL> classpathUrls, String targetClassName) {
        String classPathInJar = targetClassName.replace('.', '/') + ".class";
        for (URL url : classpathUrls) {
            try {
                File file = new File(url.toURI());
                if (file.isFile() && StringUtils.isNotBlank(findJarFilePath(file.getPath()))) {
                    if (isClassInJar(file, classPathInJar)) {
                        return file;
                    }
                }
            } catch (Exception e) {
                System.err.println("检查JAR失败：" + url.getFile() + "，原因：" + e.getMessage());
            }
        }
        return null;
    }

    /**
     * 检查JAR文件中是否包含目标类
     */
    private static boolean isClassInJar(File jarFile, String classPathInJar) {
        try (JarFile jar = new JarFile(jarFile)) {
            Enumeration<?> entries = jar.entries();
            while (entries.hasMoreElements()) {
                if (entries.nextElement().toString().equals(classPathInJar)) {
                    return true;
                }
            }
        } catch (IOException e) {
            System.err.println("读取JAR失败：" + jarFile.getName() + "，原因：" + e.getMessage());
        }
        return false;
    }

    /**
     * 创建项目类加载器
     *
     * @param urls urls
     * @return ClassLoader
     */
    public static ClassLoader createProjectClassLoader(URL[] urls, Map<String, Class<?>> classDataMap) {
        return new URLClassLoader(urls, null) {
            @Override
            protected Class<?> findClass(String name) throws ClassNotFoundException {
                try {
                    return super.findClass(name);
                } catch (ClassNotFoundException e) {
                    if (Objects.nonNull(classDataMap) && classDataMap.containsKey(name)) {
                        return classDataMap.get(name);
                    }
                    return ClassLoader.getSystemClassLoader().loadClass(name);
                }
            }
        };
    }

}
