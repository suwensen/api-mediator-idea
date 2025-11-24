package io.github.luons.idea.config;

import com.intellij.openapi.components.PersistentStateComponent;
import com.intellij.openapi.components.State;
import com.intellij.openapi.components.Storage;
import com.intellij.openapi.project.Project;
import org.jdom.Element;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/*
@State(name = "EnvVariablesConfig", storages = @Storage(".api-mediator_env.xml"))
*/
/*@State(
        name = "EnvVariablesConfig",
        storages = @Storage(value = "env_variables.xml", file = StoragePathMacros.PROJECT_CONFIG_DIR + "/env_variables.xml")
)*/
@State(name = "EnvVariablesConfig", storages = @Storage(".api-mediator_env.xml"))
public class ProjectConfigService implements PersistentStateComponent<Element> {

    private static final String ENV_ELEMENT_KEY = "env_variables";

    private final Map<String, String> envVariables = new LinkedHashMap<>();

    public static ProjectConfigService getInstance(Project project) {
        return project.getService(ProjectConfigService.class);
    }

    @Override
    public @Nullable Element getState() {
        Element root = new Element("EnvVariables");
        envVariables.forEach((key, value) -> root.addContent(new Element(ENV_ELEMENT_KEY)
                .setAttribute("name", key)
                .setAttribute("value", value)));
        return root;
    }

    @Override
    public void loadState(@NotNull Element root) {
        envVariables.clear();
        for (Element element : root.getChildren(ENV_ELEMENT_KEY)) {
            envVariables.put(element.getAttributeValue("name"), element.getAttributeValue("value"));
        }
    }

    public void putVariable(String key, String value) {
        envVariables.put(key, value);
    }

    public Map<String, String> getVariables() {
        return Collections.unmodifiableMap(envVariables);
    }
}

