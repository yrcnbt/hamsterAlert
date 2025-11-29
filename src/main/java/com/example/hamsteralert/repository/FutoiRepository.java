package com.example.hamsteralert.repository;

import com.example.hamsteralert.model.Clgroup;
import com.example.hamsteralert.model.Futoi;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.List;

public interface FutoiRepository extends JpaRepository<Futoi, String> {

    @Query(value = """
    select * from futoi where clgroup = :clgroup and ticker = :ticker
    order by systime desc limit 1
    """, nativeQuery = true)
    Futoi findByClgroupAndTickerOrderBySystime(String clgroup, String ticker);

    @Query(value = """
    select * from futoi where clgroup = :clgroup and ticker = :ticker
    and systime >= now() - CAST(:intervalue AS INTERVAL) order by systime limit 1
    """, nativeQuery = true)
    Futoi findByClgroupAndTickerAndTimeInterval(String clgroup, String ticker, String intervalue);
}
