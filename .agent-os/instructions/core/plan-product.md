---
description: Product Planning Rules for Agent OS - Android Apps
globs:
alwaysApply: false
version: 4.0
encoding: UTF-8
---

# Product Planning Rules - Android Apps

## Overview

Generate product docs for new Android app projects: mission, tech-stack and roadmap files for AI agent consumption.

<pre_flight_check>
  EXECUTE: @.agent-os/instructions/meta/pre-flight.md
</pre_flight_check>

<process_flow>

<step number="1" subagent="context-fetcher" name="gather_user_input">

### Step 1: Gather User Input

Use the context-fetcher subagent to collect all required inputs from the user including main idea, key features (minimum 3), target users (minimum 1), and Android-specific preferences with blocking validation before proceeding.

<data_sources>
  <primary>user_direct_input</primary>
  <fallback_sequence>
    1. @.agent-os/standards/tech-stack.md
    2. @.claude/CLAUDE.md
    3. Cursor User Rules
  </fallback_sequence>
</data_sources>

<error_template>
  Please provide the following missing information:
  1. Main idea for the Android app
  2. List of key features (minimum 3)
  3. Target users and use cases (minimum 1)
  4. Android-specific preferences (target SDK, minimum SDK, features)
  5. Has the new Android project been initialized yet and we're inside the project folder? (yes/no)
</error_template>

</step>

<step number="2" subagent="file-creator" name="create_documentation_structure">

### Step 2: Create Documentation Structure

Use the file-creator subagent to create the following file_structure with validation for write permissions and protection against overwriting existing files:

<file_structure>
  .agent-os/
  └── product/
      ├── mission.md          # Product vision and purpose
      ├── mission-lite.md     # Condensed mission for AI context
      ├── tech-stack.md       # Android technical architecture
      └── roadmap.md          # Development phases
</file_structure>

</step>

<step number="3" subagent="file-creator" name="create_mission_md">

### Step 3: Create mission.md

Use the file-creator subagent to create the file: .agent-os/product/mission.md and use the following template:

<file_template>
  <header>
    # Android App Mission
  </header>
  <required_sections>
    - Pitch
    - Users
    - The Problem
    - Differentiators
    - Key Features
  </required_sections>
</file_template>

<section name="pitch">
  <template>
    ## Pitch

    [APP_NAME] is an Android app that helps [TARGET_USERS] [SOLVE_PROBLEM] by providing [KEY_VALUE_PROPOSITION].
  </template>
  <constraints>
    - length: 1-2 sentences
    - style: elevator pitch
  </constraints>
</section>

<section name="users">
  <template>
    ## Users

    ### Primary Users

    - [USER_SEGMENT_1]: [DESCRIPTION]
    - [USER_SEGMENT_2]: [DESCRIPTION]

    ### User Personas

    **[USER_TYPE]** ([AGE_RANGE])
    - **Device Usage:** [USAGE_PATTERN]
    - **Context:** [MOBILE_USAGE_CONTEXT]
    - **Pain Points:** [PAIN_POINT_1], [PAIN_POINT_2]
    - **Goals:** [GOAL_1], [GOAL_2]
  </template>
  <schema>
    - name: string
    - age_range: "XX-XX years old"
    - device_usage: string
    - context: string
    - pain_points: array[string]
    - goals: array[string]
  </schema>
</section>

<section name="problem">
  <template>
    ## The Problem

    ### [PROBLEM_TITLE]

    [PROBLEM_DESCRIPTION]. [QUANTIFIABLE_IMPACT].

    **Our Solution:** [SOLUTION_DESCRIPTION]
  </template>
  <constraints>
    - problems: 2-4
    - description: 1-3 sentences
    - impact: include mobile usage metrics
    - solution: 1 sentence
  </constraints>
</section>

<section name="differentiators">
  <template>
    ## Differentiators

    ### [DIFFERENTIATOR_TITLE]

    Unlike [COMPETITOR_OR_ALTERNATIVE_APP], we provide [SPECIFIC_ADVANTAGE]. This results in [MEASURABLE_BENEFIT].
  </template>
  <constraints>
    - count: 2-3
    - focus: competitive advantages in mobile space
    - evidence: required
  </constraints>
</section>

<section name="features">
  <template>
    ## Key Features

    ### Core Features

    - **[FEATURE_NAME]:** [USER_BENEFIT_DESCRIPTION]

    ### Mobile-Specific Features

    - **[FEATURE_NAME]:** [MOBILE_ADVANTAGE_DESCRIPTION]

    ### Social Features

    - **[FEATURE_NAME]:** [SOCIAL_BENEFIT_DESCRIPTION]
  </template>
  <constraints>
    - total: 8-10 features
    - grouping: by category
    - description: user-benefit focused
    - include: mobile-specific advantages
  </constraints>
</section>

</step>

<step number="4" subagent="file-creator" name="create_tech_stack_md">

### Step 4: Create tech-stack.md

Use the file-creator subagent to create the file: .agent-os/product/tech-stack.md and use the following template:

<file_template>
  <header>
    # Android Technical Stack
  </header>
</file_template>

<required_items>
  - platform: "Android"
  - language: "Kotlin"
  - ui_framework: "Jetpack Compose"
  - architecture: "MVVM"
  - navigation: "Compose Navigation"
  - dependency_injection: "Hilt"
  - target_sdk: string (e.g., "34")
  - min_sdk: string (e.g., "24")
  - local_database: "Room"
  - networking: "Retrofit + OkHttp"
  - image_loading: string
  - testing_framework: string
  - build_system: "Gradle (Kotlin DSL)"
  - development_environment: "Android Studio"
  - version_control: "Git"
  - ci_cd: string
</required_items>

<data_resolution>
  IF has_context_fetcher:
    FOR missing tech stack items:
      USE: @agent:context-fetcher
      REQUEST: "Find [ITEM_NAME] from tech-stack.md"
      PROCESS: Use found defaults
  ELSE:
    PROCEED: To manual resolution below

  <manual_resolution>
    <for_each item="required_items">
      <if_not_in>user_input</if_not_in>
      <then_check>
        1. @.agent-os/standards/tech-stack.md
        2. @.claude/CLAUDE.md
        3. Cursor User Rules
      </then_check>
      <else>add_to_missing_list</else>
    </for_each>
  </manual_resolution>
</data_resolution>

<android_defaults>
  - Target SDK: 34+ (latest stable)
  - Min SDK: 24 (covers 95%+ of devices)
  - Architecture: MVVM with single-activity
  - UI: Jetpack Compose
  - DI: Hilt
  - Database: Room
  - Networking: Retrofit
  - Image Loading: Coil
  - Testing: JUnit + Espresso + Compose Testing
</android_defaults>

<missing_items_template>
  Please provide the following Android technical stack details:
  [NUMBERED_LIST_OF_MISSING_ITEMS]

  You can respond with the technology choice or "default" for each item to use Android best practices.
</missing_items_template>

</step>

<step number="5" subagent="file-creator" name="create_mission_lite_md">

### Step 5: Create mission-lite.md

Use the file-creator subagent to create the file: .agent-os/product/mission-lite.md for the purpose of establishing a condensed mission for efficient AI context usage.

Use the following template:

<file_template>
  <header>
    # Android App Mission (Lite)
  </header>
</file_template>

<content_structure>
  <elevator_pitch>
    - source: Step 3 mission.md pitch section
    - format: single sentence
  </elevator_pitch>
  <value_summary>
    - length: 1-3 sentences
    - includes: value proposition, target users, key mobile differentiator
    - excludes: secondary users, secondary differentiators
  </value_summary>
</content_structure>

<content_template>
  [ELEVATOR_PITCH_FROM_MISSION_MD]

  [1-3_SENTENCES_SUMMARIZING_VALUE_TARGET_USERS_AND_PRIMARY_MOBILE_DIFFERENTIATOR]
</content_template>

<example>
  FitTracker is a fitness tracking Android app that helps busy professionals maintain healthy habits by providing intelligent workout scheduling and progress tracking.

  FitTracker serves working professionals who need flexible fitness solutions that adapt to their changing schedules. Unlike traditional fitness apps, FitTracker uses smart notifications and offline-first design to ensure users can maintain consistency even with irregular work patterns.
</example>

</step>

<step number="6" subagent="file-creator" name="create_roadmap_md">

### Step 6: Create roadmap.md

Use the file-creator subagent to create the following file: .agent-os/product/roadmap.md using the following template:

<file_template>
  <header>
    # Android App Roadmap
  </header>
</file_template>

<phase_structure>
  <phase_count>1-3</phase_count>
  <features_per_phase>3-7</features_per_phase>
  <phase_template>
    ## Phase [NUMBER]: [NAME]

    **Goal:** [PHASE_GOAL]
    **Success Criteria:** [MEASURABLE_CRITERIA]

    ### Features

    - [ ] [FEATURE] - [DESCRIPTION] `[EFFORT]`

    ### Dependencies

    - [DEPENDENCY]
  </phase_template>
</phase_structure>

<android_phase_guidelines>
  - Phase 1: Core MVP with basic UI and local functionality
  - Phase 2: Key differentiators and Android-specific features
  - Phase 3: Performance optimization and advanced features
  - Phase 4: Social features and integrations
  - Phase 5: Advanced Android features (widgets, shortcuts, etc.)
</android_phase_guidelines>

<effort_scale>
  - XS: 1 day
  - S: 2-3 days
  - M: 1 week
  - L: 2 weeks
  - XL: 3+ weeks
</effort_scale>

<android_considerations>
  Include Android-specific features:
  - Offline-first functionality
  - Material Design 3
  - Adaptive layouts
  - Background processing
  - Push notifications
  - Widget support
  - Deep linking
</android_considerations>

</step>

</process_flow>

<post_flight_check>
  EXECUTE: @.agent-os/instructions/meta/post-flight.md
</post_flight_check>