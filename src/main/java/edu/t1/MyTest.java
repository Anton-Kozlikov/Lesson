package edu.t1;

public class MyTest {
    private TestResult testResult;
    private String testName;
    private Throwable exception; // Для хранения упавшего исключения

    public MyTest() {
    }

    public MyTest(TestResult testResult, String testName, Throwable exception) {
        this.testResult = testResult;
        this.testName = testName;
        this.exception = exception;
    }

    public TestResult getTestResult() {
        return testResult;
    }
    //
    public void setTestResult(TestResult testResult) {
        this.testResult = testResult;
    }

    public String getTestName() {
        return testName;
    }

    public void setTestName(String testName) {
        this.testName = testName;
    }

    public Throwable getException() {
        return exception;
    }

    public void setException(Throwable exception) {
        this.exception = exception;
    }

    // Тесты
    @BeforeSuite
    public static void beforeSuite() {}

    @BeforeEach
    public void beforeEach() {}

    @AfterEach
    public void afterEach() {}

    @Test(name = "TEST_1", priority = 7)
    public void test1() {}

    @Test(priority = 10)
    public void test2() {}

    @Test
    public void test3() {}

    @Test
    @Disabled
    public void test4() {}

    @Test
    public void test5() {
        throw new TestAssertionError("Ошибка выполнения метода");
    }

    @Test
    public void test6() {
        throw new RuntimeException("Иная ошибка выполнения теста");
    }

    @AfterSuite
    public static void afterSuite() {}
}