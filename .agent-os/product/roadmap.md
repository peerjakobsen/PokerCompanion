# Product Roadmap

> Last Updated: 2025-08-31
> Version: 1.0.0
> Status: Planning

## Phase 1: MVP - Core Functionality (3 months)

**Goal:** Establish core poker calculation engine with essential UI for real-time decision support
**Success Criteria:** 
- Users can input hole cards and board cards within 3 seconds
- Accurate equity calculations displayed in under 1 second
- Basic recommendations provided for fold/call/raise decisions
- 90% calculation accuracy validated against PokerStove
- Stealth mode prevents screen detection during live play

### Must-Have Features

**Card Input System (L - 2 weeks)**
- Pill-based UI for quick card selection
- Gesture-based input optimization
- Touch feedback and validation
- Clear/reset functionality

**Equity Calculation Engine (XL - 3+ weeks)**
- Monte Carlo simulation implementation
- Real-time pot odds calculation
- Outs counting and probability display
- Equity ring visualization component

**Basic Recommendation System (L - 2 weeks)**
- Simple fold/call/raise logic
- Integration with pot odds calculations
- Confidence indicators for recommendations
- Customizable aggression settings

**Stealth/Dark Mode (M - 1 week)**
- Pure black background for OLED displays
- Minimal brightness controls
- Quick toggle accessibility
- Screen timeout management

**Core UI Framework (L - 2 weeks)**
- Material Design 3 implementation
- Responsive layout for various screen sizes
- Accessibility compliance (TalkBack support)
- Performance optimization for smooth animations

### Dependencies
- Android SDK 24+ (API level 24)
- Monte Carlo algorithm validation
- UI/UX mockup completion

## Phase 2: Advanced Decision Support (3 months)

**Goal:** Add sophisticated opponent modeling and advanced poker concepts for experienced players
**Success Criteria:**
- Support for 9 opponent range presets with custom adjustments
- MDF, blocker effects, and board texture analysis implemented
- Hand logging captures 95% of played hands accurately
- Users report 20% improvement in decision confidence

### Must-Have Features

**Opponent Range Modeling (XL - 3+ weeks)**
- Prebuilt range presets (tight/loose/aggressive combinations)
- Visual range grid interface
- Custom range builder and editor
- Range vs range equity calculations

**Advanced Poker Concepts (L - 2 weeks)**
- Minimum Defense Frequency (MDF) calculations
- Blocker effects analysis
- Board texture categorization (dry/wet/coordinated)
- Reverse implied odds considerations

**Post-Hand Quick Log (M - 1 week)**
- One-tap hand result logging
- Position and action tracking
- Profit/loss integration
- Session management

**Enhanced Recommendation Engine (L - 2 weeks)**
- Multi-street planning integration
- Stack depth considerations
- Tournament vs cash game modes
- Betting size optimization suggestions

**Performance Optimization (M - 1 week)**
- Background calculation threading
- Memory usage optimization
- Battery life improvements
- Calculation result caching

### Dependencies
- Phase 1 core engine stability
- Opponent modeling algorithm validation
- Advanced poker theory research completion

## Phase 3: Scale and Polish (6 months)

**Goal:** Transform into comprehensive poker analysis platform with advanced features and integrations
**Success Criteria:**
- Hand history review identifies 3+ leak categories per session
- Voice input achieves 95% accuracy for card recognition
- Wear OS companion provides glanceable information
- ICM calculations support tournament play
- 10,000+ active users with 4.5+ Play Store rating

### Must-Have Features

**Review Mode with Leak Finder (XL - 3+ weeks)**
- Hand history database and storage
- Statistical analysis and leak detection
- Visualization of playing patterns
- Improvement recommendations and coaching tips
- Export capabilities for external tools

**Voice Input Integration (L - 2 weeks)**
- Speech-to-text for card input ("Ace King suited")
- Offline voice recognition capability
- Noise filtering for casino environments
- Multiple language support (EN, ES, FR, DE)

**Wear OS Companion (L - 2 weeks)**
- Quick glance equity display
- Discrete vibration notifications
- Basic recommendation indicators
- Standalone calculation capability

**Tournament Support (ICM) (XL - 3+ weeks)**
- Independent Chip Model calculations
- Bubble factor integration
- Stack size vs blind level analysis
- Final table strategy adjustments
- Satellite tournament specific features

**Advanced Analytics (L - 2 weeks)**
- Session tracking and profitability analysis
- Bankroll management integration
- Goal setting and progress tracking
- Detailed statistical reports

**Social and Sharing (M - 1 week)**
- Anonymous hand sharing
- Community discussion integration
- Strategy tip sharing
- Achievement system

### Dependencies
- Phase 2 stability and user feedback incorporation
- Wear OS development environment setup
- Tournament poker expert consultation
- Voice recognition API integration testing
- Google Play Store optimization and marketing preparation

## Future Considerations (Post-V2)

**Potential Phase 4 Features:**
- Multi-table tournament support
- AI-powered opponent profiling
- Integration with online poker platforms
- Desktop companion app
- Coaching mode with guided tutorials