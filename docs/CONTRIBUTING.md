# Contributing to AutoScroller

Welcome to the AutoScroller project! As we move into Phase 3 development, we have established a professional development workflow to protect the stability of the `v1.0.0` baseline while allowing for rapid feature development.

## Repository Structure & Branching Strategy

The repository follows a structured branching model:

```
main
│
├── phase3-development
│       │
│       ├── feature/per-app-profiles
│       ├── feature/gesture-presets
│       ├── feature/session-history
│       ├── feature/export-import
│       ├── feature/material3-polish
│       ├── feature/performance-dashboard
│       └── feature/developer-tools
│
├── bugfix/<issue>
│
├── hotfix/<critical-production-issue>
│
└── release/v1.1.0
```

### Branching Rules
- **Every feature gets its own branch.** Name it `feature/<feature-name>`.
- **Feature branches are created FROM `phase3-development`.** 
- **Completed features merge back INTO `phase3-development`.** Do not merge features directly into `main`.
- **Only stable, fully tested releases are merged into `main`.** The `main` branch must ALWAYS remain deployable.
- **Releases are tagged using Semantic Versioning (SemVer).**

## Development Workflow

Follow this exact development lifecycle for all Phase 3 work:

1. **Feature idea**
2. **Create feature branch** (from `phase3-development`)
3. **Implementation**
4. **Regression testing**
5. **Documentation update**
6. **Merge into `phase3-development`**
7. **Integration testing**
8. **Release branch** (when preparing a new version)
9. **Merge into `main`**
10. **Create release tag**
11. **Publish GitHub Release**

## Versioning Policy

We strictly follow Semantic Versioning (SemVer):

- **Patch (`v1.0.1`)**: Bug fixes only.
- **Minor (`v1.1.0`)**: New backwards-compatible features.
- **Major (`v2.0.0`)**: Breaking architectural changes.

## Git Conventions

- **Branch Naming**: 
  - `feature/<name>` for new features.
  - `bugfix/<name>` for non-critical bugs.
  - `hotfix/<name>` for critical production issues.
  - `release/vX.Y.Z` for release preparation.
- **Commit Messages**: Write clear, descriptive commit messages. Explain the *why* alongside the *what*.

## Pull Request Expectations
- Ensure the code follows the established Architecture Principles outlined in the Phase 3 Roadmap.
- All PRs must include a completed regression checklist.
- Verify that `SessionManager`, `AccessibilityService`, `ForegroundService`, and other core components follow their documented responsibilities.

## Testing & Regression Checklist
Before merging any code:
- [ ] Working tree is clean.
- [ ] No regression introduced to the core scrolling engine.
- [ ] Bounded recovery works correctly during gesture dispatch failures.
- [ ] Battery consumption / performance metrics are within acceptable limits.

## Documentation Requirements
- If you introduce a new feature, update the corresponding documentation.
- If you add or modify a configuration option, ensure it is documented for users.
- Submit your Feature Proposal using `docs/FEATURE_PROPOSAL_TEMPLATE.md` before starting implementation.
