---
description: Rules to execute an Android task and its sub-tasks using Agent OS
globs:
alwaysApply: false
version: 1.0
encoding: UTF-8
---

# Android Task Execution Rules

## Overview

Execute a specific Android task along with its sub-tasks systematically following a TDD development workflow with Android-specific tools and patterns.

<pre_flight_check>
  EXECUTE: @.agent-os/instructions/meta/pre-flight.md
</pre_flight_check>

<process_flow>

<step number="1" name="task_understanding">

### Step 1: Android Task Understanding

Read and analyze the given parent task and all its sub-tasks from tasks.md to gain complete understanding of what Android functionality needs to be built.

<task_analysis>
  <read_from_tasks_md>
    - Parent task description
    - All sub-task descriptions
    - Android component dependencies
    - Expected UI/functionality outcomes
  </read_from_tasks_md>
</task_analysis>

<android_considerations>
  - Jetpack Compose UI requirements
  - MVVM architecture patterns
  - Room database changes
  - Navigation flow impact
  - Material Design 3 compliance
  - Offline-first data handling
</android_considerations>

<instructions>
  ACTION: Read the specific parent task and all its sub-tasks
  ANALYZE: Full scope of Android implementation required
  UNDERSTAND: Dependencies and expected Android deliverables
  NOTE: Test requirements for each Android sub-task
</instructions>

</step>

<step number="2" name="technical_spec_review">

### Step 2: Android Technical Specification Review

Search and extract relevant sections from technical-spec.md to understand the Android technical implementation approach for this task.

<selective_reading>
  <search_technical_spec>
    FIND sections in technical-spec.md related to:
    - Current Android feature functionality
    - Jetpack Compose components needed
    - ViewModel and Repository requirements
    - Room database schema changes
    - API integration requirements
    - Navigation requirements
    - Performance criteria
  </search_technical_spec>
</selective_reading>

<instructions>
  ACTION: Search technical-spec.md for Android task-relevant sections
  EXTRACT: Only implementation details for current Android task
  SKIP: Unrelated technical specifications
  FOCUS: Android-specific technical approach for this feature
</instructions>

</step>

<step number="3" subagent="context-fetcher" name="android_best_practices_review">

### Step 3: Android Best Practices Review

Use the context-fetcher subagent to retrieve relevant sections from @.agent-os/standards/best-practices.md that apply to Android development and the current task's feature type.

<selective_reading>
  <search_best_practices>
    FIND sections relevant to:
    - Android development patterns
    - Jetpack Compose best practices
    - MVVM architecture guidelines
    - Testing approaches for Android
    - Code organization for Android projects
  </search_best_practices>
</selective_reading>

<instructions>
  ACTION: Use context-fetcher subagent
  REQUEST: "Find best practices sections relevant to:
            - Android development with Kotlin + Compose
            - Feature type: [CURRENT_ANDROID_FEATURE_TYPE]
            - MVVM architecture patterns
            - Android testing approaches (Unit/UI tests)
            - Code organization patterns for Android"
  PROCESS: Returned best practices
  APPLY: Relevant Android patterns to implementation
</instructions>

</step>

<step number="4" subagent="context-fetcher" name="android_code_style_review">

### Step 4: Android Code Style Review

Use the context-fetcher subagent to retrieve relevant code style rules from @.agent-os/standards/code-style.md for Kotlin, Compose, and Android file types being used in this task.

<selective_reading>
  <search_code_style>
    FIND style rules for:
    - Kotlin language style
    - Jetpack Compose code style
    - Android project structure
    - Testing style guidelines
    - XML resources (if applicable)
  </search_code_style>
</selective_reading>

<instructions>
  ACTION: Use context-fetcher subagent
  REQUEST: "Find code style rules for:
            - Kotlin language formatting
            - Jetpack Compose component style
            - Android file organization
            - Unit and UI testing style guidelines"
  PROCESS: Returned style rules
  APPLY: Relevant Android formatting and patterns
</instructions>

</step>

<step number="5" name="android_task_execution">

### Step 5: Android Task and Sub-task Execution

Execute the parent task and all sub-tasks in order using test-driven development (TDD) approach with Android testing tools.

<typical_android_task_structure>
  <first_subtask>Write tests for Android feature (Unit/Compose UI tests)</first_subtask>
  <middle_subtasks>Android implementation steps</middle_subtasks>
  <final_subtask>Verify all Android tests pass</final_subtask>
</typical_android_task_structure>

<execution_order>
  <subtask_1_tests>
    IF sub-task 1 is "Write tests for [Android feature]":
      - Write unit tests for ViewModels and repositories
      - Write Compose UI tests for screens/components
      - Write instrumentation tests if needed
      - Include edge cases and error handling
      - Run tests to ensure they fail appropriately
      - Mark sub-task 1 complete
  </subtask_1_tests>

  <middle_subtasks_implementation>
    FOR each Android implementation sub-task (2 through n-1):
      - Implement Compose UI components
      - Implement ViewModels with proper state management
      - Implement Repository pattern with Room/API integration
      - Handle navigation flow
      - Apply Material Design 3 styling
      - Make relevant tests pass
      - Update any adjacent/related tests if needed
      - Refactor while keeping tests green
      - Mark sub-task complete
  </middle_subtasks_implementation>

  <final_subtask_verification>
    IF final sub-task is "Verify all tests pass":
      - Run unit tests (./gradlew test)
      - Run Compose UI tests
      - Run instrumentation tests if applicable
      - Fix any remaining failures
      - Ensure no regressions in existing functionality
      - Mark final sub-task complete
  </final_subtask_verification>
</execution_order>

<android_test_management>
  <new_tests>
    - Written in first sub-task
    - Cover all aspects of Android feature
    - Include Compose UI tests for screens/components
    - Include unit tests for ViewModels and repositories
    - Include edge cases and error handling
  </new_tests>
  <test_updates>
    - Made during implementation sub-tasks
    - Update expectations for changed behavior
    - Maintain backward compatibility
    - Update integration tests as needed
  </test_updates>
</android_test_management>

<android_implementation_patterns>
  <ui_layer>
    - Use Jetpack Compose for all UI
    - Follow Material Design 3 guidelines
    - Implement proper state management
    - Handle configuration changes
  </ui_layer>
  <viewmodel_layer>
    - Use StateFlow/LiveData for state
    - Handle business logic
    - Manage UI state properly
    - Handle lifecycle correctly
  </viewmodel_layer>
  <data_layer>
    - Implement Repository pattern
    - Use Room for local storage
    - Use Retrofit for network calls
    - Handle offline-first scenarios
  </data_layer>
</android_implementation_patterns>

<instructions>
  ACTION: Execute sub-tasks in their defined order
  RECOGNIZE: First sub-task typically writes all Android tests
  IMPLEMENT: Middle sub-tasks build Android functionality
  VERIFY: Final sub-task ensures all Android tests pass
  UPDATE: Mark each sub-task complete as finished
  FOLLOW: Android architecture best practices (MVVM)
</instructions>

</step>

<step number="6" subagent="test-runner" name="android_test_verification">

### Step 6: Android Task-Specific Test Verification

Use the test-runner subagent to run and verify only the Android tests specific to this parent task (not the full test suite) to ensure the Android feature is working correctly.

<focused_test_execution>
  <run_only>
    - All new Android tests written for this parent task
    - All Android tests updated during this task
    - Tests directly related to this Android feature
    - Both unit tests and Compose UI tests
  </run_only>
  <skip>
    - Full Android test suite (done later in execute-tasks.md)
    - Unrelated test files
  </skip>
</focused_test_execution>

<android_test_commands>
  <unit_tests>./gradlew test[VariantName]UnitTest</unit_tests>
  <instrumented_tests>./gradlew connected[VariantName]AndroidTest</instrumented_tests>
  <specific_test_class>./gradlew test --tests [TestClassName]</specific_test_class>
</android_test_commands>

<final_verification>
  IF any test failures:
    - Debug and fix the specific Android issue
    - Re-run only the failed Android tests
    - Check for Android-specific issues (lifecycle, state, etc.)
  ELSE:
    - Confirm all task-specific Android tests passing
    - Ready to proceed
</final_verification>

<instructions>
  ACTION: Use test-runner subagent
  REQUEST: "Run Android tests for [this parent task's test files]:
            - Unit tests: [SPECIFIC_TEST_CLASSES]
            - Compose UI tests: [SPECIFIC_UI_TEST_CLASSES]"
  WAIT: For test-runner analysis
  PROCESS: Returned failure information
  VERIFY: 100% pass rate for task-specific Android tests
  CONFIRM: This Android feature's tests are complete
</instructions>

</step>

<step number="7" name="android_task_status_updates">

### Step 7: Mark Android task and sub-tasks complete

IMPORTANT: In the tasks.md file, mark this Android task and its sub-tasks complete by updating each task checkbox to [x].

<update_format>
  <completed>- [x] Android task description</completed>
  <incomplete>- [ ] Android task description</incomplete>
  <blocked>
    - [ ] Android task description
    ⚠️ Blocking issue: [ANDROID_SPECIFIC_DESCRIPTION]
  </blocked>
</update_format>

<android_blocking_criteria>
  <attempts>maximum 3 different approaches</attempts>
  <action>document blocking issue with Android context</action>
  <emoji>⚠️</emoji>
  <android_specifics>
    - Build errors
    - Compose compilation issues
    - Test failures
    - Device compatibility issues
  </android_specifics>
</android_blocking_criteria>

<instructions>
  ACTION: Update tasks.md after each Android task completion
  MARK: [x] for completed items immediately
  DOCUMENT: Android blocking issues with ⚠️ emoji
  LIMIT: 3 attempts before marking as blocked
  CONTEXT: Include Android-specific error details
</instructions>

</step>

</process_flow>

<post_flight_check>
  EXECUTE: @.agent-os/instructions/meta/post-flight.md
</post_flight_check>