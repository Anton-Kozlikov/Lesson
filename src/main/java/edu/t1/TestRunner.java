package edu.t1;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.*;


public class TestRunner {
    public static Map<TestResult, List<MyTest>> runTests(Class<?> cl) throws BadTestClassError, InvocationTargetException, IllegalAccessException {
        Map<TestResult, List<MyTest>> results = new HashMap<>();

        //Инициализация списков для каждого типа результата
        for (TestResult tr : TestResult.values()) {
            results.put(tr, new ArrayList<>());
        }

        // Пробуем создать объект класс MyTest
        try {
            cl.getDeclaredConstructor().newInstance();
        } catch (Exception e) {
            throw new BadTestClassError("Невозможно создать объект класса MyTest: " + e.getMessage());
        }

        // Блок проверок
        for (Method method : cl.getDeclaredMethods()) {
            if (method.isAnnotationPresent(Test.class) | method.isAnnotationPresent(BeforeEach.class) | method.isAnnotationPresent(AfterEach.class)) {
                if (Modifier.isStatic(method.getModifiers())) {
                    throw new BadTestClassError("Аннотация добавлена к статическому методу: " + method.getName());
                }
            } else if (method.isAnnotationPresent(BeforeSuite.class) | method.isAnnotationPresent(AfterSuite.class)) {
                if (!Modifier.isStatic(method.getModifiers())) {
                    throw new BadTestClassError("Аннотация добавлена к объектному методу: " + method.getName());
                }
            }
        }

        MyTest test = new MyTest();
        List<Method> testMethods = new ArrayList<>();

        // Добавляем тестовые методы в List
        for (Method method : cl.getDeclaredMethods()) {
            if (method.isAnnotationPresent(Test.class)) {
                testMethods.add(method);
            }
        }

        // Сортировка тестовых методов
        testMethods.sort(Comparator
                .comparingInt((Method m) -> m.getAnnotation(Test.class).priority())
                .thenComparing(m -> { // Затем по имени
                    Test annotation = m.getAnnotation(Test.class);
                    return annotation.name().isEmpty() ? m.getName() : annotation.name();
                }));

        System.out.println("<<<Выполнение тестов>>>");

        // Поиск и выполнение @BeforeSuite
        for (Method method : cl.getDeclaredMethods()) {
            if (method.isAnnotationPresent(BeforeSuite.class)) {
                method.invoke(test);
                System.out.println("Выполнился метод : " + method.getName());
            }
        }

        // Поиск и выполнение @Test с учетом @Disabled, @BeforeEach, @AfterEach
        for (Method method : testMethods) {
            if (method.isAnnotationPresent(Test.class)) {
                // Выполнение @BeforeEach
                for (Method beforeEachMethod : cl.getDeclaredMethods()) {
                    if (beforeEachMethod.isAnnotationPresent(BeforeEach.class)) {
                        beforeEachMethod.invoke(test);
                        System.out.println("Выполнился метод : " + beforeEachMethod.getName());
                    }
                }

                // Выполнение @Test
                Test anno = method.getAnnotation(Test.class);
                String testName = anno.name().isEmpty() ? method.getName() : anno.name();
                test.setTestName(testName);

                if (method.isAnnotationPresent(Disabled.class)) {
                    test.setTestResult(TestResult.Skipped);
                    test.setException(null);
                    System.out.println("Тест " + test.getTestName() + "----->>> " + test.getTestResult());
                    results.get(test.getTestResult()).add(test);
                    continue;
                }

                try {
                    method.invoke(test);
                    test.setTestResult(TestResult.Success);
                    test.setException(null);
                    System.out.println("Тест " + test.getTestName() + "----->>> " + test.getTestResult());
                    results.get(test.getTestResult()).add(test);
                } catch (InvocationTargetException e) {
                    if (e.getTargetException() instanceof TestAssertionError) {
                        test.setTestResult(TestResult.Failed);
                        test.setException(e.getTargetException());
                        System.out.println("Тест " + test.getTestName() + "----->>> " + test.getTestResult());
                        results.get(test.getTestResult()).add(test);
                    } else {
                        test.setTestResult(TestResult.Error);
                        test.setException(e.getTargetException());
                        System.out.println("Тест " + test.getTestName() + "----->>> " + test.getTestResult());
                        results.get(test.getTestResult()).add(test);
                    }
                } catch (Exception e) {
                    test.setTestResult(TestResult.Error);
                    test.setException(e);
                    System.out.println("Тест " + test.getTestName() + " упал с исключением " + e.getCause().getMessage());
                }

                // Выполнение @AfterEach
                for (Method afterEachMethod : cl.getDeclaredMethods()) {
                    if (afterEachMethod.isAnnotationPresent(AfterEach.class)) {
                        afterEachMethod.invoke(test);
                        System.out.println("Выполнился метод : " + afterEachMethod.getName());
                    }
                }
            }
        }

        // Поиск и выполнение @AfterSuite
        for (Method method : cl.getDeclaredMethods()) {
            if (method.isAnnotationPresent(AfterSuite.class)) {
                method.invoke(test);
                System.out.println("Выполнился метод : " + method.getName());
            }
        }

        System.out.println("*****************************");

        return results;
    }


}
