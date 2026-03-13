package com.veekthorcodes.devpulse.utils;

import com.veekthorcodes.devpulse.users.User;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class Auth {

  /**
   * Gets the authenticated user's ID from the security context
   */
  public static UUID getAuthenticatedUserId() {
    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

    if (authentication == null || !authentication.isAuthenticated()) {
      throw new IllegalStateException("No authenticated user found");
    }

    Object principal = authentication.getPrincipal();

    if (principal instanceof UserDetails) {
      // If you store the user ID in the UserDetails
      return UUID.fromString(((UserDetails) principal).getUsername());
    } else if (principal instanceof User) {
      // If your User entity is directly in the principal
      return ((User) principal).getId();
    } else if (principal instanceof String) {
      // If the principal is just the username (you'll need to look up the user)
      // This is less ideal, you might want to inject UserRepository here
      throw new UnsupportedOperationException("Please implement user lookup from username");
    }

    throw new IllegalStateException("Unknown principal type: " + principal.getClass());
  }

  /**
   * Gets the authenticated user's username
   */
  public static String getAuthenticatedUsername() {
    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

    if (authentication == null || !authentication.isAuthenticated()) {
      throw new IllegalStateException("No authenticated user found");
    }

    return authentication.getName();
  }

  /**
   * Gets the full Authentication object if needed
   */
  public static Authentication getAuthentication() {
    return SecurityContextHolder.getContext().getAuthentication();
  }
}
