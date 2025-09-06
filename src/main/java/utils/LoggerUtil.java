package utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.ThreadContext;

/**
 * 使用 Log4j2 进行日志记录的工具类。
 * 提供不同级别的日志记录方法和上下文管理。
 */
public class LoggerUtil {
    private static final String DEFAULT_TEST_NAME = "UnknownTest";
    private static final String TEST_NAME_KEY = "testName";
    private static final String TEST_CLASS_KEY = "testClass";
    
    /**
     * 获取指定类的日志记录器。
     *
     * @param clazz 要获取日志记录器的类
     * @return Logger 实例
     */
    public static Logger getLogger(Class<?> clazz) {
        return LogManager.getLogger(clazz);
    }
    
    /**
     * 设置当前测试的日志上下文。
     * 此信息将包含在日志条目中。
     *
     * @param testClass 测试类名称
     * @param testName 测试方法名称
     */
    public static void setTestContext(String testClass, String testName) {
        ThreadContext.put(TEST_CLASS_KEY, testClass);
        ThreadContext.put(TEST_NAME_KEY, testName);
    }
    
    /**
     * 在测试完成后清除测试上下文。
     */
    public static void clearTestContext() {
        ThreadContext.remove(TEST_CLASS_KEY);
        ThreadContext.remove(TEST_NAME_KEY);
        ThreadContext.clearAll();
    }
    
    /**
     * 从上下文中获取当前测试名称。
     *
     * @return 当前测试名称，如果未设置则返回默认值
     */
    public static String getCurrentTestName() {
        String testName = ThreadContext.get(TEST_NAME_KEY);
        return testName != null ? testName : DEFAULT_TEST_NAME;
    }
    
    /**
     * 记录测试开始。
     *
     * @param logger Logger 实例
     * @param testClass 测试类名称
     * @param testName 测试方法名称
     */
    public static void logTestStart(Logger logger, String testClass, String testName) {
        setTestContext(testClass, testName);
        logger.info("========== TEST STARTED: {} - {} ==========", testClass, testName);
    }
    
    /**
     * 记录测试结束。
     *
     * @param logger Logger 实例
     * @param testClass 测试类名称
     * @param testName 测试方法名称
     * @param status 测试状态（PASSED/FAILED/SKIPPED）
     */
    public static void logTestEnd(Logger logger, String testClass, String testName, String status) {
        logger.info("========== TEST {}: {} - {} ==========", status, testClass, testName);
        clearTestContext();
    }
    
    /**
     * 记录测试执行中的步骤。
     *
     * @param logger Logger 实例
     * @param stepDescription 步骤描述
     */
    public static void logStep(Logger logger, String stepDescription) {
        logger.info("STEP: {}", stepDescription);
    }
    
    /**
     * 记录测试执行期间执行的操作。
     *
     * @param logger Logger 实例
     * @param action 操作描述
     * @param element 执行操作的元素
     */
    public static void logAction(Logger logger, String action, String element) {
        logger.info("ACTION: {} on {}", action, element);
    }
    
    /**
     * 记录测试执行期间的断言。
     *
     * @param logger Logger 实例
     * @param assertion 断言描述
     * @param expected 期望值
     * @param actual 实际值
     */
    public static void logAssertion(Logger logger, String assertion, Object expected, Object actual) {
        logger.info("ASSERTION: {} - Expected: [{}], Actual: [{}]", assertion, expected, actual);
    }
    
    /**
     * 使用自定义消息记录异常。
     *
     * @param logger Logger 实例
     * @param message 自定义消息
     * @param e 发生的异常
     */
    public static void logException(Logger logger, String message, Throwable e) {
        logger.error("EXCEPTION: {} - {}: {}", message, e.getClass().getSimpleName(), e.getMessage(), e);
    }
    
    /**
     * 记录警告消息。
     *
     * @param logger Logger 实例
     * @param message 警告消息
     */
    public static void logWarning(Logger logger, String message) {
        logger.warn("WARNING: {}", message);
    }
    
    /**
     * 记录调试消息。
     *
     * @param logger Logger 实例
     * @param message 调试消息
     */
    public static void logDebug(Logger logger, String message) {
        logger.debug("DEBUG: {}", message);
    }
    
    /**
     * 记录追踪消息。
     *
     * @param logger Logger 实例
     * @param message 追踪消息
     */
    public static void logTrace(Logger logger, String message) {
        logger.trace("TRACE: {}", message);
    }
}