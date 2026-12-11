package ru.yandex.practicum.filmorate.controller;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import ru.yandex.practicum.filmorate.dto.UserDTO;
import ru.yandex.practicum.filmorate.dto.UserUpdateDTO;
import ru.yandex.practicum.filmorate.model.User;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class UserControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldRejectNonNumericUserId() throws Exception {
        mockMvc.perform(get("/users/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details[0].field").value("userId"));
    }

    private UserDTO getUserDTO(int index) {
        return new UserDTO(
                index + "qwe@rty.com",
                index + "_login",
                index + "_Ivan",
                LocalDate.of(2014, 11, 7)
        );
    }

    private UserDTO getUserDTO(String prefix) {
        return new UserDTO(
                prefix + "qwe@rty.com",
                prefix + "_qwerty",
                prefix + "_Ivan",
                LocalDate.of(2014, 11, 7)
        );
    }

    private UserDTO getUserDTO() {
        return getUserDTO(0);
    }

    private List<UserDTO> getUserDTOs(int start, int count) {
        List<UserDTO> userDTOs = new ArrayList<>();

        for (int i = start; i < count + start; i++) {
            userDTOs.add(getUserDTO(i));
        }

        return userDTOs;
    }

    private List<UserDTO> getUserDTOs(int count) {
        return getUserDTOs(0, count);
    }

    @Test
    void shouldCreateUser() throws Exception {
        UserDTO dto = getUserDTO();

        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value(dto.name()))
                .andExpect(jsonPath("$.email").value(dto.email()))
                .andExpect(jsonPath("$.login").value(dto.login()))
                .andExpect(jsonPath("$.birthday").value(dto.birthday().toString()))
                .andExpect(jsonPath("$.id").isNumber());
    }

    @Test
    void shouldRejectCreateWithEmptyBody() throws Exception {
        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Invalid request body"));
    }

    @Test
    void shouldRejectUpdateWithEmptyBody() throws Exception {
        mockMvc.perform(put("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Invalid request body"));
    }

    @Test
    void shouldThrowValidationErrorWhenEmailIsEmpty() throws Exception {
        UserDTO dto = new UserDTO("", "qwerty", "Ivan", LocalDate.of(2014, 11, 7));

        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldThrowValidationErrorWhenLoginIsEmpty() throws Exception {
        UserDTO dto = new UserDTO("qwe@rty.com", "", "Ivan", LocalDate.of(2014, 11, 7));

        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldThrowValidationErrorWhenBirthdayIsInFuture() throws Exception {
        UserDTO dto = new UserDTO("qwe@rty.com", "qwerty", "Ivan", LocalDate.now().plusDays(1));

        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldThrowValidationErrorWhenEmailIsInvalid() throws Exception {
        UserDTO dto = new UserDTO("qwerty.com", "qwerty", "Ivan", LocalDate.of(2014, 11, 7));

        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldUpdateUser() throws Exception {
        UserDTO original = getUserDTO();
        User created = createUser(original);
        UserUpdateDTO updated = new UserUpdateDTO(created.getId(), "new@example.com", "newlogin", "Petr", LocalDate.of(2000, 1, 1));

        mockMvc.perform(put("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updated)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(created.getId()))
                .andExpect(jsonPath("$.email").value(updated.email()))
                .andExpect(jsonPath("$.login").value(updated.login()))
                .andExpect(jsonPath("$.name").value(updated.name()))
                .andExpect(jsonPath("$.birthday").value(updated.birthday().toString()));
    }

    @Test
    void shouldRejectUpdateWithSpacesInLogin() throws Exception {
        User created = createUser(new UserDTO("user@example.com", "login", "Name", LocalDate.of(2000, 1, 1)));
        UserUpdateDTO update = new UserUpdateDTO(created.getId(), "user@example.com", "invalid login",
                "Changed", LocalDate.of(2000, 1, 1));

        mockMvc.perform(put("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(update)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details[0].field").value("login"));

        mockMvc.perform(get("/users"))
                .andExpect(jsonPath("$[0].login").value("login"));
    }

    @Test
    void shouldRejectUpdateWithUnknownId() throws Exception {
        UserUpdateDTO dto = new UserUpdateDTO(9999L, "user@example.com", "login", "Name", LocalDate.of(2000, 1, 1));

        mockMvc.perform(put("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldRejectUpdateWithoutId() throws Exception {
        UserUpdateDTO dto = new UserUpdateDTO(null, "user@example.com", "login", "Name", LocalDate.of(2000, 1, 1));

        mockMvc.perform(put("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details[0].field").value("id"));
    }

    @Test
    void shouldGetUsers() throws Exception {
        UserDTO dto = getUserDTO();
        User created = createUser(dto);

        mockMvc.perform(get("/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].id").value(created.getId()))
                .andExpect(jsonPath("$[0].email").value(dto.email()))
                .andExpect(jsonPath("$[0].login").value(dto.login()));
    }

    @Test
    void shouldAddFriendSuccessfully() throws Exception {
        User user = createUser(getUserDTO());

        List<User> friends = createFriends(getUserDTOs(3), mockMvc);

        addFriendsToUser(user, friends, mockMvc);

        mockMvc.perform(get("/users/{id}/friends", user.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(friends.size()))
                .andExpect(jsonPath("$[*].id").value(
                        containsInAnyOrder(2, 3, 4)
                ));

        compareGettingFriendsResults(user,
                friends.stream()
                        .map(User::getId)
                        .toList(), mockMvc);
    }

    @Test
    void shouldRemoveUserFriendSuccessfully() throws Exception {
        User user = createUser(getUserDTO());

        List<User> friends = createFriends(getUserDTOs(3), mockMvc);
        addFriendsToUser(user, friends, mockMvc);

        User friendToDelete = friends.getFirst();

        mockMvc
                .perform(delete("/users/{id}/friends/{friendId}", user.getId(), friendToDelete.getId()))
                .andExpect(status().isNoContent())
                .andReturn();

        compareGettingFriendsResults(user,
                friends.stream()
                        .map(User::getId)
                        .filter(id -> !id.equals(friendToDelete.getId()))
                        .toList(), mockMvc);
    }

    @Test
    void shouldReturnCommonFriendsSuccessfully() throws Exception {
        User user1 = createUser(getUserDTO("user1"));
        User user2 = createUser(getUserDTO("user2"));

        List<User> user1Friends = createFriends(getUserDTOs(0, 3), mockMvc);
        List<User> user2Friends = createFriends(getUserDTOs(3, 3), mockMvc);
        List<User> commonFriends = createFriends(getUserDTOs(6, 3), mockMvc);

        addFriendsToUser(user1, user1Friends, mockMvc);
        addFriendsToUser(user1, commonFriends, mockMvc);

        addFriendsToUser(user2, user2Friends, mockMvc);
        addFriendsToUser(user2, commonFriends, mockMvc);

        MvcResult result = mockMvc.perform(get("/users/{userId}/friends/common/{otherId}", user1.getId(), user2.getId()))
                .andExpect(status().isOk()).andReturn();

        List<User> actualFriends = objectMapper.readValue(
                result.getResponse().getContentAsString(),
                new TypeReference<>() {
                }
        );

        assertThat(actualFriends)
                .extracting(User::getId)
                .containsExactlyInAnyOrderElementsOf(commonFriends.stream().map(User::getId).toList());

    }

    private List<User> createFriends(List<UserDTO> friendDTOs, MockMvc mockMvc) {
        return friendDTOs.stream().map(d -> {
            try {
                return createUser(d);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }).toList();
    }


    private void addFriendsToUser(User user, List<User> friends, MockMvc mockMvc) throws Exception {
        for (User friend : friends) {
            mockMvc.perform(put(String.format("/users/%d/friends/%d", user.getId(), friend.getId())));
        }
    }

    private void compareGettingFriendsResults(User user, List<Long> friendsIds, MockMvc mockMvc) throws Exception {
        MvcResult result = mockMvc
                .perform(get("/users/{id}/friends", user.getId()))
                .andExpect(status().isOk())
                .andReturn();

        List<User> actualFriends = objectMapper.readValue(
                result.getResponse().getContentAsString(),
                new TypeReference<>() {
                }
        );

        assertThat(actualFriends)
                .extracting(User::getId)
                .containsExactlyInAnyOrderElementsOf(friendsIds);
    }

    private User createUser(UserDTO dto) throws Exception {
        MvcResult result = mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andReturn();

        return objectMapper.readValue(result.getResponse().getContentAsString(), User.class);
    }
}
