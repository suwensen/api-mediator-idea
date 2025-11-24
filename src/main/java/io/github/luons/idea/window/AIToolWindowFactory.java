package io.github.luons.idea.window;

import com.intellij.openapi.project.Project;
import com.intellij.openapi.wm.ToolWindow;
import com.intellij.openapi.wm.ToolWindowFactory;
import com.intellij.ui.content.Content;
import com.intellij.ui.content.ContentFactory;
import io.github.luons.idea.window.tool.AIToolWindow;
import org.jetbrains.annotations.NotNull;


public class AIToolWindowFactory implements ToolWindowFactory {
    @Override
    public void createToolWindowContent(@NotNull Project project, @NotNull ToolWindow toolWindow) {

        AIToolWindow aiToolWindow = new AIToolWindow(project);
        ContentFactory contentFactory = ContentFactory.getInstance();
        Content content = contentFactory.createContent(aiToolWindow.getContent(), "", false);
        toolWindow.getContentManager().addContent(content);

    }

}


