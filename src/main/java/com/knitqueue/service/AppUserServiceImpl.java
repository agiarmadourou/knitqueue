package com.knitqueue.service;

import com.knitqueue.entity.AppUser;
import com.knitqueue.repository.AppUserRepository;
import java.util.NoSuchElementException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AppUserServiceImpl implements AppUserService{
  private final AppUserRepository appUserRepository;
  private final PasswordEncoder passwordEncoder;

  @Autowired
  public AppUserServiceImpl(AppUserRepository theAppUserRepository,
                            PasswordEncoder thePasswordEncoder) {
    appUserRepository = theAppUserRepository;
    passwordEncoder = thePasswordEncoder;
  }

  @Override
  public AppUser save(String email, String password, String firstName) {
      String passwordHash = passwordEncoder.encode(password);
      AppUser theAppUser = new AppUser(email, passwordHash, firstName);
      return appUserRepository.save(theAppUser);
  }

  @Override
  public AppUser findById(int theId) {
    return appUserRepository.findById(theId).
            orElseThrow(()->
                    new NoSuchElementException("User with id " + theId + " not found."));
  }

  @Override
  public AppUser findByEmail(String email) {
    return appUserRepository
        .findByEmail(email)
        .orElseThrow(() -> new NoSuchElementException("User not found."));
  }
}
