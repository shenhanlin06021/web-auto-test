package utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

/**
 * 配置读取器类，用于从不同环境配置文件中读取属性。
 * 支持 dev、qa 和 prod 环境。
 */
public class ConfigReader {
    private static final Logger logger = LogManager.getLogger(ConfigReader.class);
    private static Properties properties;
    private static final String DEFAULT_ENV = "dev";

    static {
        loadConfig();
    }

    /**
     * 根据系统属性中指定的环境加载配置文件。
     */
    private static void loadConfig() {
        String env = System.getProperty("environment", DEFAULT_ENV);
        String configFile = "config-" + env + ".properties";
        
        properties = new Properties();
        try {
            FileInputStream fis = new FileInputStream(configFile);
            properties.load(fis);
            logger.info("Loaded configuration for environment: {}", env);
        } catch (IOException e) {
            logger.error("Failed to load configuration file: {}", configFile, e);
            throw new RuntimeException("Failed to load configuration file: " + configFile, e);
        }
    }

    /**
     * 从配置中获取属性值。
     *
     * @param key 属性键
     * @return 属性值
     */
    public static String getProperty(String key) {
        String value = properties.getProperty(key);
        if (value == null) {
            logger.warn("Property not found: {}", key);
            return null;
        }
        
        // 处理环境变量占位符，如 ${env.VAR_NAME}
        if (value.startsWith("${env.") && value.endsWith("}")) {
            String envVar = value.substring(6, value.length() - 1);
            String envValue = System.getenv(envVar);
            if (envValue != null) {
                return envValue;
            } else {
                logger.warn("Environment variable not found: {}", envVar);
                return null;
            }
        }
        
        return value;
    }

    /**
     * 获取整数类型的属性值。
     *
     * @param key 属性键
     * @return 整数类型的属性值
     */
    public static int getIntProperty(String key) {
        String value = getProperty(key);
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            logger.error("Failed to parse property as integer: {}", key, e);
            throw new RuntimeException("Failed to parse property as integer: " + key, e);
        }
    }

    /**
     * 获取布尔类型的属性值。
     *
     * @param key 属性键
     * @return 布尔类型的属性值
     */
    public static boolean getBooleanProperty(String key) {
        String value = getProperty(key);
        return Boolean.parseBoolean(value);
    }
    
    /**
     * 从配置中获取属性值，如果未找到则返回默认值。
     *
     * @param key 属性键
     * @param defaultValue 如果未找到属性时返回的默认值
     * @return 属性值或默认值（如果未找到）
     */
    public static String getProperty(String key, String defaultValue) {
        String value = getProperty(key);
        return value != null ? value : defaultValue;
    }
    
    /**
     * 获取双精度浮点数类型的属性值。
     *
     * @param key 属性键
     * @return 双精度浮点数类型的属性值
     */
    public static double getDoubleProperty(String key) {
        String value = getProperty(key);
        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException e) {
            logger.error("Failed to parse property as double: {}", key, e);
            throw new RuntimeException("Failed to parse property as double: " + key, e);
        }
    }
    
    /**
     * 获取双精度浮点数类型的属性值，如果未找到则返回默认值。
     *
     * @param key 属性键
     * @param defaultValue 如果未找到属性或无法解析时返回的默认值
     * @return 双精度浮点数类型的属性值或默认值
     */
    public static double getDoubleProperty(String key, double defaultValue) {
        String value = getProperty(key);
        if (value == null) {
            return defaultValue;
        }
        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException e) {
            logger.warn("Failed to parse property as double: {}, using default value: {}", key, defaultValue);
            return defaultValue;
        }
    }
    
    /**
     * 获取整数类型的属性值，如果未找到则返回默认值。
     *
     * @param key 属性键
     * @param defaultValue 如果未找到属性或无法解析时返回的默认值
     * @return 整数类型的属性值或默认值
     */
    public static int getIntProperty(String key, int defaultValue) {
        String value = getProperty(key);
        if (value == null) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            logger.warn("Failed to parse property as integer: {}, using default value: {}", key, defaultValue);
            return defaultValue;
        }
    }
    
    /**
     * 获取布尔类型的属性值，如果未找到则返回默认值。
     *
     * @param key 属性键
     * @param defaultValue 如果未找到属性时返回的默认值
     * @return 布尔类型的属性值或默认值
     */
    public static boolean getBooleanProperty(String key, boolean defaultValue) {
        String value = getProperty(key);
        if (value == null) {
            return defaultValue;
        }
        return Boolean.parseBoolean(value);
    }
}
