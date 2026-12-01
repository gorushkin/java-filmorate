package ru.yandex.practicum.filmorate.model;

import lombok.Builder;
import lombok.Data;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import ru.yandex.practicum.filmorate.exception.ValidationException;

import java.time.LocalDate;

public class UserTest {
    TestCase[] datalist = {
            new TestCase("shouldFailToCreateUserWithInvalidEmail", TestCaseData.builder().email("invalidEmail").build()),
            new TestCase("shouldFailToCreateUserWithEmptyEmail", TestCaseData.builder().email("").build()),
            new TestCase("shouldFailToCreateUserWithEmptyLogin", TestCaseData.builder().login("").build()),
            new TestCase("shouldFailToCreateUserWithInvalidLogin", TestCaseData.builder().login("login with spaces").build()),
            new TestCase("shouldFailToCreateUserWithBirthdayInFuture", TestCaseData.builder().birthday(LocalDate.now().plusDays(1)).build()),
    };

    @Test
    public void shouldCreateUser() {
        TestCaseData data = TestCaseData.builder().build();
        User user = User.of(data.id, data.name, data.email, data.login, data.birthday);

        Assertions.assertEquals(data.id, user.getId());
        Assertions.assertEquals(data.name, user.getName());
        Assertions.assertEquals(data.email, user.getEmail());
        Assertions.assertEquals(data.login, user.getLogin());
        Assertions.assertEquals(data.birthday, user.getBirthday());
    }

    @Test
    public void shouldFailCreationUser() {
        for (TestCase testCase : datalist) {
            TestCaseData data = testCase.data;

            Assertions.assertThrows(
                    ValidationException.class,
                    () -> User.of(data.id, data.name, data.email, data.login, data.birthday),
                    testCase.name()
            );
        }
    }

    @Test
    public void shouldCreateUserWithEmptyName() {
        TestCaseData data = TestCaseData.builder().name("").build();
        User user = User.of(data.id, data.name, data.email, data.login, data.birthday);

        Assertions.assertEquals(data.login, user.getName());
    }

    @Test
    public void shouldAcceptBirthdayTodayAndUseLoginForBlankNameOnUpdate() {
        User user = User.of(1, "Name", "user@example.com", "login", LocalDate.now());

        user.updateUser("   ", "user@example.com", "newLogin", LocalDate.now());

        Assertions.assertEquals("newLogin", user.getName());
    }

    @Test
    void shouldUpdateUser() {
        TestCaseData data = TestCaseData.builder().build();
        User user = User.of(data.id, data.name, data.email, data.login, data.birthday);

        String newName = "newName";
        String newEmail = "newEmail@qwer.com";
        String newLogin = "newLogin";
        LocalDate newBirthday = LocalDate.now();

        user.updateUser(newName, newEmail, newLogin, newBirthday);

        Assertions.assertEquals(data.id, user.getId());
        Assertions.assertEquals(newName, user.getName());
        Assertions.assertEquals(newEmail, user.getEmail());
        Assertions.assertEquals(newLogin, user.getLogin());
        Assertions.assertEquals(newBirthday, user.getBirthday());
    }

    @Test
    public void shouldFailUpdatingUser() {
        TestCaseData initUserData = TestCaseData.builder().build();
        User user = User.of(initUserData.id, initUserData.name, initUserData.email, initUserData.login, initUserData.birthday);

        for (TestCase testCase : datalist) {
            TestCaseData data = testCase.data;

            Assertions.assertThrows(
                    ValidationException.class,
                    () -> user.updateUser(data.name, data.email, data.login, data.birthday),
                    testCase.name()
            );
        }
    }

    record TestCase(String name, TestCaseData data) {
    }

    @Data
    @Builder
    private static class TestCaseData {
        @Builder.Default
        long id = 15;

        @Builder.Default
        String name = "Ivan";

        @Builder.Default
        String email = "ivan@mail.ru";

        @Builder.Default
        String login = "ivan";

        @Builder.Default
        LocalDate birthday = LocalDate.of(1970, 1, 1);
    }
}
