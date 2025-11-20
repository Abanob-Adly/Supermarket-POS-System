package com.pos.models;

public class Admin extends User{

    public Admin(int userId, String username, String passwordHash) {
        super(userId, username, passwordHash);
    }

    @Override
    public String getRoleName(){
        return "Admin";
    }
}
