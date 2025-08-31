---
description: Create an Agent OS tasks list from an approved Android feature spec
globs:
alwaysApply: false
version: 1.1
encoding: UTF-8
---

# Android Spec Task Creation Rules

## Overview

With the user's approval, proceed to creating a tasks list based on the current Android feature spec.

<pre_flight_check>
  EXECUTE: @.agent-os/instructions/meta/pre-flight.md
</pre_flight_check>

<process_flow>

<step number="1" subagent="file-creator" name="create_tasks">

### Step 1: Create tasks.md

Use the file-creator subagent to create file: tasks.md inside of the current Android feature's spec folder.

<file_template>
  <header>
    # Android Feature Spec Tasks
  </header>
</file_template>

<task_structure>
  <major_tasks>
    - count: 1-5
    - format: numbered checklist
    - grouping: by Android component or feature layer
  </major_tasks>
  <subtasks>
    - count: up to 8 per major task
    - format: decimal notation (1.1, 1.2)
    - first_subtask: typically write tests (unit/UI tests)
    - android_specific: include Compose UI, ViewModel, Repository
    - last_subtask: verify all tests pass
  </subtasks>
</task_structure>

<android_task_patterns>
  <ui_tasks>
    - Write Compose UI tests
    - Implement Compose screens/components
    - Handle UI state management
    - Apply Material Design 3
  </ui_tasks>
  <architecture_tasks>
    - Implement ViewModel
    - Create/update Repository
    - Handle data flow
    - Manage navigation
  </architecture_tasks>
  <data_tasks>
    - Room database changes
    - API integration
    - Offline-first implementation
    - Data validation
  </data_tasks>
</android_task_patterns>

<task_template>
  ## Tasks

  - [ ] 1. [ANDROID_UI_TASK_DESCRIPTION]
    - [ ] 1.1 Write Compose UI tests for [COMPONENT]
    - [ ] 1.2 [COMPOSE_IMPLEMENTATION_STEP]
    - [ ] 1.3 [STATE_MANAGEMENT_STEP]
    - [ ] 1.4 Apply Material Design 3 styling
    - [ ] 1.5 Verify all UI tests pass

  - [ ] 2. [VIEWMODEL_TASK_DESCRIPTION]
    - [ ] 2.1 Write ViewModel unit tests
    - [ ] 2.2 [VIEWMODEL_IMPLEMENTATION_STEP]
    - [ ] 2.3 [STATE_HANDLING_STEP]
    - [ ] 2.4 Verify all ViewModel tests pass

  - [ ] 3. [DATA_LAYER_TASK_DESCRIPTION]
    - [ ] 3.1 Write Repository/DAO tests
    - [ ] 3.2 [DATA_IMPLEMENTATION_STEP]
    - [ ] 3.3 [OFFLINE_HANDLING_STEP]
    - [ ] 3.4 Verify all data tests pass
</task_template>

<ordering_principles>
  - Consider Android architecture layers (UI -> ViewModel -> Repository)
  - Follow TDD approach with Android testing tools
  - Group related Compose components
  - Build incrementally with testable outcomes
  - Include offline-first considerations
</ordering_principles>

</step>

<step number="2" name="execution_readiness">

### Step 2: Execution Readiness Check

Evaluate readiness to begin Android implementation by presenting the first task summary and requesting user confirmation to proceed.

<readiness_summary>
  <present_to_user>
    - Android spec name and description
    - First task summary from tasks.md
    - Estimated complexity/scope for Android development
    - Key Android deliverables for task 1
    - Required Android tools/setup
  </present_to_user>
</readiness_summary>

<execution_prompt>
  PROMPT: "The Android spec planning is complete. The first task is:

  **Task 1:** [FIRST_TASK_TITLE]
  [BRIEF_DESCRIPTION_OF_ANDROID_TASK_1_AND_SUBTASKS]

  This will involve:
  - Jetpack Compose UI development
  - Android testing (Unit/UI tests)
  - MVVM architecture implementation

  Would you like me to proceed with implementing Task 1? I will focus only on this first task and its subtasks unless you specify otherwise.

  Type 'yes' to proceed with Task 1, or let me know if you'd like to review or modify the plan first."
</execution_prompt>

<execution_flow>
  IF user_confirms_yes:
    REFERENCE: @.agent-os/instructions/core/execute-tasks.md
    FOCUS: Only Task 1 and its subtasks
    CONSTRAINT: Do not proceed to additional tasks without explicit user request
  ELSE:
    WAIT: For user clarification or modifications
</execution_flow>

</step>

</process_flow>

<post_flight_check>
  EXECUTE: @.agent-os/instructions/meta/post-flight.md
</post_flight_check>