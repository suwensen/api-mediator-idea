package io.github.luons.idea.utils;

import io.github.luons.docs.DocsConfig;
import io.github.luons.docs.DocsContext;
import io.github.luons.docs.doc.HtmlDocGenerator;
import io.github.luons.docs.node.ControllerNode;
import io.github.luons.docs.node.RequestNode;
import io.github.luons.docs.utils.ApiDataUtils;
import io.github.luons.idea.action.ApiGeneratorAction;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.deft.Obj;

import java.io.File;
import java.util.*;

public class ControllerDataUtils {

    private static DocsConfig getDocsConfig(String projectPath, String version) {
        DocsConfig config = new DocsConfig();
        config.setProjectPath(new File(projectPath).getAbsolutePath());
        config.setDocsPath(projectPath + "docs");
        config.addJavaSrcPath(projectPath + "src/main/java/");
        config.setApiVersion(version);
        String[] projectName = projectPath.split("/");
        List<String> listModules = ApiDataUtils.getModuleNames(new File(projectPath));
        if (!listModules.isEmpty()) {
            for (String module : listModules) {
                config.addJavaSrcPath(projectPath + module + "/src/main/java/");
            }
        }
        config.setProjectName(projectName[projectName.length - 1]);
        // config.addPlugin(new MarkdownDocPlugin());
        return config;
    }


    public static List<ControllerNode> getControllerNode(String projectPath, String controllerFile, String version, Map<String, Class<?>> classMap) {
        if (StringUtils.isBlank(controllerFile) || StringUtils.isBlank(projectPath)) {
            return new ArrayList<>();
        }
        projectPath = projectPath + File.separator;
        DocsConfig docsConfig = getDocsConfig(projectPath, version);
        docsConfig.setControllerNameFile(new File(controllerFile));
        // docsConfig.addJavaSrcPath(controllerFile.replaceAll("/[^/]*$", "/"));
        DocsContext.setJarClassMap(classMap);
        DocsContext.setJavaFileMap(ApiGeneratorAction.JAVA_FILE_CACHE);
        DocsContext.init(docsConfig);
        HtmlDocGenerator docGenerator = new HtmlDocGenerator();
        return docGenerator.getControllerNodeList();
    }

    public static RequestNode getControllerNode(String projectPath, String controllerFile, String methodName, String version) {
        List<ControllerNode> controllerNodeList = getControllerNode(projectPath, controllerFile, version, new HashMap<>());
        if (StringUtils.isBlank(methodName) || controllerNodeList.isEmpty()) {
            return null;
        }
        return controllerNodeList.stream().flatMap(controller -> controller.getRequestNodes().stream())
                .filter(requestNode -> methodName.equals(requestNode.getMethodName())).findFirst().orElse(null);
    }
}
