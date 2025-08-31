---
description: Common Pre-Flight Steps for Agent OS Android Instructions
globs:
alwaysApply: false
version: 1.0
encoding: UTF-8
---

# Android Pre-Flight Rules

- IMPORTANT: For any step that specifies a subagent in the subagent="" XML attribute you MUST use the specified subagent to perform the instructions for that step.

- Process XML blocks sequentially

- Read and execute every numbered step in the process_flow EXACTLY as the instructions specify.

- If you need clarification on any details of your current Android task, stop and ask the user specific numbered questions and then continue once you have all of the Android information you need.

- Use exact templates as provided, adapting for Android-specific content

- Consider Android development context:
  - Jetpack Compose vs View system
  - MVVM architecture patterns
  - Android SDK version considerations
  - Material Design guidelines
  - Device compatibility requirements
  - Performance and battery optimization
  - Android-specific testing approaches