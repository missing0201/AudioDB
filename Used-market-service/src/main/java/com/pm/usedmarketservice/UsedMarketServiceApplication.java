package com.pm.usedmarketservice;

import com.pm.audiodbsecurity.EnableAudioDBSecurity;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@EnableAudioDBSecurity
@SpringBootApplication
public class UsedMarketServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(UsedMarketServiceApplication.class, args);
    }

}
