# Contract Exception Handler

Unified Exception Handling Starter for Contract Reviewer System

## Overview

This module provides a comprehensive exception handling framework for Spring Boot applications, offering standardized error responses and validation handling.

## Configuration Changes for Open Source Release

This is the open-source version of the module. The following changes have been made:

### 1. POM Configuration

**Original Configuration:**
- Parent POM: `com.saltyfish:contract-reviewer:0.0.1`
- Relative path: `../pom.xml` (referenced parent project)

**Current Configuration:**
- Removed parent POM dependency
- Changed groupId to: `com.contractreview`
- Added dependency management section with version properties:
  - Spring Boot: 3.2.0
  - Spring Cloud: 2023.0.0
  - Micrometer Tracing: 1.12.0
  - Lombok: 1.18.30

**Action Required:**
If you want to use this module as part of a larger project:
- Option 1: Add a parent POM to manage dependency versions
- Option 2: Adjust the version properties in the `<properties>` section as needed

### 2. Internal Module Dependencies

**Original Configuration:**
The exception handler included specialized handlers for internal module exceptions:
- `ContractNotFoundException`
- `FileProcessingException`
- `ClauseExtractionException`

**Current Configuration:**
These handlers have been commented out in `GlobalExceptionHandler.java` to remove dependencies on internal modules.

**Action Required:**
If you need these specific exception handlers:
1. Implement the corresponding exception classes in your project
2. Uncomment the relevant sections in `GlobalExceptionHandler.java`
3. Uncomment the import statements at the top of the file

Example:
```java
// Implement your exception class
public class ContractNotFoundException extends RuntimeException {
    public ContractNotFoundException(String message) {
        super(message);
    }
}

// Then uncomment in GlobalExceptionHandler.java
// import com.yourpackage.ContractNotFoundException;
// ... and the corresponding @ExceptionHandler method
```

## Features

- Standardized API response format
- Internationalization support for error messages
- Integration with Spring Validation
- Support for Feign client exceptions
- Comprehensive exception handlers for common Spring exceptions

## Usage

1. Add the module as a dependency in your project
2. The auto-configuration will automatically enable the global exception handler
3. Throw defined exceptions (`BusinessException`, `SystemException`, `ValidationException`) in your code

## Exception Types

- `BaseException`: Base class for all custom exceptions
- `BusinessException`: For business logic errors
- `SystemException`: For system-level errors
- `ValidationException`: For validation errors with field details

## Response Format

Success Response:
```json
{
  "success": true,
  "code": "200",
  "message": "Success",
  "data": {...},
  "traceId": "...",
  "timestamp": 1234567890
}
```

Error Response:
```json
{
  "success": false,
  "code": "ERROR_CODE",
  "message": "Error description",
  "data": null,
  "traceId": "...",
  "timestamp": 1234567890
}
```

## License

[Add your license here]
