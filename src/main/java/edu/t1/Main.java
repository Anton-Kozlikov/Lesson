package edu.t1;

import java.lang.reflect.InvocationTargetException;

public class Main {
    public static void main(String[] args) throws BadTestClassError, InvocationTargetException, IllegalAccessException {
        Class<?> cl = MyTest.class;

        TestRunner.runTests(cl).forEach((k, v) -> System.out.println(k + "=" + v));
    }
}
