package com.example.hamsteralert.controller;


import com.example.hamsteralert.dto.FutoiOneResponse;
import com.example.hamsteralert.service.FutoiProcessorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class HamsterContoller {

    @Autowired
    private FutoiProcessorService futoiProcessorService;

    @GetMapping("/futoiOne/{ticket}")
    public FutoiOneResponse getFutoiOneTicket(@PathVariable String ticket) {
        return futoiProcessorService.futoiOneTickerExchangeAndSave(ticket);
    }

//    @GetMapping("/futoiOne/changeInQuotation/{ticket}/{interval}")
//    public String changeInQuotation(@PathVariable String ticket, @PathVariable String interval) {
//
//    }
}
