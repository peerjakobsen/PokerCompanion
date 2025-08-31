---
description: Analyze Current Android App & Install Agent OS
globs:
alwaysApply: false
version: 1.0
encoding: UTF-8
---

# Analyze Current Android App & Install Agent OS

## Overview

Install Agent OS into an existing Android app codebase, analyze current app state and progress. Builds on plan-product.md for Android apps.

<pre_flight_check>
  EXECUTE: @.agent-os/instructions/meta/pre-flight.md
</pre_flight_check>

<process_flow>

<step number="1" name="analyze_existing_android_codebase">

### Step 1: Analyze Existing Android Codebase

Perform a deep Android codebase analysis of the current app to understand current state before documentation purposes.

<analysis_areas>
  <android_project_structure>
    - App module organization
    - Package structure
    - Resource organization (layouts, drawables, values)
    - Gradle build configuration
    - Manifest configuration
  </android_project_structure>
  <technology_stack>
    - Android framework version (targetSdk, minSdk)
    - Build tools and Gradle version
    - Kotlin version and features used
    - Dependencies (build.gradle files)
    - Architecture components in use
    - UI framework (View system vs Compose)
  </technology_stack>
  <implementation_progress>
    - Completed features/screens
    - Work in progress
    - Authentication/authorization implementation
    - Navigation implementation
    - Database/data persistence setup
    - API integration status
    - Testing coverage
  </implementation_progress>
  <android_code_patterns>
    - Architecture pattern (MVVM, MVP, etc.)
    - Dependency injection setup (Hilt, Dagger, etc.)
    - Testing approach and frameworks
    - Code style and naming conventions
    - Resource management patterns
  </android_code_patterns>
</analysis_areas>

<instructions>
  ACTION: Thoroughly analyze the existing Android codebase
  DOCUMENT: Current Android technologies, features, and patterns
  IDENTIFY: Android architectural decisions already made
  NOTE: Development progress and completed Android work
  CHECK: build.gradle files, manifest, and key source files
</instructions>

</step>

<step number="2" subagent="context-fetcher" name="gather_android_product_context">

### Step 2: Gather Android Product Context

Use the context-fetcher subagent to supplement Android codebase analysis with business context and future plans.

<context_questions>
  Based on my analysis of your Android app codebase, I can see you're building [OBSERVED_ANDROID_APP_TYPE].

  To properly set up Agent OS for your Android app, I need to understand:

  1. **App Vision**: What problem does this Android app solve? Who are the target users?

  2. **Current State**: Are there Android features I should know about that aren't obvious from the code?

  3. **Roadmap**: What Android features are planned next? Any major refactoring planned?

  4. **Android Preferences**: 
     - Any specific Android versions you're targeting?
     - UI preferences (Material Design version, custom theming)?
     - Performance or battery optimization requirements?
     - Any specific Android features you plan to use (sensors, background processing, etc.)?

  5. **Team Preferences**: Any Android coding standards or practices the team follows that I should capture?
</context_questions>

<instructions>
  ACTION: Ask user for Android product context
  COMBINE: Merge user input with Android codebase analysis
  PREPARE: Information for plan-product.md execution with Android specifics
</instructions>

</step>

<step number="3" name="execute_android_plan_product">

### Step 3: Execute Plan-Product with Android Context

Execute our standard flow for installing Agent OS in existing Android products

<execution_parameters>
  <main_idea>[DERIVED_FROM_ANDROID_ANALYSIS_AND_USER_INPUT]</main_idea>
  <key_features>[IDENTIFIED_IMPLEMENTED_AND_PLANNED_ANDROID_FEATURES]</key_features>
  <target_users>[FROM_USER_CONTEXT]</target_users>
  <tech_stack>[DETECTED_FROM_ANDROID_CODEBASE]</tech_stack>
</execution_parameters>

<execution_prompt>
  @.agent-os/instructions/core/plan-product.md

  I'm installing Agent OS into an existing Android app. Here's what I've gathered:

  **Main Idea**: [SUMMARY_FROM_ANDROID_ANALYSIS_AND_CONTEXT]

  **Key Features**:
  - Already Implemented: [LIST_FROM_ANDROID_ANALYSIS]
  - Planned: [LIST_FROM_USER]

  **Target Users**: [FROM_USER_RESPONSE]

  **Android Tech Stack**: [DETECTED_ANDROID_STACK_WITH_VERSIONS]
  - Target SDK: [DETECTED_TARGET_SDK]
  - Min SDK: [DETECTED_MIN_SDK]  
  - UI Framework: [COMPOSE_OR_VIEW_SYSTEM]
  - Architecture: [DETECTED_ARCHITECTURE_PATTERN]
  - Dependencies: [KEY_ANDROID_DEPENDENCIES]
</execution_prompt>

<instructions>
  ACTION: Execute plan-product.md with gathered Android information
  PROVIDE: All Android context as structured input
  ALLOW: plan-product.md to create .agent-os/product/ structure with Android specifics
</instructions>

</step>

<step number="4" name="customize_android_generated_files">

### Step 4: Customize Generated Android Documentation

Refine the generated documentation to ensure accuracy for the existing Android app by updating roadmap, tech stack, and decisions based on actual Android implementation.

<customization_tasks>
  <android_roadmap_adjustment>
    - Mark completed Android features as done
    - Move implemented screens/components to "Phase 0: Already Completed"
    - Adjust future phases based on Android development progress
    - Include Android-specific milestones (Play Store release, etc.)
  </android_roadmap_adjustment>
  <android_tech_stack_verification>
    - Verify detected Android SDK versions are correct
    - Add any missing Android libraries/dependencies
    - Document actual Android build configuration
    - Include testing framework details
  </android_tech_stack_verification>
</customization_tasks>

<android_roadmap_template>
  ## Phase 0: Already Completed (Android)

  The following Android features have been implemented:

  - [x] [ANDROID_FEATURE_1] - [DESCRIPTION_FROM_CODE]
    - Screens: [LIST_OF_IMPLEMENTED_SCREENS]
    - Components: [LIST_OF_IMPLEMENTED_COMPONENTS]
  - [x] [ANDROID_FEATURE_2] - [DESCRIPTION_FROM_CODE]
    - Architecture: [VIEWMODEL_REPOSITORY_PATTERN]
    - Data: [DATABASE_API_INTEGRATION]
  - [x] [ANDROID_FEATURE_3] - [DESCRIPTION_FROM_CODE]
    - UI: [COMPOSE_OR_VIEW_COMPONENTS]
    - Testing: [IMPLEMENTED_TESTS]

  ## Phase 1: Current Android Development

  - [ ] [IN_PROGRESS_ANDROID_FEATURE] - [DESCRIPTION]

  [CONTINUE_WITH_STANDARD_ANDROID_PHASES]
</android_roadmap_template>

</step>

<step number="5" name="android_final_verification">

### Step 5: Final Verification and Android Summary

Verify installation completeness and provide clear next steps for the user to start using Agent OS with their existing Android codebase.

<verification_checklist>
  - [ ] .agent-os/product/ directory created
  - [ ] All product documentation reflects actual Android codebase
  - [ ] Roadmap shows completed and planned Android features accurately
  - [ ] Tech stack matches installed Android dependencies
  - [ ] Android-specific considerations documented
</verification_checklist>

<android_summary_template>
  ## ✅ Agent OS Successfully Installed for Android App

  I've analyzed your Android app codebase and set up Agent OS with documentation that reflects your actual Android implementation.

  ### What I Found

  - **Android Tech Stack**: [SUMMARY_OF_DETECTED_ANDROID_STACK]
    - Target/Min SDK: [SDK_VERSIONS]
    - UI Framework: [COMPOSE_OR_VIEW_SYSTEM]
    - Architecture: [MVVM_MVP_ETC]
    - Key Dependencies: [MAJOR_LIBRARIES]
  - **Completed Features**: [COUNT] Android features already implemented
  - **Code Style**: [DETECTED_ANDROID_PATTERNS]
  - **Current Phase**: [IDENTIFIED_ANDROID_DEVELOPMENT_STAGE]

  ### What Was Created

  - ✓ Android product documentation in `.agent-os/product/`
  - ✓ Roadmap with completed Android work in Phase 0
  - ✓ Tech stack reflecting actual Android dependencies
  - ✓ Android-specific development considerations

  ### Next Steps

  1. Review the generated documentation in `.agent-os/product/`
  2. Make any necessary adjustments to reflect your Android app vision
  3. See the Agent OS README for usage instructions: https://github.com/buildermethods/agent-os
  4. Start using Agent OS for your next Android feature:
     ```
     @.agent-os/instructions/core/create-spec.md
     ```

  Your Android app is now Agent OS-enabled! 🤖📱
</android_summary_template>

</step>

</process_flow>

<post_flight_check>
  EXECUTE: @.agent-os/instructions/meta/post-flight.md
</post_flight_check>