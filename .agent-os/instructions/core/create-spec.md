---
description: Spec Creation Rules for Agent OS - Android Apps
globs:
alwaysApply: false
version: 1.1
encoding: UTF-8
---

# Spec Creation Rules - Android Apps

## Overview

Generate detailed Android feature specifications aligned with app roadmap and mission.

<pre_flight_check>
  EXECUTE: @.agent-os/instructions/meta/pre-flight.md
</pre_flight_check>

<process_flow>

<step number="1" subagent="context-fetcher" name="spec_initiation">

### Step 1: Spec Initiation

Use the context-fetcher subagent to identify spec initiation method by either finding the next uncompleted roadmap item when user asks "what's next?" or accepting a specific Android feature spec idea from the user.

<option_a_flow>
  <trigger_phrases>
    - "what's next?"
  </trigger_phrases>
  <actions>
    1. CHECK @.agent-os/product/roadmap.md
    2. FIND next uncompleted item
    3. SUGGEST item to user
    4. WAIT for approval
  </actions>
</option_a_flow>

<option_b_flow>
  <trigger>user describes specific Android feature spec idea</trigger>
  <accept>any format, length, or detail level</accept>
  <proceed>to context gathering</proceed>
</option_b_flow>

</step>

<step number="2" subagent="context-fetcher" name="context_gathering">

### Step 2: Context Gathering (Conditional)

Use the context-fetcher subagent to read @.agent-os/product/mission-lite.md and @.agent-os/product/tech-stack.md only if not already in context to ensure minimal context for Android spec alignment.

<conditional_logic>
  IF both mission-lite.md AND tech-stack.md already read in current context:
    SKIP this entire step
    PROCEED to step 3
  ELSE:
    READ only files not already in context:
      - mission-lite.md (if not in context)
      - tech-stack.md (if not in context)
    CONTINUE with context analysis
</conditional_logic>

<context_analysis>
  <mission_lite>core app purpose and value</mission_lite>
  <tech_stack>Android technical requirements</tech_stack>
</context_analysis>

</step>

<step number="3" subagent="context-fetcher" name="requirements_clarification">

### Step 3: Requirements Clarification

Use the context-fetcher subagent to clarify Android-specific scope boundaries and technical considerations by asking numbered questions as needed to ensure clear requirements before proceeding.

<clarification_areas>
  <scope>
    - in_scope: what Android functionality is included
    - out_of_scope: what is excluded (optional)
  </scope>
  <technical>
    - UI/UX requirements (Compose components)
    - Navigation requirements
    - Data persistence needs
    - Background processing needs
    - Integration points (APIs, other apps)
    - Android permissions required
  </technical>
  <mobile_specific>
    - Offline functionality
    - Push notifications
    - Device sensors usage
    - Performance considerations
  </mobile_specific>
</clarification_areas>

<decision_tree>
  IF clarification_needed:
    ASK numbered_questions
    WAIT for_user_response
  ELSE:
    PROCEED to_date_determination
</decision_tree>

</step>

<step number="4" subagent="date-checker" name="date_determination">

### Step 4: Date Determination

Use the date-checker subagent to determine the current date in YYYY-MM-DD format for folder naming. The subagent will output today's date which will be used in subsequent steps.

<subagent_output>
  The date-checker subagent will provide the current date in YYYY-MM-DD format at the end of its response. Store this date for use in folder naming in step 5.
</subagent_output>

</step>

<step number="5" subagent="file-creator" name="spec_folder_creation">

### Step 5: Spec Folder Creation

Use the file-creator subagent to create directory: .agent-os/specs/YYYY-MM-DD-spec-name/ using the date from step 4.

Use kebab-case for spec name. Maximum 5 words in name.

<folder_naming>
  <format>YYYY-MM-DD-spec-name</format>
  <date>use stored date from step 4</date>
  <name_constraints>
    - max_words: 5
    - style: kebab-case
    - descriptive: true
  </name_constraints>
</folder_naming>

<example_names>
  - 2025-03-15-user-profile-screen
  - 2025-03-16-workout-tracking-flow
  - 2025-03-17-push-notifications
</example_names>

</step>

<step number="6" subagent="file-creator" name="create_spec_md">

### Step 6: Create spec.md

Use the file-creator subagent to create the file: .agent-os/specs/YYYY-MM-DD-spec-name/spec.md using this template:

<file_template>
  <header>
    # Android Feature Spec Requirements Document

    > Spec: [SPEC_NAME]
    > Created: [CURRENT_DATE]
  </header>
  <required_sections>
    - Overview
    - User Stories
    - Spec Scope
    - Out of Scope
    - Expected Deliverable
  </required_sections>
</file_template>

<section name="overview">
  <template>
    ## Overview

    [1-2_SENTENCE_ANDROID_FEATURE_GOAL_AND_OBJECTIVE]
  </template>
  <constraints>
    - length: 1-2 sentences
    - content: Android-specific goal and objective
  </constraints>
  <example>
    Implement a user profile screen using Jetpack Compose that allows users to view and edit their personal information with offline-first data handling. This feature will improve user engagement by providing easy access to account management within the app.
  </example>
</section>

<section name="user_stories">
  <template>
    ## User Stories

    ### [STORY_TITLE]

    As a [MOBILE_USER_TYPE], I want to [ACTION_ON_ANDROID], so that [MOBILE_BENEFIT].

    [DETAILED_ANDROID_WORKFLOW_DESCRIPTION]
  </template>
  <constraints>
    - count: 1-3 stories
    - include: Android-specific workflow and problem solved
    - format: title + story + details
    - consider: mobile usage patterns
  </constraints>
</section>

<section name="spec_scope">
  <template>
    ## Spec Scope

    1. **[ANDROID_FEATURE_NAME]** - [ONE_SENTENCE_DESCRIPTION]
    2. **[UI_COMPONENT_NAME]** - [ONE_SENTENCE_DESCRIPTION]
    3. **[DATA_HANDLING]** - [ONE_SENTENCE_DESCRIPTION]
  </template>
  <constraints>
    - count: 1-5 features
    - format: numbered list
    - description: one sentence each
    - include: UI, data, and business logic components
  </constraints>
</section>

<section name="out_of_scope">
  <template>
    ## Out of Scope

    - [EXCLUDED_ANDROID_FUNCTIONALITY_1]
    - [EXCLUDED_UI_COMPONENT_2]
    - [EXCLUDED_INTEGRATION_3]
  </template>
  <purpose>explicitly exclude Android functionalities</purpose>
</section>

<section name="expected_deliverable">
  <template>
    ## Expected Deliverable

    1. [TESTABLE_ANDROID_OUTCOME_1]
    2. [COMPOSE_UI_OUTCOME_2]
    3. [DATA_PERSISTENCE_OUTCOME_3]
  </template>
  <constraints>
    - count: 1-3 expectations
    - focus: device-testable outcomes
    - include: UI, functionality, and data outcomes
  </constraints>
</section>

</step>

<step number="7" subagent="file-creator" name="create_spec_lite_md">

### Step 7: Create spec-lite.md

Use the file-creator subagent to create the file: .agent-os/specs/YYYY-MM-DD-spec-name/spec-lite.md for the purpose of establishing a condensed Android spec for efficient AI context usage.

<file_template>
  <header>
    # Android Feature Spec Summary (Lite)
  </header>
</file_template>

<content_structure>
  <spec_summary>
    - source: Step 6 spec.md overview section
    - length: 1-3 sentences
    - content: core Android feature goal and objective
  </spec_summary>
</content_structure>

<content_template>
  [1-3_SENTENCES_SUMMARIZING_ANDROID_SPEC_GOAL_AND_OBJECTIVE]
</content_template>

<example>
  Implement user profile screen with Jetpack Compose allowing users to view and edit personal information with offline-first data handling. Users can update profile details, upload profile pictures, and sync changes when connectivity is available following Material Design 3 guidelines.
</example>

</step>

<step number="8" subagent="file-creator" name="create_technical_spec">

### Step 8: Create Technical Specification

Use the file-creator subagent to create the file: sub-specs/technical-spec.md using this template:

<file_template>
  <header>
    # Android Technical Specification

    This is the technical specification for the spec detailed in @.agent-os/specs/YYYY-MM-DD-spec-name/spec.md
  </header>
</file_template>

<spec_sections>
  <technical_requirements>
    - Jetpack Compose UI components
    - ViewModel architecture
    - Repository pattern implementation
    - Room database schema (if needed)
    - Navigation requirements
    - State management
    - Performance criteria
  </technical_requirements>
  <android_specific>
    - Target/Min SDK considerations
    - Permissions required
    - Background processing (if applicable)
    - Offline-first approach
    - Material Design 3 compliance
  </android_specific>
  <external_dependencies_conditional>
    - only include if new dependencies needed
    - new libraries/packages
    - justification for each
    - version requirements
  </external_dependencies_conditional>
</spec_sections>

<example_template>
  ## Technical Requirements

  ### UI Components
  - [COMPOSE_COMPONENT_1] - [PURPOSE]
  - [COMPOSE_COMPONENT_2] - [PURPOSE]

  ### Architecture
  - **ViewModel:** [SPECIFIC_VIEWMODEL_REQUIREMENTS]
  - **Repository:** [DATA_SOURCE_REQUIREMENTS]
  - **Navigation:** [NAVIGATION_FLOW]

  ### Android Specific
  - **Permissions:** [REQUIRED_PERMISSIONS]
  - **Offline Support:** [OFFLINE_BEHAVIOR]

  ## External Dependencies (Conditional)

  [ONLY_IF_NEW_DEPENDENCIES_NEEDED]
  - **[LIBRARY_NAME]** - [PURPOSE]
  - **Justification:** [REASON_FOR_INCLUSION]
</example_template>

<conditional_logic>
  IF spec_requires_new_external_dependencies:
    INCLUDE "External Dependencies" section
  ELSE:
    OMIT section entirely
</conditional_logic>

</step>

<step number="9" subagent="file-creator" name="create_database_schema">

### Step 9: Create Database Schema (Conditional)

Use the file-creator subagent to create the file: sub-specs/database-schema.md ONLY IF Room database changes needed for this task.

<decision_tree>
  IF spec_requires_database_changes:
    CREATE sub-specs/database-schema.md
  ELSE:
    SKIP this_step
</decision_tree>

<file_template>
  <header>
    # Room Database Schema

    This is the Room database schema implementation for the spec detailed in @.agent-os/specs/YYYY-MM-DD-spec-name/spec.md
  </header>
</file_template>

<schema_sections>
  <changes>
    - new entities
    - new DAOs
    - database version updates
    - migration scripts
  </changes>
  <specifications>
    - exact Kotlin entity classes
    - DAO interface methods
    - database migration code
    - foreign key relationships
  </specifications>
  <rationale>
    - reason for each change
    - performance considerations
    - data integrity rules
  </rationale>
</schema_sections>

</step>

<step number="10" subagent="file-creator" name="create_api_spec">

### Step 10: Create API Specification (Conditional)

Use the file-creator subagent to create file: sub-specs/api-spec.md ONLY IF API integration needed.

<decision_tree>
  IF spec_requires_api_integration:
    CREATE sub-specs/api-spec.md
  ELSE:
    SKIP this_step
</decision_tree>

<file_template>
  <header>
    # API Specification

    This is the API specification for the spec detailed in @.agent-os/specs/YYYY-MM-DD-spec-name/spec.md
  </header>
</file_template>

<api_sections>
  <endpoints>
    - HTTP method
    - endpoint path
    - request/response models
    - error handling
  </endpoints>
  <retrofit_implementation>
    - service interface
    - data models
    - repository integration
  </retrofit_implementation>
  <purpose>
    - endpoint rationale
    - integration with Android features
  </purpose>
</api_sections>

<endpoint_template>
  ## Endpoints

  ### [HTTP_METHOD] [ENDPOINT_PATH]

  **Purpose:** [DESCRIPTION]
  **Request Model:** [KOTLIN_DATA_CLASS]
  **Response Model:** [KOTLIN_DATA_CLASS]
  **Errors:** [POSSIBLE_ERRORS]

  ## Retrofit Implementation

  **Service Interface:** [INTERFACE_NAME]
  **Repository Method:** [METHOD_SIGNATURE]
</endpoint_template>

</step>

<step number="11" name="user_review">

### Step 11: User Review

Request user review of spec.md and all sub-specs files, waiting for approval or revision requests.

<review_request>
  I've created the Android feature spec documentation:

  - Spec Requirements: @.agent-os/specs/YYYY-MM-DD-spec-name/spec.md
  - Spec Summary: @.agent-os/specs/YYYY-MM-DD-spec-name/spec-lite.md
  - Technical Spec: @.agent-os/specs/YYYY-MM-DD-spec-name/sub-specs/technical-spec.md
  [LIST_OTHER_CREATED_SPECS]

  Please review and let me know if any changes are needed.

  When you're ready, run the /create-tasks command to have me build the tasks checklist from this Android spec.
</review_request>

</step>

</process_flow>

<post_flight_check>
  EXECUTE: @.agent-os/instructions/meta/post-flight.md
</post_flight_check>