---
description: Rules to initiate execution of a set of Android tasks using Agent OS
globs:
alwaysApply: false
version: 1.0
encoding: UTF-8
---

# Android Task Execution Rules

## Overview

Execute Android tasks for a given spec following three distinct phases:
1. Pre-execution setup (Steps 1-3)
2. Android task execution loop (Step 4)
3. Post-execution tasks (Step 5)

**IMPORTANT**: All three phases MUST be completed. Do not stop after phase 2.

<pre_flight_check>
  EXECUTE: @.agent-os/instructions/meta/pre-flight.md
</pre_flight_check>

<process_flow>

## Phase 1: Pre-Execution Setup

<step number="1" name="android_task_assignment">

### Step 1: Android Task Assignment

Identify which Android tasks to execute from the spec (using spec_srd_reference file path and optional specific_tasks array), defaulting to the next uncompleted parent task if not specified.

<task_selection>
  <explicit>user specifies exact Android task(s)</explicit>
  <implicit>find next uncompleted Android task in tasks.md</implicit>
</task_selection>

<instructions>
  ACTION: Identify Android task(s) to execute
  DEFAULT: Select next uncompleted parent task if not specified
  CONFIRM: Android task selection with user
</instructions>

</step>

<step number="2" subagent="context-fetcher" name="android_context_analysis">

### Step 2: Android Context Analysis

Use the context-fetcher subagent to gather minimal context for Android task understanding by always loading spec tasks.md, and conditionally loading @.agent-os/product/mission-lite.md, spec-lite.md, and sub-specs/technical-spec.md if not already in context.

<instructions>
  ACTION: Use context-fetcher subagent to:
    - REQUEST: "Get Android app pitch from mission-lite.md"
    - REQUEST: "Get Android spec summary from spec-lite.md"
    - REQUEST: "Get Android technical approach from technical-spec.md"
  PROCESS: Returned information with Android context
</instructions>

<context_gathering>
  <essential_docs>
    - tasks.md for Android task breakdown
  </essential_docs>
  <conditional_docs>
    - mission-lite.md for Android app alignment
    - spec-lite.md for Android feature summary
    - technical-spec.md for Android implementation details
  </conditional_docs>
</context_gathering>

</step>

<step number="3" subagent="git-workflow" name="android_git_branch_management">

### Step 3: Android Git Branch Management

Use the git-workflow subagent to manage git branches to ensure proper isolation by creating or switching to the appropriate branch for the Android spec.

<instructions>
  ACTION: Use git-workflow subagent
  REQUEST: "Check and manage branch for Android spec: [SPEC_FOLDER]
            - Create branch if needed
            - Switch to correct branch
            - Handle any uncommitted changes
            - Verify Android Studio project structure"
  WAIT: For branch setup completion
</instructions>

<branch_naming>
  <source>Android spec folder name</source>
  <format>exclude date prefix</format>
  <example>
    - folder: 2025-03-15-user-profile-screen
    - branch: user-profile-screen
  </example>
</branch_naming>

</step>

## Phase 2: Android Task Execution Loop

<step number="4" name="android_task_execution_loop">

### Step 4: Android Task Execution Loop

**IMPORTANT**: This is a loop. Execute ALL assigned Android tasks before proceeding to Phase 3.

Execute all assigned parent Android tasks and their subtasks using @.agent-os/instructions/core/execute-task.md instructions, continuing until all Android tasks are complete.

<execution_flow>
  LOAD @.agent-os/instructions/core/execute-task.md ONCE

  FOR each android_parent_task assigned in Step 1:
    EXECUTE instructions from execute-task.md with:
      - parent_task_number
      - all associated Android subtasks
      - Android-specific considerations
    WAIT for Android task completion
    UPDATE tasks.md status
  END FOR

  **IMPORTANT**: After loop completes, CONTINUE to Phase 3 (Step 5). Do not stop here.
</execution_flow>

<android_loop_considerations>
  <android_specific_checks>
    - Gradle build success
    - Compose UI compilation
    - Android test execution
    - Device compatibility
    - Performance validation
  </android_specific_checks>
</android_loop_considerations>

<loop_logic>
  <continue_conditions>
    - More unfinished Android parent tasks exist
    - User has not requested stop
    - Android build remains stable
  </continue_conditions>
  <exit_conditions>
    - All assigned Android tasks marked complete
    - User requests early termination
    - Blocking Android issue prevents continuation
  </exit_conditions>
</loop_logic>

<android_task_status_check>
  AFTER each Android task execution:
    CHECK tasks.md for remaining Android tasks
    VERIFY Android project builds successfully
    IF all assigned tasks complete:
      PROCEED to next step
    ELSE:
      CONTINUE with next Android task
</android_task_status_check>

<instructions>
  ACTION: Load execute-task.md instructions once at start
  REUSE: Same instructions for each Android parent task iteration
  LOOP: Through all assigned Android parent tasks
  UPDATE: Task status after each Android completion
  VERIFY: All Android tasks complete before proceeding
  HANDLE: Android-specific blocking issues appropriately
  CHECK: Android project builds after each task
  **IMPORTANT**: When all Android tasks complete, proceed to Step 5
</instructions>

</step>

## Phase 3: Post-Execution Tasks

<step number="5" name="android_post_execution_tasks">

### Step 5: Run the Android task completion steps

**CRITICAL**: This step MUST be executed after all Android tasks are implemented. Do not end the process without completing this phase.

After all Android tasks in tasks.md have been implemented, use @.agent-os/instructions/core/post-execution-tasks.md to run our series of steps we always run when finishing and delivering a new Android feature.

<instructions>
  LOAD: @.agent-os/instructions/core/post-execution-tasks.md once
  ACTION: execute all steps in the post-execution-tasks.md process_flow with Android context.
  **IMPORTANT**: This includes:
    - Running full Android test suite (Unit + UI tests)
    - Git workflow (commit, push, PR) for Android changes
    - Verifying Android task completion
    - Updating roadmap (if applicable)
    - Creating Android feature recap document
    - Generating Android completion summary
    - Playing notification sound
</instructions>

<android_post_execution_specifics>
  <testing>
    - Run ./gradlew test for unit tests
    - Run Compose UI tests
    - Verify instrumentation tests if applicable
    - Check Android lint warnings
  </testing>
  <build_verification>
    - Ensure clean Gradle build
    - Verify APK generation
    - Check for Android-specific warnings
  </build_verification>
</android_post_execution_specifics>

</step>

</process_flow>

<post_flight_check>
  EXECUTE: @.agent-os/instructions/meta/post-flight.md
</post_flight_check>