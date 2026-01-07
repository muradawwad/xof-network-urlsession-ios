# xof-network-urlsession-ios Module Documentation

## Overview

The `xof-network-urlsession-ios` module provides a URLSession-based implementation of the `HttpClient` interface for iOS platforms. This is an alternative to the Ktor implementation, specifically optimized for iOS.

## Purpose

This module:
- Implements the HttpClient interface using URLSession
- Provides iOS-specific HTTP client functionality
- Handles request/response conversion
- Implements security checks (URL allowlist)

## Key Components

### URLSessionHttpClient

iOS-specific implementation using Foundation's URLSession.

**Note**: This module is a placeholder/stub implementation. The primary implementation used in the XoF engine is `xof-network-ktor`, which provides cross-platform support.

## Usage

If you prefer URLSession for iOS-specific builds, you can implement this module similarly to `xof-network-ktor`:

1. Create a URLSessionHttpClient class implementing HttpClient
2. Use URLSession for HTTP operations
3. Implement URL allowlist checking
4. Convert URLSession responses to HttpResponse

## Dependencies

- `xof-network-api`: HttpClient interface
- Foundation framework (URLSession)

## Recommendation

For most use cases, prefer `xof-network-ktor` as it provides:
- Cross-platform support (Android, iOS, Desktop)
- Consistent API across platforms
- Better integration with Kotlin Multiplatform

Use this module only if you have specific requirements for URLSession on iOS.

---

*Last updated: Based on XoF Engine v1.0*


