package com.github.pcmnac.perilaku;

/** Thrown when a behavior is missing or cannot be instantiated. */
public class BehaviorException extends RuntimeException {
  private static final long serialVersionUID = 1L;

  public BehaviorException(String message) {
    super(message);
  }

  public BehaviorException(String message, Throwable cause) {
    super(message, cause);
  }
}
