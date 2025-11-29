package com.example.hamsteralert.service;

import com.example.hamsteralert.repository.UserRepository;
import io.github.natanimn.telebof.types.updates.Message;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class UserInfoProcessor {
    private final UserRepository userRepository;

    public Long userId(Long chatId) {
        return userRepository.findByChatId(chatId).get().getId();
    }

}
