package com.knitqueue.service;

import com.knitqueue.entity.AppUser;

public interface AppUserService {
    AppUser save(String email, String password, String firstName);
    AppUser findById(int theId);
    AppUser findByEmail(String email);
}
