# Handoff (2026-12-09)

Done today: per-person share breakdown on trip page (0fa82be and 6d49c76 pushed, live). H2 console off by default.

Fixed 2026-12-09 (uncommitted, not browser-tested): style.css rules moved out of reduced-motion block; trip.html has 'tap for breakdown'. Slop Patterns ran on CSS: Inter (A2), -0.05em on .pay-big (A22). UI Design Review (UXKIN) is NOT enabled on the account, so not run; phone/desktop render review not done.

Redesign 2026-12-09 (uncommitted, NOT seen in a browser): Inter -> DM Sans body + Fraunces display (h1, h2, .pay-big); warm paper/terracotta palette light+dark; .pay-big tracking -0.02em; font link in all 4 templates. Browser pane refused localhost:8082, so no phone/desktop screenshots. Run: .claude/launch.json (JAVA_HOME ms-21.0.12.1). Check terracotta contrast on dark buttons and the look of #4 (pill buttons/18px radius) next.

Round 2 (PR #32): ticket-style cards (6px radius, printed border), rectangular stamp buttons, dated kicker above title, stamp status badges, dashed route progress, boarding-pass price block with tear line + notches. Tests pass; still not seen rendered by Claude.

Open:
- (DONE) style.css: .edit-cost, .me-row, .plain-form, .remove-list rules sit inside `@media (prefers-reduced-motion: reduce)`, so only apply for reduced-motion users. Move the closing brace.
- (DONE) trip.html: the big total's click-to-open breakdown has no hint it is clickable. Add "tap for breakdown".
- Design looks generic (Apple-style Inter/blue/pills, no trip personality). Plan: install UI Design Review (UXKIN) plugin, run it in a fresh session after real-user feedback; Slop Patterns and frontend-design are enabled on the account but did not load in the old session.
- Uncommitted user edits: README.md, GroupController.java (MAX_TARGET_SIZE). Not mine, not pushed.
