# Product Mission

> Last Updated: 2025-08-31
> Version: 1.0.0

## Pitch

Poker Companion is a real-time Texas Hold'em assistant Android app designed for recreational poker players who want to make better decisions without slowing down live games. Unlike traditional poker calculators that require tedious typing, our ultra-fast 2-3 tap input system delivers instant equity calculations, pot odds, and strategic recommendations in under 50ms. Built for stealth mode operation, it's the discrete edge every casual player needs to level up their game.

## Users

### Primary Users: Recreational Poker Players
- Play in casual home games with friends
- Want to improve their decision-making without appearing unprofessional
- Need quick, reliable calculations without disrupting game flow
- Value privacy and offline functionality for live play scenarios
- Comfortable with mobile apps but want streamlined, purpose-built tools

### Secondary Users: Poker Students
- Learning Texas Hold'em fundamentals
- Want to review hands after sessions to identify leaks
- Need educational tools that show the "why" behind decisions
- Studying pot odds, equity, and position-based strategy
- Prefer self-paced learning with immediate feedback

## The Problem

### Slow Decision-Making in Live Games
Recreational players often struggle to quickly calculate pot odds and equity in live situations, leading to either slow play that frustrates other players or rushed decisions based on gut feeling rather than mathematical foundation.

### Lack of Accessible Calculation Tools
Existing poker calculators require extensive typing of card combinations and betting actions, making them impractical for live use. Players need to either memorize complex charts or disrupt the game flow with lengthy calculations.

### Poor Strategic Decisions Without Context
Many recreational players make costly mistakes because they don't understand fundamental concepts like pot odds, implied odds, stack-to-pot ratios, or minimum defense frequency. They lack tools that provide both the numbers and the reasoning behind optimal play.

### Privacy Concerns with Online Tools
Live poker environments require discretion, and many existing tools are online-based or visually obvious, making them unsuitable for actual game situations where players need subtle assistance.

## Differentiators

### Ultra-Fast Input System
Unlike poker calculator apps that require typing card names or complex interfaces, Poker Companion's revolutionary 2-3 tap input system uses suit rows and pill interfaces to input any hand or board state in seconds, not minutes.

### Offline-First Architecture
While competitors rely on cloud calculations or online databases, Poker Companion performs all Monte Carlo simulations locally on-device, ensuring complete privacy and functionality even without internet connection.

### Live Game Optimization
Unlike study-only applications, Poker Companion is specifically designed for real-time use with stealth/dark mode operation, minimal screen brightness, and instant calculations that won't slow down live play.

### Comprehensive Decision Support
Beyond basic equity calculations, provides integrated pot odds, outs counting, stack-to-pot ratio analysis, minimum defense frequency calculations, and contextual recommendations that explain the strategic reasoning.

### Modern Android Experience
Built with Jetpack Compose and Material 3 design principles, delivering a native Android experience optimized for both phone and tablet form factors with intuitive gesture controls.

## Key Features

### Core Calculation Engine
- **Real-time Equity Calculation**: Monte Carlo simulation with 50ms query response cap
- **Pot Odds Calculator**: Instant pot-to-call ratio with break-even equity display
- **Outs Counter**: Automatic identification of improving cards with equity percentages
- **Stack-to-Pot Ratio (SPR)**: Position-based strategy recommendations
- **Minimum Defense Frequency**: Bluff-catching guidance for facing bets

### Ultra-Fast Input Interface
- **My Hand Input**: Suit row layout with pill-style card selection
- **Board State Input**: Progressive street-by-street card entry (flop/turn/river)
- **Game State Controls**: Position wheel, pot sizing, stack depth input
- **Opponent Range Modeling**: Quick range assignment based on position and action

### Live Game Assistant
- **Stealth Mode**: Dark theme with minimal brightness for discrete use
- **Instant Recommendations**: Clear fold/call/raise guidance with reasoning
- **Real-time Updates**: Calculations update automatically as board develops
- **Gesture Controls**: Tap-and-hold shortcuts for common actions

### Post-Game Analysis
- **Hand Review System**: Save and analyze key hands from sessions
- **Leak Finder**: Identify patterns in suboptimal play
- **Decision Tracking**: Compare actual decisions vs. recommended actions
- **Progress Monitoring**: Track improvement in key decision spots over time

### Technical Excellence
- **Jetpack Compose UI**: Modern, responsive Android interface
- **Material 3 Theming**: Consistent design language with dynamic color
- **Offline Functionality**: No internet required for core calculations
- **Performance Optimized**: Smooth 60fps interactions with instant response times