package com.kushagra.ai_support_assistant.exception;

import java.time.Instant;

// Standard API error response returned for all handled exceptions.
public record ApiError(Instant timestamp, int status,String error, String message) {
}
