package com.example.hamsteralert.model;

import java.util.List;

public record MessagesSession(Long userId, List<Integer> messagesForDelete) {
}
