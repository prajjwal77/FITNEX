package com.FITNEX.controller;

import java.security.Principal;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ModelAttribute;

import com.FITNEX.model.User;
import com.FITNEX.service.UserService;

@Controller
public class GlobalController {

     @Autowired
     private UserService userService;

     @ModelAttribute("user")
     public User addUserToModel(Principal principal) {

          if (principal == null) {
               return null;
          }

          return userService.findByEmail(principal.getName());
     }
}
