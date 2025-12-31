package com.example.hamsteralert.service;

import com.example.hamsteralert.model.User;
import com.example.hamsteralert.repository.UserRepository;
import io.github.natanimn.telebof.types.updates.Message;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class RegistrationUserService {
    private final UserRepository userRepository;

    @Transactional
    public Long userRegistration(Message message) {
        Optional<User> user = userRepository.findByChatId(message.chat.id);
        if(user.isPresent()) {
           return user.get().getId();
        } else {
            return newUser(message);
        }
    }

    private Long newUser(Message message) {
        User user = User.builder()
                .id(message.from.id)
                .chatId(message.chat.id)
                .firstName(message.chat.first_name)
                .lastName(message.chat.last_name)
                .isActive(Boolean.TRUE)
                .username(message.chat.username)
                .registeredAt(LocalDateTime.now())
                .build();
        userRepository.save(user);
        return user.getId();
    }

}
