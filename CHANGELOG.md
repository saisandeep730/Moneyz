# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Changed
- Fix deleteTransaction settlement reversal to use pre-settlement friend balance instead of current balance, preventing incorrect balance recalculation when subsequent transactions changed the balance sign.
- Fix logout() to clear all user state instead of injecting demo data, so the login screen starts with a clean empty state.

### Added
- Initial project setup
- Documentation scaffold (docs/)
- CI/CD pipeline configuration
- GitHub templates for issues and pull requests
