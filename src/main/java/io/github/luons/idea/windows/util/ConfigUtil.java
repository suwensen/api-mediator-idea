package io.github.luons.idea.windows.util;

import io.github.luons.idea.windows.datacenter.GlobalBus;

import java.util.Properties;

public class ConfigUtil {
    public static int getIntValue(String key){
        Properties configProperties = GlobalBus.configProperties;
        String property = configProperties.getProperty(key);
        if (property == null || property.trim().isEmpty()) {
            return 0;
        }
        return Integer.parseInt(property);
    }
}
