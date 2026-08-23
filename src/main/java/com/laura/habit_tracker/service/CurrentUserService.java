package com.laura.habit_tracker.service;

import com.laura.habit_tracker.entity.User;
import com.laura.habit_tracker.exception.UserNotFoundException;
import com.laura.habit_tracker.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CurrentUserService {

  private final UserRepository userRepository;

  public User getUser() {
    String email = SecurityContextHolder.getContext().getAuthentication().getName();
    return userRepository.findByEmail(email).orElseThrow(()->new UserNotFoundException(email));
  }

  public Long getUserId(){
    return getUser().getId();
  }
}
