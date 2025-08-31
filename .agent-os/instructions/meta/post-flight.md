---
description: Common Post-Flight Steps for Agent OS Android Instructions
globs:
alwaysApply: false
version: 1.0
encoding: UTF-8
---

# Android Post-Flight Rules

After completing all steps in a process_flow, always review your work and verify:

- Every numbered step has read, executed, and delivered according to its instructions with proper Android context.

- All steps that specified a subagent should be used, did in fact delegate those tasks to the specified subagent. IF they did not, see why the subagent was not used and report your findings to the user.

- IF you notice a step wasn't executed according to it's instructions, report your findings and explain which part of the Android instructions were misread or skipped and why.

- Android-specific verification:
  - All Android features work as expected
  - Proper MVVM architecture is followed
  - Jetpack Compose components follow best practices
  - Material Design guidelines are adhered to
  - Android tests (unit/UI) are passing
  - No Android lint warnings for critical issues
  - Proper Android project structure is maintained