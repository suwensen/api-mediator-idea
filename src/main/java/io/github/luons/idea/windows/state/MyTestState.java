package io.github.luons.idea.windows.state;

import com.intellij.openapi.components.*;
import com.intellij.util.xmlb.XmlSerializerUtil;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;


@Service
@State(name = "MyTestState",storages = {
        @Storage(value = "lilicode-demo-state.xml")
})
public final class MyTestState implements PersistentStateComponent<MyTestState> {

    private String data;

    @Nullable
    @Override
    public MyTestState getState() {
        return this;
    }

    @Override
    public void loadState(@NotNull MyTestState state) {
        XmlSerializerUtil.copyBean(state, this);
    }

    public String getData() {
        return data;
    }

    public void setData(String data) {
        this.data = data;
    }
}
