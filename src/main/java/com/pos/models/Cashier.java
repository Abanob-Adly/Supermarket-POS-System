package com.pos.models;

public class Cashier extends User{

    public Cashier(int userId, String username, String passwordHash) {
        super(userId, username, passwordHash);
    }

    @Override
    public String getRoleName(){
        return "Cashier";
    }
}
