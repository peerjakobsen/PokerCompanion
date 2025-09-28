# Spec Requirements Document

> Spec: equity-calculation-engine
> Created: 2025-08-31
> Status: Planning

## Overview

The equity calculation engine is the core computational component of the Poker Companion app, responsible for calculating Texas Hold'em hand equity in real-time. This engine must deliver sub-200ms calculations for 2-player scenarios and support up to 9 players with reasonable performance.

## User Stories

- As a poker player, I want to input my hole cards and see my equity percentage against opponents instantly
- As a player in a multi-way pot, I want to see my equity against multiple opponents with known/unknown cards
- As someone using the app discretely, I want calculations to happen instantly without noticeable delay
- As a user analyzing post-flop scenarios, I want to see how my equity changes with community cards

## Spec Scope

- Real-time equity calculation for Texas Hold'em
- Support for 2-9 players
- Monte Carlo simulation engine with configurable precision
- Hand strength evaluation and ranking
- Community card integration (preflop, flop, turn, river)
- Optimized calculation algorithms for mobile performance
- Caching mechanism for common scenarios
- Real-time pot odds calculation utilities
- Outs counting and improvement probability calculations

## Out of Scope

- Other poker variants (Omaha, Stud, etc.)
- Tournament ICM calculations
- Betting strategy recommendations
- Historical hand analysis
- Network-based calculations or cloud processing

## Expected Deliverable

A high-performance equity calculation engine integrated into the Android app with:
- Sub-200ms response time for 2-player calculations
- Configurable simulation precision (1K-100K iterations)
- Memory-efficient operation suitable for mobile devices
- Comprehensive unit test coverage
- Integration with the card input system

## Spec Documentation

- Technical Specification: @.agent-os/specs/2025-08-31-equity-calculation-engine/sub-specs/technical-spec.md
- API Specification: @.agent-os/specs/2025-08-31-equity-calculation-engine/sub-specs/api-spec.md
- Tests Specification: @.agent-os/specs/2025-08-31-equity-calculation-engine/sub-specs/tests.md

## UI Integration

- Equity ring visualization: consumes per-player equity percentages and optional confidence values produced by the engine. Data contract defined in API spec.
