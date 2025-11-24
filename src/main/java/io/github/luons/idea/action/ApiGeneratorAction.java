package io.github.luons.idea.action;

import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.actionSystem.CommonDataKeys;
import com.intellij.openapi.module.Module;
import com.intellij.openapi.module.ModuleUtilCore;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.psi.*;
import com.intellij.psi.search.GlobalSearchScope;
import io.github.luons.docs.node.ControllerNode;
import io.github.luons.idea.dialog.ApiGeneratorDialog;
import io.github.luons.idea.utils.ControllerDataUtils;
import io.github.luons.idea.utils.JarResolverUtils;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.File;
import java.lang.annotation.Annotation;
import java.lang.reflect.Method;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.*;

import static io.github.luons.idea.utils.JarResolverUtils.createProjectClassLoader;

public class ApiGeneratorAction extends AnAction {

    private static final List<String> EXCLUDE_PACKAGES = Arrays.asList(
            "java.", "javax.", "com.sun.", "jdk.", "org.jetbrains.", "org.intellij.",
            "org.apache.", "org.springframework.", "lombok.", "org.hibernate.", "org.junit.",
            "com.fasterxml.jackson", "com.google.", "org.slf4j.", "ch.qos.logback.", "org.apache.commons.",
            "lombok."
    );

    public static Map<String, File> JAVA_FILE_CACHE = new HashMap<>();

    @Override
    public void actionPerformed(@NotNull AnActionEvent event) {

        VirtualFile virFile = event.getData(CommonDataKeys.VIRTUAL_FILE);
        Project project = event.getProject();
        if (Objects.isNull(virFile)) {
            return;
        }
        List<ControllerNode> controllerNodeList = null;
        if (Objects.nonNull(project)) {
            PsiJavaFile javaFile = virFileToPsiJavaFile(project, virFile);
            Set<String> qualifiedClazzPaths = new LinkedHashSet<>();
            Map<String, List<String>> dependencyMap = findAllDependencies(project, javaFile, qualifiedClazzPaths);
            Map<String, Class<?>> classMap = JarResolverUtils.getReflectClassMap(dependencyMap);
            Map<String, Class<?>> controllerClass = getControllerClass(project, javaFile, qualifiedClazzPaths, classMap);
            if (controllerClass == null) {
                com.intellij.openapi.ui.Messages.showWarningDialog(project, "本服务需要依赖项目编译的文件，建议先手动编译项目。", "类加载失败");
                return;
            }
            classMap.putAll(controllerClass);
            controllerNodeList = ControllerDataUtils.getControllerNode(project.getBasePath(), virFile.getPath(), "v1", classMap);
        }
        ApiGeneratorDialog linerDialog = new ApiGeneratorDialog(project, (Objects.isNull(controllerNodeList) || controllerNodeList.isEmpty()) ? null : controllerNodeList.get(0));
        linerDialog.show();
    }

    public static PsiJavaFile virFileToPsiJavaFile(Project project, VirtualFile virFile) {
        if (project == null || virFile == null) {
            return null;
        }
        PsiFile psiFile = PsiManager.getInstance(project).findFile(virFile);
        if (!(psiFile instanceof PsiJavaFile)) {
            return null;
        }
        return (PsiJavaFile) psiFile;
    }

    private static Map<String, List<String>> findAllDependencies(Project project, PsiJavaFile javaFile, Set<String> clazzPaths) {
        Map<String, List<String>> result = new HashMap<>();
        if (Objects.isNull(javaFile)) {
            return result;
        }
        Set<String> dependencies = new HashSet<>();
        Set<String> jarPaths = new HashSet<>();
        if (Objects.isNull(javaFile.getImportList()) || javaFile.getImportList().getImportStatements().length == 0) {
            return result;
        }
        // 解析 import 语句
        for (PsiImportStatement importStatement : javaFile.getImportList().getImportStatements()) {
            String qualifiedName = importStatement.getQualifiedName();
            if (qualifiedName == null) {
                continue;
            }
            if (importStatement.isOnDemand()) {
                // 处理通配符导入
                //String packageName = qualifiedName.substring(0, qualifiedName.length() - 2); // 去掉 "*"
                PsiPackage psiPackage = JavaPsiFacade.getInstance(project).findPackage(qualifiedName);
                if (psiPackage != null) {
                    for (PsiClass psiClass : psiPackage.getClasses()) {
                        findDependencies(project, psiClass, dependencies, jarPaths, clazzPaths);
                    }
                }
            } else {
                // 处理普通导入
                PsiClass psiClass = JavaPsiFacade.getInstance(project).findClass(qualifiedName, GlobalSearchScope.allScope(project));
                if (psiClass != null) {
                    findDependencies(project, psiClass, dependencies, jarPaths, clazzPaths);
                }
            }
        }
        // 封装结果
        for (String className : dependencies) {
            PsiClass psiClass = JavaPsiFacade.getInstance(project).findClass(className, GlobalSearchScope.allScope(project));
            if (psiClass == null) {
                continue;
            }
            VirtualFile virtualFile = psiClass.getContainingFile().getVirtualFile();
            if (virtualFile == null) {
                continue;
            }
            String jarPath = JarResolverUtils.findJarFilePath(virtualFile.getPath());
            if (StringUtils.isNotBlank(jarPath)) {
                result.computeIfAbsent(jarPath, k -> new ArrayList<>()).add(className);
            }
        }

        return result;
    }

    private static void findDependencies(Project project, PsiClass psiClass, Set<String> dependencies, Set<String> jarPaths, Set<String> clazzPaths) {
        if (psiClass == null || dependencies.contains(psiClass.getQualifiedName())) {
            return;
        }
        String qualifiedName = psiClass.getQualifiedName();
        if (qualifiedName == null) {
            return;
        }
        // 1. 跳过通用依赖、跳过接口、注解、枚举
        if (!parsePsClass(qualifiedName, psiClass)) {
            return;
        }
        dependencies.add(qualifiedName);
        // 3. 获取类所在的 JAR 包路径
        VirtualFile virtualFile = psiClass.getContainingFile().getVirtualFile();
        if (virtualFile != null) {
            String jarPath = virtualFile.getPath();
            if (jarPath.contains(".jar")) {
                jarPaths.add(jarPath);
            } else {
                clazzPaths.add(qualifiedName);
                // 解析import语句并递归解析依赖
                PsiFile containingFile = psiClass.getContainingFile();
                if (containingFile instanceof PsiJavaFile javaFile) {
                    if (javaFile.getImportList() != null && javaFile.getImportList().getImportStatements().length > 0) {
                        String scrBasePath = jarPath.replaceAll((qualifiedName.trim().replace(("."), ("/")) + ".*"), "");
                        String fileKey = scrBasePath + qualifiedName;
                        if (!JAVA_FILE_CACHE.containsKey(fileKey)) {
                            JAVA_FILE_CACHE.put(fileKey, new File(virtualFile.getPath()));
                            for (PsiImportStatement importStatement : javaFile.getImportList().getImportStatements()) {
                                String importName = importStatement.getQualifiedName();
                                if (importName == null) {
                                    continue;
                                }
                                PsiClass importedClass = JavaPsiFacade.getInstance(project).findClass(importName, GlobalSearchScope.allScope(project));
                                if (parsePsClass(importName, psiClass)) {
                                    findDependencies(project, importedClass, dependencies, jarPaths, clazzPaths);
                                }
                            }
                        }
                    }
                }
            }
        }
        // 4. 递归查找依赖的其他类
        for (PsiClass referencedClass : psiClass.getSupers()) {
            findDependencies(project, referencedClass, dependencies, jarPaths, clazzPaths);
        }
        for (PsiMethod method : psiClass.getMethods()) {
            for (PsiClassType referencedClass : method.getThrowsList().getReferencedTypes()) {
                PsiClass resolvedClass = referencedClass.resolve();
                if (resolvedClass != null) {
                    findDependencies(project, resolvedClass, dependencies, jarPaths, clazzPaths);
                }
            }
        }
    }

    /**
     * 加载 Controller 类，确保所有 module 的 class 目录都加入 classpath
     */
    @Nullable
    public static Map<String, Class<?>> getControllerClass(Project project, PsiJavaFile javaFile, Set<String> qualifiedClazzPaths, Map<String, Class<?>> classMap) {
        String controllerName = javaFile.getName().replace(".java", "");
        String qualifiedName = javaFile.getPackageName() + "." + controllerName;
        List<URL> urlList = new ArrayList<>();
        Map<String, Class<?>> qualifiedClassMap = new HashMap<>();
        Module[] modules = com.intellij.openapi.module.ModuleManager.getInstance(project).getModules();
        for (Module module : modules) {
            String outputPath = com.intellij.openapi.compiler.CompilerPaths.getModuleOutputPath(module, false);
            if (outputPath != null) {
                try {
                    urlList.add(new File(outputPath).toURI().toURL());
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
        URL[] urls = urlList.toArray(new URL[0]);
        qualifiedClazzPaths.add(qualifiedName);
        for (String qualifiedClazzPath : qualifiedClazzPaths) {
            try {
                ClassLoader projectClassLoader = createProjectClassLoader(urls, classMap);
                Class<?> clazz = Class.forName(qualifiedClazzPath, false, projectClassLoader);
                qualifiedClassMap.put(qualifiedClazzPath, clazz);

                String[] name = qualifiedClazzPath.split("\\.");
                qualifiedClassMap.put(name[name.length - 1], clazz);
            } catch (Exception e) {
                //System.err.println("加载类失败: " + qualifiedClazzPath);
                e.printStackTrace();
            }
            //return loader.loadClass(qualifiedName);
            //return clazz;
        }
        return qualifiedClassMap;

    }

    private static boolean parsePsClass(String qualifiedName, PsiClass psiClass) {
        // 1. 跳过通用依赖
        for (String excludePackage : EXCLUDE_PACKAGES) {
            if (qualifiedName.startsWith(excludePackage)) {
                return false;
            }
        }
        // 2. 跳过接口、注解、枚举
        return !psiClass.isInterface() && !psiClass.isAnnotationType() && !psiClass.isEnum() ;//&& !psiClass.isRecord();
    }

}