package com.example.hamsteralert.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.*;

import java.sql.Timestamp;
import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@AllArgsConstructor
@RequiredArgsConstructor
public class BaseEntity {
    @Id
    public Long id;
    public Timestamp createDate = Timestamp.valueOf(LocalDateTime.now());
    public Timestamp updateDate;
}
