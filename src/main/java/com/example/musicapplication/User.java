package com.example.musicapplication;

import java.net.URI;

import jakarta.enterprise.context.SessionScoped;
import jakarta.inject.Named;

@Named
@SessionScoped
public class User {

    

private String username;
private String password;
protected URI defaultFilePathURI;

public String getUsername() {
    return username;
}

public void setUsername(String username) {
    this.username = username;
}

public String getPassword() {
    return password;
}

public void setPassword(String password) {
    this.password = password;
}



public String login(String username, String password) {
    // Logic for user login
    DatabaseChecker databaseChecker = new DatabaseChecker(username, password);
    
    if (databaseChecker.checkAccount() == 0) {
        return "success";
    } else {
        return "failure";
    }
}


public String logout() {
    return "logoutSuccess";}


    
}



