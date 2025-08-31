---
description: Rules to finish off and deliver Android features using Agent OS
globs:
alwaysApply: false
version: 1.0
encoding: UTF-8
---

# Android Task Completion Rules

## Overview

Follow these steps to mark your Android progress updates, create a recap, and deliver the final Android feature to the user.

<pre_flight_check>
  EXECUTE: @.agent-os/instructions/meta/pre-flight.md
</pre_flight_check>

<process_flow>

<step number="1" subagent="test-runner" name="android_test_suite_verification">

### Step 1: Run All Android Tests

Use the test-runner subagent to run ALL tests in the Android app's test suite to ensure no regressions and fix any failures until all tests pass.

<instructions>
  ACTION: Use test-runner subagent
  REQUEST: "Run the full Android test suite:
            - Unit tests: ./gradlew test
            - Instrumentation tests: ./gradlew connectedAndroidTest
            - Compose UI tests if applicable"
  WAIT: For test-runner analysis
  PROCESS: Fix any reported Android test failures
  REPEAT: Until all Android tests pass
</instructions>

<android_test_execution>
  <order>
    1. Run unit tests (./gradlew test)
    2. Run Compose UI tests
    3. Run instrumentation tests if applicable
    4. Check Android lint warnings
    5. Fix any failures
  </order>
  <requirement>100% pass rate for all Android tests</requirement>
</android_test_execution>

<android_failure_handling>
  <action>troubleshoot and fix Android-specific issues</action>
  <priority>before proceeding</priority>
  <considerations>
    - Android lifecycle issues
    - Compose state management
    - Room database migrations
    - API integration problems
  </considerations>
</android_failure_handling>

</step>

<step number="2" subagent="git-workflow" name="android_git_workflow">

### Step 2: Android Git Workflow

Use the git-workflow subagent to create git commit, push to GitHub, and create pull request for the implemented Android features.

<instructions>
  ACTION: Use git-workflow subagent
  REQUEST: "Complete git workflow for Android [SPEC_NAME] feature:
            - Spec: [SPEC_FOLDER_PATH]
            - Changes: All modified Android files
            - Target: main branch
            - Description: [SUMMARY_OF_IMPLEMENTED_ANDROID_FEATURES]"
  WAIT: For workflow completion
  PROCESS: Save PR URL for Android summary
</instructions>

<android_commit_process>
  <commit>
    <message>descriptive summary of Android changes</message>
    <format>conventional commits if applicable</format>
    <android_specifics>mention UI components, ViewModels, etc.</android_specifics>
  </commit>
  <push>
    <target>Android spec branch</target>
    <remote>origin</remote>
  </push>
  <pull_request>
    <title>descriptive Android PR title</title>
    <description>Android functionality recap with technical details</description>
  </pull_request>
</android_commit_process>

</step>

<step number="3" subagent="project-manager" name="android_tasks_list_check">

### Step 3: Android Tasks Completion Verification

Use the project-manager subagent to read the current Android spec's tasks.md file and verify that all tasks have been properly marked as complete with [x] or documented with blockers.

<instructions>
  ACTION: Use project-manager subagent
  REQUEST: "Verify that all Android tasks have been marked with their outcome:
            - Read [SPEC_FOLDER_PATH]/tasks.md
            - Check all Android tasks are marked complete with [x] or (in rare cases) a documented blocking issue."
  WAIT: For Android task verification analysis
  PROCESS: Update Android task status as needed
</instructions>

</step>

<step number="4" subagent="project-manager" name="android_roadmap_progress_check">

### Step 4: Android Roadmap Progress Update (conditional)

Use the project-manager subagent to read @.agent-os/product/roadmap.md and mark Android roadmap items as complete with [x] ONLY IF the executed tasks have completed any Android roadmap item(s) and the spec completes that item.

<conditional_execution>
  <preliminary_check>
    EVALUATE: Did executed Android tasks complete any roadmap item(s)?
    IF NO:
      SKIP this entire step
      PROCEED to step 5
    IF YES:
      CONTINUE with Android roadmap check
  </preliminary_check>
</conditional_execution>

<android_roadmap_criteria>
  <update_when>
    - Android spec fully implements roadmap feature
    - all related Android tasks completed
    - Android tests passing
    - UI properly implemented with Compose/Views
  </update_when>
</android_roadmap_criteria>

<instructions>
  ACTION: First evaluate if Android roadmap check is needed
      SKIP: If Android tasks clearly don't complete roadmap items
  EVALUATE: If current Android spec completes roadmap goals
  UPDATE: Mark Android roadmap items complete with [x] if applicable
</instructions>

</step>

<step number="5" subagent="project-manager" name="android_document_recap">

### Step 5: Create Android Recap Document

Use the project-manager subagent to create a recap document in .agent-os/recaps/ folder that summarizes what Android functionality was built for this spec.

<instructions>
  ACTION: Use project-manager subagent
  REQUEST: "Create Android recap document for current spec:
            - Create file: .agent-os/recaps/[SPEC_FOLDER_NAME].md
            - Use template format with completed Android features summary
            - Include context from spec-lite.md
            - Document: [SPEC_FOLDER_PATH]"
  WAIT: For Android recap document creation
  PROCESS: Verify file is created with proper Android content
</instructions>

<android_recap_template>
  # [yyyy-mm-dd] Android Recap: Feature Name

  This recaps what Android functionality was built for the spec documented at .agent-os/specs/[spec-folder-name]/spec.md.

  ## Android Recap

  [1 paragraph summary plus short bullet list of what Android components were completed]
  
  ### Implemented Components
  - **UI Components:** [List of Compose components or Views created]
  - **ViewModels:** [List of ViewModels implemented]
  - **Repository/Data:** [Data layer components]
  - **Navigation:** [Navigation changes]
  - **Tests:** [Testing coverage added]

  ### Technical Details
  - **Architecture:** [MVVM implementation details]
  - **Dependencies:** [New Android dependencies added]
  - **Database:** [Room changes if applicable]
  - **API:** [Network integration if applicable]

  ## Context

  [Copy the summary found in spec-lite.md to provide concise context of what the initial Android goal for this spec was]
</android_recap_template>

<file_creation>
  <location>.agent-os/recaps/</location>
  <naming>[SPEC_FOLDER_NAME].md</naming>
  <format>markdown with Android-specific details</format>
</file_creation>

<content_requirements>
  <summary>1 paragraph plus Android bullet points</summary>
  <context>from spec-lite.md summary</context>
  <reference>link to original Android spec</reference>
  <technical_details>Android architecture and implementation notes</technical_details>
</content_requirements>

</step>

<step number="7" subagent="project-manager" name="android_completion_summary">

### Step 7: Android Completion Summary

Use the project-manager subagent to create a structured summary message with emojis showing what Android functionality was done, any issues, testing instructions, and PR link.

<android_summary_template>
  ## ✅ Android Features Completed

  1. **[ANDROID_FEATURE_1]** - [ONE_SENTENCE_DESCRIPTION]
  2. **[ANDROID_FEATURE_2]** - [ONE_SENTENCE_DESCRIPTION]

  ### 🤖 Android Technical Details
  - **UI Framework:** [Jetpack Compose / View System]
  - **Architecture:** [MVVM implementation]
  - **Database:** [Room changes if applicable]
  - **Testing:** [Unit + UI tests added]

  ## ⚠️ Android Issues encountered

  [ONLY_IF_APPLICABLE]
  - **[ANDROID_ISSUE_1]** - [DESCRIPTION_AND_REASON]

  ## 📱 Ready to test on device/emulator

  [ONLY_IF_APPLICABLE]
  1. [STEP_1_TO_TEST_ON_ANDROID]
  2. [STEP_2_TO_TEST_ON_ANDROID]
  3. [ANDROID_SPECIFIC_TESTING_NOTES]

  ### 🏗️ Build Instructions
  - Run `./gradlew assembleDebug` to build
  - Run `./gradlew test` to run unit tests
  - Run `./gradlew connectedAndroidTest` for instrumentation tests

  ## 📦 Pull Request

  View PR: [GITHUB_PR_URL]
</android_summary_template>

<android_summary_sections>
  <required>
    - Android functionality recap
    - technical implementation details
    - pull request info
  </required>
  <conditional>
    - Android issues encountered (if any)
    - device testing instructions (if testable)
    - build and test commands
  </conditional>
</android_summary_sections>

<instructions>
  ACTION: Create comprehensive Android summary
  INCLUDE: All required sections with Android context
  ADD: Conditional sections if applicable to Android
  FORMAT: Use emoji headers for scannability
  DETAIL: Include Android-specific technical information
</instructions>

</step>

<step number="8" subagent="project-manager" name="android_completion_notification">

### Step 8: Android Task Completion Notification

Use the project-manager subagent to play a system sound to alert the user that Android tasks are complete.

<notification_command>
  afplay /System/Library/Sounds/Glass.aiff
</notification_command>

<instructions>
  ACTION: Play completion sound
  PURPOSE: Alert user that Android task is complete
</instructions>

</step>

</process_flow>

<post_flight_check>
  EXECUTE: @.agent-os/instructions/meta/post-flight.md
</post_flight_check>