package com.gulafsha.url_shortener;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

public class PasswordUtility {
    public static void main(String[] args){
        PasswordEncoder encoder = new BCryptPasswordEncoder();
        System.out.println("user1 " + encoder.encode("user1"));
        System.out.println("admin " + encoder.encode("admin"));
    }
}
