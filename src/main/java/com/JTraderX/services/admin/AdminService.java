package com.JTraderX.services.admin;

public interface AdminService {
    String lockAccount(String userId);
    String unlockAccount(String userId);
}
